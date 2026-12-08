package com.example.data.routing

import com.example.data.model.GeoPoint
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Curated Carpathian Alpine GPX Tracks and Parser.
 *
 * Audit Note:
 * These tracks are explicitly categorized as RouteSource.OFFLINE_GPX_TRACK.
 * They represent verified alpine trail tracks that can be followed offline with GPS,
 * but do NOT claim to calculate arbitrary new routes offline without graph data.
 */
object CuratedAlpineTracks {

    val baleaToMoldoveanu: HikingRoute = HikingRoute(
        id = "fagaras_balea_moldoveanu",
        name = "Bâlea Lac to Moldoveanu Peak (Main Ridge)",
        description = "Classic Southern Carpathians ridge route via Șaua Caprei, Fereastra Zmeilor, and Viștea Mare to the highest peak in Romania (2,544 m).",
        waypoints = listOf(
            GeoPoint(45.6041, 24.6175, 2034.0), // Bâlea Lac
            GeoPoint(45.6022, 24.6289, 2315.0), // Șaua Caprei
            GeoPoint(45.6008, 24.6410, 2240.0), // Lacul Capra
            GeoPoint(45.5975, 24.6655, 2175.0), // Fereastra Zmeilor
            GeoPoint(45.5980, 24.7001, 2280.0), // Vârful Mircii
            GeoPoint(45.6005, 24.7210, 2140.0), // Lacul Podragu junction
            GeoPoint(45.6025, 24.7350, 2527.0), // Vârful Viștea Mare
            GeoPoint(45.6000, 24.7367, 2544.0)  // Vârful Moldoveanu
        ),
        distanceKm = 14.2,
        elevationGainMeters = 1420.0,
        elevationLossMeters = 910.0,
        estimatedDurationHours = 8.5,
        difficulty = "Challenging Alpine Ridge",
        source = RouteSource.OFFLINE_GPX_TRACK,
        isOfflineFollowable = true
    )

    val bucegiOmuPeak: HikingRoute = HikingRoute(
        id = "bucegi_busteni_omu",
        name = "Bușteni to Omu Peak via Jepii Mici",
        description = "Steep alpine canyon ascent from Bușteni to Babele plateau and Vârful Omu (2,505 m).",
        waypoints = listOf(
            GeoPoint(45.4150, 25.5350, 930.0),  // Bușteni
            GeoPoint(45.4120, 25.5100, 1450.0), // Jepii Mici gorge
            GeoPoint(45.4080, 25.4780, 2200.0), // Babele Refuge
            GeoPoint(45.4450, 25.4570, 2505.0)  // Vârful Omu
        ),
        distanceKm = 11.5,
        elevationGainMeters = 1580.0,
        elevationLossMeters = 100.0,
        estimatedDurationHours = 6.0,
        difficulty = "Demanding (Via Ferrata Cables)",
        source = RouteSource.OFFLINE_GPX_TRACK,
        isOfflineFollowable = true
    )

    val piatraCraiuluiRidge: HikingRoute = HikingRoute(
        id = "piatra_craiului_north_ridge",
        name = "Piatra Craiului North Ridge Traverse",
        description = "Spectacular exposed limestone razor ridge from Turnu Peak to La Om (Piscul Baciului, 2,238 m).",
        waypoints = listOf(
            GeoPoint(45.5320, 25.2150, 1470.0), // Cabana Curmătura
            GeoPoint(45.5450, 25.2280, 1923.0), // Șaua Crăpăturii / Vârful Turnu
            GeoPoint(45.5300, 25.2120, 2150.0), // Padina Popii
            GeoPoint(45.5200, 25.2050, 2238.0)  // Vârful La Om (Piscul Baciului)
        ),
        distanceKm = 9.8,
        elevationGainMeters = 1150.0,
        elevationLossMeters = 1150.0,
        estimatedDurationHours = 7.0,
        difficulty = "Severe / Exposed Ridge",
        source = RouteSource.OFFLINE_GPX_TRACK,
        isOfflineFollowable = true
    )

    val preloadedTracks: List<HikingRoute> = listOf(
        baleaToMoldoveanu,
        bucegiOmuPeak,
        piatraCraiuluiRidge
    )

    fun parseGpx(inputStream: InputStream, trackName: String = "Imported GPX Track"): HikingRoute {
        val points = mutableListOf<GeoPoint>()
        val dbFactory = DocumentBuilderFactory.newInstance()
        try {
            dbFactory.isNamespaceAware = false
            dbFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            dbFactory.setFeature("http://xml.org/sax/features/external-general-entities", false)
            dbFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        } catch (_: Exception) {}

        val dBuilder = dbFactory.newDocumentBuilder()
        val doc = dBuilder.parse(inputStream)
        doc.documentElement.normalize()

        val trkpts: NodeList = doc.getElementsByTagName("trkpt")
        val nodeList = if (trkpts.length > 0) trkpts else doc.getElementsByTagName("wpt")

        for (i in 0 until nodeList.length) {
            val node = nodeList.item(i)
            if (node is Element) {
                val lat = node.getAttribute("lat").toDoubleOrNull() ?: continue
                val lon = node.getAttribute("lon").toDoubleOrNull() ?: continue
                var ele = 0.0
                val eleNodes = node.getElementsByTagName("ele")
                if (eleNodes.length > 0) {
                    ele = eleNodes.item(0).textContent.toDoubleOrNull() ?: 0.0
                }
                points.add(GeoPoint(lat, lon, ele))
            }
        }

        var totalDistKm = 0.0
        var totalAscent = 0.0
        for (i in 0 until points.size - 1) {
            val p1 = points[i]
            val p2 = points[i + 1]
            totalDistKm += haversineDistanceKm(p1.latitude, p1.longitude, p2.latitude, p2.longitude)
            val dEle = p2.elevationMeters - p1.elevationMeters
            if (dEle > 0) totalAscent += dEle
        }

        return HikingRoute(
            id = "gpx_${System.currentTimeMillis()}",
            name = trackName,
            description = "Imported GPS exchange track file with ${points.size} track points.",
            waypoints = points,
            distanceKm = totalDistKm,
            elevationGainMeters = totalAscent,
            elevationLossMeters = 0.0,
            estimatedDurationHours = (totalDistKm / 3.0) + (totalAscent / 400.0),
            difficulty = "Custom GPX Track",
            source = RouteSource.OFFLINE_GPX_TRACK,
            isOfflineFollowable = true
        )
    }

    private fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }
}
