package com.example.nearhelp.data.places

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Multi-provider nearby places repository: tries Google Places SDK first, then transparently falls
 * back to (and enriches with) live OpenStreetMap Overpass and NearHelp's verified facility API.
 */
class ResilientNearbyPlacesRepository(
    private val primary: NearbyPlacesRepository,
    private val overpass: NearbyPlacesRepository,
    private val backend: NearbyPlacesRepository,
) : NearbyPlacesRepository {

    override suspend fun search(center: GeoPoint, category: NearbyCategory, language: String): List<NearbyPlace> =
        coroutineScope {
            val primaryAttempt = runCatching { primary.search(center, category, language) }
                .onFailure { if (it is CancellationException) throw it }

            val primaryResults = primaryAttempt.getOrNull()
            if (!primaryResults.isNullOrEmpty()) {
                if (category == NearbyCategory.HOSPITALS || category == NearbyCategory.EMERGENCY) {
                    val backendResults = runCatching { backend.search(center, category, language) }
                        .onFailure { if (it is CancellationException) throw it }
                        .getOrNull()
                        .orEmpty()
                    return@coroutineScope mergeAndDeduplicatePlaces(listOf(primaryResults, backendResults))
                }
                return@coroutineScope primaryResults
            }

            val overpassDeferred = async {
                runCatching { overpass.search(center, category, language) }
                    .onFailure { if (it is CancellationException) throw it }
            }
            val backendDeferred = if (category == NearbyCategory.HOSPITALS || category == NearbyCategory.EMERGENCY) {
                async {
                    runCatching { backend.search(center, category, language) }
                        .onFailure { if (it is CancellationException) throw it }
                }
            } else {
                null
            }

            val overpassAttempt = overpassDeferred.await()
            val backendAttempt = backendDeferred?.await()

            val anySucceeded = primaryAttempt.isSuccess ||
                overpassAttempt.isSuccess ||
                (backendAttempt?.isSuccess == true)

            if (!anySucceeded) {
                throw overpassAttempt.exceptionOrNull()
                    ?: primaryAttempt.exceptionOrNull()
                    ?: backendAttempt?.exceptionOrNull()
                    ?: IllegalStateException("All nearby search providers failed")
            }

            val lists = listOfNotNull(
                backendAttempt?.getOrNull(),
                overpassAttempt.getOrNull(),
                primaryResults,
            )
            mergeAndDeduplicatePlaces(lists)
        }

    companion object {
        fun mergeAndDeduplicatePlaces(lists: List<List<NearbyPlace>>): List<NearbyPlace> {
            val merged = mutableListOf<NearbyPlace>()
            for (list in lists) {
                for (candidate in list) {
                    if (!candidate.point.valid || candidate.name.isBlank()) continue
                    val duplicateIndex = merged.indexOfFirst { existing ->
                        existing.id == candidate.id || isSamePhysicalPlace(existing, candidate)
                    }
                    if (duplicateIndex == -1) {
                        merged.add(candidate)
                    } else {
                        val existing = merged[duplicateIndex]
                        merged[duplicateIndex] = preferRicherPlace(existing, candidate)
                    }
                }
            }
            return merged
        }

        private fun isSamePhysicalPlace(a: NearbyPlace, b: NearbyPlace): Boolean {
            if (a.point.distanceTo(b.point) > 200.0) return false
            val normA = normalizeName(a.name)
            val normB = normalizeName(b.name)
            if (normA.isEmpty() || normB.isEmpty()) return false
            if (normA == normB) return true
            return minOf(normA.length, normB.length) >= 8 && (normA.contains(normB) || normB.contains(normA))
        }

        private fun normalizeName(name: String): String =
            name.lowercase().replace(Regex("[^a-z0-9]"), "")

        private fun preferRicherPlace(existing: NearbyPlace, candidate: NearbyPlace): NearbyPlace {
            val existingScore = metadataScore(existing)
            val candidateScore = metadataScore(candidate)
            return if (candidateScore > existingScore) candidate else existing
        }

        private fun metadataScore(place: NearbyPlace): Int {
            var score = 0
            if (place.address.isNotBlank()) score += 2
            if (!place.phone.isNullOrBlank()) score += 2
            if (!place.mapsUrl.isNullOrBlank()) score += 1
            return score
        }
    }
}
