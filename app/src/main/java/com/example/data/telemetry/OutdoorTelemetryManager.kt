package com.example.data.telemetry

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.GnssStatus
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import com.example.data.model.GeoPoint
import com.example.data.model.SensorDiagnostics
import com.example.data.model.TelemetryData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OutdoorTelemetryManager(private val context: Context) : SensorEventListener, LocationListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val pressureSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PRESSURE)
    private val compassSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var gnssCallback: GnssStatus.Callback? = null

    private val _telemetry = MutableStateFlow(
        TelemetryData(
            sensors = SensorDiagnostics(
                hasGps = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true,
                hasBarometer = pressureSensor != null,
                hasMagnetometer = compassSensor != null,
                hasAccelerometer = accelSensor != null,
                hasGyroscope = gyroSensor != null,
                hasDualFrequencyGnss = false,
                satelliteCount = 0
            )
        )
    )
    val telemetry: StateFlow<TelemetryData> = _telemetry.asStateFlow()

    fun startListening() {
        // Register available hardware sensors
        pressureSensor?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        compassSensor?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        registerLocationUpdates()
        registerGnssStatus()
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
        try {
            locationManager?.removeUpdates(this)
            gnssCallback?.let { locationManager?.unregisterGnssStatusCallback(it) }
        } catch (e: SecurityException) {
            // Ignore
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerGnssStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                gnssCallback = object : GnssStatus.Callback() {
                    override fun onSatelliteStatusChanged(status: GnssStatus) {
                        val count = status.satelliteCount
                        var dualFreqDetected = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            for (i in 0 until count) {
                                if (status.hasCarrierFrequencyHz(i)) {
                                    val freq = status.getCarrierFrequencyHz(i)
                                    // L5 / E5a carrier frequency ~1176.45 MHz (1.176e9 Hz)
                                    if (freq in 1.15e9..1.20e9) {
                                        dualFreqDetected = true
                                        break
                                    }
                                }
                            }
                        }
                        _telemetry.value = _telemetry.value.copy(
                            sensors = _telemetry.value.sensors.copy(
                                satelliteCount = count,
                                hasDualFrequencyGnss = dualFreqDetected
                            )
                        )
                    }
                }
                locationManager?.registerGnssStatusCallback(gnssCallback!!)
            } catch (e: SecurityException) {
                // Permission not yet granted
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerLocationUpdates() {
        val lm = locationManager ?: return
        try {
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2000L,
                    3f,
                    this
                )
            }
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    5000L,
                    10f,
                    this
                )
            }

            val lastGps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastNet = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val best = lastGps ?: lastNet
            if (best != null) {
                onLocationChanged(best)
            }
        } catch (e: SecurityException) {
            // Permission not yet granted
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_PRESSURE) {
            val pressureHpa = event.values[0]
            // Standard barometric altitude formula from sea level pressure (1013.25 hPa)
            val baroAltitude = 44330.0 * (1.0 - Math.pow((pressureHpa / 1013.25).toDouble(), 0.19029496))

            _telemetry.value = _telemetry.value.copy(
                baroPressureHpa = pressureHpa,
                baroAltitudeMeters = baroAltitude,
                sensors = _telemetry.value.sensors.copy(hasBarometer = true)
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onLocationChanged(location: Location) {
        val point = GeoPoint(
            latitude = location.latitude,
            longitude = location.longitude,
            altitude = if (location.hasAltitude()) location.altitude else null
        )

        _telemetry.value = _telemetry.value.copy(
            currentPosition = point,
            gpsAltitudeMeters = if (location.hasAltitude()) location.altitude else _telemetry.value.gpsAltitudeMeters,
            gpsAccuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
            bearingDegrees = if (location.hasBearing()) location.bearing else null,
            speedKmh = if (location.hasSpeed()) location.speed * 3.6f else null,
            isGpsActive = true
        )
    }

    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
}
