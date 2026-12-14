package com.example.nearhelp.data.repository

import com.example.nearhelp.data.api.SessionTokens
import com.example.nearhelp.data.api.UserApiService
import com.example.nearhelp.data.api.models.EmergencyContact
import com.example.nearhelp.data.api.models.EmergencyContactCreateRequest
import com.example.nearhelp.data.api.models.EmergencyContactUpdateRequest
import com.example.nearhelp.data.api.models.LanguagePreferencesRequest
import com.example.nearhelp.data.api.models.MedicalIdResponse
import com.example.nearhelp.data.api.models.MedicalIdUpdateRequest
import com.example.nearhelp.data.api.models.UserProfileUpdateRequest
import com.example.nearhelp.data.api.models.UserResponse
import com.example.nearhelp.data.local.ITokenStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(
  private val apiService: UserApiService,
  private val tokenStorage: ITokenStorage,
  private val apiServiceProvider: (() -> UserApiService)? = null,
) : IUserRepository {

  private fun service(): UserApiService = apiServiceProvider?.invoke() ?: apiService

  private suspend fun getBearerToken(): String {
    if (!tokenStorage.getRefreshToken().isNullOrBlank()) {
      return SessionTokens.bearer()
    }
    val token = tokenStorage.getAccessToken() ?: ""
    return if (token.startsWith("Bearer ")) token else "Bearer $token"
  }

  private fun updateCachedProfile(transform: (UserResponse) -> UserResponse) {
    tokenStorage.getCachedUserProfile()?.let { current ->
      tokenStorage.saveCachedUserProfile(transform(current))
    }
  }

  override suspend fun getProfile(): Result<UserResponse> = withContext(Dispatchers.IO) {
    try {
      val response = service().getCurrentUserProfile(getBearerToken())
      if (response.isSuccessful && response.body() != null) {
        val user = response.body()!!
        tokenStorage.saveCachedUserProfile(user)
        Result.success(user)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to load profile (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun updateProfile(
    name: String?,
    phone: String?,
    photoUrl: String?,
    bloodGroup: String?,
    languages: List<String>?,
    hasPacemaker: Boolean?,
    isOrganDonor: Boolean?,
    medicalNotes: String?,
    medicalConditions: List<String>?,
    knownAllergies: List<String>?,
  ): Result<UserResponse> = withContext(Dispatchers.IO) {
    try {
      val req = UserProfileUpdateRequest(
        name = name,
        phone = phone,
        photoUrl = photoUrl,
        bloodGroup = bloodGroup,
        languages = languages,
        hasPacemaker = hasPacemaker,
        isOrganDonor = isOrganDonor,
        medicalNotes = medicalNotes,
        medicalConditions = medicalConditions,
        knownAllergies = knownAllergies,
      )
      val response = service().updateUserProfile(getBearerToken(), req)
      if (response.isSuccessful && response.body() != null) {
        val updated = response.body()!!
        tokenStorage.saveCachedUserProfile(updated)
        Result.success(updated)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to update profile (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun getMedicalId(): Result<MedicalIdResponse> = withContext(Dispatchers.IO) {
    try {
      val response = service().getMedicalId(getBearerToken())
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to load medical ID (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun updateMedicalId(
    bloodGroup: String?,
    medicalConditions: List<String>?,
    knownAllergies: List<String>?,
    hasPacemaker: Boolean?,
    isOrganDonor: Boolean?,
    medicalNotes: String?,
  ): Result<MedicalIdResponse> = withContext(Dispatchers.IO) {
    try {
      val req = MedicalIdUpdateRequest(
        bloodGroup = bloodGroup,
        medicalConditions = medicalConditions,
        knownAllergies = knownAllergies,
        hasPacemaker = hasPacemaker,
        isOrganDonor = isOrganDonor,
        medicalNotes = medicalNotes,
      )
      val response = service().updateMedicalId(getBearerToken(), req)
      if (response.isSuccessful && response.body() != null) {
        val updatedMed = response.body()!!
        updateCachedProfile {
          it.copy(
            bloodGroup = updatedMed.bloodGroup,
            medicalConditions = updatedMed.medicalConditions,
            knownAllergies = updatedMed.knownAllergies,
            hasPacemaker = updatedMed.hasPacemaker,
            isOrganDonor = updatedMed.isOrganDonor,
            medicalNotes = updatedMed.medicalNotes,
          )
        }
        Result.success(updatedMed)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to update medical ID (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun listEmergencyContacts(): Result<List<EmergencyContact>> = withContext(Dispatchers.IO) {
    try {
      val response = service().listEmergencyContacts(getBearerToken())
      if (response.isSuccessful && response.body() != null) {
        Result.success(response.body()!!)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to list contacts (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun addEmergencyContact(
    name: String,
    phone: String,
    relationship: String,
    isPrimary: Boolean,
  ): Result<EmergencyContact> = withContext(Dispatchers.IO) {
    try {
      val req = EmergencyContactCreateRequest(
        name = name.trim(),
        phone = phone.trim(),
        relationship = relationship.trim(),
        isPrimary = isPrimary,
      )
      val response = service().addEmergencyContact(getBearerToken(), req)
      if (response.isSuccessful && response.body() != null) {
        val added = response.body()!!
        updateCachedProfile { user ->
          val list = user.emergencyContacts.map { if (added.isPrimary) it.copy(isPrimary = false) else it } + added
          user.copy(emergencyContacts = list)
        }
        Result.success(added)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to add emergency contact (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun updateEmergencyContact(
    contactId: String,
    name: String?,
    phone: String?,
    relationship: String?,
    isPrimary: Boolean?,
  ): Result<EmergencyContact> = withContext(Dispatchers.IO) {
    try {
      val req = EmergencyContactUpdateRequest(
        name = name?.trim(),
        phone = phone?.trim(),
        relationship = relationship?.trim(),
        isPrimary = isPrimary,
      )
      val response = service().updateEmergencyContact(getBearerToken(), contactId, req)
      if (response.isSuccessful && response.body() != null) {
        val updated = response.body()!!
        updateCachedProfile { user ->
          val list = user.emergencyContacts.map { c ->
            if (c.id == contactId) updated else if (isPrimary == true) c.copy(isPrimary = false) else c
          }
          user.copy(emergencyContacts = list)
        }
        Result.success(updated)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to update contact (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun deleteEmergencyContact(contactId: String): Result<Boolean> = withContext(Dispatchers.IO) {
    try {
      val response = service().deleteEmergencyContact(getBearerToken(), contactId)
      if (response.isSuccessful) {
        updateCachedProfile { user ->
          user.copy(emergencyContacts = user.emergencyContacts.filterNot { it.id == contactId })
        }
        Result.success(true)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to delete contact (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override suspend fun updateLanguages(languages: List<String>): Result<UserResponse> = withContext(Dispatchers.IO) {
    try {
      val req = LanguagePreferencesRequest(languages = languages)
      val response = service().updateLanguages(getBearerToken(), req)
      if (response.isSuccessful && response.body() != null) {
        val updated = response.body()!!
        tokenStorage.saveCachedUserProfile(updated)
        Result.success(updated)
      } else {
        val errorMsg = response.errorBody()?.string() ?: "Failed to update languages (${response.code()})"
        Result.failure(Exception(errorMsg))
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  override fun getStoredBloodGroup(): String? = tokenStorage.getBloodGroup()
  override fun getStoredUserName(): String? = tokenStorage.getUserName()
  override fun getStoredUserEmail(): String? = tokenStorage.getUserEmail()
  override fun isAnonymous(): Boolean = tokenStorage.isAnonymous()
  override fun getCachedProfile(): UserResponse? = tokenStorage.getCachedUserProfile()
}
