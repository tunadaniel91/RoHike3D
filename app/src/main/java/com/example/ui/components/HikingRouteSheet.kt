package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.routing.HikingRoute
import com.example.data.routing.RouteSource
import com.example.ui.theme.*

@Composable
fun HikingRouteSheet(
    activeRoute: HikingRoute?,
    preloadedTracks: List<HikingRoute>,
    isNavigating: Boolean,
    onSelectTrack: (HikingRoute) -> Unit,
    onStartNavigation: () -> Unit,
    onStopNavigation: () -> Unit,
    onImportGpxClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hiking_route_sheet"),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = AlpineSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Drag handle indicator
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0xFF37474F), RoundedCornerShape(2.dp))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Active Route Header
            if (activeRoute != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeRoute.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = AlpineTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeRoute.difficulty,
                            style = MaterialTheme.typography.labelSmall,
                            color = AlpineAccentOrange
                        )
                    }

                    // Source badge clearly showing RouteSource
                    val badgeColor = when (activeRoute.source) {
                        RouteSource.ONLINE_CALCULATED -> AlpineSkyBlue
                        RouteSource.OFFLINE_GPX_TRACK -> AlpineSuccessGreen
                    }
                    Surface(
                        color = badgeColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = activeRoute.sourceDisplayLabel,
                            color = badgeColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("route_source_badge")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Key metrics row (Distance, Ascent, Time)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AlpineSurfaceVariant, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MetricItem(label = "Distance", value = "${String.format("%.1f", activeRoute.distanceKm)} km")
                    MetricItem(label = "Ascent", value = "+${activeRoute.elevationGainMeters.toInt()} m")
                    MetricItem(label = "Duration", value = "${String.format("%.1f", activeRoute.estimatedDurationHours)} h")
                    MetricItem(label = "Waypoints", value = "${activeRoute.waypoints.size} pts")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isNavigating) {
                        Button(
                            onClick = onStopNavigation,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("stop_navigation_button")
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Stop Navigation")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop Following")
                        }
                    } else {
                        Button(
                            onClick = onStartNavigation,
                            colors = ButtonDefaults.buttonColors(containerColor = TrailOrange, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_navigation_button")
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = "Start GPS Follow")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Follow Track (GPS)")
                        }
                    }

                    OutlinedButton(
                        onClick = onImportGpxClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TrailOrange),
                        modifier = Modifier.testTag("import_gpx_button")
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Import GPX")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import GPX")
                    }
                }
            } else {
                Text(
                    text = "No route selected. Select a curated track below or import a GPX file.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Preloaded Curated Tracks Horizontal Selector
            Text(
                text = "Curated Carpathian Alpine Tracks (Offline GPX):",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(preloadedTracks) { track ->
                    val isSelected = activeRoute?.id == track.id
                    Surface(
                        color = if (isSelected) TrailOrange else SlateSurfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clickable { onSelectTrack(track) }
                            .testTag("track_chip_${track.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.DirectionsWalk,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = track.name,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else TextPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = "${String.format("%.1f", track.distanceKm)} km • +${track.elevationGainMeters.toInt()}m",
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color(0xFFFFE0B2) else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = AlpineTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(text = label, color = AlpineTextSecondary, fontSize = 11.sp)
    }
}
