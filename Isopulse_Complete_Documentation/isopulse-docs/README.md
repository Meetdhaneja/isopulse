# Isopulse — Master Documentation Index

> **Version:** 1.0 — Pre-Build Blueprint  
> **Classification:** Internal — Confidential  
> **Last Updated:** 2025  

---

## What Is Isopulse?

**Isopulse is an Android-first ambient recovery companion that reads wearable data through Health Connect, understands recovery patterns, and delivers simple, energetic, emotionally supportive guidance.**

Core promise:

> *Feel more in tune with your body — without stress, charts, or overthinking.*

---

## Document Index

### 01 — Executive

| Document | Description |
|---|---|
| [Executive Summary](./01_Executive/Executive_Summary.md) | One-page product brief for leadership and investors |
| [Product North Star](./01_Executive/Product_North_Star.md) | Vision, philosophy, and success definition |

---

### 02 — Product

| Document | Description |
|---|---|
| [PRD — Product Requirements Document](./02_Product/PRD.md) | Full product scope, user problems, V1 features |
| [Feature Specifications](./02_Product/Feature_Specifications.md) | Detailed breakdown of every V1 feature |
| [UX Guidelines](./02_Product/UX_Guidelines.md) | Tone, language, and emotional design rules |

---

### 03 — Technical

| Document | Description |
|---|---|
| [TRD — Technical Requirements Document](./03_Technical/TRD.md) | Stack, permissions, modules, dependencies |
| [System Architecture](./03_Technical/System_Architecture.md) | Complete architecture layers and data flows |
| [Database Design](./03_Technical/Database_Design.md) | Room tables, schemas, relationships |

---

### 04 — Engineering

| Document | Description |
|---|---|
| [Data Models](./04_Engineering/Data_Models.md) | All Kotlin data classes and enums |
| [Recovery Engine](./04_Engineering/Recovery_Engine.md) | Scoring logic, formula, bands, baseline |
| [Notification Engine](./04_Engineering/Notification_Engine.md) | Personality engine, tone rules, output logic |
| [Module Specifications](./04_Engineering/Module_Specifications.md) | Every module's responsibility and interface |

---

### 05 — Design

| Document | Description |
|---|---|
| [Screen Flows](./05_Design/Screen_Flows.md) | All screens, states, and navigation |
| [Onboarding Flow](./05_Design/Onboarding_Flow.md) | Step-by-step first launch sequence |
| [Notification Design](./05_Design/Notification_Design.md) | All notification templates and examples |

---

### 06 — Operations

| Document | Description |
|---|---|
| [Build Plan](./06_Operations/Build_Plan.md) | 4-week sprint plan with deliverables |
| [Testing Plan](./06_Operations/Testing_Plan.md) | Functional, device, and edge case testing |
| [Security & Privacy](./06_Operations/Security_Privacy.md) | Privacy model, data handling, disclaimers |

---

## Product at a Glance

```
Platforms      Android (API 26+)
Language       Kotlin
UI             Jetpack Compose
Health API     Health Connect
Storage        Room (local only)
Background     WorkManager + Foreground Service
Architecture   MVVM + Clean Architecture
Backend        None (V1 is fully offline)
```

---

## V1 Scope Boundary

**In scope:**
- Health Connect data reading (HR, SpO2, Sleep, Steps)
- Local recovery score generation
- Persistent emotional notification
- Onboarding, Home, Settings screens
- Guardian Moments (small wins)

**Out of scope (V1):**
- Backend, login, cloud sync
- AI chatbot
- Payments
- Wear OS native app
- Social or leaderboard features

---

*Isopulse is not a medical device. It does not diagnose, treat, cure, or prevent any condition.*
