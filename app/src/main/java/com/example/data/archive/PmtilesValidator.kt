package com.example.data.archive

import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Official PMTiles v3 Specification Validator
 *
 * Spec reference: https://github.com/protomaps/PMTiles/blob/main/spec/v3/spec.md
 * - Header length: 127 bytes.
 * - Offset 0..6 (7 bytes): ASCII signature "PMTiles" (0x50, 0x4D, 0x54, 0x69, 0x6C, 0x65, 0x73)
 * - Offset 7 (1 byte): Version byte, value must be 0x03 (PMTiles v3).
 *
 * Note: Legacy v1/v2 formats used 0x4D 0x50 ('M', 'P'). The official v3 specification
 * strictly requires "PMTiles" (0x50 0x4D 0x54 0x69 0x6C 0x65 0x73) followed by 0x03.
 */
object PmtilesValidator {

    const val HEADER_SIZE_BYTES = 127
    val V3_SIGNATURE_BYTES: ByteArray = "PMTiles".toByteArray(Charsets.US_ASCII)
    const val V3_VERSION_BYTE: Byte = 0x03

    // Legacy v2 signature: 0x4D 0x50 ('M', 'P')
    val V2_SIGNATURE_BYTES: ByteArray = byteArrayOf(0x4D.toByte(), 0x50.toByte())

    sealed class ValidationResult {
        data class Valid(val header: PmtilesHeader) : ValidationResult()
        data class Invalid(val errorCode: String, val message: String) : ValidationResult()
    }

    data class PmtilesHeader(
        val version: Int,
        val rootDirOffset: Long,
        val rootDirLength: Long,
        val jsonMetadataOffset: Long,
        val jsonMetadataLength: Long,
        val leafDirectoriesOffset: Long,
        val leafDirectoriesLength: Long,
        val tileDataOffset: Long,
        val tileDataLength: Long,
        val numAddressedTiles: Long,
        val numTileEntries: Long,
        val numTileContents: Long,
        val isClustered: Boolean,
        val internalCompression: CompressionType,
        val tileCompression: CompressionType,
        val tileType: TileType,
        val minZoom: Int,
        val maxZoom: Int,
        val minLon: Double,
        val minLat: Double,
        val maxLon: Double,
        val maxLat: Double,
        val centerZoom: Int,
        val centerLon: Double,
        val centerLat: Double
    )

    enum class CompressionType(val code: Int) {
        UNKNOWN(0), NONE(1), GZIP(2), BROTLI(3), ZSTD(4);

        companion object {
            fun fromCode(code: Int) = entries.find { it.code == code } ?: UNKNOWN
        }
    }

    enum class TileType(val code: Int) {
        UNKNOWN(0), MVT(1), PNG(2), JPEG(3), WEBP(4), AVIF(5);

        companion object {
            fun fromCode(code: Int) = entries.find { it.code == code } ?: UNKNOWN
        }
    }

    fun validateHeader(bytes: ByteArray): ValidationResult {
        if (bytes.size < HEADER_SIZE_BYTES) {
            return ValidationResult.Invalid(
                errorCode = "ERR_HEADER_TOO_SHORT",
                message = "File too small: header requires at least $HEADER_SIZE_BYTES bytes, but got ${bytes.size} bytes."
            )
        }

        // Check for legacy v2 magic bytes (0x4D, 0x50)
        if (bytes[0] == V2_SIGNATURE_BYTES[0] && bytes[1] == V2_SIGNATURE_BYTES[1]) {
            val legacyVersion = bytes[2].toInt()
            return ValidationResult.Invalid(
                errorCode = "ERR_PMTILES_V2_UNSUPPORTED",
                message = "Detected PMTiles v$legacyVersion header with legacy signature [0x4D, 0x50]. Rohike requires official PMTiles v3 (signature 'PMTiles' with version 0x03)."
            )
        }

        // Verify official 7-byte ASCII signature: "PMTiles"
        for (i in V3_SIGNATURE_BYTES.indices) {
            if (bytes[i] != V3_SIGNATURE_BYTES[i]) {
                val hexString = bytes.take(7).joinToString(" ") { String.format("%02X", it) }
                return ValidationResult.Invalid(
                    errorCode = "ERR_INVALID_SIGNATURE",
                    message = "Invalid PMTiles signature bytes [$hexString]. Expected ASCII 'PMTiles' [50 4D 54 69 6C 65 73]."
                )
            }
        }

        // Verify Version byte at offset 7: must be 0x03
        val versionByte = bytes[7]
        if (versionByte != V3_VERSION_BYTE) {
            return ValidationResult.Invalid(
                errorCode = "ERR_UNSUPPORTED_VERSION",
                message = "Invalid PMTiles version: expected 0x03 (version 3), but encountered 0x${String.format("%02X", versionByte)} (version ${versionByte.toInt()})."
            )
        }

        // Parse 127-byte little-endian header
        val buffer = ByteBuffer.wrap(bytes, 0, HEADER_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        buffer.position(8) // Skip 7-byte signature + 1-byte version

        val rootDirOffset = buffer.long
        val rootDirLength = buffer.long
        val jsonMetadataOffset = buffer.long
        val jsonMetadataLength = buffer.long
        val leafDirectoriesOffset = buffer.long
        val leafDirectoriesLength = buffer.long
        val tileDataOffset = buffer.long
        val tileDataLength = buffer.long
        val numAddressedTiles = buffer.long
        val numTileEntries = buffer.long
        val numTileContents = buffer.long

        val isClustered = buffer.get().toInt() == 1
        val internalCompression = CompressionType.fromCode(buffer.get().toInt())
        val tileCompression = CompressionType.fromCode(buffer.get().toInt())
        val tileType = TileType.fromCode(buffer.get().toInt())

        val minZoom = buffer.get().toInt() and 0xFF
        val maxZoom = buffer.get().toInt() and 0xFF

        val minLon = buffer.int.toDouble() / 10_000_000.0
        val minLat = buffer.int.toDouble() / 10_000_000.0
        val maxLon = buffer.int.toDouble() / 10_000_000.0
        val maxLat = buffer.int.toDouble() / 10_000_000.0

        val centerZoom = buffer.get().toInt() and 0xFF
        val centerLon = buffer.int.toDouble() / 10_000_000.0
        val centerLat = buffer.int.toDouble() / 10_000_000.0

        // Sanity checks on header values
        if (minZoom > maxZoom) {
            return ValidationResult.Invalid(
                errorCode = "ERR_INVALID_ZOOM_RANGE",
                message = "minZoom ($minZoom) exceeds maxZoom ($maxZoom)."
            )
        }

        if (minLon < -180.0 || maxLon > 180.0 || minLat < -90.0 || maxLat > 90.0) {
            return ValidationResult.Invalid(
                errorCode = "ERR_INVALID_BOUNDS",
                message = "Geographic bounds out of range: [$minLon, $minLat, $maxLon, $maxLat]."
            )
        }

        val header = PmtilesHeader(
            version = 3,
            rootDirOffset = rootDirOffset,
            rootDirLength = rootDirLength,
            jsonMetadataOffset = jsonMetadataOffset,
            jsonMetadataLength = jsonMetadataLength,
            leafDirectoriesOffset = leafDirectoriesOffset,
            leafDirectoriesLength = leafDirectoriesLength,
            tileDataOffset = tileDataOffset,
            tileDataLength = tileDataLength,
            numAddressedTiles = numAddressedTiles,
            numTileEntries = numTileEntries,
            numTileContents = numTileContents,
            isClustered = isClustered,
            internalCompression = internalCompression,
            tileCompression = tileCompression,
            tileType = tileType,
            minZoom = minZoom,
            maxZoom = maxZoom,
            minLon = minLon,
            minLat = minLat,
            maxLon = maxLon,
            maxLat = maxLat,
            centerZoom = centerZoom,
            centerLon = centerLon,
            centerLat = centerLat
        )

        return ValidationResult.Valid(header)
    }

    fun validateFile(file: File): ValidationResult {
        if (!file.exists() || !file.isFile) {
            return ValidationResult.Invalid("ERR_FILE_NOT_FOUND", "File does not exist: ${file.absolutePath}")
        }
        if (file.length() < HEADER_SIZE_BYTES) {
            return ValidationResult.Invalid(
                "ERR_FILE_TOO_SMALL",
                "File size is ${file.length()} bytes, smaller than the 127-byte header."
            )
        }
        val headerBytes = ByteArray(HEADER_SIZE_BYTES)
        file.inputStream().use { stream ->
            var totalRead = 0
            while (totalRead < HEADER_SIZE_BYTES) {
                val read = stream.read(headerBytes, totalRead, HEADER_SIZE_BYTES - totalRead)
                if (read == -1) break
                totalRead += read
            }
            if (totalRead < HEADER_SIZE_BYTES) {
                return ValidationResult.Invalid("ERR_INCOMPLETE_READ", "Could not read full $HEADER_SIZE_BYTES bytes header.")
            }
        }
        return validateHeader(headerBytes)
    }

    /**
     * Builds a minimal valid PMTiles v3 header for unit testing or built-in mock offline archives.
     */
    fun createSyntheticV3Header(
        minZoom: Int = 10,
        maxZoom: Int = 16,
        minLon: Double = 24.5,
        minLat: Double = 45.5,
        maxLon: Double = 25.0,
        maxLat: Double = 45.7,
        tileType: TileType = TileType.MVT
    ): ByteArray {
        val buffer = ByteBuffer.allocate(HEADER_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put(V3_SIGNATURE_BYTES) // 7 bytes
        buffer.put(V3_VERSION_BYTE)    // 1 byte (version 3)
        buffer.putLong(127L)          // rootDirOffset
        buffer.putLong(512L)          // rootDirLength
        buffer.putLong(639L)          // jsonMetadataOffset
        buffer.putLong(256L)          // jsonMetadataLength
        buffer.putLong(0L)            // leafDirectoriesOffset
        buffer.putLong(0L)            // leafDirectoriesLength
        buffer.putLong(895L)          // tileDataOffset
        buffer.putLong(4096L)         // tileDataLength
        buffer.putLong(10L)           // numAddressedTiles
        buffer.putLong(10L)           // numTileEntries
        buffer.putLong(10L)           // numTileContents
        buffer.put(1.toByte())        // isClustered
        buffer.put(CompressionType.GZIP.code.toByte()) // internalCompression
        buffer.put(CompressionType.GZIP.code.toByte()) // tileCompression
        buffer.put(tileType.code.toByte())             // tileType (MVT)
        buffer.put(minZoom.toByte())
        buffer.put(maxZoom.toByte())
        buffer.putInt((minLon * 10_000_000).toInt())
        buffer.putInt((minLat * 10_000_000).toInt())
        buffer.putInt((maxLon * 10_000_000).toInt())
        buffer.putInt((maxLat * 10_000_000).toInt())
        buffer.put(((minZoom + maxZoom) / 2).toByte()) // centerZoom
        buffer.putInt((((minLon + maxLon) / 2.0) * 10_000_000).toInt())
        buffer.putInt((((minLat + maxLat) / 2.0) * 10_000_000).toInt())
        return buffer.array()
    }
}
