package com.example.data.search

import com.example.data.model.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

class PhotonSearchProvider(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) : SearchProvider {
    override val name: String = "Photon (Komoot OSM Geocoder & Offline POIs)"
    override val isOfflineCapable: Boolean = true

    override suspend fun search(query: String, proximity: GeoPoint?): Result<List<SearchResultItem>> =
        withContext(Dispatchers.IO) {
            val localResults = AlpinePoiRepository.searchLocal(query).map { poi ->
                SearchResultItem(
                    id = poi.id,
                    title = poi.name,
                    subtitle = "${poi.romanianName} • ${poi.mountainRange}",
                    coordinates = poi.toGeoPoint(),
                    elevationMeters = poi.elevationMeters,
                    categoryLabel = poi.type.label,
                    isOfflineVerified = true
                )
            }

            if (query.isBlank()) {
                return@withContext Result.success(localResults)
            }

            // Attempt online Photon query if query is longer and remote is reachable
            val onlineResults = mutableListOf<SearchResultItem>()
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val proximityParam = if (proximity != null) {
                    "&lat=%.4f&lon=%.4f".format(Locale.US, proximity.latitude, proximity.longitude)
                } else {
                    "&lat=45.60&lon=24.74" // Center on Făgăraș ridge
                }

                val url = "https://photon.komoot.io/api/?q=$encoded$proximityParam&limit=8"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Rohike3D-Android/1.0 (tunadaniel91@gmail.com)")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyString = response.body?.string()
                    if (bodyString != null) {
                        val json = JSONObject(bodyString)
                        val features = json.getJSONArray("features")
                        for (i in 0 until features.length()) {
                            val f = features.getJSONObject(i)
                            val props = f.getJSONObject("properties")
                            val geom = f.getJSONObject("geometry")
                            val coords = geom.getJSONArray("coordinates")

                            val lon = coords.getDouble(0)
                            val lat = coords.getDouble(1)
                            val name = props.optString("name", "Unknown Place")
                            val country = props.optString("country", "")
                            val state = props.optString("state", "")
                            val osmValue = props.optString("osm_value", "place")

                            val subtitle = listOfNotNull(
                                if (state.isNotBlank()) state else null,
                                if (country.isNotBlank()) country else null
                            ).joinToString(", ")

                            onlineResults.add(
                                SearchResultItem(
                                    id = "photon_$i",
                                    title = name,
                                    subtitle = subtitle.ifEmpty { "OpenStreetMap Location" },
                                    coordinates = GeoPoint(lat, lon),
                                    elevationMeters = null,
                                    categoryLabel = osmValue.replaceFirstChar { it.uppercase() },
                                    isOfflineVerified = false
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore network issues and return verified local offline results
            }

            // Combine: local verified offline POIs first, then remote photon results (avoiding duplicates)
            val combined = (localResults + onlineResults).distinctBy { "${it.coordinates.latitude},${it.coordinates.longitude}" }
            Result.success(combined)
        }
}
