package com.example.nearhelp

import android.app.Application
import com.example.nearhelp.data.api.RetrofitClient
import com.example.nearhelp.data.local.TokenStorage
import com.example.nearhelp.data.repository.AiAgentRepository
import com.example.nearhelp.data.repository.AuthRepository
import com.example.nearhelp.data.repository.IAiAgentRepository
import com.example.nearhelp.data.repository.IAuthRepository
import com.example.nearhelp.data.repository.IUserRepository
import com.example.nearhelp.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NearHelpApplication : Application() {

  lateinit var tokenStorage: TokenStorage
    private set

  lateinit var authRepository: IAuthRepository
    private set

  lateinit var userRepository: IUserRepository
    private set

  lateinit var aiAgentRepository: IAiAgentRepository
    private set

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    instance = this
    com.example.nearhelp.theme.ThemeManager.initialize(this)

    tokenStorage = TokenStorage(this)
    val metaUrl = getSharedPreferences("nearhelp_server_prefs", MODE_PRIVATE).getString("server_base_url", null)
    if (!metaUrl.isNullOrBlank() &&
        !metaUrl.contains("onrender.com") &&
        !metaUrl.contains("192.168.") &&
        !metaUrl.contains("twin-greatly-secretariat-members") &&
        !metaUrl.contains("trycloudflare.com")) {
      RetrofitClient.setBaseUrl(metaUrl)
    } else {
      RetrofitClient.setBaseUrl(com.example.nearhelp.BuildConfig.API_BASE_URL)
    }

    // Pre-warm EncryptedSharedPreferences, cached profile, and HTTP connection pool off Main Thread.
    appScope.launch {
      tokenStorage.prewarm()
      RetrofitClient.prewarmConnection()
    }

    val authApiService = RetrofitClient.getAuthApiService()
    val userApiService = RetrofitClient.getUserApiService()
    val aiAgentApiService = RetrofitClient.getAiAgentApiService()
    authRepository = AuthRepository(authApiService, tokenStorage) { RetrofitClient.getAuthApiService() }
    userRepository = UserRepository(userApiService, tokenStorage) { RetrofitClient.getUserApiService() }
    aiAgentRepository = AiAgentRepository(aiAgentApiService, tokenStorage)
  }

  companion object {
    lateinit var instance: NearHelpApplication
      private set
  }
}
