# Rohike (Phase 1) — Alpine Topographic Map, Multi-Waypoint Planner & Track Recorder
## Architecture & Technical Stack Specification

### 1. Technology Stack & Operational Modality

| Component | Selected Technology | Licensing & Cost | Operational Reality |
| :--- | :--- | :--- | :--- |
| **Map Engine** | `org.maplibre.gl:android-sdk:11.8.2` | BSD 2-Clause (100% Free / Open Source) | **Strictly 2D** top-down view (pitch locked to 0.0°, tilt gestures disabled). No 3D options. Hardware-accelerated OpenGL/Vulkan rendering. |
| **Offline Vector Format** | **PMTiles** (`pmtiles://file://...`) | BSD 3-Clause (Free) | Validates standard ASCII magic signature `PMTiles` (`0x50 0x4D 0x54 0x69 0x6C 0x65 0x73`) and v3 format. Single-file regional vector archive with ranged directory read. |
| **Offline Data Source** | Prebuilt OpenStreetMap regional extracts + Local custom archive import | Open Database License (ODbL) | **Honest Limitation**: Free public servers cannot cut arbitrary vector bounding boxes on-demand. Rohike bundles/downloads verified prebuilt regional packages (Făgăraș, Bucegi, Piatra Craiului, Carpathians) and allows users to import any `.pmtiles` archive generated via Planetiler/tilemaker. |
| **Map Style** | Local Protomaps Alpine Topo (`alpine_topo.json`) | BSD 3-Clause | Bundled locally in `assets/styles/`, no network calls when offline. Topographic contours, alpine rock/forest shading, safety-orange trail markings. |
| **Route Planning** | BRouter + OSRM Open Services | GNU GPLv3 & BSD 2-Clause | Multi-waypoint route planning (start, via-points, destination) across 4 profiles: **Alpine Hiking**, **Cycling / Gravel**, **Motorcycling**, and **Car Driving**. Public demo endpoints have fair-use limits (~1 req/s). Offline recalculation displays clear connection advisory while preserving active route and loaded tracks. |
| **GPS Track Recorder** | Android Foreground Service (`location`) | Native Android Jetpack | Persistent notification, balanced 5s / 10m outdoor trekking mode, separate raw GPS logs from filtered analytics, moving vs. paused time accounting. |
| **Local Track Storage** | Room Database (SQLite) + GPX 1.1 | Apache 2.0 | Persists tracks, pause intervals, and elevation profiles. Exports and imports standard `.gpx` files with `<trkseg>` pause segment separation. |
| **Sensors & Telemetry** | Android Sensor & Location API | Native Android API | Detects GNSS satellites, dual-frequency L1+L5 carrier confirmation, barometer pressure (hPa), barometric altitude, digital compass, accelerometer, and gyroscope. **No weather or storm-warning inferences**. |
| **Localization** | Jetpack Compose String State | Native | **English** as the initial default language; **Romanian (Română)** selectable in Settings. |

---

### 2. Implemented Features vs. Phase 2 Boundary

#### Fully Implemented in Phase 1:
- [x] **2D Topographic Map Canvas**: MapLibre Native 2D view with zero-tilt lock, compass orientation, and touch gesture controls.
- [x] **Official PMTiles Validation**: Supports standard ASCII `PMTiles` signature (`50 4D 54 69 6C 65 73`) and v3 headers, verifying version, bounds, and SHA-256 integrity.
- [x] **Regional Offline Maps**: Prebuilt regional packages and direct custom `.pmtiles` file import from device storage.
- [x] **Safe Two-Stage Atomic Replacement**: Streams to staging file, validates integrity before replacing `current_region.pmtiles`, and preserves `previous_region.pmtiles` rollback backup on failure.
- [x] **Multi-Waypoint Route Planner**: Add, remove, and reorder intermediate waypoints.
- [x] **4 Distinct Routing Profiles**: Alpine Hiking (`hiking-alpine`), Cycling (`fastbike`), Motorcycling (`motorcycle`), and Car Driving (OSRM).
- [x] **Navigation & Recording Coupling**: Starting planned A-to-B navigation automatically starts GPS track recording. Freeform recording without a destination is also available.
- [x] **Deep Track Telemetry & Statistics**: Raw GPS points preserved independently; moving time, paused time, moving average speed, valid maximum speed, min/max altitude, ascent, and descent.
- [x] **Background GPS Recording**: Android 14+ compliant Foreground Service (`FOREGROUND_SERVICE_LOCATION`) with persistent system notification and battery advisory.
- [x] **Local Track Library & GPX Manager**: Room database storage with interactive elevation charts, standard GPX 1.1 export with pause segments, and external GPX import.
- [x] **Sensor Diagnostics**: Detects GNSS fix, dual-frequency status, barometer, compass, accelerometer, and gyroscope without unverified weather claims.
- [x] **Bilingual Settings**: English default, Romanian selectable in Settings.
- [x] **Automated Tests**: Comprehensive Robolectric and JVM unit tests for PMTiles validation, atomic replacement, routing, and GPX import/export.

#### Deferred to Phase 2 (Explicitly Excluded from Phase 1):
- [ ] **RoHike Studio**: 3D video generation, camera fly-through paths, and social video export remain Phase 2.
- [ ] **3D Relief Map**: 3D terrain mesh and perspective pitch tilt remain Phase 2.

---

### 3. Automated Test Suite

Unit tests in `app/src/test/java/com/example/OfflineArchiveAndRoutingTest.kt`:
1. `testStandardAsciiPmtilesMagicValidation`: Validates ASCII `PMTiles` (`0x50 0x4D 0x54 0x69 0x6C 0x65 0x73`) magic signature and header extraction.
2. `testPmtilesV3SignatureValidation`: Validates PMTiles v3 signature (`0x4D 0x50`).
3. `testCorruptedMagicBytesPmtilesRejected`: Confirms non-matching signatures are rejected.
4. `testTruncatedPmtilesRejected`: Confirms files under minimum header size fail validation.
5. `testArchiveManagerAtomicDownloadAndSwap`: Confirms atomic download, staging, and backup retention.
6. `testFailedDownloadPreservesWorkingRegion`: Confirms aborted/invalid downloads preserve active regions intact.
7. `testMultiWaypointLocalTrailRouting`: Tests multi-waypoint route calculation with realistic distances and elevations.
8. `testGpxExportWithPauseSegmentsAndImport`: Confirms GPX 1.1 export with separate `<trkseg>` pause intervals and validates GPX parsing.
