# StopScroll — Google Play Store Compliance Guide

This document maps every 2026 Google Play Store policy requirement directly to StopScroll's implementation and provides ready-to-use declaration text for the Google Play Console.

---

## 1. Technical Compliance Matrix

| Policy Requirement | Status | Evidence in Code |
| --- | --- | --- |
| **Target API Level (2026)** | API 36 (Android 16) | `app/build.gradle.kts` (`targetSdk = 36`, `minSdk = 26`) |
| **Edge-to-Edge UI (Android 15/16)** | Enabled | `enableEdgeToEdge()` in `MainActivity.kt` and `InterventionActivity.kt` |
| **`isAccessibilityTool` Flag** | Explicitly `false` | `res/xml/accessibility_service_config.xml` (`android:isAccessibilityTool="false"`) |
| **In-App Prominent Disclosure** | Implemented | `AccessibilityDisclosureDialog` & `UsageStatsDisclosureDialog` shown **before** launching system settings |
| **No `INTERNET` Permission** | Omitted | `AndroidManifest.xml` — zero network calls possible |
| **No `QUERY_ALL_PACKAGES`** | Omitted | `AndroidManifest.xml` uses explicit `<queries>` entries only |
| **No `SYSTEM_ALERT_WINDOW`** | Omitted | Uses `GLOBAL_ACTION_BACK` + standard `InterventionActivity` |
| **No `BIND_DEVICE_ADMIN`** | Omitted | Strict Mode uses voluntary Hold/Phrase/PIN friction only |
| **No Unnecessary Foreground Service** | Omitted | Zero `specialUse` FGS policy risk |
| **Narrow Accessibility Scope** | Enforced | `packageNames` filtered in XML; `AccessibilityNodeAdapter` ignores messages, passwords, and non-URL text |
| **Manual User Activation** | Enforced | No attempt to auto-enable Accessibility (`WRITE_SECURE_SETTINGS` omitted); persistent in-app checklist + step-by-step dialog + brief guiding Toast guide the user until enabled |

---

## 2. Play Console Declarations (Copy-Paste Ready)

### A. AccessibilityService API Declaration
Go to **Play Console → App content → Accessibility API**:

- **Is your app an accessibility tool?** → **No**
- **Core functionality / User benefit:**
  > StopScroll is a digital wellbeing and self-control application that helps users stop compulsive short-form video scrolling (YouTube Shorts, Instagram Reels, TikTok, Facebook Reels, Snapchat Spotlight, and mobile browser `/shorts` or `/reels` pages) while keeping regular YouTube long-form videos, search, subscriptions, and private messages accessible.
- **Why can't you use another API?**
  > Android does not provide a public API for third-party digital wellbeing apps to distinguish a YouTube Shorts feed from a regular YouTube video player or an Instagram Reels feed from Instagram DMs inside native apps. `AccessibilityService` is the only OS-supported mechanism to deterministically detect those short-form feed container view IDs and trigger a user-requested Back action or mindful pause screen.
- **Does it collect or share personal/sensitive user data?**
  > **No.** StopScroll has NO `INTERNET` permission. Container view IDs, selected tab labels, and browser URL bar strings are inspected purely in memory and never logged, stored, or transmitted off-device.

### B. Required Review Demo Video (YouTube Unlisted Link)

A real **41-second, 1080×2424 screen recording** captured on a Pixel 9a emulator is included at [`docs/media/stopscroll_play_store_demo.mp4`](media/stopscroll_play_store_demo.mp4). It demonstrates:
1. Fresh install launching `OnboardingScreen` (Slides 1–3).
2. Tapping **Review Disclosure & Enable** to open the **Accessibility Service Disclosure** popup (held for 6.5s so reviewers can read every line).
3. Tapping **Agree & Open Settings**, opening **StopScroll Feed Blocker** under **Accessibility → Downloaded apps**, toggling it ON, and tapping **Allow**.
4. Returning to **StopScroll Home** showing **Shield Active** (`✓ Normal YT Allowed`), followed by **Rules**, **Focus**, **Insights**, and the **Google Play Compliance Summary** in **Settings**.

> **Optional final clip before Play Store submission:** Append a ~10-second clip recorded on a physical phone signed into YouTube showing a normal long-form video playing uninterrupted, then tapping **Shorts** and being exited back out. Upload the combined MP4 as **Unlisted** on YouTube and paste the link into the Play Console Accessibility declaration form.

### C. Data Safety Form
- **Does your app collect or share any required user data types?** → **No**
- **Is all data processed ephemerally / locally on-device?** → **Yes** (no network permission declared)
- **Can users delete their data?** → **Yes** (Settings → Clear Local History & Stats, or uninstall)
