package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.archive.OfflineArchiveManager
import com.example.ui.theme.*

@Composable
fun OfflineDownloadsSheet(
    installedPackages: List<OfflineArchiveManager.RegionalPackage>,
    onImportPmtilesClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("offline_downloads_sheet"),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = AlpineSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Offline PMTiles Archives",
                        style = MaterialTheme.typography.titleMedium,
                        color = AlpineTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Vector Topo Maps • Official PMTiles v3 Format",
                        style = MaterialTheme.typography.labelSmall,
                        color = AlpineTextSecondary
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_sheet_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = AlpineTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Informational Audit Banner
            Surface(
                color = AlpineSurfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = AlpineSkyBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Protomaps does not host unauthenticated per-range extract downloads. You can import any PMTiles v3 archive generated via 'pmtiles extract' or Tilemaker.",
                        color = Color(0xFFCFD8DC),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action: Import custom PMTiles v3 file
            Button(
                onClick = onImportPmtilesClick,
                colors = ButtonDefaults.buttonColors(containerColor = TrailOrange, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("import_pmtiles_button")
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import Custom PMTiles v3 Archive")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Regional Packages & Basemaps:",
                color = AlpineTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(installedPackages) { pkg ->
                    Surface(
                        color = AlpineSurfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("package_card_${pkg.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pkg.regionName,
                                    color = AlpineTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                if (pkg.isBundledOrInstalled) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Installed",
                                            tint = AlpineSuccessGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Active (v3)", color = AlpineSuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Text("Extract Needed", color = AlpineTextSecondary, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Coverage: ${pkg.geographicBounds} • ~${pkg.approximateSizeMb} MB",
                                color = AlpineTextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Attribution: ${pkg.attribution}",
                                color = Color(0xFF90A4AE),
                                fontSize = 10.sp
                            )
                            Text(
                                text = "Licensing: ${pkg.licensing}",
                                color = Color(0xFF78909C),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pkg.downloadNote,
                                color = AlpineAccentOrange,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
