package com.example.nearhelp.ui.home

import com.example.nearhelp.i18n.LocalizedText as Text
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nearhelp.NearHelpApplication
import com.example.nearhelp.ui.auth.AuthViewModel
import com.example.nearhelp.ui.design.*
import com.example.nearhelp.ui.components.EmergencyAlertOverlay
import com.example.nearhelp.ui.components.VictimBottomNavBar
import com.example.nearhelp.ui.components.VictimNavTab
import com.example.nearhelp.ui.incident.isFreshOpenAlert

@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToResponderProfile: () -> Unit = onNavigateToProfile,
    onNavigateToHistory: () -> Unit = onNavigateToProfile,
    onNavigateToMap: () -> Unit = {},
    onNavigateToTracking: () -> Unit = {},
    onOpenIncident: (String) -> Unit = { onNavigateToTracking() },
    onCreateSos: () -> Unit = onNavigateToTracking,
    onNavigateToAssistant: () -> Unit = {},
    viewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    showBottomBar: Boolean = true,
    onOverlayStateChanged: (Boolean) -> Unit = {},
    enableAlertPolling: Boolean = true,
    mapActive: Boolean = true,
) {
    val (location, requestLocation) = rememberCareLocation()
    var editLocation by rememberSaveable { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember { context.getSharedPreferences("location_label", android.content.Context.MODE_PRIVATE) }
    var landmark by rememberSaveable { mutableStateOf(preferences.getString("landmark", "").orEmpty()) }
    var draft by rememberSaveable { mutableStateOf(landmark) }
    // Read again whenever Home is re-entered after an incident is created or closed.
    val activeIncident = NearHelpApplication.instance.tokenStorage.getActiveIncidentId()
    val pendingSos = NearHelpApplication.instance.tokenStorage.getPendingSosKey() != null
    var nearbyAlert by remember { mutableStateOf<com.example.nearhelp.data.api.Incident?>(null) }
    var dismissedAlertId by rememberSaveable { mutableStateOf<String?>(null) }
    val myUserId = remember { NearHelpApplication.instance.tokenStorage.getUserId() }
    val latestLocation by rememberUpdatedState(location)

    if (enableAlertPolling) {
        LaunchedEffect(Unit) {
            var lastAvailabilityHeartbeatMs = 0L
            while (true) {
                runCatching {
                    val storage = NearHelpApplication.instance.tokenStorage
                    if (storage.isLoggedIn()) {
                        val api = com.example.nearhelp.data.api.RetrofitClient.getSosApiService()
                        val token = com.example.nearhelp.data.api.SessionTokens.bearer()
                        val loc = latestLocation
                        val hasLoc = loc.hasFix && loc.hasPermission
                        if (storage.isResponderAvailable() && hasLoc) {
                            val nowElapsed = android.os.SystemClock.elapsedRealtime()
                            if (lastAvailabilityHeartbeatMs == 0L || nowElapsed - lastAvailabilityHeartbeatMs >= 60_000L) {
                                lastAvailabilityHeartbeatMs = nowElapsed
                                api.location(token, com.example.nearhelp.data.api.DeviceLocation(loc.latitude, loc.longitude, true))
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
                kotlinx.coroutines.delay(2_000)
            }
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

    LaunchedEffect(editLocation) { onOverlayStateChanged(editLocation) }
    Column(modifier.fillMaxSize()) {
        CarePage(if (editLocation) "Your location" else null, if (editLocation) ({ editLocation = false }) else null, Modifier.weight(1f)) {
            if (!editLocation) { CareBrand(); CareHeading("Medical help, nearby.", "Your location stays in view.") }
            CareMap(location, active = mapActive)
            if (editLocation) {
                CareHeading("Confirm your location")
                CareField("Address or landmark", draft, { draft = it }, hint = "Add a nearby landmark")
                CareButton("Use current GPS location", { draft = ""; requestLocation() }, icon = Icons.Outlined.MyLocation)
                CareMuted("Add a nearby landmark so responders can find you.")
                CareButton("Save location", { landmark = draft.trim(); preferences.edit().putString("landmark", landmark).apply(); editLocation = false }, style = CareButtonStyle.PRIMARY)
                CareButton("Cancel", { editLocation = false }, style = CareButtonStyle.QUIET)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) { CareMuted(landmark.ifBlank { location.localityName }); CareMuted("GPS location is shared with your SOS") }
                    TextButton(onClick = { draft = landmark; editLocation = true }) { Text("Edit") }
                }
                if (!location.hasPermission) CareButton("Allow location access", requestLocation, icon = Icons.Outlined.MyLocation)
                if (activeIncident != null) CareButton("Track your medical SOS", onNavigateToTracking, style = CareButtonStyle.PRIMARY, subtitle = "View acceptance and live arrival status", icon = Icons.Outlined.Navigation)
                else if (pendingSos) CareButton("Resume pending SOS", onCreateSos, style = CareButtonStyle.PRIMARY,
                    subtitle = "Check sending or cancellation without creating a duplicate", icon = Icons.Outlined.Refresh)
                else CareSosHoldButton(onTrigger = onCreateSos, holdDurationMillis = 2000L)
                Column {
                    CareRow("Nearby medical requests", "Help someone in your community", Icons.Outlined.Groups, onNavigateToTracking)
                    CareRow("First-aid guidance", "Find a topic or ask the assistant", Icons.AutoMirrored.Outlined.MenuBook, onNavigateToAssistant)
                    CareRow("Become a responder", "Add your qualifications", Icons.Outlined.VerifiedUser, onNavigateToResponderProfile)
                }
            }
        }
        if (showBottomBar) VictimBottomNavBar(VictimNavTab.HOME, { when (it) { VictimNavTab.HOME -> {}; VictimNavTab.CHAT -> onNavigateToAssistant(); VictimNavTab.MAP -> onNavigateToMap(); VictimNavTab.PROFILE -> onNavigateToProfile() } })
    }
}
