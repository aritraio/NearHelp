package com.example.nearhelp.data.places

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResilientNearbyPlacesRepositoryTest {
    private val barasat = GeoPoint(22.722, 88.481)

    @Test
    fun primaryFailure_fallsBackToOverpassAndBackendAndDeduplicates() = runBlocking {
        val primary = FakeRepo(shouldFail = true)
        val osmHospital = NearbyPlace(
            id = "osm-1",
            name = "Barasat Government Medical College & Hospital",
            address = "",
            point = GeoPoint(22.7211, 88.4922),
        )
        val backendHospital = NearbyPlace(
            id = "nearhelp-1",
            name = "Barasat Government Medical College & Hospital",
            address = "80, Jessore Road, Barasat",
            point = GeoPoint(22.7212, 88.4923),
            phone = "+91 33 2552 3228",
        )
        val overpass = FakeRepo(results = listOf(osmHospital))
        val backend = FakeRepo(results = listOf(backendHospital))

        val repo = ResilientNearbyPlacesRepository(primary, overpass, backend)
        val results = repo.search(barasat, NearbyCategory.HOSPITALS, "en")

        assertEquals(1, results.size)
        assertEquals("nearhelp-1", results.first().id)
        assertEquals("+91 33 2552 3228", results.first().phone)
    }

    @Test
    fun allProvidersFail_propagatesException() = runBlocking {
        val repo = ResilientNearbyPlacesRepository(
            primary = FakeRepo(shouldFail = true),
            overpass = FakeRepo(shouldFail = true),
            backend = FakeRepo(shouldFail = true),
        )
        val outcome = runCatching { repo.search(barasat, NearbyCategory.HOSPITALS, "en") }
        assertTrue(outcome.isFailure)
    }

    private class FakeRepo(
        private val results: List<NearbyPlace> = emptyList(),
        private val shouldFail: Boolean = false,
    ) : NearbyPlacesRepository {
        override suspend fun search(center: GeoPoint, category: NearbyCategory, language: String): List<NearbyPlace> {
            if (shouldFail) error("Provider unavailable")
            return results
        }
    }
}
