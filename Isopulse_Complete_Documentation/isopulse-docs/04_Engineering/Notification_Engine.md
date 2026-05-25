# Isopulse — Notification Engine

> How Isopulse decides what to say, how to say it, and when to say it.

---

## Overview

The notification system has three components:

| Component | Responsibility |
|---|---|
| `InsightEngine` | Selects the right insight sentence for a recovery state |
| `NotificationPersonalityEngine` | Composes the full notification from all inputs |
| `NotificationEngine` | Builds and posts the Android notification |

These are separate concerns deliberately — they can each be tested, updated, and improved independently.

---

## InsightEngine

### Purpose
Convert a `RecoveryState` + tone preference into a single human insight sentence.

### Input
```kotlin
data class InsightInput(
    val state: RecoveryState,
    val tone: NotificationTone,
    val lastState: RecoveryState?,     // For trend-aware messages
    val timeOfDay: TimeOfDay           // MORNING / AFTERNOON / EVENING / NIGHT
)
```

### TimeOfDay
```kotlin
enum class TimeOfDay {
    MORNING,   // 6 AM – 12 PM
    AFTERNOON, // 12 PM – 5 PM
    EVENING,   // 5 PM – 10 PM
    NIGHT      // 10 PM – 6 AM
}
```

### Output
A single insight string selected from the message bank.

---

### Message Bank — STRONG

```kotlin
val strongMessages = listOf(
    "You're in good shape today.",
    "Your body is handling things well.",
    "Looking balanced — a solid day ahead.",
    "Recovery's strong. Good day for whatever you have planned.",
    "Body's doing well. Keep it going.",
    "Everything's looking on point today.",
)
```

### Message Bank — STABLE

```kotlin
val stableMessages = listOf(
    "Recovery's looking steady today.",
    "Nothing unusual — a normal kind of day.",
    "Your body is doing its usual thing.",
    "Holding steady. A balanced day.",
    "All looking reasonably good today.",
    "Steady as it goes.",
)
```

### Message Bank — SLIGHTLY_LOW

```kotlin
val slightlyLowMessages = listOf(
    "Your body might enjoy a lighter evening.",
    "Consider taking it a bit easier today.",
    "Recovery's a little below usual — nothing major.",
    "A quieter day might suit your body today.",
    "Body's asking for a slightly lighter pace.",
    "Not your highest recovery — easy day recommended.",
)
```

### Message Bank — NEEDS_REST

```kotlin
val needsRestMessages = listOf(
    "Today might be a good day to rest.",
    "Your body seems to be asking for a slower pace.",
    "Rest well tonight — recovery will bounce back.",
    "Body's signalling rest. Listen to it.",
    "A lighter day and early night could help.",
    "Recovery needs a boost. Rest is productive.",
)
```

### Comeback Messages (trend-aware)

Shown when recovery improves after one or more SLIGHTLY_LOW / NEEDS_REST days.

```kotlin
val comebackMessages = listOf(
    "Recovery's bouncing back nicely.",
    "Nice comeback. Things are improving.",
    "Body's picking itself back up — good sign.",
    "Recovery's trending upward again.",
)
```

### Selection Logic

```kotlin
fun getInsight(input: InsightInput): String {
    val isComebackMoment = input.lastState in listOf(
        RecoveryState.SLIGHTLY_LOW, RecoveryState.NEEDS_REST
    ) && input.state in listOf(
        RecoveryState.STRONG, RecoveryState.STABLE
    )

    val pool = when {
        isComebackMoment -> comebackMessages
        else -> when (input.state) {
            RecoveryState.STRONG       -> strongMessages
            RecoveryState.STABLE       -> stableMessages
            RecoveryState.SLIGHTLY_LOW -> slightlyLowMessages
            RecoveryState.NEEDS_REST   -> needsRestMessages
            RecoveryState.NO_DATA      -> listOf("Isopulse is waiting for data from your wearable.")
        }
    }

    return pool.random() // Further filtering by tone can be applied here
}
```

---

## NotificationPersonalityEngine

### Purpose
Compose the full notification `title + body` from all available signals.

### Input

```kotlin
data class PersonalityInput(
    val recoveryResult: RecoveryResult,
    val insight: String,
    val latestVitals: VitalReading,
    val guardianMoment: GuardianMoment?,
    val tone: NotificationTone,
    val recentNotifications: List<NotificationEvent>,
    val timeOfDay: TimeOfDay
)
```

### Output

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

### Emoji Selection

```kotlin
val emojiByState = mapOf(
    RecoveryState.STRONG       to listOf("💪", "👌", "✨"),
    RecoveryState.STABLE       to listOf("👌", "✨"),
    RecoveryState.SLIGHTLY_LOW to listOf("🌙", "🙏"),
    RecoveryState.NEEDS_REST   to listOf("🌙", "🙏"),
    RecoveryState.NO_DATA      to listOf("")
)
```

---

### Notification Templates by State

**STRONG:**
```
Title:  "Looking great today 💪"
Body:   "HR {value} · Sleep {quality}"
```

**STABLE:**
```
Title:  "Steady day 👌"
Body:   "Recovery's holding up. HR {value} · {steps} steps"
```

**SLIGHTLY_LOW:**
```
Title:  "Easy today 🌙"
Body:   "Recovery a little below usual. A lighter pace may help."
```

**NEEDS_REST:**
```
Title:  "Rest day 🙏"
Body:   "Body's asking for a slower pace today."
```

**GUARDIAN_MOMENT:**
```
Title:  {moment.title}
Body:   {moment.message}
```

**NO_DATA:**
```
Title:  "Isopulse"
Body:   "Waiting for your wearable to sync…"
```

---

### Tone Modifiers

| Tone | Effect |
|---|---|
| CALM | Use quieter phrases ("Steady day.") no exclamation marks |
| FRIENDLY | Standard templates as above |
| ENERGETIC | Add emphasis ("Recovery's solid today 💪") |
| MINIMAL | Remove emoji, use plain text only |

---

### Anti-Repetition Rule

Do not send the same notification title as the previous notification.

```kotlin
fun isTooRepetitive(proposed: String, recent: List<NotificationEvent>): Boolean {
    val lastTitle = recent.lastOrNull()?.title ?: return false
    return proposed == lastTitle
}
```

If repetition detected: select next variant from the pool.

---

### Notification Fatigue Rule

Do not send more than 2 non-silent notifications within a 4-hour window.

```kotlin
fun isOverNotified(recent: List<NotificationEvent>): Boolean {
    val fourHoursAgo = System.currentTimeMillis() - (4 * 60 * 60 * 1000)
    return recent
        .filter { it.sentAt > fourHoursAgo }
        .filter { it.notificationType != "STATUS_UPDATE" }
        .size >= 2
}
```

---

### Calm Mode Rule

If `calmModeEnabled` is true and current time is between `calmModeStartHour` and `calmModeEndHour`:

- Still update the persistent status notification silently
- Do NOT send Guardian Moment notifications
- Do NOT send any non-silent notification

---

## NotificationEngine

### Purpose
Build and post Android notifications. This is the only class that touches the Android notification APIs.

### Notification Channels

```kotlin
// Channel 1 — Persistent status (always visible, silent)
NotificationChannel(
    "isopulse_status",
    "Isopulse Status",
    NotificationManager.IMPORTANCE_LOW  // Silent, always shown
)

// Channel 2 — Guardian Moments (meaningful events, subtle sound)
NotificationChannel(
    "isopulse_moments",
    "Isopulse Moments",
    NotificationManager.IMPORTANCE_DEFAULT
)
```

### Persistent Notification Build

```kotlin
fun buildStatusNotification(content: NotificationContent): Notification {
    return NotificationCompat.Builder(context, "isopulse_status")
        .setSmallIcon(R.drawable.ic_isopulse_notification)
        .setContentTitle(content.title)
        .setContentText(content.body)
        .setOngoing(true)              // Cannot be dismissed by user swipe
        .setSilent(true)               // No sound, no vibration
        .setContentIntent(openAppPendingIntent())
        .setForegroundServiceBehavior(
            NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE
        )
        .build()
}
```

### Guardian Moment Notification

```kotlin
fun postMomentNotification(content: NotificationContent) {
    val notification = NotificationCompat.Builder(context, "isopulse_moments")
        .setSmallIcon(R.drawable.ic_isopulse_notification)
        .setContentTitle(content.title)
        .setContentText(content.body)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(MOMENT_NOTIFICATION_ID, notification)
}
```

---

## Full Notification Examples

### Strong + Friendly + Morning

```
Isopulse
Looking great today 💪 · HR 68 · Sleep: Good
```

### Stable + Calm + Afternoon

```
Isopulse
Steady day. · Recovery holding. HR 74.
```

### Slightly Low + Friendly + Evening

```
Isopulse
Easy tonight 🌙 · A lighter pace may help your body.
```

### Needs Rest + Energetic + Morning

```
Isopulse
Rest day 🙏 · Your body's asking for a slower one today.
```

### Guardian Moment

```
Isopulse
Nice consistency 👏 · Recovery stayed steady all week.
```

### Minimal Mode + Stable

```
Isopulse
Steady day. Recovery normal.
```
