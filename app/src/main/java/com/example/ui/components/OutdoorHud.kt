package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TelemetryData
import com.example.ui.theme.AlpineAmber
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineCyanWater
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineTextMuted
import com.example.ui.theme.AlpineTextPrimary
import com.example.ui.theme.AlpineTextSecondary

@Composable
fun OutdoorHud(
    telemetry: TelemetryData,
    onOpenSearch: () -> Unit,
    onOpenOfflineManager: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAttribution: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("outdoor_telemetry_hud"),
        color = AlpineCardBg.copy(alpha = 0.94f),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: App Brand & Quick Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AlpineOrangePrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Terrain,
                            contentDescription = "Rohike Logo",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ROHIKE",
                                color = AlpineTextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AlpineOrangePrimary.copy(alpha = 0.25f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "2D TOPO",
                                    color = AlpineOrangePrimary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Alpine Outdoor Topographic Map",
                            color = AlpineTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("open_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Summits & Trails",
                            tint = AlpineTextPrimary
                        )
                    }
                    IconButton(
                        onClick = onOpenOfflineManager,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("open_offline_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDownload,
                            contentDescription = "Offline Regional PMTiles",
                            tint = AlpineOrangePrimary
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings & Language",
                            tint = AlpineTextPrimary
                        )
                    }
                    IconButton(
                        onClick = onOpenAttribution,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("open_attribution_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "OSM Attribution & Licenses",
                            tint = AlpineTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Telemetry Grid: Altitude, Barometer Pressure, GPS Accuracy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Altitude Chip
                TelemetryMetricItem(
                    icon = Icons.Default.Terrain,
                    iconTint = AlpineAmber,
                    label = "ALTITUDE",
                    value = telemetry.getFormattedAltitude(),
                    subtext = if (telemetry.sensors.hasBarometer) "Baro + GPS" else "GPS Sensor"
                )

                // Barometer Pressure Chip (Technical reading without weather forecasting claims)
                TelemetryMetricItem(
                    icon = Icons.Default.Compress,
                    iconTint = AlpineCyanWater,
                    label = "BAROMETER",
                    value = telemetry.getFormattedPressure(),
                    subtext = if (telemetry.sensors.hasBarometer) "Hardware sensor" else "Unavailable"
                )

                // GPS Accuracy / Status
                val gnssSub = if (telemetry.sensors.satelliteCount > 0) {
                    "${telemetry.sensors.satelliteCount} satellites" + if (telemetry.sensors.hasDualFrequencyGnss) " (L1+L5)" else ""
                } else {
                    if (telemetry.isGpsActive) "Live Fix" else "Searching"
                }

                TelemetryMetricItem(
                    icon = Icons.Default.LocationOn,
                    iconTint = AlpineOrangePrimary,
                    label = "GNSS ACCURACY",
                    value = telemetry.getFormattedAccuracy(),
                    subtext = gnssSub
                )
            }
        }
    }
}

@Composable
private fun TelemetryMetricItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    subtext: String
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = AlpineTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = AlpineTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = subtext,
            color = AlpineTextSecondary,
            fontSize = 10.sp
        )
    }
}
