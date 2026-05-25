# Isopulse — Feature Specifications

> Detailed breakdown of every V1 feature.

---

## Feature 1 — Recovery Status

### Purpose
Give users a single, instantly understandable summary of how their body is recovering today.

### States

| State | Score Range | Meaning |
|---|---|---|
| Strong | 80–100 | Body is recovering well — great day for activity |
| Stable | 60–79 | Recovery is normal — proceed as usual |
| Slightly Low | 40–59 | Recovery is below usual — consider lighter activity |
| Needs Rest | 0–39 | Body needs rest — prioritise sleep and recovery |
| No Data | N/A | Insufficient data to calculate — shown on first launch or after permission denial |

### Display Rules
- Always show exactly one state at a time
- Never show a numerical score to the user (score is internal only)
- Use a simple coloured indicator (not red/green for accessibility — use warm/cool palette)
- State label is the primary text — insight message is secondary

### Refresh Logic
- Recalculated every time WorkManager sync runs (30–60 min)
- Can be manually refreshed from Home screen
- Persisted to Room database — shown even if fresh data is unavailable

---

## Feature 2 — Persistent Notification

### Purpose
The primary product surface. Users should understand their recovery state at a glance without opening the app.

### Format

```
[App name]
[Friendly phrase] [emoji]  •  [Key metric]  •  [Secondary metric]
```

### Examples

```
Isopulse
Steady day 👌  •  HR 72  •  Sleep: Good
```

```
Isopulse
Easy today 🌙  Recovery may benefit from rest.
```

```
Isopulse
Nice comeback 💪  HR looking better today.
```

### Rules
- Maximum two lines total
- Maximum one emoji
- No numbers that require interpretation
- Must be readable without opening the app
- Updates silently (no sound, no vibration for routine updates)
- Persists across phone reboots via RECEIVE_BOOT_COMPLETED
- Special meaningful updates may use a brief vibration (once only)

### Notification Channels

| Channel | Purpose | Priority |
|---|---|---|
| Isopulse Status | Persistent daily status | Low (silent, always visible) |
| Isopulse Moments | Guardian Moments / notable events | Default (subtle sound once) |

---

## Feature 3 — Guardian Moments

### Purpose
Celebrate genuine positive patterns in the user's data — without fake praise or empty achievement badges.

### Trigger Conditions (V1)

| Moment Type | Trigger |
|---|---|
| Recovery Streak | 3+ days of Stable or Strong recovery |
| Sleep Consistency | Sleep timing within ±30 min for 4+ days |
| Heart Rate Improvement | Resting HR trending down for 5+ days |
| Activity Balance | Steps within healthy range for 5+ consecutive days |
| Comeback | Recovery improves after 2+ days of Slightly Low / Needs Rest |

### Display Rules
- Shown on Home screen as a card
- Also sent as a one-time notification (Moments channel)
- Not shown more than once per 24 hours
- Must represent a genuine pattern — not generated every day
- Uses warm, human language — not achievement badge language

### Examples

```
Nice consistency 👏
Recovery stayed steady this whole week.
```

```
Good pacing 👌
Your body handled the week well.
```

```
Smoother nights 🌙
Your sleep timing is getting steadier.
```

```
Solid comeback 💪
Recovery's bouncing back after a tough few days.
```

---

## Feature 4 — Emotional Insight Message

### Purpose
One human sentence that contextualises the user's recovery state in plain, warm language.

### Rules
- Exactly one sentence
- Maximum 12 words
- No numbers
- No clinical language
- Use "may" when uncertain ("Your body may enjoy a lighter evening")
- Never shame or judge
- Never diagnose

### Examples by State

**Strong:**
```
You're in good shape today.
Your body is handling things well.
Looking balanced — a good day ahead.
```

**Stable:**
```
Recovery's looking steady today.
Nothing unusual — a normal kind of day.
Your body is doing its usual thing.
```

**Slightly Low:**
```
Your body might enjoy a lighter evening.
Consider taking it a bit easier today.
Recovery's a little below usual — no big deal.
```

**Needs Rest:**
```
Today might be a good day to rest.
Your body seems to be asking for a slower pace.
Rest well tonight — recovery will bounce back.
```

---

## Feature 5 — Home Screen

### Purpose
A simple, clean dashboard for when users want more detail than the notification provides.

### Content (Top to Bottom)

```
1. Recovery status indicator (state label + coloured ring/bar)
2. Emotional insight message
3. Vitals row
   - Heart rate (bpm)
   - Sleep (hours or "Good / Fair / Poor")
   - Steps (count)
   - SpO2 (% if available)
4. Guardian Moment card (if active)
5. Last updated timestamp
6. Manual refresh button
```

### Rules
- No charts in V1
- No historical trend lines in V1
- All data displayed in plain language — no raw numbers without context
- SpO2 and respiratory rate hidden if unavailable (no placeholder shown)
- "No Data" state shown gracefully — not as an error

---

## Feature 6 — Settings Screen

### Content

```
Health
  - Health Connect permissions (opens Health Connect settings)
  - Connected data types (read-only display)

Notifications
  - Notifications enabled toggle
  - Notification tone (Calm / Friendly / Energetic / Minimal)
  - Sync interval (30 min / 1 hour / 2 hours)

Preferences
  - Calm Mode (suppress non-urgent notifications after 10 PM)

Privacy & Data
  - Delete all local data (with confirmation)
  - View privacy policy
  - Medical disclaimer

About
  - App version
  - Open-source licences
```

---

## Feature 7 — Onboarding

See [Onboarding Flow](../05_Design/Onboarding_Flow.md) for complete screen-by-screen specification.

### Summary
7-step sequence covering:
1. Welcome
2. Value proposition
3. Medical disclaimer
4. Health Connect explanation + permission
5. Notification permission
6. Battery optimisation guide
7. Launch

### Rules
- Cannot skip medical disclaimer
- Cannot skip Health Connect permission request (but can be denied — handled gracefully)
- Battery guide can be dismissed ("I'll do this later")
- Onboarding shown only once — skipped on subsequent launches
