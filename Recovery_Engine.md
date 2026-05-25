# Isopulse — Recovery Engine

> The core intelligence of Isopulse. Calculates personal recovery score from health signals.

---

## Overview

The `RecoveryEngine` is a pure function: it takes a `RecoveryInput` (vitals + baseline) and returns a `RecoveryResult` (score + state + reasons). It has no side effects, no database access, and no network calls.

```kotlin
class RecoveryEngine @Inject constructor() {
    fun calculate(input: RecoveryInput): RecoveryResult
}
```

This makes it trivially testable with no mocking required.

---

## Scoring Formula — V1

Recovery is calculated using a weighted sum of five signals.

| Signal | Weight | Max Points |
|---|---|---|
| Sleep quality and duration | 30% | 30 points |
| Resting heart rate trend | 25% | 25 points |
| Heart rate variability / trend | 20% | 20 points |
| Activity load (steps) | 15% | 15 points |
| SpO2 wellness | 10% | 10 points |
| **Total** | 100% | **100 points** |

---

## Score Bands

| Band | Score Range | State |
|---|---|---|
| Excellent | 80–100 | `STRONG` |
| Good | 60–79 | `STABLE` |
| Below average | 40–59 | `SLIGHTLY_LOW` |
| Low | 0–39 | `NEEDS_REST` |
| Unavailable | — | `NO_DATA` |

`NO_DATA` is returned when fewer than 2 signals have usable data.

---

## Signal Calculation — Detail

### Signal 1 — Sleep (30 points)

```
Input:  sleepMinutes, sleepQuality
Output: 0–30 points

Scoring:
  Duration component (0–20 points):
    >= 480 min (8h)   → 20
    420–479 min (7h)  → 17
    360–419 min (6h)  → 12
    300–359 min (5h)  → 7
    < 300 min (< 5h)  → 3
    NULL              → 0 (signal unavailable)

  Quality component (0–10 points):
    GOOD    → 10
    FAIR    → 6
    POOR    → 2
    UNKNOWN → 5 (neutral)

Total sleep score = duration component + quality component (max 30)
```

---

### Signal 2 — Resting Heart Rate Trend (25 points)

```
Input:  restingHeartRate, baseline.restingHeartRate
Output: 0–25 points

Strategy:
  Compare today's resting HR to personal baseline average.
  Lower is generally better for resting HR.

  If baseline not ready: use safe default range (50–80 bpm)

Scoring (deviation from baseline):
  Within ±3 bpm of baseline average          → 25 (optimal)
  3–6 bpm above baseline                     → 18
  6–10 bpm above baseline                    → 12
  > 10 bpm above baseline                    → 5
  Below baseline (improving trend)           → 25
  NULL resting HR                            → use heart_rate fallback
  No data at all                             → 0 (signal unavailable)
```

---

### Signal 3 — Heart Rate Trend (20 points)

```
Input:  heartRate, baseline.heartRate
Output: 0–20 points

Strategy:
  Compare today's average HR to personal baseline.

Scoring:
  Within ±5 bpm of baseline average          → 20 (normal)
  5–10 bpm above baseline                    → 14
  10–15 bpm above baseline                   → 8 (elevated — possible stress)
  > 15 bpm above baseline                    → 3
  Below baseline                             → 20 (calm)
  NULL                                       → 0 (signal unavailable)
```

---

### Signal 4 — Activity Load / Steps (15 points)

```
Input:  steps, baseline.steps
Output: 0–15 points

Strategy:
  Activity should be in a balanced range — too high or too low both hurt recovery.

Scoring:
  If baseline not ready: use safe default range (4000–12000 steps)

  Within ±20% of baseline average             → 15 (balanced)
  0–3999 steps (very low activity)            → 8 (sedentary)
  Within 4000–baseline×1.2                    → 15
  baseline×1.2 to baseline×1.5               → 10 (slightly high load)
  > baseline×1.5                             → 5 (very high load)
  NULL                                        → 0 (signal unavailable)
```

---

### Signal 5 — SpO2 Wellness (10 points)

```
Input:  spo2
Output: 0–10 points

Scoring:
  >= 98%        → 10
  96–97%        → 8
  94–95%        → 5
  92–93%        → 2
  < 92%         → 0 (significant concern — no alarm language, just low score)
  NULL          → score not penalised (signal weight redistributed)
```

Note: If SpO2 is unavailable, its 10-point weight is redistributed proportionally to available signals. This prevents the score from being artificially low simply because the device does not measure SpO2.

---

## Weight Redistribution (Missing Signals)

When a signal is unavailable (NULL), its weight is redistributed proportionally.

```kotlin
fun redistributeWeights(availableSignals: List<SignalResult>): Map<Signal, Double> {
    val totalAvailableWeight = availableSignals.sumOf { it.signal.weight }
    return availableSignals.associate { signal ->
        signal.signal to (signal.signal.weight / totalAvailableWeight)
    }
}
```

Minimum rule: at least 2 signals must be available to produce a valid score. If fewer than 2, return `NO_DATA`.

---

## Baseline Logic

### First 7 Days — Safe Default Mode

```
Use population-safe reference ranges (see Data Models)
Score calculated against fixed ranges
Recovery state may be slightly inaccurate — acceptable for first week
User sees note: "Isopulse is learning your patterns"
```

### After 7 Days — Personal Baseline Mode

```
BaselineEngine computes rolling 7-day average, min, max per metric
Minimum 5 readings required for a metric to use personal baseline
RecoveryEngine uses personal baseline for deviation scoring
User experience significantly more accurate
```

### Baseline Update Strategy

```kotlin
// Run by BaselineEngine after each sync
fun updateBaseline(since: Long = sevenDaysAgo()) {
    val readings = vitalsRepository.getSince(since)
    for (metric in TRACKABLE_METRICS) {
        val values = readings.mapNotNull { it.getValue(metric) }
        if (values.size >= 5) {
            baselineRepository.upsert(
                metricName = metric,
                average = values.average(),
                min = values.min(),
                max = values.max(),
                dataPointCount = values.size
            )
        }
    }
}
```

---

## Recovery Engine — Full Pseudocode

```kotlin
fun calculate(input: RecoveryInput): RecoveryResult {
    val vitals = input.vitals
    val baseline = input.baseline
    val usePersonal = input.isBaselineReady

    // Calculate each signal
    val sleepScore    = calculateSleepSignal(vitals)       // 0–30
    val restHrScore   = calculateRestingHrSignal(vitals, baseline, usePersonal) // 0–25
    val hrScore       = calculateHeartRateSignal(vitals, baseline, usePersonal) // 0–20
    val stepsScore    = calculateStepsSignal(vitals, baseline, usePersonal)     // 0–15
    val spo2Score     = calculateSpo2Signal(vitals)        // 0–10 or null

    // Collect available signals
    val signals = listOfNotNull(
        sleepScore?.let { SignalResult(Signal.SLEEP, it) },
        restHrScore?.let { SignalResult(Signal.RESTING_HR, it) },
        hrScore?.let { SignalResult(Signal.HEART_RATE, it) },
        stepsScore?.let { SignalResult(Signal.STEPS, it) },
        spo2Score?.let { SignalResult(Signal.SPO2, it) }
    )

    // Minimum data check
    if (signals.size < 2) {
        return RecoveryResult(
            score = 0, state = RecoveryState.NO_DATA,
            reasons = listOf("Insufficient data"),
            timestamp = System.currentTimeMillis()
        )
    }

    // Redistribute weights and calculate final score
    val weights = redistributeWeights(signals)
    val totalScore = signals.sumOf { signal ->
        val normalised = signal.points.toDouble() / signal.signal.maxPoints
        normalised * (weights[signal.signal]!! * 100)
    }.toInt().coerceIn(0, 100)

    val state = when (totalScore) {
        in 80..100 -> RecoveryState.STRONG
        in 60..79  -> RecoveryState.STABLE
        in 40..59  -> RecoveryState.SLIGHTLY_LOW
        else       -> RecoveryState.NEEDS_REST
    }

    val reasons = buildReasonsList(signals, baseline)

    return RecoveryResult(
        score = totalScore,
        state = state,
        sleepComponent = sleepScore,
        restingHrComponent = restHrScore,
        heartRateComponent = hrScore,
        activityComponent = stepsScore,
        spo2Component = spo2Score,
        reasons = reasons,
        timestamp = System.currentTimeMillis()
    )
}
```

---

## Reason String Examples

These are used internally for debugging. They are not shown to users directly — the `InsightEngine` translates them into human language.

```
"Sleep duration above 7 hours"
"Resting HR within personal baseline"
"Heart rate elevated compared to baseline"
"Activity load balanced"
"SpO2 optimal"
"Resting HR elevated — may indicate stress or fatigue"
"Steps unusually high — high activity load"
"Sleep below 6 hours"
```
