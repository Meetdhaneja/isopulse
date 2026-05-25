# Isopulse — Security & Privacy

> How Isopulse handles user data, permissions, and legal obligations.

---

## Privacy Philosophy

Isopulse is built on a single guiding principle:

> **Your health data belongs to you. It never leaves your phone.**

This is not a marketing claim — it is an architectural decision. There is no backend. There is no cloud. There is no account. There is no data transmission of any kind in V1.

---

## Data Architecture

### What Isopulse Reads

| Data Type | Source | Purpose |
|---|---|---|
| Heart rate | Health Connect | Primary recovery signal |
| Resting heart rate | Health Connect | Recovery trend signal |
| SpO2 (blood oxygen) | Health Connect | Wellness signal |
| Steps | Health Connect | Activity load signal |
| Sleep session | Health Connect | Sleep quality signal |
| Respiratory rate | Health Connect | Optional recovery signal |

### What Isopulse Stores

| Data | Storage Location | Accessible to Other Apps? |
|---|---|---|
| Health readings | Room (internal storage) | No |
| Recovery results | Room (internal storage) | No |
| Guardian Moments | Room (internal storage) | No |
| Baseline metrics | Room (internal storage) | No |
| Notification history | Room (internal storage) | No |
| User settings | Room (internal storage) | No |

### What Isopulse Does NOT Do

```
✗ Send any data to any server
✗ Upload to cloud storage
✗ Share data with third parties
✗ Collect analytics or crash data (V1)
✗ Create a user account
✗ Require email, phone, or any personal identifier
✗ Write data back to Health Connect
✗ Access any data types beyond those listed above
✗ Access contacts, camera, microphone, location, or files
```

---

## Android Permissions — Justification

Every permission must be justified. Isopulse requests only what is strictly required.

| Permission | Why Required | When Requested |
|---|---|---|
| `POST_NOTIFICATIONS` | Required to show the persistent notification (Android 13+) | Onboarding step 5 |
| `FOREGROUND_SERVICE` | Required to run the persistent background service | Implicit; declared in manifest |
| `FOREGROUND_SERVICE_HEALTH` | Required by Android 14 for health-type foreground services | Implicit; declared in manifest |
| `RECEIVE_BOOT_COMPLETED` | Required to restart the service after phone reboot | Implicit; declared in manifest |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Required to request battery whitelist (used in battery guide) | Onboarding step 6 |
| Health Connect read permissions | Required to read each health data type from Health Connect | Onboarding step 4 |

**Permissions NOT requested:**

```
No location
No camera
No microphone
No contacts
No storage (external)
No SMS
No call logs
No Bluetooth direct (handled by companion apps)
```

---

## Health Connect Permission Model

Health Connect permissions are managed by the Health Connect platform, not Isopulse directly.

Key properties:
- User grants permissions through the Health Connect permission UI — not through Isopulse's own dialog
- User can revoke permissions at any time through Health Connect settings
- Isopulse checks for permissions before each read cycle — handles revocation gracefully
- Isopulse never requests write permissions
- Each data type requires a separate, individually grantable permission

---

## Data Retention Policy

| Data | Retention Period | Deletion Method |
|---|---|---|
| Vital readings | 30 days | Automatic purge; manual delete |
| Recovery results | 30 days | Automatic purge; manual delete |
| Guardian Moments | 90 days | Manual delete |
| Baseline metrics | 7 days (rolling) | Automatic; manual delete |
| Notification history | 7 days | Automatic; manual delete |
| User settings | Indefinite | Manual delete |

Automatic purge runs during each sync cycle as a maintenance task.

---

## User Data Deletion

Users can permanently delete all locally stored data from:

```
Settings → Privacy & Data → Delete all local data
```

This action:
1. Drops and recreates all Room database tables
2. Resets `user_settings` to defaults (except `medicalDisclaimerAccepted`)
3. Does NOT affect data in Health Connect (which Isopulse never wrote to)
4. Does NOT restart onboarding
5. Is irreversible — confirmed via explicit dialog

---

## Medical Disclaimer

This disclaimer must be accepted before the app functions. It is displayed during onboarding and accessible in Settings at all times.

```
MEDICAL DISCLAIMER

Isopulse is not a medical device and is not intended 
for medical use.

The information and insights provided by Isopulse 
are for general wellness awareness purposes only.

Isopulse does not diagnose, treat, cure, monitor, 
or prevent any disease, medical condition, or health 
problem.

The recovery scores, notifications, and insights 
provided by Isopulse are based on generalised 
patterns and personal trend data, and should not 
be interpreted as medical advice.

Do not use Isopulse to make medical decisions.

For any health concerns, symptoms, or questions 
about your wellbeing, please consult a qualified 
healthcare professional.

By continuing, you confirm that you understand and 
agree to these terms.
```

---

## Security Model

### Data at Rest

- Room database stored in Android's internal app storage
- Protected by Android's application sandbox
- Inaccessible to other applications without root access
- Not backed up to Google Drive by default (Android backup exclusion recommended)

To explicitly exclude database from Google Backup:

```xml
<application
    android:allowBackup="false"
    android:fullBackupContent="false">
```

Or use a `backup_rules.xml` to exclude the database file:

```xml
<full-backup-content>
    <exclude domain="database" path="isopulse.db" />
</full-backup-content>
```

### Data in Transit

There is no data in transit. No network requests are made in V1.

### Code Security

| Practice | Status |
|---|---|
| No hardcoded secrets | ✓ — no secrets exist in V1 |
| No third-party analytics SDKs | ✓ — none in V1 |
| No third-party ad SDKs | ✓ — none in V1 |
| ProGuard / R8 obfuscation | Enabled in release builds |
| Dependency versions pinned | Recommended — use `dependencies.lock` |

---

## Play Store Privacy Requirements

For Play Store submission, Isopulse must declare:

### Data Safety Section

| Question | Answer |
|---|---|
| Does your app collect or share user data? | No data is collected or shared |
| Does your app handle health or fitness data? | Yes — health and fitness data is read |
| Is health data encrypted in transit? | N/A — no data leaves the device |
| Is health data encrypted at rest? | Protected by Android sandbox |
| Can users request data deletion? | Yes — from Settings |

### Health Connect Declaration

Apps that use Health Connect must declare this in the Play Store listing and comply with Health Connect's developer policies, which require:
- A clear privacy policy
- A prominent disclosure of health data use
- No selling of health data
- No using health data for advertising

---

## Privacy Policy Requirements (V1)

A privacy policy URL is required for Play Store submission. The policy must cover:

```
1. What data is collected (health data types from Health Connect)
2. How data is used (local recovery score calculation only)
3. Where data is stored (on-device only)
4. Whether data is shared (it is not)
5. How users can delete their data (Settings → Delete all local data)
6. Contact information for privacy inquiries
7. Medical disclaimer
8. Effective date
```

---

## Compliance Considerations

| Area | Consideration |
|---|---|
| DPDP Act (India) | No personal data collected; minimal compliance obligation |
| GDPR (future EU expansion) | On-device-only architecture is GDPR-friendly by design |
| CCPA (future US expansion) | No data sold; no data shared; minimal compliance obligation |
| Health Connect policies | Must comply with Google's Health Connect developer policy |
| Play Store policies | Must comply with sensitive data and health app policies |

---

## Incident Response (V1)

Since Isopulse has no backend and no data transmission, the attack surface for a data breach is limited to:
- Physical device access (not in Isopulse's control)
- Malicious app with root access (not in Isopulse's control)

There are no servers to breach, no databases to leak, and no accounts to compromise.

In the event of a vulnerability discovered in the app code:
1. Release a patched version immediately
2. Notify users via Play Store update
3. Document the vulnerability and fix
