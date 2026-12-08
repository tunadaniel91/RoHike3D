package com.example.data.routing.brouter

import com.example.data.model.ElevationProfilePoint
import com.example.data.model.GeoPoint
import com.example.data.model.HikingRoute
import com.example.data.model.TransportProfile
import com.example.data.routing.RoutingProvider
import com.example.data.routing.fallback.LocalAlpineTrailProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

class BRouterRoutingProvider(
    private val offlineFallback: LocalAlpineTrailProvider = LocalAlpineTrailProvider(),
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build()
) : RoutingProvider {
    override val name: String = "BRouter & OSRM Open Routing Services"
    override val isOfflineCapable: Boolean = false
    override val rateLimitDescription: String =
        "Public community servers (BRouter GPLv3 & OSRM). Free personal use with rate limit ~1 req/sec. Requires internet access."

    override suspend fun calculateRoute(
        waypoints: List<GeoPoint>,
        profile: TransportProfile
    ): Result<HikingRoute> = withContext(Dispatchers.IO) {
        if (waypoints.size < 2) {
            return@withContext Result.failure(IllegalArgumentException("Route planning requires at least start and destination waypoints"))
        }

        try {
            if (profile == TransportProfile.CAR_DRIVING) {
                // Query OSRM Driving Engine
                val coordString = waypoints.joinToString(";") {
                    String.format(Locale.US, "%.6f,%.6f", it.longitude, it.latitude)
                }
                val osrmUrl = "https://router.project-osrm.org/route/v1/driving/$coordString?overview=full&geometries=geojson"
                val request = Request.Builder()
                    .url(osrmUrl)
                    .header("User-Agent", "Rohike2D-Android/1.0 (tunadaniel91@gmail.com)")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (bodyString != null) {
                        return@withContext Result.success(parseOsrmGeoJson(bodyString, profile, waypoints))
                    }
                }
            }

            // Query BRouter for Hiking, Cycling, and Motorcycling
            val lonlatsParam = waypoints.joinToString("|") {
                String.format(Locale.US, "%.6f,%.6f", it.longitude, it.latitude)
            }
            val brouterUrl = "https://brouter.de/brouter" +
                    "?lonlats=" + lonlatsParam +
                    "&profile=" + profile.id +
                    "&alternativeidx=0" +
                    "&format=geojson"

            val request = Request.Builder()
                .url(brouterUrl)
                .header("User-Agent", "Rohike2D-Android/1.0 (tunadaniel91@gmail.com)")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext fallbackOrError(waypoints, profile, "Server returned HTTP ${response.code}")
            }

            val bodyString = response.body?.string()
                ?: return@withContext fallbackOrError(waypoints, profile, "Empty response from BRouter")

            Result.success(parseBRouterGeoJson(bodyString, profile, waypoints))
        } catch (e: Exception) {
            fallbackOrError(waypoints, profile, e.message ?: "Network unavailable")
        }
    }

    private suspend fun fallbackOrError(
        waypoints: List<GeoPoint>,
        profile: TransportProfile,
        reason: String
    ): Result<HikingRoute> {
        val start = waypoints.first()
        val dest = waypoints.last()
        // If query is in the preloaded Făgăraș demo area, provide the preloaded trail
        if (start.longitude in 24.3..25.1 && dest.longitude in 24.3..25.1) {
            return offlineFallback.calculateRoute(waypoints, profile)
        }
        return Result.failure(
            IllegalStateException(
                "Route calculation requires an active internet connection to query $name ($reason). Previously loaded routes and imported GPX tracks remain available."
            )
        )
    }

    private fun parseBRouterGeoJson(
        geoJsonString: String,
        profile: TransportProfile,
        originalWaypoints: List<GeoPoint>
    ): HikingRoute {
        val json = JSONObject(geoJsonString)
        val features = json.getJSONArray("features")
        if (features.length() == 0) {
            throw IllegalStateException("BRouter returned empty features array")
        }

        val feature = features.getJSONObject(0)
        val properties = feature.optJSONObject("properties")
        val geometry = feature.getJSONObject("geometry")
        val coords = geometry.getJSONArray("coordinates")

        val totalLengthMeters = properties?.optDouble("total-length", 0.0) ?: 0.0
        val totalAscendMeters = properties?.optDouble("filtered-ascend", 0.0) ?: 0.0
        val totalTimeSeconds = properties?.optDouble("total-time", 0.0) ?: 0.0

        val profilePoints = mutableListOf<ElevationProfilePoint>()
        var accumulatedDist = 0.0
        var prevLat: Double? = null
        var prevLon: Double? = null
        var calculatedDescent = 0.0
        var prevAlt: Double? = null

        for (i in 0 until coords.length()) {
            val ptArray = coords.getJSONArray(i)
            val lon = ptArray.getDouble(0)
            val lat = ptArray.getDouble(1)
            val alt = if (ptArray.length() > 2) ptArray.getDouble(2) else 2000.0

            if (prevLat != null && prevLon != null) {
                val dist = GeoPoint(prevLat, prevLon).distanceTo(GeoPoint(lat, lon))
                accumulatedDist += dist

                if (prevAlt != null) {
                    val diff = alt - prevAlt
                    if (diff < 0) calculatedDescent += Math.abs(diff)
                }
            }

            profilePoints.add(
                ElevationProfilePoint(
                    distanceMeters = accumulatedDist,
                    elevationMeters = alt,
                    latitude = lat,
                    longitude = lon
                )
            )

            prevLat = lat
            prevLon = lon
            prevAlt = alt
        }

        val durationMinutes = if (totalTimeSeconds > 0) {
            (totalTimeSeconds / 60.0).toInt()
        } else {
            val flatHours = (accumulatedDist / 1000.0) / 4.0
            val ascentHours = totalAscendMeters / 600.0
            ((flatHours + ascentHours) * 60).toInt()
        }

        return HikingRoute(
            id = UUID.randomUUID().toString(),
            title = "BRouter Trail (${profile.displayName})",
            profile = profile,
            distanceMeters = if (totalLengthMeters > 0) totalLengthMeters else accumulatedDist,
            ascentMeters = totalAscendMeters,
            descentMeters = calculatedDescent,
            estimatedDurationMinutes = durationMinutes.coerceAtLeast(10),
            waypoints = originalWaypoints,
            elevationProfile = profilePoints,
            geometryGeoJson = geoJsonString,
            providerName = name,
            isOfflineCalculated = false,
            surfaceNotice = "${profile.engineName} (Online OpenStreetMap service)"
        )
    }

    private fun parseOsrmGeoJson(
        geoJsonString: String,
        profile: TransportProfile,
        originalWaypoints: List<GeoPoint>
    ): HikingRoute {
        val json = JSONObject(geoJsonString)
        val routes = json.getJSONArray("routes")
        val route = routes.getJSONObject(0)
        val distance = route.getDouble("distance")
        val duration = route.getDouble("duration")
        val geometry = route.getJSONObject("geometry")
        val coords = geometry.getJSONArray("coordinates")

        val profilePoints = mutableListOf<ElevationProfilePoint>()
        var accumulatedDist = 0.0
        var prevLat: Double? = null
        var prevLon: Double? = null

        for (i in 0 until coords.length()) {
            val pt = coords.getJSONArray(i)
            val lon = pt.getDouble(0)
            val lat = pt.getDouble(1)

            if (prevLat != null && prevLon != null) {
                accumulatedDist += GeoPoint(prevLat, prevLon).distanceTo(GeoPoint(lat, lon))
            }

            profilePoints.add(
                ElevationProfilePoint(
                    distanceMeters = accumulatedDist,
                    elevationMeters = 2000.0,
                    latitude = lat,
                    longitude = lon
                )
            )
            prevLat = lat
            prevLon = lon
        }

        return HikingRoute(
            id = UUID.randomUUID().toString(),
            title = "OSRM Road Route (${profile.displayName})",
            profile = profile,
            distanceMeters = distance,
            ascentMeters = 0.0,
            descentMeters = 0.0,
            estimatedDurationMinutes = (duration / 60.0).toInt().coerceAtLeast(5),
            waypoints = originalWaypoints,
            elevationProfile = profilePoints,
            geometryGeoJson = geometry.toString(),
            providerName = "OSRM Project (Road Routing)",
            isOfflineCalculated = false,
            surfaceNotice = "OSRM public road routing engine"
        )
    }
}
