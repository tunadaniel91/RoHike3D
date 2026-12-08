package com.example.data.model

data class RawGpsPoint(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double?,
    val accuracyMeters: Float?,
    val speedKmh: Float?,
    val timestamp: Long
)

data class PauseInterval(
    val pauseTimestamp: Long,
    val resumeTimestamp: Long?,
    val durationSeconds: Long = 0L
)

data class TrackProfilePoint(
    val distanceMeters: Double,
    val elevationMeters: Double,
    val speedKmh: Float,
    val timestamp: Long
)

data class TrackStatistics(
    val totalElapsedSeconds: Long = 0L,
    val movingSeconds: Long = 0L,
    val pausedSeconds: Long = 0L,
    val distanceMeters: Double = 0.0,
    val avgMovingSpeedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val minAltitudeMeters: Double? = null,
    val maxAltitudeMeters: Double? = null,
    val startAltitudeMeters: Double? = null,
    val endAltitudeMeters: Double? = null,
    val totalAscentMeters: Double = 0.0,
    val totalDescentMeters: Double = 0.0,
    val pauseIntervals: List<PauseInterval> = emptyList()
) {
    fun getFormattedDistance(): String = "%.2f km".format(distanceMeters / 1000.0)

    fun getFormattedMovingTime(): String {
        val h = movingSeconds / 3600
        val m = (movingSeconds % 3600) / 60
        val s = movingSeconds % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    fun getFormattedTotalTime(): String {
        val h = totalElapsedSeconds / 3600
        val m = (totalElapsedSeconds % 3600) / 60
        val s = totalElapsedSeconds % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    fun getFormattedAvgSpeed(): String = "%.1f km/h".format(avgMovingSpeedKmh)
    fun getFormattedMaxSpeed(): String = "%.1f km/h".format(maxSpeedKmh)
    fun getFormattedAscent(): String = "+%.0f m".format(totalAscentMeters)
    fun getFormattedDescent(): String = "-%.0f m".format(totalDescentMeters)
}

enum class RecordingStatus {
    IDLE,
    RECORDING,
    PAUSED
}

data class SavedTrack(
    val id: String,
    val title: String,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val statistics: TrackStatistics,
    val rawPoints: List<RawGpsPoint>,
    val profilePoints: List<TrackProfilePoint>,
    val gpxFilePath: String? = null
)
