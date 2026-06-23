# CarApp — Android Automotive Dashboard

A production-grade car dashboard application built for **Android Automotive OS (AAOS)**. Runs natively on a car's built-in screen — displaying real-time vehicle signals, media controls, battery status, and climate data in a driver-safe, animated HMI.

---

## Screenshots

> _Running on Android Automotive Ultrawide Emulator_

| Instrument Cluster | Center Hub | Status Panel |
|---|---|---|
| Speedometer · RPM · Gear | Media · NATS Feed · Quick Actions | Battery · Climate · Vehicle Info |

---

## Features

- **Live Speedometer** — 270° animated arc gauge with speed-zone color transitions (Cyan → Amber → Red)
- **RPM Gauge** — 40-segment bar with danger-zone highlight
- **NATS Pub/Sub Feed** — Real-time vehicle signal topic stream with message rate counter
- **Media Player** — Track info, circular album art progress ring, play/pause/skip controls
- **Battery Card** — 20-segment level bar, range estimate, charging state
- **Climate Card** — Cabin and outside temperature, fan speed
- **Top Status Bar** — Time, date, UX mode (PARKED / DRIVING), NATS connection dot, battery %
- **Driver Safety Compliance** — UX mode switches automatically based on live speed signal
- **VHAL + Simulation** — Reads real vehicle signals on hardware; falls back to coroutine simulation on emulator

---

## Tech Stack

| Layer | Technology |
|---|---|
| Platform | Android Automotive OS (AAOS) |
| Language | Kotlin |
| UI | Jetpack Compose + Canvas API |
| Architecture | MVVM · StateFlow · Unidirectional Data Flow |
| Vehicle Data | VHAL via `CarPropertyManager` (`android.car`) |
| Messaging | NATS pub/sub (event-driven vehicle telemetry) |
| Async | Kotlin Coroutines · Flow · `callbackFlow` |
| Lifecycle | `collectAsStateWithLifecycle` · `ViewModelProvider.Factory` |

---

## Architecture

```
┌──────────────────────────────────────────────┐
│               VEHICLE HARDWARE               │
│   ECU → CAN Bus → VHAL → CarPropertyManager  │
└─────────────────────┬────────────────────────┘
                      │ android.car API
                      ▼
┌──────────────────────────────────────────────┐
│                 DATA LAYER                   │
│                                              │
│  CarServiceLocator                           │
│    └─ Car.createCar() → CarPropertyManager?  │
│                                              │
│  VehicleSignalRepository                     │
│    ├─ REAL:  callbackFlow (VHAL)             │
│    └─ SIM:   flow { } (emulator fallback)    │
└─────────────────────┬────────────────────────┘
                      │ Flow<VehicleState>
                      ▼
┌──────────────────────────────────────────────┐
│               VIEWMODEL LAYER                │
│                                              │
│  DashboardViewModel                          │
│    ├─ collectVehicleState()                  │
│    ├─ collectBattery()                       │
│    ├─ collectTemperatures()                  │
│    ├─ simulateMedia()                        │
│    └─ simulateNats()                         │
│              │                               │
│              ▼  StateFlow<DashboardUiState>  │
└─────────────────────┬────────────────────────┘
                      │
                      ▼
┌──────────────────────────────────────────────┐
│                  UI LAYER                    │
│  ┌────────────┬──────────────┬────────────┐  │
│  │ LEFT 30%   │  CENTER 42%  │  RIGHT 28% │  │
│  │ Speedometer│  Media       │  Battery   │  │
│  │ RPM Gauge  │  Quick Acts  │  Climate   │  │
│  │ Gear/Trip  │  NATS Feed   │  Info      │  │
│  └────────────┴──────────────┴────────────┘  │
│              Top Status Bar                  │
└──────────────────────────────────────────────┘
```

---

## VHAL Properties

| Signal | `VehiclePropertyIds` | Unit |
|---|---|---|
| Speed | `PERF_VEHICLE_SPEED` | m/s → km/h |
| RPM | `ENGINE_RPM` | RPM |
| Gear | `GEAR_SELECTION` | Int enum → P/R/N/1–6 |
| Odometer | `PERF_ODOMETER` | km |
| EV Battery | `EV_BATTERY_LEVEL` | % (0–100) |
| Outside Temp | `ENV_OUTSIDE_TEMPERATURE` | °C |
| Cabin Temp | `HVAC_TEMPERATURE_CURRENT` | °C |

---

## NATS Subject Hierarchy

```
vehicle.<vin>.signals.speed
vehicle.<vin>.signals.rpm
vehicle.<vin>.signals.gear
vehicle.<vin>.signals.fuel
vehicle.<vin>.climate.temp
vehicle.<vin>.alerts.warning
vehicle.<vin>.alerts.critical
```

---

## Project Structure

```
com.jgd.carapp/
│
├── MainActivity.kt                      # Entry point — wires VHAL → repo → ViewModel
│
├── data/
│   ├── CarServiceLocator.kt             # Connects to android.car platform API
│   └── VehicleSignalRepository.kt       # VHAL flows + simulation fallback per signal
│
└── ui/
    ├── theme/
    │   ├── Color.kt                     # Automotive dark palette
    │   ├── Type.kt                      # Car-safe large typography
    │   └── Theme.kt                     # Material3 dark theme + glassmorphism modifiers
    │
    ├── components/
    │   ├── SpeedometerGauge.kt          # Canvas arc gauge — 270° sweep, animated glow
    │   ├── RpmGauge.kt                  # 40-segment horizontal bar gauge
    │   ├── TopStatusBar.kt              # Time, UX mode chip, NATS dot, battery
    │   ├── MediaWidget.kt               # Album ring, track info, playback controls
    │   ├── VehicleStatusPanel.kt        # Battery + climate cards
    │   └── NatsStatusWidget.kt          # Live NATS topic feed
    │
    └── dashboard/
        ├── DashboardUiState.kt          # Single immutable state data class
        ├── DashboardViewModel.kt        # Collects repo flows, drives all state
        ├── DashboardViewModelFactory.kt # Injects VehicleSignalRepository
        └── DashboardScreen.kt           # 3-zone layout root
```

---

## Setup & Running

### Prerequisites

- Android Studio Hedgehog or later
- Android Automotive OS system image (Automotive Ultrawide)
- JDK 11

### 1. Clone

```bash
git clone https://github.com/<your-username>/CarApp.git
cd CarApp
```

### 2. Create an Automotive AVD

1. Open **Device Manager** in Android Studio
2. Create Virtual Device → **Automotive** → **Automotive Ultrawide (1024 × 600)**
3. Select system image: **Android 14 (API 34) Automotive with Play Store**
4. Edit AVD settings:
   - RAM: **6144 MB**
   - VM Heap: **512 MB**
   - Graphics: **Software - GLES 2.0**
   - Boot: **Cold Boot**

### 3. Wait for Full Boot Before Running

```bash
adb wait-for-device shell "until [ \"\$(getprop sys.boot_completed)\" = '1' ]; do sleep 2; done && echo BOOTED"
```

Only click **Run** in Android Studio after `BOOTED` appears.

### 4. Build & Run

```bash
./gradlew :automotive:installDebug
```

Or press **Run** in Android Studio with the Automotive AVD selected.

---

## Key Design Decisions

### Hardware Abstraction
`VehicleSignalRepository` checks `CarPropertyManager != null` at construction. On real AAOS hardware it uses `callbackFlow` backed by VHAL callbacks. On an emulator without VHAL it silently falls back to coroutine-based simulators — **zero code changes required** between environments.

### Driver Safety
`uxMode` is derived directly from live speed: `speed > 5 km/h → DRIVING`. This is the foundation for `CarUxRestrictionsManager` enforcement — restricting text input and complex interactions while driving.

### Renderer Compatibility
The glow effect on gauge arcs uses **layered `drawArc` calls** (decreasing alpha, increasing stroke width) instead of `BlurMaskFilter`. This works on SwiftShader (software renderer) used by AAOS emulators, which do not support hardware-layer native paint operations.

### Error Resilience
Every VHAL `registerCallback` is wrapped in `tryRegister()` — if a property is absent on a given hardware variant (e.g. `ENGINE_RPM` on an EV platform), it logs a warning and continues rather than crashing.

---

## Permissions

```xml
<uses-permission android:name="android.car.permission.CAR_SPEED" />
<uses-permission android:name="android.car.permission.CAR_ENGINE_DETAILED" />
<uses-permission android:name="android.car.permission.CAR_ENERGY" />
<uses-permission android:name="android.car.permission.CAR_EXTERIOR_ENVIRONMENT" />
<uses-permission android:name="android.car.permission.CONTROL_CAR_CLIMATE" />
```

These are granted automatically on AAOS system images and OEM-signed builds.

---

## Roadmap

- [ ] Real NATS client integration (`io.nats:jnats`)
- [ ] `CarUxRestrictionsManager` — enforce driving mode UI lockdown
- [ ] OEM theme switching (Brand A / Brand B at runtime)
- [ ] `MediaBrowser` / `MediaController` for real audio session
- [ ] Navigation panel with map placeholder
- [ ] Hilt dependency injection
- [ ] Unit tests for `VehicleSignalRepository` and `DashboardViewModel`

---

## License

```
MIT License — see LICENSE file for details
```

---

## Built With

- [Android Automotive OS](https://developers.google.com/cars/design) — Google's automotive platform
- [Jetpack Compose](https://developer.android.com/jetpack/compose) — Declarative UI toolkit  
- [NATS.io](https://nats.io) — Lightweight pub/sub messaging
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) — Async & reactive streams
