# Rohike (Phase 1) — Alpine Hiking Map, Track Recorder & Regional PMTiles

Rohike is a free-only, local-first Android topographic outdoor application. Built with MapLibre Native for Android and PMTiles vector tile archives, Phase 1 delivers a strictly 2D topographic map, prebuilt regional offline map packages and custom archive import, multi-waypoint route planning (hiking, cycling, motorcycling, car), background GPS track recording with persistent system notification and deep statistics, a local track library with GPX import/export, sensor detection, and bilingual English/Romanian support.

---

### User Review & Critical Decisions

> [!IMPORTANT]
> The following architectural corrections and verified decisions govern the Phase 1 implementation:

1. **Offline Map Data Source & Limitations (Honest Free Strategy)**:
   - **Limitation**: Free public services cannot generate custom PMTiles archives on-demand for arbitrary user viewport bounding boxes. Tile extraction at scale requires dedicated compute (e.g. Planetiler/tilemaker) or commercial cloud services. Downloading a global archive (~100+ GB) for a small region is impossible and abusive.
   - **Phase 1 Solution**:
     1. Curated, legally permitted regional PMTiles extracts (e.g., Romania National, Carpathians, Alps, Pyrenees) sourced from Protomaps daily/monthly country builds under ODbL with mandatory OpenStreetMap attribution.
     2. A "Custom Archive Import" feature allowing users to import any valid `.pmtiles` archive generated locally or obtained externally via the Android file picker.
   - **PMTiles Validation**: Strict validation against the official PMTiles specification: checks the standard ASCII magic signature `PMTiles` (`0x50 0x4D 0x54 0x69 0x6C 0x65 0x73` in v2/v1) and `0x4D 0x50` in v3, verifying version byte, header boundary integrity, and checksums.
2. **Multi-Waypoint Route Planning & Navigation Engine**:
   - Start point, destination, and arbitrary intermediate waypoints (add, delete, reorder).
   - Four distinct routing profiles:
     - **Hiking**: BRouter (`hiking-mountain` / `hiking-alpine`) with elevation gains and terrain slopes.
     - **Cycling**: BRouter (`fastbike` / `trekking`).
     - **Motorcycling**: BRouter (`motorcycle`) / OSRM bike profile.
     - **Car Driving**: OSRM road routing engine.
   - **Service Limitations**: Documented fair-use rate limits (~1 req/sec) and zero production SLA on public demo endpoints.
   - **Navigation & Recording Coupling**: Tapping "Start Navigation" on a planned A-to-B route automatically initiates GPS recording. Freeform GPS recording without a destination remains directly available.
   - **Offline Handling**: The app displays an explicit offline banner indicating that recalculation requires internet access, while preserving the active route and allowing track following.
3. **Comprehensive GPS Track Recording & Statistics**:
   - Stores raw GPS points independently from smoothed/filtered analytics.
   - Metrics: total elapsed time, moving time, paused time (with exact pause intervals and timestamps surviving app restarts), distance, average moving speed, valid max speed, speed graph, min/max altitude, start/end altitude, cumulative ascent/descent, and elevation profile.
   - Export: Standard GPX 1.1 format preserving separate `<trkseg>` segments for pause intervals.
4. **Sensor Detection (Without Weather Inferences)**:
   - Detects GPS/GNSS availability, satellite fix metrics, hardware magnetometer/compass, barometer pressure, accelerometer, and gyroscope.
   - No dual-frequency GNSS claims unless confirmed by Android `GnssStatus` / `GnssAntennaInfo`.
   - **No weather or storm-warning inferences**: Raw barometric pressure (hPa) and barometric altitude are displayed as technical instrument readings without unverified meteorological claims.
5. **Background Recording & OS Constraints**:
   - Android Foreground Service using `foregroundServiceType="location"` (Android 14+ / API 34+ compliant) and `POST_NOTIFICATIONS`.
   - Explicit handling for permission denial, process restarts, and device battery optimization advisories (acknowledging OS memory management realities).
6. **Strict 2D Map & Scope Boundaries**:
   - 2D flat top-down map only (pitch locked to 0°). All 3D tilt controls removed.
   - RoHike Studio and 3D video generation remain Phase 2.
   - English default language; Romanian selectable in Settings.

---

### 1. Overview & Core Concept

- **What It Does**: Rohike provides hikers, cyclists, and outdoor travelers with a fast, private, 2D vector topographic map, comprehensive route planning with intermediate waypoints, resilient background track recording with deep telemetry, and local track management with GPX import/export.
- **Target Audience**: Alpine hikers, wilderness navigators, and outdoor enthusiasts needing dependable offline mapping, track logging, and route elevation analysis without paywalls or subscriptions.
- **Key Value**: 100% free, local-first privacy, genuine open-source routing profiles, and fail-safe regional archive management.

---

### 2. User Experience & Visual Design

#### Key User Flows
1. **2D Topographic Map & Orientation**:
   - MapLibre Native 2D canvas with high-contrast alpine topographic contours, trails, summits, and waterways.
   - Floating Instrument Bar displaying live GPS altitude, barometric pressure (hPa), GPS accuracy, and sensor status.
2. **Multi-Waypoint Route Planner**:
   - Add Start, Destination, and multiple intermediate via-points.
   - Drag to reorder, tap to delete waypoints.
   - Switch between **Hiking**, **Cycling**, **Motorcycling**, and **Car Driving**.
   - Displays elevation profile, distance, ascent, descent, and estimated time.
   - Tapping "Start Navigation" transitions into live track navigation and automatically launches GPS recording.
3. **GPS Track Recording (Freeform or Navigated)**:
   - Dedicated recording bar with Start, Pause, Resume, and Stop controls.
   - Foreground notification keeps recording alive with screen off.
   - Real-time statistics: elapsed time, moving time, paused time, distance, moving average speed, elevation curve, and speed curve.
   - Stopping saves track into the local Room database and offers instant GPX export.
4. **Offline Map Archive Manager**:
   - Prebuilt regional catalog (Romania National, Făgăraș Ridge, Bucegi, Alps) with download sizes, zoom ranges, and ODbL attribution.
   - Custom `.pmtiles` file import directly from device storage.
   - Two-stage atomic replacement (`.download` -> header validation -> active swap -> backup retention).
5. **Local Track Library & GPX Manager**:
   - List saved tracks with distance, ascent, and dates.
   - Track detail screen with interactive elevation and speed Canvas graphs.
   - Export track to `.gpx` or import external `.gpx` files to display on map.
6. **Settings & Localization**:
   - Instant language toggle: English (Default) / Română.
   - Unit selection: Metric (m, km, km/h) / Imperial (ft, mi, mph).
   - Sensor diagnostic panel showing connected hardware sensors.

---

### 3. Technical Architecture & Component Mapping

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Jetpack Compose UI Layer                        │
├───────────────────┬───────────────────┬────────────────────────────────┤
│ MapLibre 2D View  │ Instrument Bar    │ Multi-Waypoint Route Sheet     │
│ Track Recorder HUD│ Offline Manager   │ Track Library & Detail Sheet   │
│ Settings Sheet    │ GPX Import/Export │ Attribution & License Dialog   │
└───────────────────┴───────────────────┴────────────────────────────────┘
                                ▲
                                │ UI State & Actions
                                ▼
┌────────────────────────────────────────────────────────────────────────┐
│                     RohikeViewModel (StateFlow)                        │
├────────────────────────────────────────────────────────────────────────┤
│ - mapState (2D target, zoom)        - recordingState (live stats)      │
│ - multiWaypointRoute (waypoints)    - offlineRegions (staged download) │
│ - trackLibrary (saved treks)        - appSettings (EN/RO, units)       │
└───────────────┬───────────────────────────────┬────────────────────────┘
                │                               │
                ▼                               ▼
┌───────────────────────────────┐ ┌──────────────────────────────────────┐
│  Services & Data Sources      │ │ Local Persistence (Room + Files)     │
├───────────────────────────────┤ ├──────────────────────────────────────┤
│ - BRouter API (Hike/Bike/Moto)│ │ - TrackDatabase (Room Entity & DAO)  │
│ - OSRM API (Car Driving)      │ │ - PMTiles Storage (current/backup)   │
│ - TrackRecordingService (FG)  │ │ - GpxFileManager (Import/Export)    │
│ - SensorDetectionManager      │ │ - Shared Preferences (Language/Unit) │
└───────────────────────────────┘ └──────────────────────────────────────┘
```

#### Core Data Entities
- `TrackEntity`: id, title, startTimestamp, endTimestamp, totalElapsedSeconds, movingSeconds, pausedSeconds, pauseIntervalsJson, totalDistanceMeters, totalAscentMeters, totalDescentMeters, minAltitudeMeters, maxAltitudeMeters, startAltitudeMeters, endAltitudeMeters, avgMovingSpeedKmh, maxSpeedKmh, rawPointsJson, filteredPointsJson, gpxUri.
- `RawGpsPoint`: lat, lon, altitude, accuracy, speed, timestamp.
- `PauseInterval`: pauseTimestamp, resumeTimestamp, durationSeconds.
- `RoutingWaypoint`: id, label, coordinates, orderIndex.
- `SensorReport`: hasGps, hasGnssAntenna, satelliteCount, hasBarometer, hasMagnetometer, hasAccelerometer, hasGyroscope.
- `OfflineRegionPackage`: id, name, description, sizeBytes, remoteUrl, bounds, minZoom, maxZoom, isPrebuilt, localFile.

#### Automated Test Suite
- `PmtilesValidatorTest`: Tests PMTiles magic signatures (`PMTiles` `50 4D 54 69 6C 65 73` and v3), version bounds, and header sanity.
- `ArchiveAtomicSwapTest`: Tests staging, atomic replacement, and failed download rollback.
- `MultiWaypointRoutingTest`: Tests waypoint addition, removal, reordering, and profile query generation.
- `TrackStatisticsTest`: Tests moving time vs. paused time calculation, elevation profile, and ascent/descent filtering.
- `GpxImportExportTest`: Tests GPX generation with `<trkseg>` for pause intervals and GPX parsing.
