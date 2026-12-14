package com.example.nearhelp.data.places

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OverpassNearbyPlacesRepositoryTest {
    private val barasat = GeoPoint(22.722, 88.481)

    @Test
    fun parseOverpassResponse_extractsNodesWayCentersAddressesPhonesAndSkipsDisused() {
        val json = """
            {
              "elements": [
                {
                  "type": "way",
                  "id": 1001,
                  "center": { "lat": 22.7211, "lon": 88.4922 },
                  "tags": {
                    "amenity": "hospital",
                    "name": "Barasat Government Medical College & Hospital",
                    "addr:street": "Jessore Road",
                    "addr:city": "Barasat",
                    "addr:postcode": "700124",
                    "phone": "+91 33 2552 3228"
                  }
                },
                {
                  "type": "node",
                  "id": 1002,
                  "lat": 22.7235,
                  "lon": 88.4815,
                  "tags": {
                    "amenity": "pharmacy",
                    "name": "Apollo Pharmacy Barasat",
                    "addr:full": "Champadali More, Barasat"
                  }
                },
                {
                  "type": "node",
                  "id": 1003,
                  "lat": 22.7240,
                  "lon": 88.4820,
                  "tags": {
                    "disused:amenity": "hospital",
                    "name": "Old Closed Clinic"
                  }
                }
              ]
            }
        """.trimIndent()

        val parsed = OverpassNearbyPlacesRepository.parseOverpassResponse(json, NearbyCategory.HOSPITALS)
        assertEquals(2, parsed.size)
        assertEquals("osm-way-1001", parsed[0].id)
        assertEquals("Barasat Government Medical College & Hospital", parsed[0].name)
        assertEquals("Jessore Road, Barasat, 700124", parsed[0].address)
        assertEquals("+91 33 2552 3228", parsed[0].phone)
        assertEquals("OpenStreetMap", parsed[0].sourceLabel)
        assertEquals("Champadali More, Barasat", parsed[1].address)
    }

    @Test
    fun search_fallsBackToSecondOverpassMirrorWhenFirstFails() = runBlocking {
        val failingServer = MockWebServer()
        val workingServer = MockWebServer()
        failingServer.enqueue(MockResponse().setResponseCode(504))
        workingServer.enqueue(
            MockResponse().setBody(
                """
                {
                  "elements": [
                    {
                      "type": "node",
                      "id": 42,
                      "lat": 22.7250,
                      "lon": 88.4800,
                      "tags": {
                        "amenity": "police",
                        "name": "Barasat Police Station"
                      }
                    }
                  ]
                }
                """.trimIndent(),
            ),
        )
        try {
            val repo = OverpassNearbyPlacesRepository(
                endpoints = listOf(failingServer.url("/").toString(), workingServer.url("/").toString()),
            )
            val results = repo.search(barasat, NearbyCategory.POLICE, "en")
            assertEquals(1, results.size)
            assertEquals("Barasat Police Station", results.first().name)
            assertTrue(failingServer.requestCount == 1)
            assertTrue(workingServer.requestCount == 1)
        } finally {
            failingServer.shutdown()
            workingServer.shutdown()
        }
    }
}
