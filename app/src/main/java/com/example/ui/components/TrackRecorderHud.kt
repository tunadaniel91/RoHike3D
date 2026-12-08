package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.data.model.RecordingStatus
import com.example.data.model.TrackStatistics
import com.example.ui.theme.AlpineAmber
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineCardBgLight
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineRedAlert
import com.example.ui.theme.AlpineSuccessGreen
import com.example.ui.theme.AlpineTextMuted
import com.example.ui.theme.AlpineTextPrimary
import com.example.ui.theme.AlpineTextSecondary

@Composable
fun TrackRecorderHud(
    recordingStatus: RecordingStatus,
    liveStats: TrackStatistics,
    onStartRecording: () -> Unit,
    onPauseRecording: () -> Unit,
    onResumeRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onOpenTrackLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_recorder_hud"),
        color = AlpineCardBg.copy(alpha = 0.96f),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            when (recordingStatus) {
                RecordingStatus.IDLE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onStartRecording,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("start_free_recording_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AlpineOrangePrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FiberManualRecord, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "RECORD TREK (GPS)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        OutlinedButton(
                            onClick = onOpenTrackLibrary,
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("open_track_library_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Folder, contentDescription = null, tint = AlpineTextPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Tracks", color = AlpineTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                RecordingStatus.RECORDING, RecordingStatus.PAUSED -> {
                    // Active Recording Dashboard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (recordingStatus == RecordingStatus.RECORDING) AlpineRedAlert else AlpineAmber)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (recordingStatus == RecordingStatus.RECORDING) "REC LIVE" else "PAUSED",
                                color = if (recordingStatus == RecordingStatus.RECORDING) AlpineRedAlert else AlpineAmber,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                        }

                        Text(
                            text = liveStats.getFormattedMovingTime(),
                            color = AlpineTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (recordingStatus == RecordingStatus.RECORDING) {
                                IconButton(
                                    onClick = onPauseRecording,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(AlpineCardBgLight)
                                        .testTag("pause_recording_button")
                                ) {
                                    Icon(imageVector = Icons.Default.Pause, contentDescription = "Pause", tint = AlpineAmber, modifier = Modifier.size(20.dp))
                                }
                            } else {
                                IconButton(
                                    onClick = onResumeRecording,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(AlpineCardBgLight)
                                        .testTag("resume_recording_button")
                                ) {
                                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Resume", tint = AlpineSuccessGreen, modifier = Modifier.size(20.dp))
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = onStopRecording,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(AlpineRedAlert)
                                    .testTag("stop_recording_button")
                            ) {
                                Icon(imageVector = Icons.Default.Stop, contentDescription = "Finish & Save", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Telemetry Readout Grid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AlpineCardBgLight)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiveMetric(label = "DIST", value = liveStats.getFormattedDistance())
                        LiveMetric(label = "SPEED", value = liveStats.getFormattedAvgSpeed())
                        LiveMetric(label = "ASCENT", value = liveStats.getFormattedAscent())
                        LiveMetric(label = "PAUSED", value = "${liveStats.pausedSeconds}s")
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = AlpineTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(text = value, color = AlpineTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}
