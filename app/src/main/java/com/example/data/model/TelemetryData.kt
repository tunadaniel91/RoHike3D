package com.example.data.model

data class SensorDiagnostics(
    val hasGps: Boolean = false,
    val hasBarometer: Boolean = false,
    val hasMagnetometer: Boolean = false,
    val hasAccelerometer: Boolean = false,
    val hasGyroscope: Boolean = false,
    val hasDualFrequencyGnss: Boolean = false,
    val satelliteCount: Int = 0
)

data class TelemetryData(
    val currentPosition: GeoPoint? = null,
    val gpsAltitudeMeters: Double? = null,
    val baroPressureHpa: Float? = null,
    val baroAltitudeMeters: Double? = null,
    val gpsAccuracyMeters: Float? = null,
    val bearingDegrees: Float? = null,
    val speedKmh: Float? = null,
    val isGpsActive: Boolean = false,
    val sensors: SensorDiagnostics = SensorDiagnostics()
) {
    val bestAltitudeMeters: Double?
        get() = baroAltitudeMeters ?: gpsAltitudeMeters

    fun getFormattedAltitude(): String {
        val alt = bestAltitudeMeters
        return if (alt != null) "%.0f m".format(alt) else "-- m"
    }

    fun getFormattedPressure(): String {
        return if (baroPressureHpa != null) "%.1f hPa".format(baroPressureHpa) else "-- hPa"
    }

    fun getFormattedAccuracy(): String {
        return if (gpsAccuracyMeters != null) "±%.0fm".format(gpsAccuracyMeters) else "Acquiring fix"
    }
}
