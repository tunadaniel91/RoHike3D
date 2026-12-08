package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.archive.OfflineArchiveManager
import com.example.data.archive.PmtilesValidator
import com.example.data.model.GeoPoint
import com.example.data.routing.BRouterRoutingProvider
import com.example.data.routing.CuratedAlpineTracks
import com.example.data.routing.HikingRoute
import com.example.data.routing.RouteSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.InputStream

data class RohikeUiState(
    val activeRoute: HikingRoute? = null,
    val preloadedTracks: List<HikingRoute> = CuratedAlpineTracks.preloadedTracks,
    val installedPackages: List<OfflineArchiveManager.RegionalPackage> = emptyList(),
    val is3DMode: Boolean = true,
    val isOfflineMode: Boolean = false,
    val isNavigating: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val pmtilesValidationError: String? = null,
    val currentElevationMeters: Double = 2034.0, // Balea Lac default
    val currentCoordinates: GeoPoint = GeoPoint(45.6041, 24.6175, 2034.0)
)

class RohikeViewModel(application: Application) : AndroidViewModel(application) {

    private val archiveManager = OfflineArchiveManager(application.applicationContext)
    private val routingProvider = BRouterRoutingProvider()

    private val _uiState = MutableStateFlow(RohikeUiState(activeRoute = CuratedAlpineTracks.baleaToMoldoveanu))
    val uiState: StateFlow<RohikeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            archiveManager.initialize()
            archiveManager.installedPackages.collect { pkgs ->
                _uiState.value = _uiState.value.copy(installedPackages = pkgs)
            }
        }
    }

    fun selectPreloadedTrack(route: HikingRoute) {
        _uiState.value = _uiState.value.copy(
            activeRoute = route,
            isNavigating = false,
            statusMessage = "Selected: ${route.name} (${route.sourceDisplayLabel})",
            errorMessage = null
        )
    }

    fun toggle3DMode() {
        val new3D = !_uiState.value.is3DMode
        _uiState.value = _uiState.value.copy(
            is3DMode = new3D,
            statusMessage = if (new3D) "Switched to 3D Alpine Terrain View (pitch 60°)" else "Switched to 2D Topo Planimetric View"
        )
    }

    fun toggleOfflineMode() {
        val newOffline = !_uiState.value.isOfflineMode
        _uiState.value = _uiState.value.copy(
            isOfflineMode = newOffline,
            statusMessage = if (newOffline) "Offline Mode Active: Using local PMTiles & GPX tracks." else "Online Mode: Connected for live satellite/routing."
        )
    }

    fun startNavigation() {
        _uiState.value = _uiState.value.copy(
            isNavigating = true,
            statusMessage = "Navigation started: Following track with GPS positioning."
        )
    }

    fun stopNavigation() {
        _uiState.value = _uiState.value.copy(
            isNavigating = false,
            statusMessage = "Navigation ended."
        )
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(statusMessage = null, errorMessage = null, pmtilesValidationError = null)
    }

    fun requestRouteCalculation(start: GeoPoint, destination: GeoPoint) {
        if (_uiState.value.isOfflineMode) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Offline route calculation is unavailable without an on-device routing engine and routing graph. " +
                        "To navigate offline, follow an imported GPX track or select a curated alpine track."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(statusMessage = "Calculating route via BRouter Alpine API...")
            val result = routingProvider.calculateRoute(start, destination)
            result.fold(
                onSuccess = { route ->
                    _uiState.value = _uiState.value.copy(
                        activeRoute = route,
                        statusMessage = "Route calculated: ${String.format("%.1f", route.distanceKm)} km, +${route.elevationGainMeters.toInt()} m",
                        errorMessage = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        statusMessage = null,
                        errorMessage = error.message ?: "Failed to calculate route."
                    )
                }
            )
        }
    }

    fun importGpxFile(inputStream: InputStream, filename: String) {
        viewModelScope.launch {
            try {
                val route = CuratedAlpineTracks.parseGpx(inputStream, filename)
                _uiState.value = _uiState.value.copy(
                    activeRoute = route,
                    statusMessage = "Imported GPX Track: ${route.name} (${route.waypoints.size} pts, ${String.format("%.1f", route.distanceKm)} km)",
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to parse GPX file: ${e.message}"
                )
            }
        }
    }

    fun importPmtilesArchive(inputStream: InputStream, filename: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(statusMessage = "Validating PMTiles v3 header...")
            val result = archiveManager.importCustomArchive(filename, inputStream)
            result.fold(
                onSuccess = { header ->
                    _uiState.value = _uiState.value.copy(
                        statusMessage = "Imported PMTiles v3 archive successfully (zoom ${header.minZoom}-${header.maxZoom})",
                        pmtilesValidationError = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        statusMessage = null,
                        pmtilesValidationError = error.message ?: "Invalid PMTiles file"
                    )
                }
            )
        }
    }
}
