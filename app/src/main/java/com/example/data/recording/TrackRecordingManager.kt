package com.example.data.recording

import android.content.Context
import android.location.Location
import com.example.data.db.TrackDatabase
import com.example.data.db.TrackEntity
import com.example.data.gpx.GpxManager
import com.example.data.model.GeoPoint
import com.example.data.model.PauseInterval
import com.example.data.model.RawGpsPoint
import com.example.data.model.RecordingStatus
import com.example.data.model.SavedTrack
import com.example.data.model.TrackProfilePoint
import com.example.data.model.TrackStatistics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object TrackRecordingManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _status = MutableStateFlow(RecordingStatus.IDLE)
    val status: StateFlow<RecordingStatus> = _status.asStateFlow()

    private val _liveStats = MutableStateFlow(TrackStatistics())
    val liveStats: StateFlow<TrackStatistics> = _liveStats.asStateFlow()

    private val _recordedGeoPoints = MutableStateFlow<List<GeoPoint>>(emptyList())
    val recordedGeoPoints: StateFlow<List<GeoPoint>> = _recordedGeoPoints.asStateFlow()

    private val rawPoints = mutableListOf<RawGpsPoint>()
    private val profilePoints = mutableListOf<TrackProfilePoint>()
    private val pauseIntervals = mutableListOf<PauseInterval>()

    private var currentTrackId = ""
    private var trackTitle = "Alpine Trek"
    private var startTimestamp = 0L
    private var currentPauseStart: Long? = null

    private var accumulatedDistanceMeters = 0.0
    private var accumulatedAscentMeters = 0.0
    private var accumulatedDescentMeters = 0.0
    private var maxRecordedSpeedKmh = 0f
    private var movingTimeSeconds = 0L
    private var pausedTimeSeconds = 0L

    private var minAlt: Double? = null
    private var maxAlt: Double? = null
    private var startAlt: Double? = null
    private var lastRecordedAlt: Double? = null
    private var lastValidLocation: Location? = null
    private var lastLocationTime = 0L

    fun startRecording(context: Context, customTitle: String = "Alpine Trek") {
        currentTrackId = UUID.randomUUID().toString()
        trackTitle = customTitle
        startTimestamp = System.currentTimeMillis()
        currentPauseStart = null

        rawPoints.clear()
        profilePoints.clear()
        pauseIntervals.clear()

        accumulatedDistanceMeters = 0.0
        accumulatedAscentMeters = 0.0
        accumulatedDescentMeters = 0.0
        maxRecordedSpeedKmh = 0f
        movingTimeSeconds = 0L
        pausedTimeSeconds = 0L
        minAlt = null
        maxAlt = null
        startAlt = null
        lastRecordedAlt = null
        lastValidLocation = null
        lastLocationTime = startTimestamp

        _recordedGeoPoints.value = emptyList()
        _liveStats.value = TrackStatistics()
        _status.value = RecordingStatus.RECORDING

        // Start Foreground Service
        TrackRecordingService.start(context)
    }

    fun pauseRecording() {
        if (_status.value != RecordingStatus.RECORDING) return
        val now = System.currentTimeMillis()
        currentPauseStart = now
        _status.value = RecordingStatus.PAUSED
    }

    fun resumeRecording() {
        if (_status.value != RecordingStatus.PAUSED) return
        val now = System.currentTimeMillis()
        val pauseStart = currentPauseStart ?: now
        val duration = (now - pauseStart) / 1000L
        pausedTimeSeconds += duration
        pauseIntervals.add(PauseInterval(pauseStart, now, duration))
        currentPauseStart = null
        _status.value = RecordingStatus.RECORDING
    }

    fun stopRecording(context: Context, onSaved: (SavedTrack) -> Unit) {
        val endTimestamp = System.currentTimeMillis()
        if (currentPauseStart != null) {
            val duration = (endTimestamp - currentPauseStart!!) / 1000L
            pausedTimeSeconds += duration
            pauseIntervals.add(PauseInterval(currentPauseStart!!, endTimestamp, duration))
            currentPauseStart = null
        }

        val totalElapsed = (endTimestamp - startTimestamp) / 1000L
        val avgSpeed = if (movingTimeSeconds > 0) {
            ((accumulatedDistanceMeters / 1000.0) / (movingTimeSeconds / 3600.0)).toFloat()
        } else 0f

        val finalStats = TrackStatistics(
            totalElapsedSeconds = totalElapsed,
            movingSeconds = movingTimeSeconds,
            pausedSeconds = pausedTimeSeconds,
            distanceMeters = accumulatedDistanceMeters,
            avgMovingSpeedKmh = avgSpeed,
            maxSpeedKmh = maxRecordedSpeedKmh,
            minAltitudeMeters = minAlt,
            maxAltitudeMeters = maxAlt,
            startAltitudeMeters = startAlt,
            endAltitudeMeters = lastRecordedAlt,
            totalAscentMeters = accumulatedAscentMeters,
            totalDescentMeters = accumulatedDescentMeters,
            pauseIntervals = ArrayList(pauseIntervals)
        )

        val savedTrack = SavedTrack(
            id = currentTrackId.ifEmpty { UUID.randomUUID().toString() },
            title = trackTitle,
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            statistics = finalStats,
            rawPoints = ArrayList(rawPoints),
            profilePoints = ArrayList(profilePoints)
        )

        _status.value = RecordingStatus.IDLE
        TrackRecordingService.stop(context)

        // Persist to Room database & export GPX
        scope.launch {
            val gpxFile = GpxManager.saveGpxToFile(context, savedTrack)
            val entity = TrackEntity(
                id = savedTrack.id,
                title = savedTrack.title,
                startTimestamp = savedTrack.startTimestamp,
                endTimestamp = savedTrack.endTimestamp,
                totalElapsedSeconds = finalStats.totalElapsedSeconds,
                movingSeconds = finalStats.movingSeconds,
                pausedSeconds = finalStats.pausedSeconds,
                distanceMeters = finalStats.distanceMeters,
                totalAscentMeters = finalStats.totalAscentMeters,
                totalDescentMeters = finalStats.totalDescentMeters,
                avgMovingSpeedKmh = finalStats.avgMovingSpeedKmh,
                maxSpeedKmh = finalStats.maxSpeedKmh,
                minAltitudeMeters = finalStats.minAltitudeMeters,
                maxAltitudeMeters = finalStats.maxAltitudeMeters,
                startAltitudeMeters = finalStats.startAltitudeMeters,
                endAltitudeMeters = finalStats.endAltitudeMeters,
                pauseIntervalsJson = serializePauseIntervals(savedTrack.statistics.pauseIntervals),
                rawPointsJson = serializeRawPoints(savedTrack.rawPoints),
                profilePointsJson = serializeProfilePoints(savedTrack.profilePoints),
                gpxFilePath = gpxFile.absolutePath
            )
            TrackDatabase.getInstance(context).trackDao().insertTrack(entity)
            onSaved(savedTrack.copy(gpxFilePath = gpxFile.absolutePath))
        }
    }

    /**
     * Called whenever a new GPS location is received from the GPS provider.
     */
    fun onLocationReceived(location: Location) {
        if (_status.value != RecordingStatus.RECORDING) return

        val now = System.currentTimeMillis()
        val speedKmh = if (location.hasSpeed()) location.speed * 3.6f else 0f
        val alt = if (location.hasAltitude()) location.altitude else null

        // 1. Preserve Raw GPS point
        val rawPoint = RawGpsPoint(
            latitude = location.latitude,
            longitude = location.longitude,
            altitudeMeters = alt,
            accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
            speedKmh = speedKmh,
            timestamp = now
        )
        synchronized(rawPoints) {
            rawPoints.add(rawPoint)
        }

        // 2. Filtered calculations & glitch removal
        // Ignore inaccurate points (> 45m accuracy) for distance/elevation accumulation
        val isAccurate = !location.hasAccuracy() || location.accuracy <= 45f

        if (isAccurate) {
            val prev = lastValidLocation
            if (prev != null) {
                val dist = prev.distanceTo(location).toDouble()
                val timeDiffSec = maxOf((now - lastLocationTime) / 1000L, 1L)

                // Filter out impossible teleportation jumps (> 150 km/h)
                val calculatedSpeed = (dist / timeDiffSec) * 3.6
                if (calculatedSpeed < 150.0) {
                    accumulatedDistanceMeters += dist

                    // Moving time threshold: > 1.2 km/h
                    if (speedKmh > 1.2f || calculatedSpeed > 1.2) {
                        movingTimeSeconds += timeDiffSec
                    }

                    // Max speed with glitch filter (< 130 km/h)
                    if (speedKmh in 0.1f..130.0f && speedKmh > maxRecordedSpeedKmh) {
                        maxRecordedSpeedKmh = speedKmh
                    }

                    // Elevation gain & loss (minimum 2.5m delta to filter barometer/GPS jitter)
                    if (alt != null) {
                        val prevAlt = lastRecordedAlt
                        if (prevAlt != null) {
                            val diff = alt - prevAlt
                            if (diff >= 2.5) {
                                accumulatedAscentMeters += diff
                                lastRecordedAlt = alt
                            } else if (diff <= -2.5) {
                                accumulatedDescentMeters += Math.abs(diff)
                                lastRecordedAlt = alt
                            }
                        } else {
                            lastRecordedAlt = alt
                        }
                    }
                }
            } else {
                startAlt = alt
                lastRecordedAlt = alt
            }

            if (alt != null) {
                if (minAlt == null || alt < minAlt!!) minAlt = alt
                if (maxAlt == null || alt > maxAlt!!) maxAlt = alt
            }

            lastValidLocation = location
            lastLocationTime = now

            // Add to profile points
            val profilePt = TrackProfilePoint(
                distanceMeters = accumulatedDistanceMeters,
                elevationMeters = alt ?: 2000.0,
                speedKmh = speedKmh,
                timestamp = now
            )
            synchronized(profilePoints) {
                profilePoints.add(profilePt)
            }

            // Update live UI state
            val totalElapsed = (now - startTimestamp) / 1000L
            val avgSpeed = if (movingTimeSeconds > 0) {
                ((accumulatedDistanceMeters / 1000.0) / (movingTimeSeconds / 3600.0)).toFloat()
            } else 0f

            _liveStats.value = TrackStatistics(
                totalElapsedSeconds = totalElapsed,
                movingSeconds = movingTimeSeconds,
                pausedSeconds = pausedTimeSeconds,
                distanceMeters = accumulatedDistanceMeters,
                avgMovingSpeedKmh = avgSpeed,
                maxSpeedKmh = maxRecordedSpeedKmh,
                minAltitudeMeters = minAlt,
                maxAltitudeMeters = maxAlt,
                startAltitudeMeters = startAlt,
                endAltitudeMeters = lastRecordedAlt,
                totalAscentMeters = accumulatedAscentMeters,
                totalDescentMeters = accumulatedDescentMeters,
                pauseIntervals = ArrayList(pauseIntervals)
            )

            _recordedGeoPoints.value = rawPoints.map { GeoPoint(it.latitude, it.longitude, it.altitudeMeters) }
        }
    }

    private fun serializePauseIntervals(intervals: List<PauseInterval>): String {
        val arr = JSONArray()
        for (i in intervals) {
            val obj = JSONObject()
            obj.put("pause", i.pauseTimestamp)
            obj.put("resume", i.resumeTimestamp ?: i.pauseTimestamp)
            obj.put("duration", i.durationSeconds)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun serializeRawPoints(points: List<RawGpsPoint>): String {
        val arr = JSONArray()
        for (p in points) {
            val obj = JSONObject()
            obj.put("lat", p.latitude)
            obj.put("lon", p.longitude)
            if (p.altitudeMeters != null) obj.put("alt", p.altitudeMeters)
            if (p.speedKmh != null) obj.put("spd", p.speedKmh)
            obj.put("t", p.timestamp)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun serializeProfilePoints(points: List<TrackProfilePoint>): String {
        val arr = JSONArray()
        for (p in points) {
            val obj = JSONObject()
            obj.put("d", p.distanceMeters)
            obj.put("e", p.elevationMeters)
            obj.put("s", p.speedKmh)
            obj.put("t", p.timestamp)
            arr.put(obj)
        }
        return arr.toString()
    }
}
