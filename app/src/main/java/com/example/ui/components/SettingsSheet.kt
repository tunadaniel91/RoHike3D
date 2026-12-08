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
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.data.model.SensorDiagnostics
import com.example.ui.theme.AlpineAmber
import com.example.ui.theme.AlpineCardBg
import com.example.ui.theme.AlpineCardBgLight
import com.example.ui.theme.AlpineCyanWater
import com.example.ui.theme.AlpineOrangePrimary
import com.example.ui.theme.AlpineSuccessGreen
import com.example.ui.theme.AlpineTextMuted
import com.example.ui.theme.AlpineTextPrimary
import com.example.ui.theme.AlpineTextSecondary

@Composable
fun SettingsSheet(
    currentLanguage: String, // "en" or "ro"
    sensorDiagnostics: SensorDiagnostics,
    onLanguageChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_sheet"),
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
                        text = if (currentLanguage == "ro") "Setări Aplicație" else "Application Settings",
                        color = AlpineTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = if (currentLanguage == "ro") "Limbă, senzori și telemetrie fundal" else "Language, hardware sensors & background telemetry",
                        color = AlpineTextSecondary,
                        fontSize = 11.sp
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = AlpineTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Language Selector Section
            Text(
                text = if (currentLanguage == "ro") "LIMBĂ / LANGUAGE" else "LANGUAGE / LIMBĂ",
                color = AlpineTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = currentLanguage == "en",
                    onClick = { onLanguageChange("en") },
                    label = { Text("English (Default)") },
                    leadingIcon = {
                        if (currentLanguage == "en") Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlpineOrangePrimary,
                        selectedLabelColor = Color.White,
                        containerColor = AlpineCardBgLight,
                        labelColor = AlpineTextSecondary
                    ),
                    modifier = Modifier.testTag("language_chip_en")
                )

                FilterChip(
                    selected = currentLanguage == "ro",
                    onClick = { onLanguageChange("ro") },
                    label = { Text("Română") },
                    leadingIcon = {
                        if (currentLanguage == "ro") Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AlpineOrangePrimary,
                        selectedLabelColor = Color.White,
                        containerColor = AlpineCardBgLight,
                        labelColor = AlpineTextSecondary
                    ),
                    modifier = Modifier.testTag("language_chip_ro")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hardware Sensors Diagnostic Panel
            Text(
                text = if (currentLanguage == "ro") "DIAGNOSTIC SENZORI HARDWARE" else "HARDWARE SENSORS STATUS",
                color = AlpineTextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AlpineCardBgLight)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SensorStatusRow(label = "GPS / GNSS Location Provider", isAvailable = sensorDiagnostics.hasGps, extra = "${sensorDiagnostics.satelliteCount} satellites in view")
                SensorStatusRow(label = "Dual-Frequency GNSS (L1+L5)", isAvailable = sensorDiagnostics.hasDualFrequencyGnss, extra = if (sensorDiagnostics.hasDualFrequencyGnss) "Confirmed L5 carrier" else "Standard L1 band")
                SensorStatusRow(label = "Barometer Pressure Sensor", isAvailable = sensorDiagnostics.hasBarometer, extra = if (sensorDiagnostics.hasBarometer) "Active baro altitude" else "Using GPS altitude")
                SensorStatusRow(label = "Magnetometer / Digital Compass", isAvailable = sensorDiagnostics.hasMagnetometer, extra = if (sensorDiagnostics.hasMagnetometer) "Magnetic bearing" else "GPS track bearing")
                SensorStatusRow(label = "Accelerometer & Gyroscope", isAvailable = sensorDiagnostics.hasAccelerometer && sensorDiagnostics.hasGyroscope, extra = "Motion telemetry")
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Background Recording & Battery Advisory
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AlpineCardBgLight)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.BatteryAlert,
                        contentDescription = null,
                        tint = AlpineAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentLanguage == "ro")
                            "Înregistrare în fundal: Funcționează ca Foreground Service Android cu notificare persistentă. Pentru drumeții lungi cu ecranul oprit, asigurați-vă că optimizarea agresivă a bateriei OEM este dezactivată pentru Rohike."
                        else
                            "Background Recording: Runs as an Android Foreground Service with a persistent notification. For multi-hour mountain treks with the screen off, ensure OEM aggressive battery saving is disabled for Rohike.",
                        color = AlpineTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SensorStatusRow(label: String, isAvailable: Boolean, extra: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = label, color = AlpineTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(text = extra, color = AlpineTextMuted, fontSize = 9.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (isAvailable) AlpineSuccessGreen.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isAvailable) "DETECTED" else "NOT PRESENT",
                color = if (isAvailable) AlpineSuccessGreen else AlpineTextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
