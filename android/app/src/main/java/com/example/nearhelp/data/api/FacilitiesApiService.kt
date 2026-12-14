package com.example.nearhelp.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

data class FacilityDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("facility_type") val facilityType: String = "hospital",
    @SerializedName("address") val address: String = "",
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("emergency_helpline") val emergencyHelpline: String? = null,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("zone") val zone: String? = null,
    @SerializedName("bed_availability") val bedAvailability: Int = 0,
    @SerializedName("icu_availability") val icuAvailability: Int = 0,
    @SerializedName("trauma_level") val traumaLevel: String? = null,
    @SerializedName("aed_building_name") val aedBuildingName: String? = null,
    @SerializedName("aed_location_description") val aedLocationDescription: String? = null,
)

data class NearbyFacilitiesResponseDto(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("facilities") val facilities: List<FacilityDto> = emptyList(),
)

interface FacilitiesApiService {
    @GET("api/v1/facilities/nearby")
    suspend fun getNearbyFacilities(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius_km") radiusKm: Double = 3.0,
        @Query("type") type: String? = null,
        @Query("verified_only") verifiedOnly: Boolean = true,
        @Query("limit") limit: Int = 50,
    ): Response<NearbyFacilitiesResponseDto>
}
