package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val totalElapsedSeconds: Long,
    val movingSeconds: Long,
    val pausedSeconds: Long,
    val distanceMeters: Double,
    val totalAscentMeters: Double,
    val totalDescentMeters: Double,
    val avgMovingSpeedKmh: Float,
    val maxSpeedKmh: Float,
    val minAltitudeMeters: Double?,
    val maxAltitudeMeters: Double?,
    val startAltitudeMeters: Double?,
    val endAltitudeMeters: Double?,
    val pauseIntervalsJson: String,
    val rawPointsJson: String,
    val profilePointsJson: String,
    val gpxFilePath: String? = null
)
