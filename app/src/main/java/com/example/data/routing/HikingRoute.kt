package com.example.data.routing

import com.example.data.model.GeoPoint
import kotlinx.serialization.Serializable

/**
 * Route source indicator distinguishing calculated routes from imported GPX tracks.
 *
 * Audit Note (Offline Routing Distinction):
 * - ONLINE_CALCULATED: Dynamically computed route from start to destination using a routing engine
 *   (e.g., BRouter / OSRM API). Requires internet access for network graph calculation.
 * - OFFLINE_GPX_TRACK: Pre-authored or imported GPX track followed offline. Does not compute
 *   new routing paths, but provides GPS position tracking, elevation profiles, and waypoint milestones.
 */
enum class RouteSource {
    ONLINE_CALCULATED,
    OFFLINE_GPX_TRACK
}

@Serializable
data class HikingRoute(
    val id: String,
    val name: String,
    val description: String,
    val waypoints: List<GeoPoint>,
    val distanceKm: Double,
    val elevationGainMeters: Double,
    val elevationLossMeters: Double,
    val estimatedDurationHours: Double,
    val difficulty: String,
    val source: RouteSource,
    val isOfflineFollowable: Boolean = true
) {
    val isDynamicallyCalculated: Boolean
        get() = source == RouteSource.ONLINE_CALCULATED

    val sourceDisplayLabel: String
        get() = when (source) {
            RouteSource.ONLINE_CALCULATED -> "Online Calculated Route"
            RouteSource.OFFLINE_GPX_TRACK -> "Curated Offline GPX Track"
        }
}
