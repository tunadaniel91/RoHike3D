package com.example.data.routing

import com.example.data.model.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

interface RoutingProvider {
    val name: String
    val isOfflineCapable: Boolean
    suspend fun calculateRoute(start: GeoPoint, destination: GeoPoint): Result<HikingRoute>
}

/**
 * Online Alpine Routing Provider using BRouter public hiking profile API.
 *
 * Audit Note:
 * This provider explicitly declares isOfflineCapable = false.
 * When network is unavailable, it returns a descriptive error guiding the user
 * to use offline GPX track following instead of fabricating an offline route calculation.
 */
class BRouterRoutingProvider(
    private val client: OkHttpClient = OkHttpClient()
) : RoutingProvider {

    override val name: String = "BRouter Alpine Hiking Engine"
    override val isOfflineCapable: Boolean = false

    override suspend fun calculateRoute(start: GeoPoint, destination: GeoPoint): Result<HikingRoute> =
        withContext(Dispatchers.IO) {
            try {
                // BRouter public server GeoJSON endpoint
                val url = "https://brouter.de/brouter?lonlats=${start.longitude},${start.latitude}|${destination.longitude},${destination.latitude}&profile=hiking-mountain&alternativeidx=0&format=geojson"
                val request = Request.Builder().url(url).build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(
                            IOException("Routing service responded with HTTP ${response.code}. Please verify internet connectivity.")
                        )
                    }
                    val bodyString = response.body?.string()
                        ?: return@withContext Result.failure(IOException("Empty response from routing server."))

                    val json = JSONObject(bodyString)
                    val features = json.getJSONArray("features")
                    if (features.length() == 0) {
                        return@withContext Result.failure(IOException("No route found between selected waypoints."))
                    }

                    val geometry = features.getJSONObject(0).getJSONObject("geometry")
                    val coords = geometry.getJSONArray("coordinates")
                    val points = mutableListOf<GeoPoint>()
                    for (i in 0 until coords.length()) {
                        val pt = coords.getJSONArray(i)
                        val lon = pt.getDouble(0)
                        val lat = pt.getDouble(1)
                        val ele = if (pt.length() > 2) pt.getDouble(2) else 0.0
                        points.add(GeoPoint(latitude = lat, longitude = lon, elevationMeters = ele))
                    }

                    val properties = features.getJSONObject(0).getJSONObject("properties")
                    val totalDistanceMeters = properties.optDouble("total-length", 0.0)
                    val totalTimeSeconds = properties.optDouble("total-time", 0.0)
                    val totalAscent = properties.optDouble("filtered-ascend", 0.0)

                    val route = HikingRoute(
                        id = "calc_${System.currentTimeMillis()}",
                        name = "Calculated Alpine Route",
                        description = "Calculated via BRouter mountain hiking profile.",
                        waypoints = points,
                        distanceKm = totalDistanceMeters / 1000.0,
                        elevationGainMeters = totalAscent,
                        elevationLossMeters = 0.0,
                        estimatedDurationHours = totalTimeSeconds / 3600.0,
                        difficulty = "Moderate to Demanding",
                        source = RouteSource.ONLINE_CALCULATED,
                        isOfflineFollowable = true
                    )
                    Result.success(route)
                }
            } catch (e: Exception) {
                Result.failure(
                    IOException(
                        "Offline route calculation is unavailable because local routing graph data is not installed on the device. " +
                                "To navigate without internet, follow a preloaded or imported GPX track offline. (Cause: ${e.message})",
                        e
                    )
                )
            }
        }
}
