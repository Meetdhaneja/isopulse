# Isopulse — Database Design

> Room database schema for V1. All data stored locally. No cloud sync.

---

## Database Overview

```
Database name:    isopulse.db
Library:          Room (Jetpack)
Engine:           SQLite (Android)
Location:         Internal app storage — inaccessible to other apps
Tables:           6
Migrations:       Versioned Room migrations from Day 1
```

---

## Table 1 — vital_readings

Stores every raw health reading captured from Health Connect.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | INTEGER | No | Primary key, autoincrement |
| `heart_rate` | REAL | Yes | Average heart rate (bpm) for the reading window |
| `resting_heart_rate` | REAL | Yes | Resting heart rate if available |
| `spo2` | REAL | Yes | Blood oxygen percentage |
| `steps` | INTEGER | Yes | Step count for the reading window |
| `sleep_minutes` | INTEGER | Yes | Total sleep duration in minutes |
| `sleep_quality` | TEXT | Yes | Computed: GOOD / FAIR / POOR / UNKNOWN |
| `respiratory_rate` | REAL | Yes | Breaths per minute if available |
| `timestamp` | INTEGER | No | Unix epoch milliseconds — when data was read |
| `data_source` | TEXT | Yes | Which companion app wrote this data (informational) |
| `sync_window_start` | INTEGER | Yes | Start of the data window read from Health Connect |
| `sync_window_end` | INTEGER | Yes | End of the data window read from Health Connect |

### Index
```sql
CREATE INDEX idx_vital_readings_timestamp ON vital_readings(timestamp DESC);
```

### Retention
Keep last 30 days. Older rows deleted during nightly maintenance job.

---

## Table 2 — recovery_results

Stores every computed recovery result.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | INTEGER | No | Primary key, autoincrement |
| `score` | INTEGER | No | Raw score 0–100 (internal only — never shown to user) |
| `state` | TEXT | No | STRONG / STABLE / SLIGHTLY_LOW / NEEDS_REST / NO_DATA |
| `sleep_component` | INTEGER | Yes | Contribution from sleep signal (0–30) |
| `resting_hr_component` | INTEGER | Yes | Contribution from resting HR signal (0–25) |
| `heart_rate_component` | INTEGER | Yes | Contribution from HR trend signal (0–20) |
| `activity_component` | INTEGER | Yes | Contribution from steps signal (0–15) |
| `spo2_component` | INTEGER | Yes | Contribution from SpO2 signal (0–10) |
| `reasons_json` | TEXT | Yes | JSON array of contributing reason strings |
| `vital_reading_id` | INTEGER | Yes | Foreign key → vital_readings.id |
| `timestamp` | INTEGER | No | Unix epoch milliseconds |

### Index
```sql
CREATE INDEX idx_recovery_results_timestamp ON recovery_results(timestamp DESC);
```

### Retention
Keep last 30 days.

---

## Table 3 — guardian_moments

Stores every triggered Guardian Moment.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | INTEGER | No | Primary key, autoincrement |
| `title` | TEXT | No | Short moment title (e.g. "Nice consistency 👏") |
| `message` | TEXT | No | Full moment message |
| `type` | TEXT | No | RECOVERY_STREAK / SLEEP_CONSISTENCY / HR_IMPROVEMENT / ACTIVITY_BALANCE / COMEBACK |
| `triggered_at` | INTEGER | No | Unix epoch milliseconds |
| `shown_in_app` | INTEGER | No | Boolean (0/1) — has been shown on Home screen |
| `shown_in_notification` | INTEGER | No | Boolean (0/1) — has been sent as notification |

### Index
```sql
CREATE INDEX idx_guardian_moments_triggered ON guardian_moments(triggered_at DESC);
```

### Retention
Keep last 90 days.

---

## Table 4 — baseline_metrics

Stores rolling 7-day personal baseline values per metric.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | INTEGER | No | Primary key, autoincrement |
| `metric_name` | TEXT | No | Unique metric key (e.g. "heart_rate", "resting_hr", "spo2") |
| `average_value` | REAL | No | 7-day rolling average |
| `min_value` | REAL | No | 7-day rolling minimum |
| `max_value` | REAL | No | 7-day rolling maximum |
| `data_point_count` | INTEGER | No | Number of readings used to compute |
| `updated_at` | INTEGER | No | Unix epoch milliseconds of last update |

### Unique Constraint
```sql
CREATE UNIQUE INDEX idx_baseline_metric_name ON baseline_metrics(metric_name);
```

### Metric Name Values
```
heart_rate
resting_heart_rate
spo2
steps
sleep_minutes
respiratory_rate
```

### Baseline Bootstrap
- First 7 days: use population-safe default ranges (not personal baseline)
- After 7 days with sufficient data (min 5 readings): switch to personal baseline
- If data drops below 5 readings for a metric: fall back to safe defaults

---

## Table 5 — notification_events

Stores a log of sent notifications for fatigue detection.

| Column | Type | Nullable | Description |
|---|---|---|---|
| `id` | INTEGER | No | Primary key, autoincrement |
| `notification_type` | TEXT | No | STATUS_UPDATE / GUARDIAN_MOMENT / ALERT |
| `title` | TEXT | No | Notification title sent |
| `body` | TEXT | No | Notification body sent |
| `sent_at` | INTEGER | No | Unix epoch milliseconds |
| `recovery_state` | TEXT | Yes | State at time of notification |

### Purpose
Used by `NotificationPersonalityEngine` to:
- Detect notification fatigue (too many in a short window)
- Avoid repeating the same phrase back-to-back
- Track tone patterns over time

### Retention
Keep last 7 days.

---

## Table 6 — user_settings

Single-row settings table.

| Column | Type | Default | Description |
|---|---|---|---|
| `id` | INTEGER | 1 | Fixed primary key (always 1) |
| `notifications_enabled` | INTEGER | 1 | Boolean |
| `tone_mode` | TEXT | FRIENDLY | CALM / FRIENDLY / ENERGETIC / MINIMAL |
| `sync_interval_minutes` | INTEGER | 60 | Background sync interval |
| `calm_mode_enabled` | INTEGER | 0 | Suppresses notifications after 10 PM |
| `calm_mode_start_hour` | INTEGER | 22 | Hour (0–23) to suppress notifications |
| `calm_mode_end_hour` | INTEGER | 7 | Hour (0–23) to resume notifications |
| `medical_disclaimer_accepted` | INTEGER | 0 | Must be 1 before app functions |
| `onboarding_completed` | INTEGER | 0 | 1 = onboarding done |
| `battery_guide_shown` | INTEGER | 0 | 1 = battery guide shown |
| `baseline_ready` | INTEGER | 0 | 1 = 7+ days of data collected |
| `last_sync_at` | INTEGER | NULL | Unix epoch of last successful sync |
| `created_at` | INTEGER | — | Unix epoch of first install |

---

## Room Entity Examples (Kotlin)

### VitalReadingEntity

```kotlin
@Entity(tableName = "vital_readings")
data class VitalReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val heartRate: Double?,
    val restingHeartRate: Double?,
    val spo2: Double?,
    val steps: Long?,
    val sleepMinutes: Int?,
    val sleepQuality: String?,
    val respiratoryRate: Double?,
    val timestamp: Long,
    val dataSource: String?,
    val syncWindowStart: Long?,
    val syncWindowEnd: Long?
)
```

### RecoveryResultEntity

```kotlin
@Entity(
    tableName = "recovery_results",
    foreignKeys = [ForeignKey(
        entity = VitalReadingEntity::class,
        parentColumns = ["id"],
        childColumns = ["vitalReadingId"],
        onDelete = ForeignKey.SET_NULL
    )]
)
data class RecoveryResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val score: Int,
    val state: String,
    val sleepComponent: Int?,
    val restingHrComponent: Int?,
    val heartRateComponent: Int?,
    val activityComponent: Int?,
    val spo2Component: Int?,
    val reasonsJson: String?,
    val vitalReadingId: Long?,
    val timestamp: Long
)
```

---

## DAO Interfaces

### VitalReadingDao

```kotlin
@Dao
interface VitalReadingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: VitalReadingEntity): Long

    @Query("SELECT * FROM vital_readings ORDER BY timestamp DESC LIMIT 1")
    fun getLatest(): Flow<VitalReadingEntity?>

    @Query("SELECT * FROM vital_readings WHERE timestamp > :since ORDER BY timestamp DESC")
    suspend fun getSince(since: Long): List<VitalReadingEntity>

    @Query("DELETE FROM vital_readings WHERE timestamp < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)
}
```

### RecoveryResultDao

```kotlin
@Dao
interface RecoveryResultDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: RecoveryResultEntity): Long

    @Query("SELECT * FROM recovery_results ORDER BY timestamp DESC LIMIT 1")
    fun getLatest(): Flow<RecoveryResultEntity?>

    @Query("SELECT * FROM recovery_results WHERE timestamp > :since ORDER BY timestamp DESC")
    suspend fun getSince(since: Long): List<RecoveryResultEntity>
}
```
