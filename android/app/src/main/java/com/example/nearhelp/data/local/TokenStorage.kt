package com.example.nearhelp.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.nearhelp.data.api.models.UserResponse
import com.example.nearhelp.data.api.models.TokenResponse
import com.example.nearhelp.data.api.Incident
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class RecordedIncident(val id: String, val address: String, val status: String, val timestamp: String, val receivedHelp: Boolean)

interface ITokenStorage {
  fun saveSession(accessToken: String, refreshToken: String, user: UserResponse)
  fun getAccessToken(): String?
  fun getRefreshToken(): String?
  fun getUserId(): String?
  fun getUserName(): String?
  fun getUserEmail(): String?
  fun getUserPhone(): String?
  fun getBloodGroup(): String?
  fun isAnonymous(): Boolean
  fun isLoggedIn(): Boolean
  fun saveFcmToken(token: String)
  fun getFcmToken(): String?
  fun saveCachedUserProfile(user: UserResponse) {}
  fun getCachedUserProfile(): UserResponse? = null
  fun clear()
}

/**
 * Thread-safe secure token and session storage using AndroidX EncryptedSharedPreferences (AES-256).
 */
open class TokenStorage(private val context: Context) : ITokenStorage {

  private val serverPrefs: SharedPreferences by lazy {
    context.getSharedPreferences("nearhelp_server_prefs", Context.MODE_PRIVATE)
  }

  private val sharedPreferences: SharedPreferences by lazy {
    try {
      val masterKey =
        MasterKey.Builder(context)
          .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
          .build()

      EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
      )
    } catch (e: Exception) {
      // Fallback for tests or devices where KeyStore initialization fails
      context.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
    }
  }

  @Volatile private var memAccessToken: String? = UNSET_STRING
  @Volatile private var memRefreshToken: String? = UNSET_STRING
  @Volatile private var memUserId: String? = UNSET_STRING
  @Volatile private var memUserName: String? = UNSET_STRING
  @Volatile private var memUserEmail: String? = UNSET_STRING
  @Volatile private var memUserPhone: String? = UNSET_STRING
  @Volatile private var memBloodGroup: String? = UNSET_STRING
  @Volatile private var memActiveIncidentId: String? = UNSET_STRING
  @Volatile private var memPendingSosKey: String? = UNSET_STRING
  @Volatile private var memPendingSosPayload: String? = UNSET_STRING
  @Volatile private var memGeminiKey: String? = UNSET_STRING
  @Volatile private var memServerBaseUrl: String? = UNSET_STRING
  @Volatile private var memResponderAvailable: Boolean? = null
  @Volatile private var memPendingSosCancel: Boolean? = null
  @Volatile private var memCachedUserProfile: UserResponse? = null
  @Volatile private var memCachedProfileLoaded: Boolean = false
  @Volatile private var memHistoryCache: List<RecordedIncident>? = null
  @Volatile private var memHistoryUserId: String? = null

  /** Initialize EncryptedSharedPreferences and warm memory caches off the main thread. */
  fun prewarm() {
    getAccessToken()
    getUserId()
    getActiveIncidentId()
    getPendingSosKey()
    getGeminiApiKey()
    isResponderAvailable()
    getCachedUserProfile()
    getIncidentHistory()
  }

  @Synchronized
  override fun saveSession(
    accessToken: String,
    refreshToken: String,
    user: UserResponse,
  ) {
    saveCachedUserProfile(user)
    val userChanged = getUserId() != user.id
    memAccessToken = accessToken
    memRefreshToken = refreshToken
    memUserId = user.id
    memUserName = user.name ?: ""
    memUserEmail = user.email ?: ""
    memUserPhone = user.phone ?: ""
    memBloodGroup = user.bloodGroup ?: ""
    if (userChanged) {
      memActiveIncidentId = null
      memPendingSosKey = null
      memPendingSosPayload = null
      memPendingSosCancel = false
      memResponderAvailable = false
      memHistoryCache = null
      memHistoryUserId = null
    }
    sharedPreferences.edit().apply {
      if (userChanged) {
        remove("active_incident_id")
        remove("pending_sos_key")
        remove("pending_sos_payload")
        remove("pending_sos_cancel")
        remove(KEY_RESPONDER_AVAILABLE)
      }
      putString(KEY_ACCESS_TOKEN, accessToken)
      putString(KEY_REFRESH_TOKEN, refreshToken)
      putString(KEY_USER_ID, user.id)
      putString(KEY_USER_NAME, user.name ?: "")
      putString(KEY_USER_EMAIL, user.email ?: "")
      putString(KEY_USER_PHONE, user.phone ?: "")
      putString(KEY_BLOOD_GROUP, user.bloodGroup ?: "")
      putBoolean(KEY_IS_ANONYMOUS, user.isAnonymous)
      putString(KEY_AUTH_PROVIDER, user.authProvider)
      apply()
    }
  }

  override fun saveCachedUserProfile(user: UserResponse) {
    memCachedUserProfile = user
    memCachedProfileLoaded = true
    memBloodGroup = user.bloodGroup ?: ""
    memUserName = user.name ?: ""
    memUserPhone = user.phone ?: ""
    try {
      sharedPreferences.edit().putString(KEY_CACHED_USER_PROFILE, gson.toJson(user)).apply()
    } catch (_: Exception) {}
  }

  override fun getCachedUserProfile(): UserResponse? {
    if (memCachedProfileLoaded) return memCachedUserProfile
    val json = sharedPreferences.getString(KEY_CACHED_USER_PROFILE, null)
    val parsed = if (json == null) null else try {
      gson.fromJson(json, UserResponse::class.java)
    } catch (_: Exception) {
      null
    }
    memCachedUserProfile = parsed
    memCachedProfileLoaded = true
    return parsed
  }

  override fun getAccessToken(): String? {
    val cached = memAccessToken
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_ACCESS_TOKEN, null).also { memAccessToken = it }
  }

  override fun getRefreshToken(): String? {
    val cached = memRefreshToken
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_REFRESH_TOKEN, null).also { memRefreshToken = it }
  }

  /** An in-flight refresh cannot restore a session after logout or an account switch. */
  @Synchronized
  fun saveRefreshedSession(expectedRefresh: String, expectedUserId: String?, session: TokenResponse): Boolean {
    if (getRefreshToken() != expectedRefresh || getUserId() != expectedUserId || session.user.id != expectedUserId) return false
    saveSession(session.accessToken, session.refreshToken, session.user)
    return true
  }

  override fun getUserId(): String? {
    val cached = memUserId
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_USER_ID, null).also { memUserId = it }
  }

  override fun getUserName(): String? {
    val cached = memUserName
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_USER_NAME, null).also { memUserName = it }
  }

  override fun getUserEmail(): String? {
    val cached = memUserEmail
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_USER_EMAIL, null).also { memUserEmail = it }
  }

  override fun getUserPhone(): String? {
    val cached = memUserPhone
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_USER_PHONE, null).also { memUserPhone = it }
  }

  override fun getBloodGroup(): String? {
    val cached = memBloodGroup
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_BLOOD_GROUP, null).also { memBloodGroup = it }
  }

  override fun isAnonymous(): Boolean = sharedPreferences.getBoolean(KEY_IS_ANONYMOUS, false)

  override fun isLoggedIn(): Boolean {
    val token = getAccessToken()
    return !token.isNullOrBlank()
  }

  override fun saveFcmToken(token: String) {
    sharedPreferences.edit().putString(KEY_FCM_TOKEN, token).apply()
  }

  override fun getFcmToken(): String? = sharedPreferences.getString(KEY_FCM_TOKEN, null)

  fun savePendingSos(key: String?, payload: String?) {
    memPendingSosKey = key
    memPendingSosPayload = payload
    sharedPreferences.edit().putString("pending_sos_key", key).putString("pending_sos_payload", payload).apply()
  }
  fun getPendingSosKey(): String? {
    val cached = memPendingSosKey
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString("pending_sos_key", null).also { memPendingSosKey = it }
  }
  fun getPendingSosPayload(): String? {
    val cached = memPendingSosPayload
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString("pending_sos_payload", null).also { memPendingSosPayload = it }
  }
  fun savePendingSosCancellation(value: Boolean) {
    memPendingSosCancel = value
    sharedPreferences.edit().putBoolean("pending_sos_cancel", value).apply()
  }
  fun getPendingSosCancellation(): Boolean {
    return memPendingSosCancel ?: sharedPreferences.getBoolean("pending_sos_cancel", false).also { memPendingSosCancel = it }
  }

  fun saveActiveIncidentId(id: String?) {
    memActiveIncidentId = id
    sharedPreferences.edit().putString("active_incident_id", id).apply()
  }

  fun getActiveIncidentId(): String? {
    val cached = memActiveIncidentId
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString("active_incident_id", null).also { memActiveIncidentId = it }
  }

  fun getIncidentHistory(): List<RecordedIncident> {
    val uid = getUserId()
    val cached = memHistoryCache
    if (cached != null && memHistoryUserId == uid) return cached
    val loaded = runCatching {
      gson.fromJson<List<RecordedIncident>>(sharedPreferences.getString("history_$uid", "[]"), historyListType) ?: emptyList()
    }.getOrDefault(emptyList())
    memHistoryCache = loaded
    memHistoryUserId = uid
    return loaded
  }

  fun recordIncident(incident: Incident) {
    val userId = getUserId() ?: return
    val received = incident.broadcasterId == userId
    if (!received && incident.responses.none { it.responderId == userId && it.status != "DECLINED" }) return
    val record = RecordedIncident(incident.id, incident.address.orEmpty(), incident.status,
      incident.timeline.lastOrNull()?.timestamp?.take(10).orEmpty(), received)
    val history = (listOf(record) + getIncidentHistory().filterNot { it.id == record.id }).take(100)
    memHistoryCache = history
    memHistoryUserId = userId
    sharedPreferences.edit().putString("history_$userId", gson.toJson(history)).apply()
  }

  fun saveServerBaseUrl(url: String) {
    memServerBaseUrl = url
    serverPrefs.edit().putString(KEY_SERVER_BASE_URL, url).apply()
  }

  fun getServerBaseUrl(): String? {
    val cached = memServerBaseUrl
    if (cached !== UNSET_STRING) return cached
    val fromMeta = serverPrefs.getString(KEY_SERVER_BASE_URL, null)
    if (fromMeta != null) return fromMeta.also { memServerBaseUrl = it }
    return sharedPreferences.getString(KEY_SERVER_BASE_URL, null).also {
      if (it != null) serverPrefs.edit().putString(KEY_SERVER_BASE_URL, it).apply()
      memServerBaseUrl = it
    }
  }

  fun saveGeminiApiKey(key: String) {
    val trimmed = key.trim()
    memGeminiKey = trimmed
    sharedPreferences.edit().putString(KEY_GEMINI_API_KEY, trimmed).apply()
  }

  fun getGeminiApiKey(): String? {
    val cached = memGeminiKey
    if (cached !== UNSET_STRING) return cached
    return sharedPreferences.getString(KEY_GEMINI_API_KEY, null).also { memGeminiKey = it }
  }

  fun setResponderAvailable(available: Boolean) {
    memResponderAvailable = available
    sharedPreferences.edit().putBoolean(KEY_RESPONDER_AVAILABLE, available).apply()
  }

  fun isResponderAvailable(): Boolean {
    return memResponderAvailable ?: sharedPreferences.getBoolean(KEY_RESPONDER_AVAILABLE, false).also { memResponderAvailable = it }
  }

  @Synchronized
  override fun clear() {
    memAccessToken = null
    memRefreshToken = null
    memUserId = null
    memUserName = null
    memUserEmail = null
    memUserPhone = null
    memBloodGroup = null
    memActiveIncidentId = null
    memPendingSosKey = null
    memPendingSosPayload = null
    memPendingSosCancel = false
    memResponderAvailable = false
    memCachedUserProfile = null
    memCachedProfileLoaded = true
    memHistoryCache = emptyList()
    memHistoryUserId = null
    sharedPreferences.edit().clear().apply()
  }

  companion object {
    private val UNSET_STRING = String(charArrayOf('\u0000'))
    private val gson = Gson()
    private val historyListType = object : TypeToken<List<RecordedIncident>>() {}.type
    private const val PREFS_NAME = "nearhelp_secure_prefs"
    private const val FALLBACK_PREFS_NAME = "nearhelp_prefs_fallback"

    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_EMAIL = "user_email"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_BLOOD_GROUP = "blood_group"
    private const val KEY_IS_ANONYMOUS = "is_anonymous"
    private const val KEY_AUTH_PROVIDER = "auth_provider"
    private const val KEY_FCM_TOKEN = "fcm_token"
    private const val KEY_SERVER_BASE_URL = "server_base_url"
    private const val KEY_GEMINI_API_KEY = "gemini_api_key"
    private const val KEY_CACHED_USER_PROFILE = "cached_user_profile"
    private const val KEY_RESPONDER_AVAILABLE = "responder_available"
  }
}
