# SyncSphere

**An Intelligent Offline-First Mobile Collaboration and Field Inspection Synchronization System**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room](https://img.shields.io/badge/Room-2.6.1-3DDC84?logo=android&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![WorkManager](https://img.shields.io/badge/WorkManager-2.9.1-0F9D58?logo=android&logoColor=white)](https://developer.android.com/topic/libraries/architecture/workmanager)
[![OkHttp](https://img.shields.io/badge/OkHttp-4.12.0-000000)](https://square.github.io/okhttp/)
[![Flask](https://img.shields.io/badge/Python%20Flask-3.0%2B-000000?logo=flask&logoColor=white)](https://flask.palletsprojects.com/)

---

## Problem Statement

Field-based inspection and engineering teams frequently operate in remote locations, industrial basements, tunnels, or disaster zones where cellular and Wi-Fi connectivity is intermittent or unavailable. Traditional server-dependent mobile apps block users with loading spinners or lose unsaved edits when network requests time out. Furthermore, when multiple inspectors edit the same shared record offline and later reconnect, naive last-write-wins overwrites can silently destroy critical field findings.

**SyncSphere** solves this with a true **offline-first architecture**: every create, view, edit, and delete operation executes immediately against an on-device Room (SQLite) database, while connectivity-aware background workers synchronize queued changes with a central Python Flask REST API and enforce version-based conflict detection.

---

## Offline-First System Architecture

![SyncSphere System Architecture](system_architecture_diagram.png)

SyncSphere separates local responsiveness from network reliability across three layers:

| Layer | Technology Stack | Responsibility |
| :--- | :--- | :--- |
| **Android Client UI & State** | Kotlin, Jetpack Compose (Material 3), Navigation Compose, StateFlow | Reactive UI screens, live network status banners, conflict side-by-side diff interface, and real-time sync telemetry. |
| **Local Persistence & Sync Engine** | Android Room (SQLite), KSP, Coroutines & Flow, WorkManager, ConnectivityManager, OkHttp | Single-source-of-truth storage, tombstone deletion tracking, event-driven network sensing, and resilient batch REST sync. |
| **Central Backend Server** | Python Flask REST API, SQLite (`syncsphere_server.db`) | Authoritative record storage, version-based optimistic concurrency checking, tombstone deletion handling, and sync coordination. |

---

## Core Modules

### 1. Offline Data Management
* **Local Single Source of Truth:** `InspectionRepository` mediates all CRUD operations against `SyncSphereDatabase` (Room / SQLite), allowing inspectors to work seamlessly in airplane mode with zero network latency.
* **Lifecycle State Machine (`SyncStatus`):** Every record explicitly tracks its synchronization state (`DRAFT`, `PENDING_SYNC`, `PENDING_DELETE`, `SYNCED`, `FAILED`, `CONFLICT`).
* **Tombstone-Based Deletion:** Deleting a record offline does not immediately purge it from Room. Instead, `InspectionRepository.deleteRecord()` marks the row as `isDeleted = true` and `syncStatus = SyncStatus.PENDING_DELETE`. Active UI queries filter out `isDeleted = 0`, while `SyncWorker` transmits the tombstone to `POST /api/sync`. Only after the Flask server confirms deletion in `deletedIds` does the client permanently remove the row via `deleteRecordById()`—preventing deleted records from reappearing or failing to delete remotely.
* **Reactive UI Streams:** Room DAOs expose Kotlin `Flow` streams so dashboard counters, record lists, and status badges update automatically whenever local data changes.

![Module 1 Workflow](module1_workflow_diagram.png)

---

### 2. Connectivity-Aware Synchronization
* **Event-Driven Network Sensing:** `NetworkConnectivityObserver` wraps Android's `ConnectivityManager.NetworkCallback` inside a Kotlin `callbackFlow` to emit real-time online/offline transitions without battery-draining polling.
* **Constraint-Based Scheduling:** `SyncManager` registers both a periodic 15-minute `PeriodicWorkRequest` (`ExistingPeriodicWorkPolicy.KEEP`) and an immediate `OneTimeWorkRequest` (`ExistingWorkPolicy.REPLACE`) upon network restoration, gated by `NetworkType.CONNECTED`.
* **Batch Sync & Concurrency Protection:** `SyncWorker` (`CoroutineWorker` on `Dispatchers.IO`) fetches all `PENDING_SYNC`, `FAILED`, and `PENDING_DELETE` records, transmits them in a batch JSON payload via `SyncApiService` (`OkHttpClient`) to `POST /api/sync`, and verifies `localVersion` before marking records `SYNCED`—ensuring new local edits made mid-flight are preserved for the next sync cycle.
* **Resilient Retry:** Unreachable servers or transient network drops return `Result.retry()`, preserving all queued edits safely in Room.

![Module 2 Workflow](module2_workflow_diagram.png)

---

### 3. Version-Based Conflict Detection & Resolution
* **Dual-Version Metadata:** Each record tracks `localVersion` and `serverVersion` (the last server revision known to the client).
* **Optimistic Concurrency Detection:** On `POST /api/sync`, the Flask backend compares the incoming `serverVersion` against the stored master `server_version` and checks all editable fields (`title`, `description`, `location`, `category`). If `client_server_version < server_version` and content differs, the server rejects silent overwriting and returns the authoritative server fields inside `conflicts`.
* **Interactive Resolution UI (`ConflictResolutionScreen`):** Conflicted records are flagged as `SyncStatus.CONFLICT` with conflicting server fields cached locally. Inspectors can review local vs. server values side by side and choose:
  * **Keep Local:** Aligns `serverVersion` with the current server version, increments `localVersion`, and re-queues for sync.
  * **Accept Server:** Adopts the server payload locally and marks the record `SYNCED`.
  * **Merge:** Combines both local and server findings into a unified description and queues the merged record for sync.

![Module 3 Workflow](module3_workflow_diagram.png)

---

### 4. Data Management & Synchronization Monitoring
* **Central REST Endpoints (`backend/app.py`):**
  * `GET /api/health` — Backend service and SQLite engine health check.
  * `GET /api/records` — Retrieves centralized inspection records ordered by `updated_at`.
  * `POST /api/sync` — Processes batch inserts, version-checked updates, tombstone deletions, and conflict responses.
* **Persistent Audit Trail (`SyncLogEntity` & `SyncLogDao`):** Records every offline creation, queued edit, tombstone deletion, network failure, conflict detection, and server acknowledgement with timestamps.
* **Live Queue & Diagnostics (`SyncActivityScreen` & `SettingsScreen`):** Displays queue counts (`Pending`, `Synced`, `Conflicts`, `Failed`), filterable sync logs, a manual **Force Sync** trigger, a live `ConnectivityBanner`, and configurable backend URL persistence via `UrlPreferencesManager`.

![Module 4 Workflow](module4_workflow_diagram.png)

---

## Backend Unit Test Suite (6 Test Cases)

The Flask synchronization engine is verified by 6 automated `unittest` cases in [`backend/test_backend.py`](backend/test_backend.py):

| # | Test Case | Verified Behavior |
| :---: | :--- | :--- |
| **1** | `test_1_first_time_record_synchronization` | Inserts a new offline record onto the server with `serverVersion = 1` and zero conflicts. |
| **2** | `test_2_normal_update_from_latest_client` | Confirms an up-to-date client cleanly updates the record and increments `serverVersion` to `2`. |
| **3** | `test_3_two_clients_editing_same_record_concurrently` | Simulates Client A and Client B editing from `serverVersion = 1`; Client B is flagged with a conflict containing Client A's server v2 data. |
| **4** | `test_4_tombstone_deletion_synchronization` | Verifies `isDeleted: true` / `PENDING_DELETE` removes the record from `server_records`, returns its ID in `deletedIds`, and excludes it from `GET /api/records`. |
| **5** | `test_5_outdated_client_prevented_from_overwriting` | Ensures a stale client payload (`serverVersion = 1`) cannot overwrite a newer server record (`serverVersion = 2`). |
| **6** | `test_6_successful_conflict_resolution_and_resync` | Confirms that after adopting `serverVersion = 2` during resolution, re-syncing commits cleanly and advances the server record to `serverVersion = 3`. |

---

## Project Structure

```text
SyncSphere/
├── app/                                  # Android application (Kotlin + Jetpack Compose)
│   └── src/main/java/com/syncsphere/app/
│       ├── MainActivity.kt               # Entry point, SyncManager initialization, theme & nav host
│       ├── data/
│       │   ├── local/                    # Room database, DAOs, entities, converters, URL prefs
│       │   ├── model/                    # Domain models & SyncStatus enum
│       │   └── repository/               # InspectionRepository (CRUD, tombstones, conflict resolution)
│       ├── navigation/                   # Compose Navigation graph & bottom bar
│       ├── network/                      # NetworkConnectivityObserver & OkHttp SyncApiService
│       ├── ui/                           # Compose screens (Home, Records, Add, Detail, Conflict, Sync, Settings)
│       └── worker/                       # SyncManager & WorkManager SyncWorker
├── backend/                              # Python Flask REST API & unit tests
│   ├── app.py                            # Flask server (/api/health, /api/records, /api/sync)
│   ├── test_backend.py                   # 6-case unittest suite for sync, tombstones & conflicts
│   └── requirements.txt                  # Python dependencies (flask, requests)
├── gradle/                               # Gradle wrapper & version catalog (libs.versions.toml)
├── build.gradle.kts                      # Top-level Gradle build configuration
└── settings.gradle.kts                   # Gradle settings
```

---

## Setup & Run Instructions

### 1. Backend Server (Python Flask)

```bash
cd backend

# Create and activate a virtual environment
python -m venv .venv
# Windows:
.venv\Scripts\activate
# macOS/Linux:
# source .venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Run the 6 backend unit tests
python -m unittest -v test_backend.py

# Start the Flask API server (http://0.0.0.0:5000)
python app.py
```

### 2. Android Application

1. Open the `SyncSphere` root directory in **Android Studio** (JDK 11+, Android SDK 34, Min SDK 26).
2. Let Gradle sync dependencies from `gradle/libs.versions.toml`.
3. Run the `app` configuration on an **Android Emulator** or physical device:
   * **Android Emulator:** Uses the preconfigured default backend URL `http://10.0.2.2:5000/api` (maps directly to your host machine's `localhost:5000`).
   * **Physical Android Device:** Ensure your phone and PC are on the same Wi-Fi network, then update the Server Base URL in the app's **Settings** tab to `http://<YOUR_PC_LAN_IP>:5000/api`.
4. Test offline-first behavior by toggling **Offline Mode** in the app banner or enabling Airplane Mode, creating/editing/deleting records, and observing automatic synchronization via **WorkManager** upon reconnecting.
