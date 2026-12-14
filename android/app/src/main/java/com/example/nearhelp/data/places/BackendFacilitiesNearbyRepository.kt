package com.example.nearhelp.data.places

import android.util.Log
import com.example.nearhelp.data.api.FacilitiesApiService
import com.example.nearhelp.data.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Queries NearHelp's verified facility registry (/api/v1/facilities/nearby) within 3 km. */
class BackendFacilitiesNearbyRepository(
    private val apiService: FacilitiesApiService = RetrofitClient.getFacilitiesApiService(),
) : NearbyPlacesRepository {

    override suspend fun search(center: GeoPoint, category: NearbyCategory, language: String): List<NearbyPlace> =
        withContext(Dispatchers.IO) {
            val typeFilter = when (category) {
                NearbyCategory.HOSPITALS -> "hospital"
                NearbyCategory.EMERGENCY -> null
                NearbyCategory.PHARMACIES, NearbyCategory.POLICE -> return@withContext emptyList()
            }
            val response = apiService.getNearbyFacilities(
                latitude = center.latitude,
                longitude = center.longitude,
                radiusKm = NEARBY_RADIUS_METERS / 1000.0,
                type = typeFilter,
                verifiedOnly = true,
                limit = 50,
            )
            if (!response.isSuccessful) {
                val msg = "Facilities API failed with HTTP ${response.code()}"
                Log.w("BackendFacilities", msg)
                error(msg)
            }
            val body = response.body() ?: return@withContext emptyList()
            body.facilities
                .filter { dto ->
                    when (category) {
                        NearbyCategory.EMERGENCY -> dto.facilityType in setOf("aed", "trauma_center", "hospital")
                        NearbyCategory.HOSPITALS -> dto.facilityType in setOf("hospital", "trauma_center", "clinic")
                        else -> false
                    }
                }
                .map { dto ->
                    val point = GeoPoint(dto.latitude, dto.longitude)
                    val phone = dto.emergencyHelpline?.takeIf { it.isNotBlank() } ?: dto.phone?.takeIf { it.isNotBlank() }
                    val extraDetail = listOfNotNull(
                        dto.traumaLevel?.takeIf { it.isNotBlank() },
                        dto.aedLocationDescription?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    val fullAddress = listOfNotNull(
                        dto.address.takeIf { it.isNotBlank() },
                        extraDetail.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    NearbyPlace(
                        id = "nearhelp-${dto.id}",
                        name = dto.name,
                        address = fullAddress,
                        point = point,
                        phone = phone,
                        mapsUrl = "https://www.google.com/maps/search/?api=1&query=${dto.latitude},${dto.longitude}",
                        sourceLabel = "NearHelp Verified",
                    )
                }
        }
}
