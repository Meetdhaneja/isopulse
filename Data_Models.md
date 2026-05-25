# Isopulse — Data Models

> All domain-layer Kotlin data classes and enums used across the application.

---

## Core Domain Models

### VitalReading

The primary data transfer object for a single health reading cycle.

```kotlin
data class VitalReading(
    val heartRate: Double?,
    val restingHeartRate: Double?,
    val spo2: Double?,
    val steps: Long?,
    val sleepMinutes: Int?,
    val sleepQuality: SleepQuality?,
    val respiratoryRate: Double?,
    val timestamp: Long
)
```

---

### SleepQuality

```kotlin
enum class SleepQuality {
    GOOD,    // >= 7 hours, consistent timing
    FAIR,    // 5–7 hours, or slightly inconsistent
    POOR,    // < 5 hours, or very inconsistent
    UNKNOWN  // Insufficient sleep data
}
```

---

### RecoveryResult

The output of `RecoveryEngine.calculate()`.

```kotlin
data class RecoveryResult(
    val score: Int,                    // 0–100, internal only
    val state: RecoveryState,
    val sleepComponent: Int?,          // 0–30 contribution
    val restingHrComponent: Int?,      // 0–25 contribution
    val heartRateComponent: Int?,      // 0–20 contribution
    val activityComponent: Int?,       // 0–15 contribution
    val spo2Component: Int?,           // 0–10 contribution
    val reasons: List<String>,         // Human-readable contributing factors
    val timestamp: Long
)
```

---

### RecoveryState

```kotlin
enum class RecoveryState {
    STRONG,       // Score 80–100
    STABLE,       // Score 60–79
    SLIGHTLY_LOW, // Score 40–59
    NEEDS_REST,   // Score 0–39
    NO_DATA       // Insufficient data to calculate
}
```

---

### BaselineMetric

Represents the rolling personal baseline for one metric.

```kotlin
data class BaselineMetric(
    val metricName: String,
    val averageValue: Double,
    val minValue: Double,
    val maxValue: Double,
    val dataPointCount: Int,
    val updatedAt: Long
)
```

---

### GuardianMoment

Represents a detected positive pattern — a small win.

```kotlin
data class GuardianMoment(
    val id: Long = 0,
    val title: String,
    val message: String,
    val type: GuardianMomentType,
    val triggeredAt: Long,
    val shownInApp: Boolean = false,
    val shownInNotification: Boolean = false
)
```

---

### GuardianMomentType

```kotlin
enum class GuardianMomentType {
    RECOVERY_STREAK,    // 3+ consecutive days of Stable or Strong
    SLEEP_CONSISTENCY,  // Sleep timing within ±30 min for 4+ days
    HR_IMPROVEMENT,     // Resting HR trending down for 5+ days
    ACTIVITY_BALANCE,   // Steps in healthy range for 5+ days
    COMEBACK            // Recovery improves after 2+ Slightly Low / Needs Rest days
}
```

---

### NotificationContent

The output of `NotificationPersonalityEngine.compose()`.

```kotlin
data class NotificationContent(
    val title: String,
    val body: String,
    val emoji: String,
    val tone: NotificationTone,
    val priority: NotificationPriority
)
```

---

### NotificationTone

```kotlin
enum class NotificationTone {
    CALM,       // Quiet, minimal — "Steady day."
    FRIENDLY,   // Warm and human — "Looking good today 👌"
    ENERGETIC,  // Upbeat and positive — "Nice! Recovery's solid."
    MINIMAL     // No emoji, plain text only
}
```

---

### NotificationPriority

```kotlin
enum class NotificationPriority {
    SILENT,   // Status update — no sound, no vibration
    DEFAULT,  // Guardian Moment — subtle
    HIGH      // Reserved (not used in V1)
}
```

---

### UserSettings

Represents the user's preferences and app state.

```kotlin
data class UserSettings(
    val notificationsEnabled: Boolean = true,
    val toneMode: NotificationTone = NotificationTone.FRIENDLY,
    val syncIntervalMinutes: Int = 60,
    val calmModeEnabled: Boolean = false,
    val calmModeStartHour: Int = 22,
    val calmModeEndHour: Int = 7,
    val medicalDisclaimerAccepted: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val batteryGuideShown: Boolean = false,
    val baselineReady: Boolean = false,
    val lastSyncAt: Long? = null
)
```

---

### RecoveryEngine Input

```kotlin
data class RecoveryInput(
    val vitals: VitalReading,
    val baseline: Map<String, BaselineMetric>,
    val isBaselineReady: Boolean
)
```

---

### InsightMessage

The output of `InsightEngine.getInsight()`.

```kotlin
data class InsightMessage(
    val text: String,           // The insight sentence
    val state: RecoveryState,   // State it was generated for
    val tone: NotificationTone  // Tone applied
)
```

---

## Default Population Safe Ranges

Used before personal baseline is established (first 7 days).

```kotlin
object SafeDefaultRanges {
    val heartRate          = 60.0..100.0   // bpm
    val restingHeartRate   = 50.0..80.0    // bpm
    val spo2               = 95.0..100.0   // %
    val steps              = 4000L..12000L // steps/day
    val sleepMinutes       = 360..540      // 6–9 hours
    val respiratoryRate    = 12.0..20.0    // breaths/min
}
```

---

## Type Converters (Room)

```kotlin
class Converters {

    @TypeConverter
    fun fromRecoveryState(state: RecoveryState): String = state.name

    @TypeConverter
    fun toRecoveryState(value: String): RecoveryState =
        RecoveryState.valueOf(value)

    @TypeConverter
    fun fromNotificationTone(tone: NotificationTone): String = tone.name

    @TypeConverter
    fun toNotificationTone(value: String): NotificationTone =
        NotificationTone.valueOf(value)

    @TypeConverter
    fun fromGuardianMomentType(type: GuardianMomentType): String = type.name

    @TypeConverter
    fun toGuardianMomentType(value: String): GuardianMomentType =
        GuardianMomentType.valueOf(value)

    @TypeConverter
    fun fromSleepQuality(quality: SleepQuality?): String? = quality?.name

    @TypeConverter
    fun toSleepQuality(value: String?): SleepQuality? =
        value?.let { SleepQuality.valueOf(it) }

    @TypeConverter
    fun fromStringList(list: List<String>): String =
        list.joinToString(separator = "|")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split("|")
}
```
