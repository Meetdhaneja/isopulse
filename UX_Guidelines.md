# Isopulse — UX & Tone Guidelines

> The rules that make Isopulse feel like a supportive friend, not a medical app.

---

## 1. Tone of Voice

Isopulse speaks like a calm, knowledgeable friend who happens to understand health — not like a doctor, not like a fitness coach, and not like a machine.

### Use These Words and Qualities

```
Simple        Warm          Energetic (when deserved)
Friendly      Short         Human
Supportive    Honest        Grounding
```

### Never Use These

```
Clinical      Scary         Judgmental
Complex       Demanding     Fake-motivational
Technical     Alarming      Passive-aggressive
```

---

## 2. Language Rules

### Rule 1 — Short sentences
Maximum 12 words per insight message. Notifications: maximum 2 lines.

**Good:** "Your body might enjoy a lighter evening."  
**Bad:** "Your recovery score of 42 indicates that your body has not fully recovered from recent activity and you should consider reducing exercise intensity today."

---

### Rule 2 — Use "may" for uncertainty
Never state something as fact if it is inferred.

**Good:** "Your body may need a bit more rest tonight."  
**Bad:** "You are not recovering properly."

---

### Rule 3 — No numbers without context
Raw numbers confuse and worry users.

**Good:** "Sleep looking good 🌙"  
**Bad:** "Sleep: 6h 42m — 18 min below average"

---

### Rule 4 — Positive framing even for bad states

**Good:** "Rest well tonight — recovery will bounce back."  
**Bad:** "Recovery critically low. Avoid strenuous activity."

---

### Rule 5 — Never shame
No comparisons to goals, averages, or other users.

**Good:** "A lighter day might suit you today."  
**Bad:** "You're 20% below your weekly step goal."

---

### Rule 6 — Never diagnose
Isopulse is not a medical device. It must never imply medical causation.

**Good:** "Your body seems to want a slower pace today."  
**Bad:** "Low HRV detected — possible overtraining or illness."

---

## 3. Emoji Usage

Emoji are allowed and encouraged — they add warmth without adding words.

### Approved Emoji Set

| Emoji | Context |
|---|---|
| 👌 | Steady, good, stable |
| 💪 | Strong recovery, comeback |
| 🌙 | Rest needed, night time, sleep |
| 👏 | Guardian Moment, achievement |
| ✨ | Something positive and notable |
| 🙏 | Rest and recovery |

### Rules
- Maximum one emoji per notification
- One emoji per insight message on the home screen
- Never use ❌ ⚠️ 🚨 or any alarm-style emoji
- Never use emoji that imply medical urgency

---

## 4. Notification Copy Guidelines

### Structure
```
Line 1: [Tone phrase] [emoji]
Line 2: [One supporting detail or context]
```

### Templates

**Strong:**
```
Looking great today 👌
HR and sleep are both on point.
```

**Stable:**
```
Steady day 👌
Recovery's holding up well.
```

**Slightly Low:**
```
Easy today 🌙
Your body may enjoy a lighter pace.
```

**Needs Rest:**
```
Rest day 🙏
Your body's asking for a slower pace today.
```

**Guardian Moment:**
```
Small win 👏
Your sleep timing is getting steadier.
```

---

## 5. Empty States

### No Data Available
```
Heading:    No reading yet
Body:       Isopulse is waiting for your wearable to sync.
            This usually happens within the next hour.
CTA:        Refresh
```

### Health Connect Not Connected
```
Heading:    Connect your health data
Body:       Isopulse needs Health Connect to read your wearable data.
CTA:        Connect Health Connect
```

### Permissions Denied
```
Heading:    Health data access needed
Body:       Isopulse can't read your data without permission.
            You can update this anytime in settings.
CTA:        Open Settings
```

---

## 6. Screen Design Principles

### Principle 1 — One thing at a time
Each screen has one primary action. Users should never be confused about what to do next.

### Principle 2 — White space is intentional
Dense layouts create anxiety. Generous spacing creates calm.

### Principle 3 — No charts in V1
Charts require interpretation. Plain language does not. Use words.

### Principle 4 — Colour encodes emotion, not data
Colour is used to make states feel different — not to visualise numbers.

| State | Colour Feel |
|---|---|
| Strong | Warm amber / energetic |
| Stable | Calm teal / balanced |
| Slightly Low | Soft blue / gentle |
| Needs Rest | Muted purple / quiet |
| No Data | Neutral grey |

### Principle 5 — Typography hierarchy is simple
```
Primary:    Recovery state label    (large, bold)
Secondary:  Insight message         (regular, readable)
Tertiary:   Vitals row              (small, quiet)
```

---

## 7. Interaction Principles

### Principle 1 — No confirmation dialogs for safe actions
Users should not be interrupted for routine actions like refreshing data.

### Principle 2 — Confirmation required for destructive actions
Deleting local data: requires explicit confirmation with clear consequences explained.

### Principle 3 — Feedback is immediate
Every tap, every refresh, every state change should have immediate visual feedback — no silent waits.

### Principle 4 — Background work is invisible
Users should never see loading spinners for background sync. Data arrives quietly.

---

## 8. Accessibility

| Requirement | Standard |
|---|---|
| Text contrast | WCAG AA minimum |
| Touch targets | Minimum 48dp |
| Content descriptions | All icons and images have content descriptions |
| Dynamic text size | Support Android font scale settings |
| Colour alone | Never used as the only differentiator between states |
