package com.example.data.model

enum class RegionStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    VALIDATING,
    ACTIVE,
    FAILED,
    BACKUP
}

data class OfflineRegion(
    val id: String,
    val name: String,
    val description: String,
    val country: String,
    val minLat: Double,
    val minLon: Double,
    val maxLat: Double,
    val maxLon: Double,
    val centerLat: Double,
    val centerLon: Double,
    val sizeBytes: Long,
    val remoteUrl: String,
    val checksumSha256: String,
    val minZoom: Int,
    val maxZoom: Int,
    val status: RegionStatus = RegionStatus.NOT_DOWNLOADED,
    val downloadProgressPercent: Int = 0,
    val transferSpeedKbps: Double = 0.0,
    val lastUpdatedTimestamp: Long = 0L,
    val isBundled: Boolean = false
) {
    fun getFormattedSize(): String {
        val mb = sizeBytes / (1024.0 * 1024.0)
        return "%.1f MB".format(mb)
    }

    fun contains(point: GeoPoint): Boolean {
        return point.latitude in minLat..maxLat && point.longitude in minLon..maxLon
    }
}
