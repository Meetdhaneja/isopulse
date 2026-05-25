# Isopulse — Module Specifications

> Every module's purpose, dependencies, inputs, outputs, and key responsibilities.

---

## Module Map

```
Data Layer
  ├── HealthConnectManager
  ├── VitalsRepository
  ├── RoomDatabase
  ├── VitalSyncWorker
  └── GuardianForegroundService

Domain Layer
  ├── BaselineEngine
  ├── RecoveryEngine
  ├── InsightEngine
  ├── GuardianMomentsEngine
  └── NotificationPersonalityEngine

Infrastructure
  └── NotificationEngine

Presentation Layer
  ├── HomeViewModel
  └── SettingsViewModel
```

---

## HealthConnectManager

| | |
|---|---|
| Layer | Data |
| Responsibility | All interaction with the Health Connect SDK |
| Injected via | Hilt — `@Singleton` |

### Responsibilities
- Check if Health Connect is installed and available
- Check if required permissions are granted
- Launch the Health Connect permission activity
- Read health records for given time windows
- Convert Health Connect records to domain `VitalReading` objects

### Key Methods
```kotlin
suspend fun isAvailable(): HealthConnectAvailability
suspend fun hasPermissions(): Boolean
suspend fun readVitals(windowStart: Instant, windowEnd: Instant): VitalReading
```

### Error Handling
- `HealthConnectException`: caught, logged, returns null/empty reading
- `SecurityException` (permissions revoked mid-session): caught, triggers permission re-request flow

---

## VitalsRepository

| | |
|---|---|
| Layer | Data |
| Responsibility | Single source of truth for all health data |
| Injected via | Hilt — `@Singleton` |

### Responsibilities
- Coordinate reading from `HealthConnectManager`
- Persist `VitalReading` to Room
- Read latest reading and recovery result from Room
- Expose reactive `Flow` streams to ViewModels

### Key Methods
```kotlin
suspend fun syncLatest(): Result<VitalReading>
fun getLatestReading(): Flow<VitalReading?>
fun getLatestRecovery(): Flow<RecoveryResult?>
suspend fun getSince(timestamp: Long): List<VitalReading>
suspend fun deleteAll()
```

---

## RoomDatabase

| | |
|---|---|
| Layer | Data |
| Responsibility | Local SQLite persistence via Room |
| Injected via | Hilt — `@Singleton` |

### Tables
See [Database Design](../03_Technical/Database_Design.md) for full schema.

### Configuration
```kotlin
@Database(
    entities = [
        VitalReadingEntity::class,
        RecoveryResultEntity::class,
        GuardianMomentEntity::class,
        BaselineMetricEntity::class,
        NotificationEventEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class IsopulseDatabase : RoomDatabase()
```

---

## VitalSyncWorker

| | |
|---|---|
| Layer | Data |
| Responsibility | Periodic background sync orchestrator |
| Type | `CoroutineWorker` (WorkManager) |

### Schedule
```kotlin
val syncRequest = PeriodicWorkRequestBuilder<VitalSyncWorker>(
    repeatInterval = 60,
    repeatIntervalTimeUnit = TimeUnit.MINUTES
)
    .setConstraints(
        Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()
    )
    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
    .build()

WorkManager.getInstance(context)
    .enqueueUniquePeriodicWork(
        "vital_sync",
        ExistingPeriodicWorkPolicy.KEEP,
        syncRequest
    )
```

### Execution Sequence
```
doWork()
  → vitalsRepository.syncLatest()
  → baselineEngine.updateBaseline()
  → recoveryEngine.calculate(input)
  → insightEngine.getInsight(state, tone)
  → guardianMomentsEngine.check(recentResults)
  → notificationPersonalityEngine.compose(...)
  → notificationEngine.updateStatus(content)
  → notificationEngine.postMoment(moment) if triggered
  → return Result.success()
```

### Failure Behaviour
- Health Connect unavailable: `Result.retry()` with exponential backoff
- Room write failure: `Result.retry()`
- All other exceptions: `Result.failure()` (logged)

---

## GuardianForegroundService

| | |
|---|---|
| Layer | Data / Infrastructure |
| Responsibility | Host the persistent notification, survive in background |
| Type | Android Foreground Service (`FOREGROUND_SERVICE_TYPE_HEALTH`) |

### Lifecycle
```
onCreate()     → Create notification channels → post initial notification → startForeground()
onStartCommand() → Register update receiver → return START_STICKY
onDestroy()    → Unregister receiver (service will restart automatically)
```

### BootReceiver
```kotlin
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            context.startForegroundService(
                Intent(context, GuardianForegroundService::class.java)
            )
            VitalSyncWorker.enqueue(context)
        }
    }
}
```

---

## BaselineEngine

| | |
|---|---|
| Layer | Domain |
| Responsibility | Compute and store rolling 7-day personal baselines |
| Injected via | Hilt |

### Responsibilities
- Read last 7 days of `VitalReading` from repository
- Compute average, min, max per metric
- Require minimum 5 readings before activating personal baseline
- Upsert `BaselineMetric` to Room
- Set `userSettings.baselineReady = true` when all primary metrics have baseline

### Key Method
```kotlin
suspend fun updateBaseline()
suspend fun getBaseline(): Map<String, BaselineMetric>
fun isBaselineReady(): Boolean
```

---

## RecoveryEngine

| | |
|---|---|
| Layer | Domain |
| Responsibility | Calculate weighted recovery score from vitals and baseline |
| Injected via | Hilt |

See [Recovery Engine](./Recovery_Engine.md) for complete specification.

### Key Method
```kotlin
fun calculate(input: RecoveryInput): RecoveryResult
```

### Design Contract
- Pure function — no I/O, no side effects
- Fully testable with no mocking
- Always returns a result (worst case: `NO_DATA` state)

---

## InsightEngine

| | |
|---|---|
| Layer | Domain |
| Responsibility | Select the right insight message for a given state and tone |
| Injected via | Hilt |

### Key Method
```kotlin
fun getInsight(input: InsightInput): String
```

### Design Contract
- Contains message banks per state
- Applies tone filtering
- Detects comeback scenarios
- Selects randomly from filtered pool (avoids same message twice)

---

## GuardianMomentsEngine

| | |
|---|---|
| Layer | Domain |
| Responsibility | Detect positive patterns and generate Guardian Moments |
| Injected via | Hilt |

### Key Methods
```kotlin
suspend fun check(recentResults: List<RecoveryResult>): GuardianMoment?
fun getLatestUnshownMoment(): Flow<GuardianMoment?>
suspend fun markShownInApp(id: Long)
suspend fun markShownInNotification(id: Long)
```

### Pattern Detection
See [Feature Specifications](../02_Product/Feature_Specifications.md) for trigger conditions.

### Rules
- Only one moment per 24-hour period
- Patterns must be genuine — not fabricated for every cycle
- Moments are queued if generated during Calm Mode hours

---

## NotificationPersonalityEngine

| | |
|---|---|
| Layer | Domain |
| Responsibility | Compose the final notification content from all signals |
| Injected via | Hilt |

### Key Method
```kotlin
fun compose(input: PersonalityInput): NotificationContent
```

### Rules
- Anti-repetition check (see Notification Engine doc)
- Notification fatigue check
- Calm Mode check
- Tone modifier application

See [Notification Engine](./Notification_Engine.md) for complete specification.

---

## HomeViewModel

| | |
|---|---|
| Layer | Presentation |
| Responsibility | Expose all data needed by the Home screen |
| Injected via | Hilt — `@HiltViewModel` |

### State
```kotlin
data class HomeUiState(
    val recoveryResult: RecoveryResult?,
    val latestVitals: VitalReading?,
    val insightMessage: String?,
    val guardianMoment: GuardianMoment?,
    val isLoading: Boolean,
    val isBaselineReady: Boolean,
    val lastSyncAt: Long?
)
```

### Exposed Flows
```kotlin
val uiState: StateFlow<HomeUiState>
```

### Actions
```kotlin
fun refresh()             // Trigger manual sync
fun dismissMoment()       // Mark Guardian Moment as shown
```

---

## SettingsViewModel

| | |
|---|---|
| Layer | Presentation |
| Responsibility | Manage all settings state and actions |
| Injected via | Hilt — `@HiltViewModel` |

### State
```kotlin
data class SettingsUiState(
    val settings: UserSettings,
    val hasHealthPermissions: Boolean,
    val isDeleteConfirmationVisible: Boolean
)
```

### Actions
```kotlin
fun updateToneMode(tone: NotificationTone)
fun toggleNotifications(enabled: Boolean)
fun toggleCalmMode(enabled: Boolean)
fun updateSyncInterval(minutes: Int)
fun openHealthConnectPermissions()
fun confirmDeleteAllData()
fun cancelDeleteAllData()
fun executeDeleteAllData()
```
