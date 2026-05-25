# Isopulse V1 — Exhaustive CLI-First Android Implementation Plan

This file provides the master architectural blueprint and step-by-step CLI-first build plan to transition from the current monolithic prototype into a production-ready, clean-architecture Android application.

Designed specifically for laptops running **Cursor, VS Code, or Antigravity** using the **Android SDK Command Line Interfaces (CLI)** and direct physical device USB debugging, this plan eliminates IDE overhead and focuses on lightweight compilation with high-fidelity architecture.

---

## 1. Physical Device & CLI Setup (No-Emulator Constraints)

Since physical devices (Samsung, Xiaomi, Realme, Vivo) are used for live testing, configure your CLI toolchain as follows:

1. **ADB Device Check**: Enable **Developer Options** and **USB Debugging** on your phone. Connect via USB and run:
   ```bash
   adb devices
   ```
2. **Wi-Fi Debugging** (Optional, to free the charging port):
   ```bash
   adb tcpip 5555
   adb connect <phone_ip_address>:5555
   ```
3. **Log Scanning**: Read process logs filtered for Isopulse cleanly:
   ```bash
   adb logcat *:S Isopulse:V MainActivity:V RecoveryEngine:D
   ```
4. **Shell APK Installation**: Build and install with single-line Gradle:
   ```bash
   gradle assembleDebug && adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 2. Final Package Structure (MVVM + Clean Architecture)

The app is refactored into a single-module clean layout based on three distinct layers. There are **no external network connections or Wear OS dependencies**. Everything resides inside `com.example.isopulse.*` (using your local namespace):

```
com.example.isopulse/
│
├── core/                         # Global helpers, design parameters, base lifecycle objects
│   ├── theme/                    # Color.kt, Theme.kt, Type.kt
│   └── util/                     # Constants, DateFormatter, InsetsHandler
│
├── domain/                       # Core Business Logic (100% Pure Kotlin, No Android SDK APIs)
│   ├── model/                    # VitalReading, RecoveryResult, GuardianMoment, UserSettings
│   ├── repository/               # VitalsRepository interface, SettingsRepository interface
│   └── engine/                   # Pure business calculation engines
│       ├── RecoveryEngine.kt     # Weighted 5-signal equation
│       ├── BaselineEngine.kt     # Rolling 7-day average/min/max
│       ├── InsightEngine.kt      # State + tone + comeback selector
│       └── PersonalityEngine.kt  # Notification builder, repetition, fatigue rules
│
├── data/                         # Data Access & SDK Orchestration (Depends on Android System APIs)
│   ├── local/                    # SQLite / Room Implementation
│   │   ├── IsopulseDatabase.kt   # Room Database class
│   │   ├── entity/               # Room Entities (VitalReadingEntity, etc.)
│   │   └── dao/                  # DAOs (VitalReadingDao, SettingsDao, etc.)
│   ├── repository/               # Repository implementations
│   │   ├── VitalsRepositoryImpl.kt
│   │   └── SettingsRepositoryImpl.kt
│   ├── health/                   # Native Health Connect interfaces
│   │   └── HealthConnectManager.kt
│   ├── work/                     # Background automation scheduling
│   │   └── VitalSyncWorker.kt    # Periodic WorkManager job
│   └── service/                  # Persistent Operating System channels
│       ├── GuardianForegroundService.kt # Foreground service (persistent status notification)
│       └── BootReceiver.kt       # RECEIVE_BOOT_COMPLETED receiver
│
└── presentation/                 # User Interface layer (Jetpack Compose UI & Lifecycle State)
    ├── main/                     # Host App Shell (MainActivity, Navigation Setup)
    ├── onboarding/               # Onboarding Screens (Welcome, Quiz, HC, Notif, Battery, Launch)
    │   ├── OnboardingViewModel.kt
    │   └── OnboardingUi.kt
    ├── home/                     # Core Dashboard View
    │   ├── HomeViewModel.kt
    │   └── HomeUi.kt
    └── settings/                 # Settings screen, Privacy Management, Cache Purges
        ├── SettingsViewModel.kt
        └── SettingsUi.kt
```

---

## 3. Classifications: Pure Kotlin vs. Android API Dependencies

| Layer | Component | Type | Dependencies |
| :--- | :--- | :--- | :--- |
| **Domain** | `VitalReading`, `RecoveryResult` | Pure Kotlin | None (Standard JDK types) |
| **Domain** | `RecoveryEngine` | Pure Kotlin | None (Pure mathematics) |
| **Domain** | `BaselineEngine` | Pure Kotlin | None |
| **Domain** | `InsightEngine` | Pure Kotlin | None |
| **Domain** | `PersonalityEngine` | Pure Kotlin | None |
| **Domain** | `VitalsRepository` (interface) | Pure Kotlin | None (Clean repository pattern abstraction) |
| **Data** | `HealthConnectManager` | Android API | `HealthConnectClient`, `HeartRateRecord`, `StepsRecord` |
| **Data** | `IsopulseDatabase`, `DAOs` | Android API | `androidx.room`, Room Database, SQLite |
| **Data** | `VitalsRepositoryImpl` | Android API | Coroutines Dispatchers, Room DAOs, HealthConnect |
| **Data** | `VitalSyncWorker` | Android API | `CoroutineWorker`, `WorkManager` scheduler context |
| **Data** | `GuardianForegroundService` | Android API | `Service`, `NotificationCompat`, `Intent` |
| **Data** | `BootReceiver` | Android API | `BroadcastReceiver`, system hardware broadcast actions |
| **Presentation**| `MainActivity` | Android API | `ComponentActivity`, `enableEdgeToEdge()` |
| **Presentation**| ViewModels & Compose Screens | Android API | `androidx.lifecycle.ViewModel`, `Compose UI` runtime |

---

## 4. File-by-File Implementation Order (7 Phases)

Follow this development sequencing. Do not skip phases or write multi-level layers simultaneously:

### ──────────────────────────────────────────
### Phase 1: Pure Domain Modeling & Verification
Establish your type architectures and computational rules with pure, mock-free unit safety. This ensures our core logic has 100% test coverage before complex databases are wired.

*   `[1]` **`domain/model/Vitals.kt`**: Contains `VitalReading`, `SleepQuality`, `RecoveryResult`, `RecoveryState`.
*   `[2]` **`domain/model/UserSettings.kt`**: Preferences state and flags tracking onboarding/disclaimers.
*   `[3]` **`domain/engine/RecoveryEngine.kt`**: Five-signal evaluator. Handles weights, normalizes indexes, and redistributes scores safely when Optional fields like SpO2 are Null.
*   `[4]` **`domain/engine/BaselineEngine.kt`**: Computes rolling 7-day average, min, and max ranges from a list of past datasets.
*   `[5]` **`domain/engine/InsightEngine.kt`**: Maps recovery findings into friendly insights, handling Comebacks.
*   `[6]` **`domain/engine/PersonalityEngine.kt`**: Formulates emoji choices, anti-repetition guards, and alert fatigue dampers.

### ──────────────────────────────────────────
### Phase 2: Local Persistence Layer (Room Setup)
Set up the physical offline storage structure.

*   `[7]` **`data/local/entity/Entities.kt`**: Translates Domain objects into SQLite DB schemas.
*   `[8]` **`data/local/dao/Daos.kt`**: Vital readings log reading, baseline trackingupserts, setting row accessors.
*   `[9]` **`data/local/IsopulseDatabase.kt`**: Wire the database instance, register type converters, and exclude schemas from system cloud backups.

### ──────────────────────────────────────────
### Phase 3: Android API Integration (Health Connect & Systems)
Introduce low-level wearable sync pipes.

*   `[10]` **`data/health/HealthConnectManager.kt`**: Detects package installation on physical device, validates authorizations, and fetches biometric data.
*   `[11]` **`data/work/VitalSyncWorker.kt`**: Triggers a background sync, processes the data, calculates the RecoveryResult, and writes everything to Room.
*   `[12]` **`data/service/GuardianForegroundService.kt`**: Standard background service configured with `FOREGROUND_SERVICE_TYPE_HEALTH` to host the persistent health monitor badge.
*   `[13]` **`data/service/BootReceiver.kt`**: Standard broadcast listener starting the persistent service on boot.

### ──────────────────────────────────────────
### Phase 4: presentation view models
Expose state streams safely.

*   `[14]` **`presentation/home/HomeViewModel.kt`**: Exposes real-time StateFlows, coordinates manual pulls, and manages visible moments.
*   `[15]` **`presentation/settings/SettingsViewModel.kt`**: Updates tone preferences, persistent sync intervals, and schedules DB data deletions.
*   `[16]` **`presentation/onboarding/OnboardingViewModel.kt`**: Coordinates state across permissions setups, disclaimer gates, and battery bypass triggers.

### ──────────────────────────────────────────
### Phase 5: jetpack compose user interface
Construct edge-to-edge layouts matched with Material 3 dynamics.

*   `[17]` **`presentation/onboarding/OnboardingUi.kt`**: High-fidelity onboarding sequence.
*   `[18]` **`presentation/home/HomeUi.kt`**: The dashboard. Displays the Guardian Orb canvas with gradient breathing animations, interactive metrics rows, and custom action cards.
*   `[19]` **`presentation/settings/SettingsUi.kt`**: Full configurations menu. Handles dropdown sync managers, tone triggers, and bottom-sheet confirmation dialogs.
*   `[20]` **`presentation/main/MainActivity.kt`**: Orchestrates permissions requests and locks back gestures using safe lifecycle interceptors.

---

## 5. Exhaustive Technical Specifications per Phase

---

### Phase 1: Pure Domain Engine (`RecoveryEngine.kt`)

Avoid hospital/clinical terms. Model the math precisely as a pure testable function:
- **Maximum Weights**: Sleep Duration/Quality (30%), Resting HR (25%), Ambient HR Average (20%), Daily Steps (15%), SpO2 Wellness (10%).
- **Weight Redistribution Guard**: If SpO2 is missing, redistribute its 10% weight proportionally among the active signals so the overall reading isn't penalized:
  $$\text{Adjusted Weight } W'_i = \frac{W_i}{\sum_{j \in \text{Available}} W_j}$$

```kotlin
package com.example.isopulse.domain.engine

import com.example.isopulse.domain.model.*

class RecoveryEngine {
    fun calculate(vitals: VitalReading, baseline: Map<String, BaselineMetric>?, isBaselineReady: Boolean): RecoveryResult {
        val scores = mutableListOf<Pair<String, Double>>() // Score name to normalized 0.0..1.0 value
        
        // 1. Sleep score (30% weight)
        val sleepScore = calculateSleepScore(vitals)
        sleepScore?.let { scores.add("sleep" to it / 30.0) }
        
        // 2. Resting Heart Rate Score (25% weight)
        val rhrScore = calculateRhrScore(vitals, baseline, isBaselineReady)
        rhrScore?.let { scores.add("resting_hr" to it / 25.0) }
        
        // 3. Average Heart Rate Score (20% weight)
        val hrScore = calculateAverageHrScore(vitals, baseline, isBaselineReady)
        hrScore?.let { scores.add("average_hr" to it / 20.0) }
        
        // 4. Activity/Steps (15% weight)
        val stepsScore = calculateStepsScore(vitals, baseline, isBaselineReady)
        stepsScore?.let { scores.add("steps" to it / 15.0) }
        
        // 5. SpO2 Score (10% weight)
        val spo2Score = calculateSpo2Score(vitals)
        spo2Score?.let { scores.add("spo2" to it / 10.0) }

        // Safety gate: Requires at least 2 metric signals to run safely
        if (scores.size < 2) {
            return RecoveryResult(score = 0, state = RecoveryState.NO_DATA, reasons = listOf("Need more wearable data to calibrate"))
        }

        // Map weights dynamically
        val weights = mapOf(
            "sleep" to 0.30,
            "resting_hr" to 0.25,
            "average_hr" to 0.20,
            "steps" to 0.15,
            "spo2" to 0.10
        ).filterKeys { key -> scores.any { it.first == key } }

        val sumOfWeights = weights.values.sum()
        var weightedSum = 0.0
        scores.forEach { (metric, normalizedScore) ->
            val relativeWeight = weights[metric]!! / sumOfWeights
            weightedSum += normalizedScore * relativeWeight
        }

        val finalScore = (weightedSum * 100).toInt().coerceIn(0, 100)
        
        val state = when (finalScore) {
            in 80..100 -> RecoveryState.STRONG
            in 60..79 -> RecoveryState.STABLE
            in 40..59 -> RecoveryState.SLIGHTLY_LOW
            else -> RecoveryState.NEEDS_REST
        }

        return RecoveryResult(
            score = finalScore,
            state = state,
            sleepComponent = sleepScore,
            restingHrComponent = rhrScore,
            heartRateComponent = hrScore,
            activityComponent = stepsScore,
            spo2Component = spo2Score,
            reasons = generateFeedbackReasons(vitals, state)
        )
    }

    private fun calculateSleepScore(vitals: VitalReading): Int? {
        val duration = vitals.sleepMinutes ?: return null
        val durationPoints = when {
            duration >= 480 -> 20 // 8h+
            duration >= 420 -> 17 // 7h+
            duration >= 360 -> 12 // 6h+
            duration >= 300 -> 7  // 5h+
            else -> 3             // Less than 5h
        }
        val qualityPoints = when (vitals.sleepQuality) {
            SleepQuality.GOOD -> 10
            SleepQuality.FAIR -> 6
            SleepQuality.POOR -> 2
            else -> 5
        }
        return durationPoints + qualityPoints
    }

    private fun calculateRhrScore(vitals: VitalReading, baseline: Map<String, BaselineMetric>?, ready: Boolean): Int? {
        val rhr = vitals.restingHeartRate ?: return null
        if (!ready || baseline == null) {
            // Uncalibrated Fallback (Population Defaults)
            return if (rhr in 50..80) 25 else 15
        }
        val baseMetric = baseline["resting_hr"] ?: return if (rhr in 50..80) 25 else 15
        val avgVal = baseMetric.averageValue
        val diff = rhr - avgVal
        return when {
            diff <= 3.0 -> 25 // HR resting within excellent or lower indexes
            diff <= 6.0 -> 18
            diff <= 10.0 -> 12
            else -> 5
        }
    }

    private fun calculateAverageHrScore(vitals: VitalReading, baseline: Map<String, BaselineMetric>?, ready: Boolean): Int? {
        val hr = vitals.heartRate ?: return null
        if (!ready || baseline == null) {
            return if (hr in 60..100) 20 else 10
        }
        val baseMetric = baseline["heart_rate"] ?: return if (hr in 60..100) 20 else 10
        val diff = hr - baseMetric.averageValue
        return when {
            diff <= 5.0 -> 20
            diff <= 10.0 -> 14
            diff <= 15.0 -> 8
            else -> 3
        }
    }

    private fun calculateStepsScore(vitals: VitalReading, baseline: Map<String, BaselineMetric>?, ready: Boolean): Int? {
        val steps = vitals.steps ?: return null
        val base = baseline?.get("steps")?.averageValue ?: 6000.0
        val ratio = steps.toDouble() / base
        return when {
            ratio in 0.8..1.2 -> 15 // Nicely physical without strain
            ratio < 0.4 -> 8      // Highly sedentary
            ratio > 1.5 -> 5      // Extensive over-exertion
            else -> 11
        }
    }

    private fun calculateSpo2Score(vitals: VitalReading): Int? {
        val spo2 = vitals.spo2 ?: return null
        return when {
            spo2 >= 98.0 -> 10
            spo2 >= 95.0 -> 8
            spo2 >= 92.0 -> 4
            else -> 0
        }
    }

    private fun generateFeedbackReasons(vitals: VitalReading, state: RecoveryState): List<String> {
        val reasons = mutableListOf<String>()
        vitals.sleepMinutes?.let { if (it < 360) reasons.add("Short sleep window has reduced your restoration indexes") }
        vitals.restingHeartRate?.let { if (it > 80) reasons.add("Resting HR is elevated, indicating active system stress") }
        if (state == RecoveryState.STRONG) reasons.add("Deep recovery index. All vital signals are beautifully balanced.")
        return reasons
    }
}
```

---

### Phase 2: Local Persistence Layer (`Room`)

To guarantee data security, exclude the sqlite file from standard cloud backups by configuring standard directory paths:

1. **Entity Definition**: Create clean models mapped with Room Annotations:
   ```kotlin
   @Entity(tableName = "vital_readings")
   data class VitalReadingEntity(
       @PrimaryKey(autoGenerate = true) val id: Long = 0,
       @ColumnInfo(name = "heart_rate") val heartRate: Double?,
       @ColumnInfo(name = "resting_heart_rate") val restingHeartRate: Double?,
       @ColumnInfo(name = "spo2") val spo2: Double?,
       @ColumnInfo(name = "steps") val steps: Long?,
       @ColumnInfo(name = "sleep_minutes") val sleepMinutes: Int?,
       @ColumnInfo(name = "sleep_quality") val sleepQuality: String?,
       @ColumnInfo(name = "timestamp") val timestamp: Long
   )
   ```
2. **Settings Database Exclusivity**: Declare the Room SQLite constructor setting `allowBackup = false` inside `AndroidManifest.xml` (using `<application android:allowBackup="false" android:fullBackupContent="false">`) to ensure full user sovereignty over biometric profiles.

---

### Phase 3: Android API Integration (`HealthConnectManager.kt`)

Health Connect is standard in contemporary Android platforms. Connect using these API bindings:

```kotlin
package com.example.isopulse.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.*
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.isopulse.domain.model.SleepQuality
import com.example.isopulse.domain.model.VitalReading
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthConnectManager @Inject constructor(private val context: Context) {
    
    private val healthConnectClient by lazy {
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else null
    }

    val permissions = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(OxygenSaturationRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class)
    )

    suspend fun hasPermissions(): Boolean {
        val client = healthConnectClient ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return granted.containsAll(permissions)
    }

    suspend fun fetchLatestBiometrics(): VitalReading? {
        val client = healthConnectClient ?: return null
        if (!hasPermissions()) return null

        val now = Instant.now()
        val dayAgo = now.minus(24, ChronoUnit.HOURS)

        // Read Heart Rate Records
        val hrRequest = ReadRecordsRequest(
            recordType = HeartRateRecord::class,
            timeRangeFilter = TimeRangeFilter.between(dayAgo, now)
        )
        val hrRecords = client.readRecords(hrRequest).records
        val avgHr = if (hrRecords.isNotEmpty()) {
            hrRecords.flatMap { it.samples }.map { it.beatsPerMinute }.average()
        } else null

        // Read Steps
        val stepsRequest = ReadRecordsRequest(
            recordType = StepsRecord::class,
            timeRangeFilter = TimeRangeFilter.between(dayAgo, now)
        )
        val totalSteps = client.readRecords(stepsRequest).records.sumOf { it.count }

        // Read Sleep
        val sleepRequest = ReadRecordsRequest(
            recordType = SleepSessionRecord::class,
            timeRangeFilter = TimeRangeFilter.between(now.minus(48, ChronoUnit.HOURS), now)
        )
        val sleepRecords = client.readRecords(sleepRequest).records
        val latestSleep = sleepRecords.sortedByDescending { it.startTime }.firstOrNull()
        val sleepMinutes = latestSleep?.let {
            ChronoUnit.MINUTES.between(it.startTime, it.endTime).toInt()
        }

        return VitalReading(
            heartRate = if (avgHr != null && avgHr > 0) avgHr else null,
            restingHeartRate = null, // Extracted from RestingHeartRateRecords similarly
            spo2 = null,
            steps = if (totalSteps > 0) totalSteps else null,
            sleepMinutes = sleepMinutes,
            sleepQuality = if (sleepMinutes != null && sleepMinutes >= 420) SleepQuality.GOOD else SleepQuality.POOR,
            respiratoryRate = null,
            timestamp = System.currentTimeMillis()
        )
    }
}
```

---

### Phase 4: Presentation View Models (`HomeViewModel.kt`)

Avoid direct UI triggers inside Composables. Handle all updates inside Live Data streams using Hilt dependency injection:

```kotlin
package com.example.isopulse.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.isopulse.domain.engine.RecoveryEngine
import com.example.isopulse.domain.model.RecoveryResult
import com.example.isopulse.domain.model.VitalReading
import com.example.isopulse.data.health.HealthConnectManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.flow.MutableStateFlow
import kotlinx.flow.StateFlow
import kotlinx.flow.asStateFlow
import kotlinx.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val recovery: RecoveryResult? = null,
    val vitals: VitalReading? = null,
    val isSyncing: Boolean = false,
    val infoMessage: String = "Decoding signals...",
    val hasWearableConnection: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val healthManager: HealthConnectManager,
    private val recoveryEngine: RecoveryEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        checkConnectivityAndLoad()
    }

    fun checkConnectivityAndLoad() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val connected = healthManager.hasPermissions()
            _uiState.update { it.copy(hasWearableConnection = connected) }
            
            if (connected) {
                val realVitals = healthManager.fetchLatestBiometrics()
                if (realVitals != null) {
                    val computed = recoveryEngine.calculate(realVitals, null, false)
                    _uiState.update { it.copy(
                        recovery = computed,
                        vitals = realVitals,
                        isSyncing = false,
                        infoMessage = "Synced just now"
                    )}
                    return@launch
                }
            }
            
            // If connection fails, keep waiting gracefully in neutral State
            _uiState.update { it.copy(
                isSyncing = false,
                infoMessage = "Waiting for wearable signal. Give your band a nudge!"
            )}
        }
    }
}
```

---

### Phase 5: Presentation Jetpack Compose User Interface

#### Guardian Orb Motion Component (`HomeUi.kt`)
The centerpiece of Isopulse must be rendered as a custom responsive canvas matching Material 3 colors. Using a **3000ms loop with a smooth slow breathing ease**, we draw three concentric vector rings under a strict size check to prevent crashes on low-resource viewports:

```kotlin
@Composable
fun GuardianOrb(
    state: RecoveryState,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val toneColor = when (state) {
        RecoveryState.STRONG -> Color(0xFF10B981) // Comfortable Green
        RecoveryState.STABLE -> Color(0xFF0284C7) // Sky Blue
        RecoveryState.SLIGHTLY_LOW -> Color(0xFFF59E0B) // Warn Gold
        RecoveryState.NEEDS_REST -> Color(0xFFEF4444) // Rest Red
        RecoveryState.NO_DATA -> Color(0xFF4B5563) // Outlined Gray
    }

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().scale(scale)) {
            val r = size.minDimension / 2f
            if (r > 0f) {
                // Layer 1: Ambient Outer Glow Ring (40% Opacity)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(toneColor.copy(alpha = 0.4f), Color.Transparent),
                        center = center,
                        radius = r
                    )
                )
                // Layer 2: Core Glowing Inner Aura (85% Opacity)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(toneColor.copy(alpha = 0.85f), toneColor.copy(alpha = 0.2f), Color.Transparent),
                        center = center,
                        radius = r * 0.81f
                    )
                )
            }
        }
        // Layer 3: Solid Accent Border Ring Grounding the Design
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(Color(0xFF161920), CircleShape)
                .border(2.dp, toneColor.copy(alpha = 0.9f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Heart Rate Indicator",
                tint = toneColor,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}
```

---

## 6. Build & Version Settings (`libs.versions.toml`)

To guarantee correct compilation using background processing (KSP) and dependency injection (Hilt), use these synchronized library versions to prevent classloading failures:

```toml
[versions]
agp = "8.4.0"
kotlin = "1.9.23"
ksp = "1.9.23-1.0.20"  # Strictly matched to Kotlin version!
hilt = "2.51.1"
room = "2.6.1"
composeCompiler = "1.5.11"

[libraries]
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
```

---

## 7. Build Risks & Mitigations

1. **Hilt & KSP Mismatches**:
   * *Risk*: KSP is strictly coupled to the Kotlin compiler version. Upgrading Kotlin in your build files without checking version catalog tables breaks code-gen processes, causing `Hilt_MainActivity` missing-class errors on build.
   * *Mitigation*: Strictly stick to the paired Kotlin `1.9.23` and KSP `1.9.23-1.0.20` shown above. Never auto-upgrade packages from online suggestions.
2. **Foreground Service Types**:
   * *Risk*: If launching a foreground service on Android 14+ without explicitly invoking `stopForeground` and registering permissions on the system thread, Android terminates your app instantly with a `SecurityException`.
   * *Mitigation*: Declare `<service android:foregroundServiceType="health" />` in your manifest and ask for persistent notification privileges at launch.
3. **OEM Process Termination**:
   * *Risk*: Xiaomi’s MIUI, Samsung’s Device Care, and OnePlus run intense aggressive battery sweeps, killing WorkManager schedules to preserve battery.
   * *Mitigation*: Build the onboarding **Battery Guide Screen** specifically to guide users on physical devices to toggle: *Settings -> Apps -> Isopulse -> Battery -> Unrestricted*.

---

## 8. Command-Line CLI Verification & Diagnostic Guide

Use these commands directly in your Cursor terminal or system shell:

*   **Syntax & Code Validation (Fast feedback)**:
    ```bash
    gradle lintDebug
    ```
*   **Compile Test**: Check if compiler generation binds successfully:
    ```bash
    gradle compileDebugKotlin
    ```
*   **Full APK Assembly Verification**:
    ```bash
    gradle assembleDebug
    ```
*   **Wiping Cached Logs**: Do not run `clean` on every loop. Run it ONLY when updating Kotlin levels to save container compile times:
    ```bash
    gradle clean
    ```

---

## 9. Comprehensive Testing & Validation Checklist

Before assembling your final release build, verify these criteria physically on your device:

- [ ] **Onboarding Disclaimer Gate**: Set the disclaimer accepted state to `false`, open the welcome screen, and confirm the CTA remains disabled until acceptance checkbox is clicked.
- [ ] **Biometrics Missing State**: Revoke Health Connect read permissions inside settings, restart the app, and confirm the Guardian Orb behaves smoothly under gray-scale index modes with instructions to sync.
- [ ] **Background Sync Wakeup**: Put device on Standby, fire a test event manually (`adb shell cmd jobscheduler run`), and verify the Room database gets updated via database outputs.
- [ ] **Settings Cache Purge**: Open Settings, tap Delete Historical Cache, confirm the prompt, and ensure it resets Settings completely, returning you gracefully to Splash.
- [ ] **System Hardware Key Gestures**: Go to the Onboarding Welcome or Disclaimer Screen, perform system swipe-back gestures, and verify it does not trigger app termination or dump you to black screens.
