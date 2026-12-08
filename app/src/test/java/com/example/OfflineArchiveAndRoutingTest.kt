package com.example

import com.example.data.archive.PmtilesValidator
import com.example.data.routing.BRouterRoutingProvider
import com.example.data.routing.CuratedAlpineTracks
import com.example.data.routing.RouteSource
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream

class OfflineArchiveAndRoutingTest {

    @Test
    fun testPmtilesV3OfficialSignatureAndVersionAccepted() {
        // Build synthetic 127-byte PMTiles v3 header
        val headerBytes = PmtilesValidator.createSyntheticV3Header(
            minZoom = 10,
            maxZoom = 16,
            minLon = 24.5,
            minLat = 45.5,
            maxLon = 25.0,
            maxLat = 45.7
        )

        val result = PmtilesValidator.validateHeader(headerBytes)
        assertTrue("PMTiles v3 header should be valid", result is PmtilesValidator.ValidationResult.Valid)

        val validHeader = (result as PmtilesValidator.ValidationResult.Valid).header
        assertEquals(3, validHeader.version)
        assertEquals(10, validHeader.minZoom)
        assertEquals(16, validHeader.maxZoom)
        assertEquals(24.5, validHeader.minLon, 0.001)
        assertEquals(45.5, validHeader.minLat, 0.001)
    }

    @Test
    fun testLegacyV2MagicBytesExplicitlyRejected() {
        // Construct header starting with legacy v2 bytes 0x4D 0x50 (MP)
        val legacyBytes = ByteArray(127)
        legacyBytes[0] = 0x4D.toByte() // 'M'
        legacyBytes[1] = 0x50.toByte() // 'P'
        legacyBytes[2] = 0x02.toByte() // Version 2

        val result = PmtilesValidator.validateHeader(legacyBytes)
        assertTrue("Legacy v2 signature must be rejected", result is PmtilesValidator.ValidationResult.Invalid)

        val invalid = result as PmtilesValidator.ValidationResult.Invalid
        assertEquals("ERR_PMTILES_V2_UNSUPPORTED", invalid.errorCode)
        assertTrue(invalid.message.contains("requires official PMTiles v3"))
    }

    @Test
    fun testInvalidSignatureRejected() {
        val corruptedBytes = ByteArray(127)
        corruptedBytes[0] = 0x00
        corruptedBytes[1] = 0x01
        corruptedBytes[2] = 0x02

        val result = PmtilesValidator.validateHeader(corruptedBytes)
        assertTrue(result is PmtilesValidator.ValidationResult.Invalid)
        val invalid = result as PmtilesValidator.ValidationResult.Invalid
        assertEquals("ERR_INVALID_SIGNATURE", invalid.errorCode)
    }

    @Test
    fun testPmtilesWrongVersionRejected() {
        // Starts with "PMTiles" but version is 4 instead of 3
        val headerBytes = PmtilesValidator.createSyntheticV3Header()
        headerBytes[7] = 0x04.toByte()

        val result = PmtilesValidator.validateHeader(headerBytes)
        assertTrue(result is PmtilesValidator.ValidationResult.Invalid)
        val invalid = result as PmtilesValidator.ValidationResult.Invalid
        assertEquals("ERR_UNSUPPORTED_VERSION", invalid.errorCode)
    }

    @Test
    fun testRoutingProviderDeclaresOnlineOnly() {
        val provider = BRouterRoutingProvider()
        assertFalse(
            "Online routing engine must not claim local offline capability without on-device graph data",
            provider.isOfflineCapable
        )
    }

    @Test
    fun testCuratedTracksAreDesignatedAsOfflineGpxTracks() {
        val tracks = CuratedAlpineTracks.preloadedTracks
        assertTrue("Must have preloaded alpine tracks", tracks.isNotEmpty())

        for (track in tracks) {
            assertEquals(
                "Curated tracks must be designated as OFFLINE_GPX_TRACK",
                RouteSource.OFFLINE_GPX_TRACK,
                track.source
            )
            assertTrue("Track must be followable offline", track.isOfflineFollowable)
            assertFalse("Track must not claim to be dynamically calculated", track.isDynamicallyCalculated)
        }
    }

    @Test
    fun testGpxParserProducesOfflineGpxTrack() {
        val sampleGpx = """
            <?xml version="1.0" encoding="UTF-8"?>
            <gpx version="1.1" creator="RohikeTest">
              <trk>
                <name>Test Ridge Path</name>
                <trkseg>
                  <trkpt lat="45.6041" lon="24.6175"><ele>2034.0</ele></trkpt>
                  <trkpt lat="45.6022" lon="24.6289"><ele>2315.0</ele></trkpt>
                  <trkpt lat="45.6000" lon="24.7367"><ele>2544.0</ele></trkpt>
                </trkseg>
              </trk>
            </gpx>
        """.trimIndent()

        val stream = ByteArrayInputStream(sampleGpx.toByteArray(Charsets.UTF_8))
        val route = CuratedAlpineTracks.parseGpx(stream, "Test Ridge Path")

        assertEquals("Test Ridge Path", route.name)
        assertEquals(3, route.waypoints.size)
        assertEquals(RouteSource.OFFLINE_GPX_TRACK, route.source)
        assertTrue(route.elevationGainMeters > 0)
        assertTrue(route.distanceKm > 0)
    }
}
