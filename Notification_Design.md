# Isopulse — Notification Design

> Complete reference for all notification templates, rules, and copy.

---

## Notification Philosophy

The notification is the product. Every person who installs Isopulse will see the notification every day. Most of them will never open the app.

This means the notification must:
- Be readable in under 3 seconds
- Make the user feel something positive
- Never create anxiety or confusion
- Work independently without the app

---

## Notification Anatomy

```
┌─────────────────────────────────────────────┐
│  [Isopulse icon]  Isopulse                  │
│  Looking great today 💪                     │  ← Title
│  HR 68 bpm · Sleep: Good · Steady           │  ← Body
└─────────────────────────────────────────────┘
```

**Title:** Emotional phrase + emoji  
**Body:** One or two supporting data points  
**Icon:** App notification icon (monochrome, small)  
**Action:** Tap → opens Home screen  

---

## Persistent Status Notification — All Templates

### STRONG Recovery

```
Template A:
Title: "Looking great today 💪"
Body:  "HR {bpm} · Sleep: Good"

Template B:
Title: "Strong recovery today 💪"
Body:  "Your body is in good shape."

Template C:
Title: "Solid day 👌"
Body:  "HR {bpm} · {steps} steps · Recovery on point."
```

---

### STABLE Recovery

```
Template A:
Title: "Steady day 👌"
Body:  "HR {bpm} · Sleep: {quality}"

Template B:
Title: "All balanced today 👌"
Body:  "Recovery holding steady."

Template C:
Title: "Normal day 👌"
Body:  "HR {bpm} · Everything looking usual."
```

---

### SLIGHTLY_LOW Recovery

```
Template A:
Title: "Easy today 🌙"
Body:  "Recovery a little lower. Lighter pace may help."

Template B:
Title: "Quieter day 🌙"
Body:  "Body might appreciate a lighter evening."

Template C:
Title: "Lighter day 🙏"
Body:  "HR {bpm} · Recovery slightly below usual."
```

---

### NEEDS_REST Recovery

```
Template A:
Title: "Rest day 🙏"
Body:  "Body's asking for a slower pace today."

Template B:
Title: "Easy one today 🌙"
Body:  "Recovery's low. Rest will help it bounce back."

Template C:
Title: "Take it easy 🙏"
Body:  "Your body may need more rest today."
```

---

### COMEBACK (State improving after low days)

```
Template A:
Title: "Nice comeback 💪"
Body:  "Recovery's improving again."

Template B:
Title: "Bouncing back 💪"
Body:  "Recovery's on the rise. Good sign."

Template C:
Title: "Getting better ✨"
Body:  "Recovery trending up after a few quieter days."
```

---

### NO_DATA

```
Template A:
Title: "Isopulse"
Body:  "Waiting for your wearable to sync…"

Template B:
Title: "Isopulse"
Body:  "No reading yet. Should arrive soon."
```

---

## Guardian Moment Notifications

Guardian Moments are sent as a separate notification on the `isopulse_moments` channel — subtle, one-time, auto-dismissed.

### Recovery Streak

```
Title: "Nice consistency 👏"
Body:  "Recovery stayed steady all week."

Title: "Solid week 👌"
Body:  "Recovery's been holding strong for 3+ days."
```

### Sleep Consistency

```
Title: "Smoother nights 🌙"
Body:  "Your sleep timing is getting steadier."

Title: "Better sleep pattern ✨"
Body:  "Sleep schedule is looking more consistent."
```

### HR Improvement

```
Title: "Heart's happy 💪"
Body:  "Resting heart rate trending lower — a good sign."

Title: "Steady pulse ✨"
Body:  "Resting HR has been improving this week."
```

### Activity Balance

```
Title: "Good pacing 👌"
Body:  "Your body handled the week's activity well."

Title: "Balanced week ✨"
Body:  "Activity load has been just right."
```

### Comeback

```
Title: "Solid comeback 💪"
Body:  "Recovery's bouncing back after a tough few days."

Title: "Back on track ✨"
Body:  "Recovery improving again — nice."
```

---

## Tone Variants

Every notification is filtered by the user's selected tone.

### CALM Tone Modifications

- Remove exclamation marks
- Reduce emoji to minimal or none
- Use quieter verbs ("may", "seems", "perhaps")

Example:
```
Default: "Looking great today 💪"
Calm:    "Recovery's looking steady today."
```

### ENERGETIC Tone Modifications

- Keep emoji
- Use stronger affirmations
- More direct language

Example:
```
Default: "Steady day 👌"
Energetic: "Solid day 👌 Recovery's looking good."
```

### MINIMAL Tone Modifications

- Remove all emoji
- Plain text only
- Keep under one line

Example:
```
Default:  "Looking great today 💪"
Minimal:  "Recovery strong today."
```

---

## Copy Rules (Non-Negotiable)

| Rule | Example of Violation | Correct Version |
|---|---|---|
| Never use medical language | "HRV deficit detected" | "Recovery's a little lower" |
| Never diagnose | "Signs of overtraining" | "Your body may want a lighter day" |
| Never use "low" without softening | "Low recovery" | "Recovery a little lower than usual" |
| Never use alarmist emoji | ⚠️ ❌ 🚨 | 🌙 🙏 👌 |
| Never exceed 2 lines | 3-line notification body | Max 1 line body |
| Never use jargon | "Parasympathetic activity suppressed" | "Body needs rest" |
| Never shame step count | "Only 2,000 steps today" | (don't mention low steps negatively) |
| Always use "may" for uncertainty | "You need rest" | "Your body may need rest" |

---

## Notification Frequency Rules

| Type | Frequency Cap |
|---|---|
| Persistent status update | Continuous (updated silently, no sound) |
| Guardian Moment | Max 1 per 24 hours |
| Non-silent notification | Max 2 per 4-hour window |
| Calm Mode (10 PM–7 AM) | Only silent updates allowed |

---

## Data Formatting in Notifications

| Data Point | Format |
|---|---|
| Heart rate | "{value} bpm" — e.g. "72 bpm" |
| SpO2 | "{value}%" — e.g. "98%" |
| Steps | "{count}" with comma — e.g. "8,420" |
| Sleep | Qualitative: "Good / Fair / Poor" — never raw minutes |
| Resting HR | Not shown in notification (too confusing) |
| Respiratory rate | Not shown in notification |

---

## Notification Channel Settings

| Channel ID | Name | Importance | Sound | Vibration | Lockscreen |
|---|---|---|---|---|---|
| `isopulse_status` | Isopulse Status | LOW | None | None | Show |
| `isopulse_moments` | Isopulse Moments | DEFAULT | Soft | Subtle | Show |
