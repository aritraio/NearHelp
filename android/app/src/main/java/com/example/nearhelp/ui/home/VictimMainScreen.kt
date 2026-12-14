package com.example.nearhelp.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nearhelp.NearHelpApplication
import com.example.nearhelp.data.api.DeviceLocation
import com.example.nearhelp.data.api.Incident
import com.example.nearhelp.data.api.RetrofitClient
import com.example.nearhelp.data.api.SessionTokens
import com.example.nearhelp.data.places.BackendFacilitiesNearbyRepository
import com.example.nearhelp.data.places.GoogleNearbyPlacesRepository
import com.example.nearhelp.data.places.OverpassNearbyPlacesRepository
import com.example.nearhelp.data.places.ResilientNearbyPlacesRepository
import com.example.nearhelp.notifications.IncidentAlertSignal
import com.example.nearhelp.ui.assistant.AiCrisisAssistantScreen
import com.example.nearhelp.ui.assistant.AiCrisisAssistantViewModel
import com.example.nearhelp.ui.auth.AuthViewModel
import com.example.nearhelp.ui.auth.clearGoogleAuthentication
import com.example.nearhelp.ui.components.EmergencyAlertOverlay
import com.example.nearhelp.ui.components.VictimBottomNavBar
import com.example.nearhelp.ui.components.VictimNavTab
import com.example.nearhelp.ui.design.ProvideSharedCareLocation
import com.example.nearhelp.ui.design.rememberCareLocation
import com.example.nearhelp.ui.incident.isFreshOpenAlert
import com.example.nearhelp.ui.map.CommunityGeoMapScreen
import com.example.nearhelp.ui.map.NearbyPlacesViewModel
import com.example.nearhelp.ui.profile.ProfileScreen
import com.example.nearhelp.ui.profile.ProfileViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Unified container for victim bottom navigation tabs (Home, Chat, Map, Profile).
 * Keeps visited screens, ViewModels, and shared location state warm across tab switches
 * and polls/listens for nearby emergency alerts across all tabs.
 */
@Composable
fun VictimMainScreen(
    initialTab: VictimNavTab = VictimNavTab.HOME,
    conditionId: String = "cardiac_arrest",
    sessionId: String = "KOL-SOS-8821",
    onNavigateToLogin: () -> Unit,
    onNavigateToTracking: () -> Unit = {},
    onOpenIncident: (String) -> Unit = { onNavigateToTracking() },
    onCreateSos: () -> Unit = onNavigateToTracking,
    onNavigateToNavigation: () -> Unit = {},
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    ProvideSharedCareLocation {
        var currentTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
        var loggingOut by rememberSaveable { mutableStateOf(false) }
        val context = LocalContext.current.applicationContext
        val scope = rememberCoroutineScope()
        val logout: () -> Unit = {
            if (!loggingOut) {
                loggingOut = true
                authViewModel.logout()
                context.getSystemService(android.app.NotificationManager::class.java)?.cancelAll()
                scope.launch {
                    try { withTimeoutOrNull(2_000) { clearGoogleAuthentication(context) } }
                    finally { onNavigateToLogin() }
                }
            }
        }
        val saveableStateHolder = rememberSaveableStateHolder()

        val profileViewModel: ProfileViewModel = viewModel {
            ProfileViewModel(NearHelpApplication.instance.userRepository)
        }
        val assistantViewModel: AiCrisisAssistantViewModel = viewModel {
            AiCrisisAssistantViewModel(NearHelpApplication.instance.aiAgentRepository)
        }
        val nearbyPlacesViewModel: NearbyPlacesViewModel = viewModel {
            NearbyPlacesViewModel(
                ResilientNearbyPlacesRepository(
                    primary = GoogleNearbyPlacesRepository(context),
                    overpass = OverpassNearbyPlacesRepository(),
                    backend = BackendFacilitiesNearbyRepository(),
                )
            )
        }

        // Track visited tabs so Home/Chat/Profile remain mounted for instant 0ms switching.
        val visitedTabs = remember { mutableStateListOf(initialTab) }
        LaunchedEffect(currentTab) {
            if (currentTab !in visitedTabs) visitedTabs.add(currentTab)
        }

        // Shared nearby-alert polling and availability heartbeat across ALL tabs.
        val (sharedLocation, _) = rememberCareLocation()
        val latestLocation by rememberUpdatedState(sharedLocation)
        var nearbyAlert by remember { mutableStateOf<Incident?>(null) }
        var dismissedAlertId by rememberSaveable { mutableStateOf<String?>(null) }
        val myUserId = remember { NearHelpApplication.instance.tokenStorage.getUserId() }
        val immediateCheckSignal = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 4) }

        LaunchedEffect(Unit) {
            IncidentAlertSignal.incomingIds.collect {
                immediateCheckSignal.tryEmit(Unit)
            }
        }

        LaunchedEffect(Unit) {
            var lastAvailabilityHeartbeatMs = 0L
            suspend fun pollOnce() {
                runCatching {
                    val storage = NearHelpApplication.instance.tokenStorage
                    if (storage.isLoggedIn()) {
                        val api = RetrofitClient.getSosApiService()
                        val token = SessionTokens.bearer()
                        val loc = latestLocation
                        val hasLoc = loc.hasFix && loc.hasPermission
                        if (storage.isResponderAvailable() && hasLoc) {
                            val nowElapsed = android.os.SystemClock.elapsedRealtime()
                            if (lastAvailabilityHeartbeatMs == 0L || nowElapsed - lastAvailabilityHeartbeatMs >= 60_000L) {
                                lastAvailabilityHeartbeatMs = nowElapsed
                                api.location(token, DeviceLocation(loc.latitude, loc.longitude, true))
                            }
                        }
                        val res = api.active(
                            token = token,
                            lat = loc.latitude.takeIf { hasLoc },
                            lon = loc.longitude.takeIf { hasLoc },
                            radiusMeters = if (hasLoc) 10_000.0 else null,
                        )
                        val nowWall = System.currentTimeMillis()
                        val alert = res.body()?.events?.firstOrNull {
                            it.broadcasterId != myUserId && isFreshOpenAlert(it, nowWall)
                        }
                        if (alert != null && alert.id != dismissedAlertId) {
                            nearbyAlert = alert
                        } else if (alert == null) {
                            nearbyAlert = null
                        }
                    }
                }
            }

            pollOnce()
            while (true) {
                withTimeoutOrNull(2_000) {
                    immediateCheckSignal.first()
                }
                pollOnce()
            }
        }

        nearbyAlert?.let { alert ->
            EmergencyAlertOverlay(
                incident = alert,
                onRespond = {
                    dismissedAlertId = alert.id
                    nearbyAlert = null
                    onOpenIncident(alert.id)
                },
                onDismiss = {
                    dismissedAlertId = alert.id
                    nearbyAlert = null
                }
            )
        }

        // Return to Home tab on back press before exiting/popping
        BackHandler(enabled = loggingOut || currentTab != VictimNavTab.HOME) {
            if (!loggingOut) currentTab = VictimNavTab.HOME
        }

        // The shared bar stays mounted so tab changes never resize the content viewport.
        Scaffold(
            bottomBar = {
                VictimBottomNavBar(
                    selected = currentTab,
                    onSelect = { tab -> if (!loggingOut && tab != currentTab) currentTab = tab },
                )
            },
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
            modifier = modifier.fillMaxSize(),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .consumeWindowInsets(PaddingValues(bottom = innerPadding.calculateBottomPadding()))
                    .clipToBounds()
            ) {
                if (VictimNavTab.HOME in visitedTabs) {
                    val active = currentTab == VictimNavTab.HOME
                    Box(
                        Modifier
                            .fillMaxSize()
                            .zIndex(if (active) 1f else 0f)
                            .offset { if (active) IntOffset.Zero else IntOffset(100_000, 0) }
                            .graphicsLayer { alpha = if (active) 1f else 0f }
                            .then(if (active) Modifier else Modifier.clearAndSetSemantics {})
                    ) {
                        saveableStateHolder.SaveableStateProvider(key = VictimNavTab.HOME) {
                            HomeScreen(
                                onNavigateToLogin = onNavigateToLogin,
                                onNavigateToProfile = { currentTab = VictimNavTab.PROFILE },
                                onNavigateToResponderProfile = {
                                    currentTab = VictimNavTab.PROFILE
                                    profileViewModel.openQualificationsDialog()
                                },
                                onNavigateToHistory = {
                                    currentTab = VictimNavTab.PROFILE
                                    profileViewModel.openEmergencyHistoryDialog()
                                },
                                onNavigateToMap = { currentTab = VictimNavTab.MAP },
                                onNavigateToTracking = onNavigateToTracking,
                                onOpenIncident = onOpenIncident,
                                onCreateSos = onCreateSos,
                                onNavigateToAssistant = { currentTab = VictimNavTab.CHAT },
                                viewModel = authViewModel,
                                showBottomBar = false,
                                enableAlertPolling = false,
                                mapActive = currentTab != VictimNavTab.MAP,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
                if (VictimNavTab.CHAT in visitedTabs) {
                    val active = currentTab == VictimNavTab.CHAT
                    Box(
                        Modifier
                            .fillMaxSize()
                            .zIndex(if (active) 1f else 0f)
                            .offset { if (active) IntOffset.Zero else IntOffset(100_000, 0) }
                            .graphicsLayer { alpha = if (active) 1f else 0f }
                            .then(if (active) Modifier else Modifier.clearAndSetSemantics {})
                    ) {
                        saveableStateHolder.SaveableStateProvider(key = VictimNavTab.CHAT) {
                            AiCrisisAssistantScreen(
                                onNavigateBack = { currentTab = VictimNavTab.HOME },
                                onNavigateToHome = { currentTab = VictimNavTab.HOME },
                                onNavigateToMap = { currentTab = VictimNavTab.MAP },
                                onNavigateToProfile = { currentTab = VictimNavTab.PROFILE },
                                viewModel = assistantViewModel,
                                conditionId = conditionId,
                                sessionId = sessionId,
                                showBottomBar = false,
                                isTabActive = active,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
                if (VictimNavTab.PROFILE in visitedTabs) {
                    val active = currentTab == VictimNavTab.PROFILE
                    Box(
                        Modifier
                            .fillMaxSize()
                            .zIndex(if (active) 1f else 0f)
                            .offset { if (active) IntOffset.Zero else IntOffset(100_000, 0) }
                            .graphicsLayer { alpha = if (active) 1f else 0f }
                            .then(if (active) Modifier else Modifier.clearAndSetSemantics {})
                    ) {
                        saveableStateHolder.SaveableStateProvider(key = VictimNavTab.PROFILE) {
                            ProfileScreen(
                                onNavigateBack = { currentTab = VictimNavTab.HOME },
                                onLogout = logout,
                                loggingOut = loggingOut,
                                onNavigateToHome = { currentTab = VictimNavTab.HOME },
                                onNavigateToAssistant = { currentTab = VictimNavTab.CHAT },
                                onNavigateToMap = { currentTab = VictimNavTab.MAP },
                                viewModel = profileViewModel,
                                showBottomBar = false,
                                isTabActive = active,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
                if (currentTab == VictimNavTab.MAP) {
                    Box(Modifier.fillMaxSize().zIndex(2f)) {
                        saveableStateHolder.SaveableStateProvider(key = VictimNavTab.MAP) {
                            CommunityGeoMapScreen(
                                onNavigateBack = { currentTab = VictimNavTab.HOME },
                                onNavigateToHome = { currentTab = VictimNavTab.HOME },
                                onNavigateToAssistant = { currentTab = VictimNavTab.CHAT },
                                onNavigateToProfile = { currentTab = VictimNavTab.PROFILE },
                                onNavigateToTracking = onNavigateToTracking,
                                onNavigateToNavigation = onNavigateToNavigation,
                                nearby = nearbyPlacesViewModel,
                                showBottomBar = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }
}
