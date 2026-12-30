# Needora

**Needora** is a native Android relief-support application planned with **Kotlin**, **Jetpack Compose**, and **Android Studio**. This repository tracks the project documentation, architecture overview, and prompt specifications in [`PROMPTS.md`](PROMPTS.md).

## Project Details

| Item | Details |
| --- | --- |
| **App Name** | Needora |
| **Category** | Relief-Support / Aid Coordination |
| **Platform** | Native Android |
| **Language** | Kotlin |
| **UI Toolkit** | Jetpack Compose (Material 3) |
| **IDE** | Android Studio |
| **Current Status** | Specification & prompt collection (Android source code pending) |

### Planned Highlights
- Clean, modern relief-support themed color palette and UI
- Splash screen with app logo, name, tagline, and smooth launch transition
- End-user workflow for browsing, requesting, and tracking relief support

---

## Application Flowchart

```mermaid
flowchart TD
    A["App Launch"] --> B["Splash Screen (Logo, Name, Tagline)"]
    B --> C{"Authenticated?"}
    C -- "No" --> D["Onboarding / Sign In / Sign Up"]
    D --> E["End User Home Dashboard"]
    C -- "Yes" --> E
    E --> F["Browse Relief Resources & Services"]
    E --> G["Submit Help / Relief Request"]
    E --> H["Track Active Requests & Status"]
    E --> I["Emergency Contacts & Announcements"]
    F --> J["Resource Details & Availability"]
    G --> K["Request Confirmation"]
    K --> H
    H --> L["Status Updates & Notifications"]
    E --> M["Profile & Settings"]
```

---

## End User Module

The **End User Module** provides the core experience for individuals seeking relief support and updates:

1. **Launch & Onboarding**
   - Displays the Needora splash screen with branding and a smooth launch transition.
   - Guides new users through quick account setup or sign-in.

2. **Home Dashboard**
   - Surfaces quick actions for requesting aid, checking active requests, and viewing urgent relief alerts.
   - Uses a clear, accessible relief-support color palette for readability under stress.

3. **Browse Relief Resources**
   - Lets users discover available support categories (such as essentials, shelter, medical aid, or local centers).
   - Shows details, availability, and location/contact information for each resource.

4. **Submit Relief Request**
   - Structured form allowing users to describe their need, urgency, and contact/location details.
   - Validates inputs and provides clear confirmation once submitted.

5. **Request Tracking & Notifications**
   - Lists submitted requests with current status progression.
   - Keeps users informed of updates and important relief announcements.

6. **Profile & Support Settings**
   - Manage personal contact information, notification preferences, and emergency contacts.
   - Sign out or update account details securely.

---

## Repository Contents

- [`README.md`](README.md) — Project overview, application flowchart, and end-user module specification.
- [`PROMPTS.md`](PROMPTS.md) — Ordered prompt log used to plan and build Needora (currently containing Prompts 1–2 of 25).
