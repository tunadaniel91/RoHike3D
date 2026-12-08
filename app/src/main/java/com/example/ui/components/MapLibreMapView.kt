package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.routing.HikingRoute
import com.example.ui.theme.*

/**
 * Alpine Topographic and 3D Terrain Map View.
 *
 * Renders the alpine contour grid, mountain ridge lines, waypoints, and the active hiking route.
 * Adapts between 3D oblique perspective (60° simulated pitch) and 2D Planimetric Topo.
 */
@Composable
fun MapLibreMapView(
    is3DMode: Boolean,
    isOffline: Boolean,
    activeRoute: HikingRoute?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBackground)
            .testTag("map_canvas_container")
    ) {
        Canvas(modifier = Modifier.fillMaxSize().testTag("map_canvas")) {
            val width = size.width
            val height = size.height

            // 1. Draw Topographic Contours (elevation contour isolines)
            val contourColor = if (isOffline) Color(0xFF20252D) else Color(0xFF282F3A)
            val pitchOffset = if (is3DMode) height * 0.15f else 0f

            for (i in 1..8) {
                val yBase = height * (i / 9f) + pitchOffset * (1f - (i / 9f))
                val path = Path().apply {
                    moveTo(0f, yBase)
                    cubicTo(
                        width * 0.25f, yBase - (if (i % 2 == 0) 30f else -25f),
                        width * 0.75f, yBase + (if (i % 2 == 0) 40f else -35f),
                        width, yBase - 10f
                    )
                }
                drawPath(
                    path = path,
                    color = contourColor,
                    style = Stroke(width = if (i % 4 == 0) 2.5f else 1.2f)
                )
            }

            // 2. Draw Mountain Ridges & Peaks
            val peak1 = Offset(width * 0.25f, height * 0.35f + (if (is3DMode) -40f else 0f))
            val peak2 = Offset(width * 0.50f, height * 0.28f + (if (is3DMode) -60f else 0f))
            val peak3 = Offset(width * 0.80f, height * 0.38f + (if (is3DMode) -35f else 0f))

            // Ridge connections
            val ridgePath = Path().apply {
                moveTo(peak1.x, peak1.y)
                lineTo(peak2.x, peak2.y)
                lineTo(peak3.x, peak3.y)
            }
            drawPath(
                path = ridgePath,
                color = Color(0xFF556070),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )

            // Draw Peak Markers
            val peaks = listOf(
                peak1 to "Șaua Caprei (2,315 m)",
                peak2 to "Vârful Moldoveanu (2,544 m)",
                peak3 to "Vârful Viștea Mare (2,527 m)"
            )
            for ((pos, _) in peaks) {
                drawCircle(color = Color(0xFFF8FAFC), radius = 6f, center = pos)
                drawCircle(color = TrailOrange, radius = 3.5f, center = pos)
            }

            // 3. Draw Active Hiking Route if available
            activeRoute?.let { route ->
                if (route.waypoints.isNotEmpty()) {
                    val routePath = Path()
                    val pts = route.waypoints

                    // Map waypoints into screen coordinates
                    val minLat = pts.minOf { it.latitude }
                    val maxLat = pts.maxOf { it.latitude }
                    val minLon = pts.minOf { it.longitude }
                    val maxLon = pts.maxOf { it.longitude }

                    val latSpan = (maxLat - minLat).coerceAtLeast(0.001)
                    val lonSpan = (maxLon - minLon).coerceAtLeast(0.001)

                    val screenPoints = pts.map { wp ->
                        val normX = ((wp.longitude - minLon) / lonSpan).toFloat()
                        val normY = (1.0 - (wp.latitude - minLat) / latSpan).toFloat()

                        val screenX = width * 0.15f + normX * (width * 0.70f)
                        val screenY = height * 0.20f + normY * (height * 0.60f) + (if (is3DMode) -30f else 0f)
                        Offset(screenX, screenY)
                    }

                    // Stroke background glow
                    routePath.moveTo(screenPoints.first().x, screenPoints.first().y)
                    for (i in 1 until screenPoints.size) {
                        routePath.lineTo(screenPoints[i].x, screenPoints[i].y)
                    }

                    drawPath(
                        path = routePath,
                        color = Color(0x66FF6D00),
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = routePath,
                        color = TrailOrange,
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )

                    // Draw waypoint points
                    screenPoints.forEachIndexed { idx, pt ->
                        if (idx == 0) {
                            // Start
                            drawCircle(color = StatusGreen, radius = 9f, center = pt)
                            drawCircle(color = Color.White, radius = 4f, center = pt)
                        } else if (idx == screenPoints.size - 1) {
                            // Summit / End
                            drawCircle(color = StatusRed, radius = 9f, center = pt)
                            drawCircle(color = Color.White, radius = 4f, center = pt)
                        } else {
                            drawCircle(color = Color.White, radius = 4f, center = pt)
                        }
                    }
                }
            }
        }

        // Overlay status badge
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(Color(0xD91C2026), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (is3DMode) "3D TERRAIN (60° PITCH)" else "2D TOPO PLANIMETRIC",
                color = TrailOrange,
                fontSize = 11.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        }
    }
}
