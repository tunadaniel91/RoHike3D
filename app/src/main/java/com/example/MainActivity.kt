package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.RohikeViewModel
import com.example.ui.components.HikingRouteSheet
import com.example.ui.components.MapLibreMapView
import com.example.ui.components.OfflineDownloadsSheet
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: RohikeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Rohike3DTheme {
                val uiState by viewModel.uiState.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }
                var showDownloadsSheet by remember { mutableStateOf(false) }

                // GPX File Picker Launcher
                val gpxPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    uri?.let {
                        contentResolver.openInputStream(it)?.use { stream ->
                            viewModel.importGpxFile(stream, it.lastPathSegment ?: "track.gpx")
                        }
                    }
                }

                // PMTiles Archive Picker Launcher
                val pmtilesPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    uri?.let {
                        contentResolver.openInputStream(it)?.use { stream ->
                            viewModel.importPmtilesArchive(stream, it.lastPathSegment ?: "archive.pmtiles")
                        }
                    }
                }

                // Show status or error in snackbar
                LaunchedEffect(uiState.statusMessage, uiState.errorMessage, uiState.pmtilesValidationError) {
                    val message = uiState.errorMessage
                        ?: uiState.pmtilesValidationError
                        ?: uiState.statusMessage
                    if (message != null) {
                        snackbarHostState.showSnackbar(message)
                        viewModel.clearMessages()
                    }
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.systemBars,
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // 1. Fullscreen Map View
                        MapLibreMapView(
                            is3DMode = uiState.is3DMode,
                            isOffline = uiState.isOfflineMode,
                            activeRoute = uiState.activeRoute,
                            modifier = Modifier.fillMaxSize()
                        )

                        // 2. Top App Bar overlay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = AlpineSurface.copy(alpha = 0.9f),
                                shape = CircleShape,
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Terrain,
                                        contentDescription = null,
                                        tint = TrailOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Rohike 3D Alpine",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextPrimary
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Offline Toggle Button
                                FloatingActionButton(
                                    onClick = { viewModel.toggleOfflineMode() },
                                    containerColor = if (uiState.isOfflineMode) TrailOrange else SlateSurfaceVariant,
                                    contentColor = TextPrimary,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("offline_toggle_button")
                                ) {
                                    Icon(
                                        if (uiState.isOfflineMode) Icons.Default.CloudOff else Icons.Default.CloudDone,
                                        contentDescription = "Toggle Offline Mode",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // PMTiles / Downloads Sheet Button
                                FloatingActionButton(
                                    onClick = { showDownloadsSheet = true },
                                    containerColor = SlateSurfaceVariant,
                                    contentColor = TextPrimary,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("downloads_sheet_button")
                                ) {
                                    Icon(
                                        Icons.Default.Layers,
                                        contentDescription = "Offline Archives",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // 3. Side FABs (3D Pitch Toggle)
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FloatingActionButton(
                                onClick = { viewModel.toggle3DMode() },
                                containerColor = SlateSurfaceVariant,
                                contentColor = TrailOrange,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pitch_toggle_button")
                            ) {
                                Text(
                                    text = if (uiState.is3DMode) "3D" else "2D",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        // 4. Bottom Sheets
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                        ) {
                            if (showDownloadsSheet) {
                                OfflineDownloadsSheet(
                                    installedPackages = uiState.installedPackages,
                                    onImportPmtilesClick = { pmtilesPickerLauncher.launch("*/*") },
                                    onClose = { showDownloadsSheet = false }
                                )
                            } else {
                                HikingRouteSheet(
                                    activeRoute = uiState.activeRoute,
                                    preloadedTracks = uiState.preloadedTracks,
                                    isNavigating = uiState.isNavigating,
                                    onSelectTrack = { viewModel.selectPreloadedTrack(it) },
                                    onStartNavigation = { viewModel.startNavigation() },
                                    onStopNavigation = { viewModel.stopNavigation() },
                                    onImportGpxClick = { gpxPickerLauncher.launch("*/*") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
