package com.example.data.model

enum class TransportProfile(
    val id: String,
    val displayName: String,
    val engineName: String,
    val description: String
) {
    HIKING_ALPINE(
        id = "hiking-alpine",
        displayName = "Alpine Hiking",
        engineName = "BRouter (hiking-alpine)",
        description = "Prioritizes steep mountain paths, alpine footways, and ridge trails with elevation analysis."
    ),
    CYCLING(
        id = "fastbike",
        displayName = "Cycling / Gravel",
        engineName = "BRouter (fastbike)",
        description = "Calculates cyclable gravel tracks, bridleways, and low-traffic paved routes."
    ),
    MOTORCYCLING(
        id = "motorcycle",
        displayName = "Motorcycling",
        engineName = "BRouter (motorcycle)",
        description = "Scenic winding mountain passes and paved/unpaved road routes."
    ),
    CAR_DRIVING(
        id = "car-fast",
        displayName = "Car Driving",
        engineName = "OSRM / BRouter (car-fast)",
        description = "Paved highways and legal vehicular roads (OSRM/BRouter road network)."
    )
}

data class RouteWaypoint(
    val id: String,
    val label: String,
    val point: GeoPoint,
    val isDestination: Boolean = false
)

data class ElevationProfilePoint(
    val distanceMeters: Double,
    val elevationMeters: Double,
    val latitude: Double,
    val longitude: Double
)

data class HikingRoute(
    val id: String,
    val title: String,
    val profile: TransportProfile,
    val distanceMeters: Double,
    val ascentMeters: Double,
    val descentMeters: Double,
    val estimatedDurationMinutes: Int,
    val waypoints: List<GeoPoint>,
    val elevationProfile: List<ElevationProfilePoint>,
    val geometryGeoJson: String,
    val providerName: String,
    val isOfflineCalculated: Boolean = false,
    val surfaceNotice: String = "OpenStreetMap trail telemetry"
) {
    fun getFormattedDistance(): String {
        return "%.1f km".format(distanceMeters / 1000.0)
    }

    fun getFormattedDuration(): String {
        val hours = estimatedDurationMinutes / 60
        val mins = estimatedDurationMinutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }

    fun getFormattedAscent(): String = "+%.0f m".format(ascentMeters)
    fun getFormattedDescent(): String = "-%.0f m".format(descentMeters)
}
