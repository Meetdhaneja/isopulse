# Isopulse — Technical Requirements Document (TRD)

> **Version:** 1.0  
> **Status:** Approved for V1 Build  
> **Owner:** Engineering  

---

## 1. Tech Stack

| Layer | Technology | Justification |
|---|---|---|
| Language | Kotlin | Modern Android standard; null safety; coroutine support |
| UI Framework | Jetpack Compose | Declarative UI; faster iteration; native Android |
| Architecture | MVVM + Clean Architecture | Separation of concerns; testable; scalable |
| Health API | Health Connect (Jetpack) | Android's official unified health data layer |
| Local Database | Room | SQLite abstraction; type-safe queries; LiveData/Flow support |
| Background Work | WorkManager | Guaranteed background execution; survives reboots |
| Persistent Service | Foreground Service | Required for persistent notification on Android 14+ |
| State Management | StateFlow + ViewModel | Reactive; lifecycle-aware; Compose-compatible |
| Async | Kotlin Coroutines | Lightweight; readable; first-class Android support |
| Dependency Injection | Hilt | Official Android DI; integrates with ViewModel/WorkManager |
| Build System | Gradle (Kotlin DSL) | Standard Android build |

---

## 2. Minimum Requirements

| Requirement | Value |
|---|---|
| Minimum Android version | Android 8.0 (API 26) |
| Target Android version | Android 14 (API 34) |
| Health Connect version | Health Connect 1.0+ |
| Minimum RAM | 2 GB |
| Storage | ~25 MB installed |

---

## 3. Android Permissions

### Manifest Permissions

```xml
<!-- Notification display -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Background service -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_HEALTH" />

<!-- Restart after reboot -->
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

<!-- Battery optimisation bypass (requested at runtime) -->
<uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
```

### Health Connect Read Permissions

```xml
android.permission.health.READ_HEART_RATE
android.permission.health.READ_STEPS
android.permission.health.READ_OXYGEN_SATURATION
android.permission.health.READ_SLEEP
android.permission.health.READ_RESTING_HEART_RATE
android.permission.health.READ_RESPIRATORY_RATE
```

### Runtime Permission Flow

```
1. Check Health Connect availability
   → Not installed: show install prompt
   → Installed: continue

2. Check Health Connect permissions
   → Not granted: launch Health Connect permission rationale screen
   → Granted: continue

3. Check POST_NOTIFICATIONS permission (Android 13+)
   → Not granted: show rationale and request
   → Denied permanently: show settings deep link

4. Check battery optimisation
   → Restricted: show OEM-specific guidance
```

---

## 4. Health Connect Integration

### SDK Dependency

```kotlin
implementation("androidx.health.connect:connect-client:1.1.0-alpha07")
```

### Availability Check

```kotlin
val availabilityStatus = HealthConnectClient.getSdkStatus(context)
when (availabilityStatus) {
    SDK_AVAILABLE         -> // proceed
    SDK_UNAVAILABLE       -> // show install prompt
    SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> // show update prompt
}
```

### Data Types Read

| Data Type | Health Connect Record Class | Fallback |
|---|---|---|
| Heart Rate | `HeartRateRecord` | Required |
| Steps | `StepsRecord` | Required |
| SpO2 | `OxygenSaturationRecord` | Optional — hide if unavailable |
| Sleep | `SleepSessionRecord` | Optional — hide if unavailable |
| Resting Heart Rate | `RestingHeartRateRecord` | Optional |
| Respiratory Rate | `RespiratoryRateRecord` | Optional |

### Read Strategy

```kotlin
// Read last 24 hours of data
val request = ReadRecordsRequest(
    recordType = HeartRateRecord::class,
    timeRangeFilter = TimeRangeFilter.between(
        startTime = Instant.now().minus(24, ChronoUnit.HOURS),
        endTime = Instant.now()
    )
)
val response = healthConnectClient.readRecords(request)
```

---

## 5. Background Architecture

### WorkManager — VitalSyncWorker

```
Trigger:    Periodic — every 30 to 60 minutes
Constraint: Requires network? No. Battery not low.
Retry:      Exponential backoff on failure
Persistence: Persists across reboots
```

### Foreground Service — GuardianForegroundService

```
Type:           FOREGROUND_SERVICE_TYPE_HEALTH (Android 14+)
Purpose:        Hosts the persistent notification
Restart policy: START_STICKY
Boot receiver:  Restarts service on RECEIVE_BOOT_COMPLETED
```

### WorkManager → Service Communication

```
WorkManager runs sync job
  → Reads Health Connect data
  → Saves to Room database
  → Triggers notification update via broadcast or direct service call
```

---

## 6. Module Architecture

### Layer Diagram

```
┌────────────────────────────────────────────────┐
│                  Presentation Layer             │
│  HomeViewModel    SettingsViewModel             │
│  Jetpack Compose UI Screens                     │
└─────────────────────┬──────────────────────────┘
                      ↓
┌────────────────────────────────────────────────┐
│                   Domain Layer                  │
│  RecoveryEngine     BaselineEngine              │
│  InsightEngine      GuardianMomentsEngine        │
│  NotificationPersonalityEngine                  │
└─────────────────────┬──────────────────────────┘
                      ↓
┌────────────────────────────────────────────────┐
│                    Data Layer                   │
│  VitalsRepository   HealthConnectManager        │
│  Room Database      WorkManager                 │
│  Foreground Service                             │
└────────────────────────────────────────────────┘
```

---

## 7. Core Module List

| Module | Layer | Responsibility |
|---|---|---|
| `HealthConnectManager` | Data | Checks availability, reads all Health Connect data types |
| `VitalsRepository` | Data | Single data source; reads from HC, writes to Room |
| `RoomDatabase` | Data | Local persistence; 6 tables |
| `VitalSyncWorker` | Data | Periodic WorkManager job; triggers full sync |
| `GuardianForegroundService` | Data | Persistent notification; boot restart |
| `BaselineEngine` | Domain | Computes rolling 7-day personal baseline per metric |
| `RecoveryEngine` | Domain | Calculates weighted recovery score |
| `InsightEngine` | Domain | Selects appropriate insight message for state |
| `GuardianMomentsEngine` | Domain | Detects positive patterns; triggers moments |
| `NotificationPersonalityEngine` | Domain | Selects tone, phrase, emoji for notification |
| `NotificationEngine` | Data | Builds and posts Android notifications |
| `HomeViewModel` | Presentation | Exposes StateFlow for Home screen |
| `SettingsViewModel` | Presentation | Manages settings state and actions |

---

## 8. Key Android 14 Compliance Notes

- Foreground services must declare a `foregroundServiceType` in the manifest
- `FOREGROUND_SERVICE_TYPE_HEALTH` is the correct type for this use case
- All Health Connect permissions are runtime permissions — must be requested explicitly
- `POST_NOTIFICATIONS` is a runtime permission on Android 13+ — must be handled
- Exact alarms (`AlarmManager.setExact`) require `SCHEDULE_EXACT_ALARM` permission — use WorkManager instead to avoid this

---

## 9. OEM Battery Optimisation — Known Issues

| Manufacturer | Known Issue | Required User Action |
|---|---|---|
| Xiaomi / Redmi | MIUI kills background apps aggressively | Enable Autostart in Security app |
| Realme / OPPO | ColorOS battery saver terminates services | Add Isopulse to battery whitelist |
| Vivo | FuntouchOS background app management | Enable background activity permission |
| Samsung | Samsung's Device Care can restrict background | Add to apps not to sleep |
| OnePlus | OxygenOS has Battery Optimisation settings | Allow background activity |

All of the above must be addressed in the onboarding battery guide screen with OEM-specific illustrated steps.

---

## 10. Testing Requirements

See [Testing Plan](../06_Operations/Testing_Plan.md) for complete specification.

### Minimum Device Coverage

```
Samsung Galaxy series (OneUI)
Redmi / Xiaomi (MIUI)
Realme (ColorOS)
Vivo (FuntouchOS)
```

All four must pass the full functional test suite before V1 release.
