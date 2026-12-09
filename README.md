# 🏔️ RoHike3D

### Explore. Navigate. Record. Relive.

**RoHike3D** is an open-source outdoor navigation and activity tracking application for Android, designed to bring hiking, trekking, mountain biking, cycling, and outdoor exploration together in one platform.

The vision behind RoHike3D is to combine the best aspects of traditional topographic mapping applications and 3D activity visualization tools into a single, modern, privacy-conscious experience.

Built around OpenStreetMap data, MapLibre Native, and the PMTiles format, RoHike3D aims to provide detailed topographic maps, offline navigation, GPS activity recording, route discovery, and immersive 3D journey visualization — without depending on proprietary mapping SDKs.

---

## 🌍 Project Vision

RoHike3D aims to become a comprehensive outdoor companion, allowing users to discover new trails, navigate through remote mountain regions, record their adventures, and relive their journeys in an immersive 3D environment.

The project follows three main principles:

- **Offline-first:** Essential maps and navigation resources should remain accessible even without an internet connection.
- **Open-source and privacy-conscious:** Prioritize free and open technologies, minimize external dependencies, and keep user data under the user's control.
- **Detailed outdoor mapping:** Provide meaningful topographic information, trails, elevation data, and outdoor points of interest.

## ✨ Key Features

### 🗺️ Advanced Topographic Maps
- Interactive maps powered by MapLibre Native.
- OpenStreetMap-based geographic data.
- Alpine Topo-inspired visual styling.
- Hiking trails, mountain paths, roads, and outdoor points of interest.
- Elevation and terrain information.
- Multiple map layers with independent visibility controls.

### 📴 Offline Maps
- Downloadable offline map regions.
- PMTiles-based vector map archives.
- Local map rendering without requiring a continuous internet connection.
- Archive validation and integrity checks.
- Safe offline archive replacement with backup and recovery mechanisms.

### 🥾 Outdoor Navigation and Route Discovery
- Hiking and trekking route discovery.
- Multi-waypoint route planning.
- Integration with BRouter routing.
- Photon-based geographic search and POI discovery.
- Local fallback route providers.
- Support for exploring mountain trails and remote outdoor locations.

### 📍 GPS Activity Tracking
- Live GPS location tracking.
- Hiking and outdoor activity recording.
- Distance and speed monitoring.
- Elevation and altitude information.
- Activity duration and movement statistics.
- Background tracking support.
- Recorded activity management.

### 🚴 Multiple Outdoor Activities

RoHike3D is designed around six main map-layer categories:

| Activity | Map layers |
|---|---|
| Hiking | Hiking routes and path candidates |
| Bicycle | Bicycle routes and path candidates |
| MTB | Mountain biking routes |
| Ski | Ski routes and piste candidates |
| Via Ferrata | Via ferrata routes and candidates |
| Country Roads | Tracks and forest roads |

### 🎬 3D Journey Visualization — Project Vision

One of the defining goals of RoHike3D is to transform recorded outdoor activities into immersive 3D visual experiences.

The planned experience includes:
- 3D terrain and route visualization.
- Animated journeys following the recorded GPS track.
- Elevation-aware route rendering.
- Integration of photographs captured during an adventure.
- Cinematic video generation to relive completed journeys.

---

## 🏗️ Technology Stack

RoHike3D is built using modern Android technologies and open-source geographic tools.

| Component | Technology |
|---|---|
| Platform | Android |
| Programming Language | Kotlin |
| UI Framework | Jetpack Compose |
| Map Engine | MapLibre Native for Android |
| Geographic Data | OpenStreetMap |
| Offline Map Format | PMTiles |
| Map Styling | MapLibre-compatible vector styles |
| Routing Engine | BRouter |
| Geocoding and Search | Photon |
| Local Database | Room / SQLite |
| Activity Tracking | Android Location Services |
| Build System | Gradle with Kotlin DSL |

### Open-Source Mapping Philosophy

RoHike3D deliberately avoids proprietary mapping dependencies.

The project is designed around:

- MapLibre instead of Google Maps SDK or Mapbox SDK.
- OpenStreetMap instead of proprietary geographic datasets.
- PMTiles instead of MBTiles for offline vector map archives.
- BRouter instead of proprietary directions services.
- Locally bundled map styles to reduce external dependencies.

---

## 🏔️ Initial Development Region

The initial development and testing focus is the **Făgăraș Mountains, Romania**, one of the most spectacular mountain regions in the Carpathians.

The initial geographic focus includes:

- Moldoveanu Peak — 2,544 m
- Negoiu Peak — 2,535 m
- Viștea Mare Peak — 2,527 m
- Bâlea Lake
- Capra Lake

This region provides a challenging environment for developing and validating topographic mapping, hiking navigation, elevation handling, and offline capabilities.

---

## 🔐 Privacy and Data Philosophy

Privacy is an important part of the RoHike3D design.

The project aims to:
- Prioritize local storage of recorded activities.
- Support offline functionality.
- Minimize unnecessary external API dependencies.
- Avoid proprietary mapping SDKs.
- Give users control over their recorded GPS tracks and personal outdoor data.

---

## 🚧 Development Status

RoHike3D is an actively evolving project.

The current development focuses on establishing the core Android architecture, map rendering, offline archive management, route discovery, GPS tracking, and outdoor activity interfaces.

Some features are still under development and the complete 3D journey visualization experience remains part of the project roadmap.

---

## 🛣️ Roadmap

- [x] Initial Android application architecture
- [x] MapLibre Native integration
- [x] Alpine Topo map styling foundation
- [x] PMTiles offline archive management foundation
- [x] BRouter routing provider foundation
- [x] Photon search provider foundation
- [x] GPS tracking and activity recording foundations
- [ ] Complete offline map download and navigation workflow
- [ ] Expanded global hiking and outdoor route coverage
- [ ] Advanced elevation profiles and terrain analysis
- [ ] Complete multi-activity navigation experience
- [ ] Advanced 3D terrain and route rendering
- [ ] Photo integration and cinematic 3D video generation
- [ ] Additional localization and accessibility improvements

---

## 🤝 Project Philosophy

RoHike3D is built on the belief that outdoor navigation should be accessible, reliable, and independent of expensive proprietary ecosystems.

The goal is not simply to display a map, but to create an open outdoor platform that helps people explore the world, discover new places, navigate confidently, and preserve the memories of their adventures.

**Explore the outdoors. Follow your path. Relive every adventure.**

---

## Screenshots

<img width="1440" height="3168" alt="Screenshot_2026-12-09-14-31-58-28_94e4c62997831ec84a12f5308ff1b034" src="https://github.com/user-attachments/assets/326a431d-60a6-4575-80e6-8f618e86b36c" />
<img width="1440" height="3168" alt="Screenshot_2026-12-09-14-32-04-49_94e4c62997831ec84a12f5308ff1b034" src="https://github.com/user-attachments/assets/e2edb833-41e0-4693-927d-3f9b7b6c3040" />
<img width="1440" height="3168" alt="Screenshot_2026-12-09-14-32-25-11_94e4c62997831ec84a12f5308ff1b034" src="https://github.com/user-attachments/assets/2c032791-2926-4757-8bcb-0ea3bc65fd6f" />
<img width="1440" height="3168" alt="Screenshot_2026-12-09-14-32-30-37_94e4c62997831ec84a12f5308ff1b034" src="https://github.com/user-attachments/assets/69e6f249-39e3-4b8d-8e15-4f7aab591ec7" />
<img width="1440" height="3168" alt="Screenshot_2026-12-09-14-32-43-04_94e4c62997831ec84a12f5308ff1b034" src="https://github.com/user-attachments/assets/50fada36-a044-4b66-87b1-b54a584e36cf" />


*RoHike3D — An open-source outdoor exploration project.*

