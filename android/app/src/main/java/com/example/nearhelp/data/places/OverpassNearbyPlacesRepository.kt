package com.example.nearhelp.data.places

import android.util.Log
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * Live OpenStreetMap Overpass API repository for hospitals, pharmacies, police stations, and
 * emergency response units within 3 km. Requires no API key or Cloud billing.
 */
class OverpassNearbyPlacesRepository(
    private val client: OkHttpClient = defaultClient,
    private val endpoints: List<String> = DEFAULT_ENDPOINTS,
) : NearbyPlacesRepository {

    override suspend fun search(center: GeoPoint, category: NearbyCategory, language: String): List<NearbyPlace> =
        withContext(Dispatchers.IO) {
            val query = buildOverpassQuery(center, category)
            val encodedBody = "data=${URLEncoder.encode(query, Charsets.UTF_8.name())}"
            var lastError: Exception? = null

            for (endpoint in endpoints) {
                try {
                    val request = Request.Builder()
                        .url(endpoint)
                        .header("User-Agent", "NearHelp-Android/1.0")
                        .header("Accept", "application/json")
                        .post(encodedBody.toRequestBody("application/x-www-form-urlencoded; charset=utf-8".toMediaType()))
                        .build()

                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            throw IllegalStateException("Overpass HTTP ${response.code} from $endpoint")
                        }
                        val body = response.body?.string().orEmpty()
                        if (body.isBlank()) {
                            throw IllegalStateException("Empty Overpass response from $endpoint")
                        }
                        return@withContext parseOverpassResponse(body, category)
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("OverpassNearbyPlaces", "Overpass mirror $endpoint failed: ${e.message}")
                    lastError = e
                }
            }
            throw lastError ?: IllegalStateException("Overpass API unavailable")
        }

    companion object {
        private val DEFAULT_ENDPOINTS = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter",
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
        )

        private val defaultClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()
        }

        fun buildOverpassQuery(center: GeoPoint, category: NearbyCategory): String {
            val radius = NEARBY_RADIUS_METERS.toInt()
            val lat = center.latitude
            val lon = center.longitude
            val selectors = when (category) {
                NearbyCategory.HOSPITALS -> """
                    nwr["amenity"~"^(hospital|clinic)$"](around:$radius,$lat,$lon);
                    nwr["healthcare"~"^(hospital|clinic)$"](around:$radius,$lat,$lon);
                """.trimIndent()
                NearbyCategory.PHARMACIES -> """
                    nwr["amenity"="pharmacy"](around:$radius,$lat,$lon);
                    nwr["healthcare"="pharmacy"](around:$radius,$lat,$lon);
                    nwr["shop"="chemist"](around:$radius,$lat,$lon);
                """.trimIndent()
                NearbyCategory.POLICE -> """
                    nwr["amenity"="police"](around:$radius,$lat,$lon);
                """.trimIndent()
                NearbyCategory.EMERGENCY -> """
                    nwr["amenity"~"^(fire_station|police)$"](around:$radius,$lat,$lon);
                    nwr["emergency"~"^(ambulance_station|defibrillator|rescue_station|disaster_response)$"](around:$radius,$lat,$lon);
                """.trimIndent()
            }
            return "[out:json][timeout:12];(\n$selectors\n);out center tags 60;"
        }

        fun parseOverpassResponse(jsonBody: String, category: NearbyCategory): List<NearbyPlace> {
            val root = JSONObject(jsonBody)
            val elements = root.optJSONArray("elements") ?: return emptyList()
            val places = mutableListOf<NearbyPlace>()

            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val tags = el.optJSONObject("tags") ?: continue
                if (isClosedOrDisused(tags)) continue

                val centerObj = el.optJSONObject("center")
                val lat = if (el.has("lat")) el.optDouble("lat", Double.NaN) else centerObj?.optDouble("lat", Double.NaN) ?: Double.NaN
                val lon = if (el.has("lon")) el.optDouble("lon", Double.NaN) else centerObj?.optDouble("lon", Double.NaN) ?: Double.NaN
                val point = GeoPoint(lat, lon)
                if (!point.valid) continue

                val name = resolveName(tags, category) ?: continue
                val address = resolveAddress(tags)
                val phone = resolvePhone(tags)
                val osmType = el.optString("type", "node")
                val osmId = el.optLong("id", i.toLong())

                places.add(
                    NearbyPlace(
                        id = "osm-$osmType-$osmId",
                        name = name,
                        address = address,
                        point = point,
                        phone = phone,
                        mapsUrl = "https://www.google.com/maps/search/?api=1&query=$lat,$lon",
                        attributions = listOf("<a href=\"https://www.openstreetmap.org/copyright\">© OpenStreetMap contributors</a>"),
                        sourceLabel = "OpenStreetMap",
                    ),
                )
            }
            return places
        }

        private fun isClosedOrDisused(tags: JSONObject): Boolean {
            val keys = tags.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                if (key.startsWith("disused:") || key.startsWith("abandoned:") || key.startsWith("was:")) {
                    return true
                }
            }
            return false
        }

        private fun resolveName(tags: JSONObject, category: NearbyCategory): String? {
            val direct = listOf("name:en", "name", "official_name", "short_name", "brand", "operator")
                .firstNotNullOfOrNull { key -> tags.optString(key).trim().takeIf { it.isNotEmpty() } }
            if (direct != null) return direct

            if (category == NearbyCategory.EMERGENCY) {
                return when (tags.optString("emergency").trim()) {
                    "ambulance_station" -> "Ambulance Station"
                    "defibrillator" -> "Public AED Defibrillator"
                    "rescue_station" -> "Emergency Rescue Station"
                    "disaster_response" -> "Disaster Response Post"
                    else -> when (tags.optString("amenity").trim()) {
                        "fire_station" -> "Fire Station"
                        "police" -> "Police Post"
                        else -> null
                    }
                }
            }
            return null
        }

        private fun resolveAddress(tags: JSONObject): String {
            val full = tags.optString("addr:full").trim()
            if (full.isNotEmpty()) return full

            val house = tags.optString("addr:housenumber").trim()
            val street = tags.optString("addr:street").trim()
            val streetLine = listOf(house, street).filter { it.isNotEmpty() }.joinToString(", ")

            val locality = listOf("addr:suburb", "addr:neighbourhood", "addr:hamlet", "addr:quarter")
                .firstNotNullOfOrNull { tags.optString(it).trim().takeIf { v -> v.isNotEmpty() } }
            val city = listOf("addr:city", "addr:town", "addr:village", "addr:district")
                .firstNotNullOfOrNull { tags.optString(it).trim().takeIf { v -> v.isNotEmpty() } }
            val postcode = tags.optString("addr:postcode").trim().takeIf { it.isNotEmpty() }

            return listOfNotNull(
                streetLine.takeIf { it.isNotEmpty() },
                locality,
                city,
                postcode,
            ).distinct().joinToString(", ")
        }

        private fun resolvePhone(tags: JSONObject): String? {
            return listOf("contact:phone", "phone", "contact:mobile", "mobile")
                .firstNotNullOfOrNull { key -> tags.optString(key).trim().takeIf { it.isNotEmpty() } }
        }
    }
}
