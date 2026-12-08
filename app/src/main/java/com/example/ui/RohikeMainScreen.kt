package com.example.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GeoPoint
import com.example.ui.components.AttributionDialog
import com.example.ui.components.MapLibreMapView
import com.example.ui.components.MultiWaypointRouteSheet
import com.example.ui.components.OfflineManagerSheet
import com.example.ui.components.OutdoorHud
import com.example.ui.components.PoiSearchSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.components.TrackLibrarySheet
import com.example.ui.components.TrackRecorderHud
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineDarkBg
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineTextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RohikeMainScreen(
    viewModel: RohikeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val downloadEvent by viewModel.downloadEvent.collectAsStateWithLifecycle()
    val recordingStatus by viewModel.recordingStatus.collectAsStateWithLifecycle()
    val liveStats by viewModel.liveRecordingStats.collectAsStateWithLifecycle()
    val recordedGeoPoints by viewModel.recordedGeoPoints.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Location Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.centerOnUserLocation()
        }
    }

    // GPX File Import Picker
    val gpxPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            context.contentResolver.openInputStream(it)?.let { stream ->
                viewModel.importGpx(stream)
            }
        }
    }

    // Custom PMTiles File Import Picker
    val pmtilesPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            viewModel.importCustomPmtiles(it)
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("rohike_main_scaffold"),
        containerColor = AlpineDarkBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. Strictly 2D MapLibre Vector Canvas
            MapLibreMapView(
                cameraTarget = uiState.cameraTarget,
                cameraZoom = uiState.cameraZoom,
                activeRoute = uiState.activeRoute,
                recordedPoints = recordedGeoPoints,
                selectedPoi = uiState.selectedPoi,
                activePmtilesFile = viewModel.archiveManager.activeRegionFile,
                onRecenter = { viewModel.centerOnUserLocation() },
                onZoomIn = { viewModel.setCameraZoom(uiState.cameraZoom + 0.8) },
                onZoomOut = { viewModel.setCameraZoom(uiState.cameraZoom - 0.8) }
            )

            // 2. Floating Top Outdoor HUD (Safe Drawing Insets applied)
            OutdoorHud(
                telemetry = telemetry,
                onOpenSearch = { viewModel.openSearchSheet(true) },
                onOpenOfflineManager = { viewModel.openOfflineSheet(true) },
                onOpenSettings = { viewModel.openSettings(true) },
                onOpenAttribution = { viewModel.openAttribution(true) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )

            // 3. Floating Route Planner Button (Bottom-Right, above track recorder)
            FloatingActionButton(
                onClick = { viewModel.openMultiWaypointSheet(true) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 90.dp, end = 16.dp)
                    .testTag("open_route_planner_fab"),
                containerColor = AlpineOrangePrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AltRoute, contentDescription = "Plan Route", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Plan Route", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 4. Notification Toast Banner
            AnimatedVisibility(
                visible = uiState.notificationMessage != null,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 135.dp, start = 16.dp, end = 16.dp)
            ) {
                uiState.notificationMessage?.let { msg ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AlpineCardBg.copy(alpha = 0.95f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = AlpineOrangePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = msg, color = AlpineTextPrimary, fontSize = 12.sp)
                    }
                }
            }

            // 5. Bottom Track Recorder HUD (Always accessible)
            TrackRecorderHud(
                recordingStatus = recordingStatus,
                liveStats = liveStats,
                onStartRecording = { viewModel.startFreeRecording() },
                onPauseRecording = { viewModel.pauseRecording() },
                onResumeRecording = { viewModel.resumeRecording() },
                onStopRecording = { viewModel.stopRecording() },
                onOpenTrackLibrary = { viewModel.openTrackLibrary(true) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )

            // 6. Multi-Waypoint Route Planner Bottom Sheet
            if (uiState.showMultiWaypointSheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.openMultiWaypointSheet(false) },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = AlpineCardBg
                ) {
                    MultiWaypointRouteSheet(
                        route = uiState.activeRoute,
                        waypoints = uiState.waypoints,
                        activeProfile = uiState.activeProfile,
                        onProfileSelected = { profile -> viewModel.setProfile(profile) },
                        onAddWaypoint = {
                            val mid = GeoPoint(
                                (uiState.waypoints.first().latitude + uiState.waypoints.last().latitude) / 2.0,
                                (uiState.waypoints.first().longitude + uiState.waypoints.last().longitude) / 2.0,
                                2200.0
                            )
                            viewModel.addWaypoint(mid)
                        },
                        onRemoveWaypoint = { index -> viewModel.removeWaypoint(index) },
                        onMoveWaypointUp = { index -> viewModel.moveWaypointUp(index) },
                        onMoveWaypointDown = { index -> viewModel.moveWaypointDown(index) },
                        onStartNavigationAndRecording = { viewModel.startNavigationAndRecording() },
                        onClose = { viewModel.openMultiWaypointSheet(false) }
                    )
                }
            }

            // 7. Local Track Library & GPX Manager Sheet
            if (uiState.showTrackLibrarySheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.openTrackLibrary(false) },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = AlpineCardBg
                ) {
                    TrackLibrarySheet(
                        tracks = uiState.savedTracks,
                        onSelectTrackOnMap = { track -> viewModel.showTrackOnMap(track) },
                        onDeleteTrack = { id -> viewModel.deleteTrack(id) },
                        onImportGpx = { gpxPickerLauncher.launch(arrayOf("*/*")) },
                        onClose = { viewModel.openTrackLibrary(false) }
                    )
                }
            }

            // 8. Settings & Sensor Diagnostics Sheet
            if (uiState.showSettingsSheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.openSettings(false) },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = AlpineCardBg
                ) {
                    SettingsSheet(
                        currentLanguage = uiState.currentLanguage,
                        sensorDiagnostics = telemetry.sensors,
                        onLanguageChange = { lang -> viewModel.setLanguage(lang) },
                        onClose = { viewModel.openSettings(false) }
                    )
                }
            }

            // 9. Offline Regional PMTiles Archive Manager Sheet
            if (uiState.showOfflineSheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.openOfflineSheet(false) },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = AlpineCardBg
                ) {
                    OfflineManagerSheet(
                        regions = uiState.regions,
                        downloadEvent = downloadEvent,
                        storageSummary = uiState.storageSummary,
                        onDownloadRegion = { id -> viewModel.startRegionDownload(id) },
                        onImportCustomPmtiles = { pmtilesPickerLauncher.launch(arrayOf("*/*")) },
                        onClose = { viewModel.openOfflineSheet(false) }
                    )
                }
            }

            // 10. POI Search & Summit Finder Sheet
            if (uiState.showSearchSheet) {
                ModalBottomSheet(
                    onDismissRequest = { viewModel.openSearchSheet(false) },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = AlpineCardBg
                ) {
                    PoiSearchSheet(
                        query = uiState.searchQuery,
                        results = uiState.searchResults,
                        isSearching = uiState.isSearching,
                        onQueryChange = { query -> viewModel.searchPlaces(query) },
                        onSelectResult = { item -> viewModel.selectSearchResult(item) },
                        onClose = { viewModel.openSearchSheet(false) }
                    )
                }
            }

            // 11. Attribution & License Dialog
            if (uiState.showAttributionDialog) {
                AttributionDialog(onDismiss = { viewModel.openAttribution(false) })
            }
        }
    }
}
