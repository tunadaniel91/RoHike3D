package com.example.data.gpx

import android.content.Context
import com.example.data.model.GeoPoint
import com.example.data.model.PauseInterval
import com.example.data.model.RawGpsPoint
import com.example.data.model.SavedTrack
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.InputStream
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object GpxManager {
    private val iso8601Format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    /**
     * Exports a SavedTrack to official GPX 1.1 format with separate <trkseg> blocks for pause intervals.
     */
    fun exportToGpx(track: SavedTrack): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8"?>""").append("\n")
        sb.append("""<gpx version="1.1" creator="Rohike 2D Topo Navigator" xmlns="http://www.topografix.com/GPX/1/1" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://www.topografix.com/GPX/1/1 http://www.topografix.com/GPX/1/1/gpx.xsd">""").append("\n")

        sb.append("  <metadata>\n")
        sb.append("    <name>").append(escapeXml(track.title)).append("</name>\n")
        sb.append("    <time>").append(iso8601Format.format(Date(track.startTimestamp))).append("</time>\n")
        sb.append("  </metadata>\n")

        sb.append("  <trk>\n")
        sb.append("    <name>").append(escapeXml(track.title)).append("</name>\n")

        // Split raw points into segments separated by pause intervals
        val segments = splitPointsByPauses(track.rawPoints, track.statistics.pauseIntervals)
        for (seg in segments) {
            if (seg.isEmpty()) continue
            sb.append("    <trkseg>\n")
            for (pt in seg) {
                sb.append(String.format(Locale.US, "      <trkpt lat=\"%.7f\" lon=\"%.7f\">\n", pt.latitude, pt.longitude))
                if (pt.altitudeMeters != null) {
                    sb.append(String.format(Locale.US, "        <ele>%.1f</ele>\n", pt.altitudeMeters))
                }
                sb.append("        <time>").append(iso8601Format.format(Date(pt.timestamp))).append("</time>\n")
                if (pt.speedKmh != null) {
                    val speedMs = pt.speedKmh / 3.6f
                    sb.append(String.format(Locale.US, "        <speed>%.2f</speed>\n", speedMs))
                }
                sb.append("      </trkpt>\n")
            }
            sb.append("    </trkseg>\n")
        }

        sb.append("  </trk>\n")
        sb.append("</gpx>\n")

        return sb.toString()
    }

    /**
     * Saves exported GPX into the app's external files directory.
     */
    fun saveGpxToFile(context: Context, track: SavedTrack): File {
        val gpxDir = File(context.getExternalFilesDir(null), "tracks").apply { mkdirs() }
        val sanitized = track.title.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(gpxDir, "${sanitized}_${track.id.take(8)}.gpx")
        file.writeText(exportToGpx(track))
        return file
    }

    /**
     * Parses an external or uploaded GPX file into a list of GeoPoints.
     */
    fun parseGpx(input: InputStream): List<GeoPoint> {
        val points = mutableListOf<GeoPoint>()
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = true
        val parser = factory.newPullParser()
        parser.setInput(input, "UTF-8")

        var eventType = parser.eventType
        var currentLat: Double? = null
        var currentLon: Double? = null
        var currentEle: Double? = null
        var currentTag = ""

        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name
                    if (currentTag.equals("trkpt", ignoreCase = true) || currentTag.equals("wpt", ignoreCase = true)) {
                        val latStr = parser.getAttributeValue(null, "lat")
                        val lonStr = parser.getAttributeValue(null, "lon")
                        currentLat = latStr?.toDoubleOrNull()
                        currentLon = lonStr?.toDoubleOrNull()
                        currentEle = null
                    }
                }
                XmlPullParser.TEXT -> {
                    if (currentTag.equals("ele", ignoreCase = true)) {
                        currentEle = parser.text.toDoubleOrNull()
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("trkpt", ignoreCase = true) || parser.name.equals("wpt", ignoreCase = true)) {
                        if (currentLat != null && currentLon != null) {
                            points.add(GeoPoint(currentLat, currentLon, currentEle))
                        }
                        currentLat = null
                        currentLon = null
                        currentEle = null
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
        return points
    }

    private fun splitPointsByPauses(
        points: List<RawGpsPoint>,
        pauses: List<PauseInterval>
    ): List<List<RawGpsPoint>> {
        if (pauses.isEmpty()) return listOf(points)

        val segments = mutableListOf<MutableList<RawGpsPoint>>()
        var currentSeg = mutableListOf<RawGpsPoint>()
        segments.add(currentSeg)

        for (pt in points) {
            // Check if pt is after a pause start and before resume
            var isInsidePause = false
            for (p in pauses) {
                val resumeTime = p.resumeTimestamp ?: Long.MAX_VALUE
                if (pt.timestamp in p.pauseTimestamp..resumeTime) {
                    isInsidePause = true
                    break
                }
            }

            if (!isInsidePause) {
                currentSeg.add(pt)
            } else if (currentSeg.isNotEmpty()) {
                currentSeg = mutableListOf()
                segments.add(currentSeg)
            }
        }

        return segments.filter { it.isNotEmpty() }
    }

    private fun escapeXml(text: String): String {
        return text.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
