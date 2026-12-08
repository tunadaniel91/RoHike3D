package com.example.data.model

enum class PoiType(val label: String) {
    SUMMIT("Peak"),
    HUT_REFUGIO("Refugio / Hut"),
    GLACIAL_LAKE("Glacial Lake"),
    WATER_SPRING("Spring"),
    MOUNTAIN_PASS("Pass"),
    RESCUE_POST("Salvamont Post")
}

data class AlpinePoi(
    val id: String,
    val name: String,
    val romanianName: String,
    val type: PoiType,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Int,
    val description: String,
    val markerColorHex: String = "#FF6B35",
    val mountainRange: String = "Făgăraș Mountains"
) {
    fun toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude, elevationMeters.toDouble())

    fun getFormattedElevation(): String = "$elevationMeters m"
}
