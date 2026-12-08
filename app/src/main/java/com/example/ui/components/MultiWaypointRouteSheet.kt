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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.data.model.GeoPoint
import com.example.data.model.HikingRoute
import com.example.data.model.TransportProfile
import com.example.ui.theme.AlpineAmber
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineCardBgLight
import com.example.ui.theme.AlpineCyanWater
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineTextMuted
import com.example.ui.theme.AlpineTextPrimary
import com.example.ui.theme.AlpineTextSecondary

@Composable
fun MultiWaypointRouteSheet(
    route: HikingRoute?,
    waypoints: List<GeoPoint>,
    activeProfile: TransportProfile,
    onProfileSelected: (TransportProfile) -> Unit,
    onAddWaypoint: () -> Unit,
    onRemoveWaypoint: (Int) -> Unit,
    onMoveWaypointUp: (Int) -> Unit,
    onMoveWaypointDown: (Int) -> Unit,
    onStartNavigationAndRecording: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_waypoint_route_sheet"),
        color = AlpineCardBg.copy(alpha = 0.98f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Drag handle pill
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(AlpineTextMuted.copy(alpha = 0.5f))
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Header with Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Route Planner & Waypoints",
                        color = AlpineTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "${waypoints.size} waypoints • ${activeProfile.engineName}",
                        color = AlpineTextSecondary,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = AlpineTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4 Distinct Profile Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TransportProfile.values().forEach { profile ->
                    val isSelected = profile == activeProfile
                    FilterChip(
                        selected = isSelected,
                        onClick = { onProfileSelected(profile) },
                        label = {
                            Text(
                                text = profile.displayName,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = when (profile) {
                                    TransportProfile.HIKING_ALPINE -> Icons.AutoMirrored.Filled.DirectionsWalk
                                    TransportProfile.CYCLING -> Icons.AutoMirrored.Filled.DirectionsBike
                                    TransportProfile.MOTORCYCLING -> Icons.Default.TwoWheeler
                                    TransportProfile.CAR_DRIVING -> Icons.Default.DirectionsCar
                                },
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlpineOrangePrimary,
                            selectedLabelColor = Color.White,
                            containerColor = AlpineCardBgLight,
                            labelColor = AlpineTextSecondary
                        ),
                        modifier = Modifier.testTag("profile_chip_${profile.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Waypoints List with Add / Remove / Reorder
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AlpineCardBgLight)
                    .padding(8.dp)
            ) {
                waypoints.forEachIndexed { index, wp ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (index) {
                                            0 -> AlpineCyanWater
                                            waypoints.lastIndex -> AlpineOrangePrimary
                                            else -> AlpineAmber
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (index == 0) "A" else if (index == waypoints.lastIndex) "B" else "$index",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (index == 0) "Start: ${wp.toFormattedString()}"
                                else if (index == waypoints.lastIndex) "Destination: ${wp.toFormattedString()}"
                                else "Via $index: ${wp.toFormattedString()}",
                                color = AlpineTextPrimary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (index > 0) {
                                IconButton(onClick = { onMoveWaypointUp(index) }, modifier = Modifier.size(24.dp)) {
                                    Icon(imageVector = Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", tint = AlpineTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (index < waypoints.lastIndex) {
                                IconButton(onClick = { onMoveWaypointDown(index) }, modifier = Modifier.size(24.dp)) {
                                    Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Move Down", tint = AlpineTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (waypoints.size > 2) {
                                IconButton(onClick = { onRemoveWaypoint(index) }, modifier = Modifier.size(24.dp)) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = AlpineTextMuted, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }

                // Add Waypoint Action
                OutlinedButton(
                    onClick = onAddWaypoint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Add Via Waypoint", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Calculated Route Summary (if computed)
            if (route != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(AlpineCardBgLight)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RouteStatItem(icon = Icons.AutoMirrored.Filled.DirectionsWalk, tint = AlpineOrangePrimary, label = "DISTANCE", value = route.getFormattedDistance())
                    RouteStatItem(icon = Icons.Default.ArrowUpward, tint = AlpineAmber, label = "ASCENT", value = route.getFormattedAscent())
                    RouteStatItem(icon = Icons.Default.ArrowDownward, tint = AlpineCyanWater, label = "DESCENT", value = route.getFormattedDescent())
                    RouteStatItem(icon = Icons.Default.Schedule, tint = Color.White, label = "DURATION", value = route.getFormattedDuration())
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Elevation Profile Graph
                ElevationProfileCanvas(
                    points = route.elevationProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(75.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AlpineCardBgLight)
                )

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Start Navigation & Automatic Recording Action
            Button(
                onClick = onStartNavigationAndRecording,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_navigation_record_button"),
                colors = ButtonDefaults.buttonColors(containerColor = AlpineOrangePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Navigation, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "START NAVIGATION (RECORDING ON)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun RouteStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(11.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text(text = label, color = AlpineTextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Text(text = value, color = AlpineTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}
