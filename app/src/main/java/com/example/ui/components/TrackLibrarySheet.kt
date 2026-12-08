package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.TrackEntity
import com.example.ui.theme.AlpineAmber
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineCardBgLight
import com.example.ui.theme.AlpineCyanWater
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineRedAlert
import com.example.ui.theme.AlpineTextMuted
import com.example.ui.theme.AlpineTextPrimary
import com.example.ui.theme.AlpineTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrackLibrarySheet(
    tracks: List<TrackEntity>,
    onSelectTrackOnMap: (TrackEntity) -> Unit,
    onDeleteTrack: (String) -> Unit,
    onImportGpx: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTrack by remember { mutableStateOf<TrackEntity?>(null) }
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_library_sheet"),
        color = AlpineCardBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Local Track Library",
                        color = AlpineTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "${tracks.size} saved treks • On-device Room database",
                        color = AlpineTextSecondary,
                        fontSize = 11.sp
                    )
                }

                Row {
                    OutlinedButton(
                        onClick = onImportGpx,
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("import_gpx_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import GPX", fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(onClick = onClose) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = AlpineTextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (tracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Route, contentDescription = null, tint = AlpineTextMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "No recorded treks yet", color = AlpineTextSecondary, fontSize = 13.sp)
                        Text(text = "Tap 'Record Trek' or import a GPX file to begin", color = AlpineTextMuted, fontSize = 11.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(tracks) { track ->
                        val isExpanded = selectedTrack?.id == track.id
                        TrackItemCard(
                            track = track,
                            isExpanded = isExpanded,
                            dateStr = dateFormat.format(Date(track.startTimestamp)),
                            onCardClick = {
                                selectedTrack = if (isExpanded) null else track
                            },
                            onShowOnMap = { onSelectTrackOnMap(track) },
                            onDelete = { onDeleteTrack(track.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackItemCard(
    track: TrackEntity,
    isExpanded: Boolean,
    dateStr: String,
    onCardClick: () -> Unit,
    onShowOnMap: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AlpineCardBgLight)
            .clickable { onCardClick() }
            .padding(14.dp)
            .testTag("track_card_${track.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = track.title, color = AlpineTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(text = dateStr, color = AlpineTextMuted, fontSize = 11.sp)
            }

            Text(
                text = "%.2f km".format(track.distanceMeters / 1000.0),
                color = AlpineOrangePrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Core stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val durMinutes = track.movingSeconds / 60
            Text(text = "Moving: ${durMinutes}m", color = AlpineTextSecondary, fontSize = 11.sp)
            Text(text = "Ascent: +%.0fm".format(track.totalAscentMeters), color = AlpineAmber, fontSize = 11.sp)
            Text(text = "Avg: %.1f km/h".format(track.avgMovingSpeedKmh), color = AlpineCyanWater, fontSize = 11.sp)
            Text(text = "Max: %.1f km/h".format(track.maxSpeedKmh), color = AlpineTextSecondary, fontSize = 11.sp)
        }

        if (isExpanded) {
            Spacer(modifier = Modifier.height(12.dp))

            // Expanded detail telemetry
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(AlpineCardBg)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "ELEVATION BOUNDS", color = AlpineTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Min: %.0fm • Max: %.0fm".format(track.minAltitudeMeters ?: 0.0, track.maxAltitudeMeters ?: 0.0), color = AlpineTextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                Column {
                    Text(text = "PAUSED DURATION", color = AlpineTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${track.pausedSeconds} seconds", color = AlpineTextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = AlpineRedAlert, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onShowOnMap,
                    modifier = Modifier.height(34.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AlpineOrangePrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Map, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Show on 2D Map", fontSize = 11.sp)
                }
            }
        }
    }
}
