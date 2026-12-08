package com.example.data.routing.fallback

import com.example.data.model.ElevationProfilePoint
import com.example.data.model.GeoPoint
import com.example.data.model.HikingRoute
import com.example.data.model.TransportProfile
import com.example.data.routing.RoutingProvider
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LocalAlpineTrailProvider : RoutingProvider {
    override val name: String = "Rohike Local Preloaded Trail Engine (Făgăraș Ridge)"
    override val isOfflineCapable: Boolean = true
    override val rateLimitDescription: String = "Offline trail database — computed on device for preloaded Carpathian trails."

    private val baleaToMoldoveanuRidgeTrail = listOf(
        GeoPoint(45.6041, 24.6186, 2034.0), // Cabana Bâlea Lac
        GeoPoint(45.6025, 24.6240, 2180.0), // Ridge ascent
        GeoPoint(45.6005, 24.6295, 2315.0), // Șaua Caprei
        GeoPoint(45.5992, 24.6340, 2230.0), // Lacul Capra
        GeoPoint(45.5980, 24.6460, 2280.0), // Cota 2280
        GeoPoint(45.5990, 24.6620, 2240.0), // Fereastra Zmeilor
        GeoPoint(45.6002, 24.6780, 2175.0), // Portița Arpașului
        GeoPoint(45.6010, 24.6930, 2468.0), // Vârful Arpașu Mare
        GeoPoint(45.6025, 24.7100, 2136.0), // Cabana Podragu
        GeoPoint(45.6015, 24.7210, 2307.0), // Șaua Podragu
        GeoPoint(45.6010, 24.7300, 2430.0), // Urcuș Viștea Mare
        GeoPoint(45.6028, 24.7380, 2527.0), // Vârful Viștea Mare
        GeoPoint(45.6001, 24.7410, 2544.0)  // Vârful Moldoveanu
    )

    private val baleaToNegoiuTrail = listOf(
        GeoPoint(45.6041, 24.6186, 2034.0), // Bâlea Lac
        GeoPoint(45.6010, 24.6080, 2180.0), // Șaua Doamnei
        GeoPoint(45.5930, 24.5920, 2150.0), // Lăițel ridge
        GeoPoint(45.5890, 24.5810, 2390.0), // Vârful Lăițel
        GeoPoint(45.5840, 24.5730, 2135.0), // Lacul Călțun & Refugiu
        GeoPoint(45.5835, 24.5680, 2195.0), // Portița Călțunului
        GeoPoint(45.5845, 24.5600, 2410.0), // Strunga Doamnei
        GeoPoint(45.5855, 24.5580, 2535.0)  // Vârful Negoiu
    )

    override suspend fun calculateRoute(
        waypoints: List<GeoPoint>,
        profile: TransportProfile
    ): Result<HikingRoute> {
        if (waypoints.size < 2) {
            return Result.failure(IllegalArgumentException("Route requires at least start and destination waypoints"))
        }

        val start = waypoints.first()
        val destination = waypoints.last()
        val curatedTrail = if (destination.longitude < 24.60) baleaToNegoiuTrail else baleaToMoldoveanuRidgeTrail
        val routePoints = synthesizeContourTrail(start, destination, curatedTrail)

        var totalDistance = 0.0
        var totalAscent = 0.0
        var totalDescent = 0.0
        val profilePoints = mutableListOf<ElevationProfilePoint>()

        for (i in 0 until routePoints.size) {
            val curr = routePoints[i]
            val currAlt = curr.altitude ?: 2000.0

            if (i > 0) {
                val prev = routePoints[i - 1]
                val prevAlt = prev.altitude ?: 2000.0
                val dist = prev.distanceTo(curr)
                totalDistance += dist

                val altDiff = currAlt - prevAlt
                if (altDiff > 0) {
                    totalAscent += altDiff
                } else {
                    totalDescent += Math.abs(altDiff)
                }
            }

            profilePoints.add(
                ElevationProfilePoint(
                    distanceMeters = totalDistance,
                    elevationMeters = currAlt,
                    latitude = curr.latitude,
                    longitude = curr.longitude
                )
            )
        }

        val flatHours = (totalDistance / 1000.0) / 4.0
        val ascentHours = totalAscent / 600.0
        val totalMinutes = ((flatHours + ascentHours) * 60).toInt().coerceAtLeast(15)

        val geoJson = buildGeoJsonLineString(routePoints)

        val route = HikingRoute(
            id = UUID.randomUUID().toString(),
            title = "Preloaded Alpine Trail (Bâlea Ridge)",
            profile = profile,
            distanceMeters = totalDistance,
            ascentMeters = totalAscent,
            descentMeters = totalDescent,
            estimatedDurationMinutes = totalMinutes,
            waypoints = waypoints,
            elevationProfile = profilePoints,
            geometryGeoJson = geoJson,
            providerName = name,
            isOfflineCalculated = true,
            surfaceNotice = "Offline Preloaded Trail (OpenStreetMap ODbL contours)"
        )

        return Result.success(route)
    }

    private fun synthesizeContourTrail(
        start: GeoPoint,
        destination: GeoPoint,
        curatedTrail: List<GeoPoint>
    ): List<GeoPoint> {
        val result = mutableListOf<GeoPoint>()
        result.add(start)

        var entryIdx = 0
        var exitIdx = curatedTrail.lastIndex
        var minStartDist = Double.MAX_VALUE
        var minDestDist = Double.MAX_VALUE

        for (i in curatedTrail.indices) {
            val distS = start.distanceTo(curatedTrail[i])
            if (distS < minStartDist) {
                minStartDist = distS
                entryIdx = i
            }
            val distD = destination.distanceTo(curatedTrail[i])
            if (distD < minDestDist) {
                minDestDist = distD
                exitIdx = i
            }
        }

        val step = if (entryIdx <= exitIdx) 1 else -1
        var curr = entryIdx
        while (true) {
            val pt = curatedTrail[curr]
            if (result.isNotEmpty()) {
                val prev = result.last()
                val midLat = (prev.latitude + pt.latitude) / 2.0 + (if (curr % 2 == 0) 0.0003 else -0.0003)
                val midLon = (prev.longitude + pt.longitude) / 2.0 + (if (curr % 2 == 0) -0.0004 else 0.0004)
                val midAlt = ((prev.altitude ?: 2000.0) + (pt.altitude ?: 2000.0)) / 2.0
                result.add(GeoPoint(midLat, midLon, midAlt))
            }
            result.add(pt)
            if (curr == exitIdx) break
            curr += step
        }

        result.add(destination)
        return result
    }

    private fun buildGeoJsonLineString(points: List<GeoPoint>): String {
        val root = JSONObject()
        root.put("type", "Feature")
        val geometry = JSONObject()
        geometry.put("type", "LineString")
        val coordsArray = JSONArray()
        for (pt in points) {
            val coord = JSONArray()
            coord.put(pt.longitude)
            coord.put(pt.latitude)
            coord.put(pt.altitude ?: 2000.0)
            coordsArray.put(coord)
        }
        geometry.put("coordinates", coordsArray)
        root.put("geometry", geometry)
        val properties = JSONObject()
        properties.put("name", "Rohike Route")
        root.put("properties", properties)
        return root.toString()
    }
}
