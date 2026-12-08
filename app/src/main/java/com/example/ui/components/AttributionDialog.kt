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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineCardBgLight
import com.example.ui.theme.AlpineCyanWater
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineSuccessGreen
import com.example.ui.theme.AlpineTextMuted
import com.example.ui.theme.AlpineTextPrimary
import com.example.ui.theme.AlpineTextSecondary

@Composable
fun AttributionDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("attribution_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = AlpineCardBg,
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = AlpineOrangePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Data Sources & Licenses",
                            color = AlpineTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AlpineTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Online vs Offline Capabilities Matrix
                Text(
                    text = "SYSTEM CAPABILITIES BREAKDOWN",
                    color = AlpineTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                CapabilityRow(
                    icon = Icons.Default.WifiOff,
                    title = "100% Offline (No Cellular/WiFi needed)",
                    items = listOf(
                        "MapLibre Native regional PMTiles vector rendering",
                        "High-contrast alpine topo contours & ridge styling",
                        "Offline trail calculation engine (Făgăraș ridge paths)",
                        "Local alpine database (summits, huts, springs, passes)",
                        "Hardware barometer pressure & altitude telemetry"
                    ),
                    color = AlpineSuccessGreen
                )

                Spacer(modifier = Modifier.height(10.dp))

                CapabilityRow(
                    icon = Icons.Default.Language,
                    title = "Online Extended Services (Free)",
                    items = listOf(
                        "BRouter Community Web Routing API (live hiking / MTB profiles)",
                        "Photon global OpenStreetMap geocoding search",
                        "Regional PMTiles vector archive downloads"
                    ),
                    color = AlpineCyanWater
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Legal Attributions
                Text(
                    text = "MANDATORY LEGAL ATTRIBUTION",
                    color = AlpineTextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                AttributionItem(
                    title = "OpenStreetMap",
                    body = "Map data © OpenStreetMap contributors. Available under the Open Database License (ODbL). Standard OSM tile server is strictly excluded from bulk prefetching."
                )

                AttributionItem(
                    title = "MapLibre Native for Android",
                    body = "Open-source OpenGL/Vulkan vector map rendering engine under BSD 2-Clause License."
                )

                AttributionItem(
                    title = "Protomaps & PMTiles",
                    body = "Single-file vector tile archive format and open basemap styles under BSD 3-Clause License."
                )

                AttributionItem(
                    title = "BRouter",
                    body = "Configurable offline-capable bike and hiking routing engine under GNU GPLv3."
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("dismiss_attribution_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AlpineCardBgLight),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "I Understand",
                        color = AlpineTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CapabilityRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    items: List<String>,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AlpineCardBgLight)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = color,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        items.forEach { item ->
            Row(modifier = Modifier.padding(vertical = 1.dp)) {
                Text(text = "• ", color = AlpineTextSecondary, fontSize = 11.sp)
                Text(text = item, color = AlpineTextSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AttributionItem(title: String, body: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = title,
            color = AlpineTextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
        Text(
            text = body,
            color = AlpineTextSecondary,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
    }
}
