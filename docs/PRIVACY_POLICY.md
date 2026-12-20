# Privacy Policy — StopScroll

**Effective Date:** December 20, 2026

StopScroll ("the App") is built to help you block short-form video feeds while keeping your privacy 100% intact.

## 1. Zero Data Collection or Sharing
StopScroll does **not** collect, transmit, sell, or share any personal or sensitive user data. The App intentionally omits the `android.permission.INTERNET` permission, making it technically impossible for StopScroll to send information over the internet.

## 2. How the AccessibilityService API Is Used
StopScroll uses Android's `AccessibilityService` API solely after you read and accept the in-app **Prominent Disclosure** and manually enable the service in Android Settings.
- **Purpose:** Detect when you open user-selected short-form video feeds (YouTube Shorts, Instagram Reels, TikTok, Facebook Reels, Snapchat Spotlight, Reddit Watch, X vertical video, and browser `/shorts` or `/reels` URLs) and perform deterministic actions such as pressing Back or opening a local mindful pause screen.
- **Preserved Content:** Regular YouTube video players, search, subscriptions, and Instagram Direct Messages remain accessible.
- **What Is NOT Read:** StopScroll never captures passwords, private messages, comments, form inputs, keystrokes, or screenshots. View IDs are evaluated strictly in volatile memory and discarded immediately.
- **Tool Classification:** StopScroll is a self-control utility (`isAccessibilityTool="false"`), not an accessibility tool for disabilities.

## 3. Optional Usage Access (`PACKAGE_USAGE_STATS`)
If you explicitly opt in via the in-app Usage Access disclosure, StopScroll queries Android's `UsageStatsManager` locally to show daily foreground durations for supported apps alongside your blocked counts inside the **Insights** tab.

## 4. Package Visibility
StopScroll does **not** use `QUERY_ALL_PACKAGES`. It declares targeted `<queries>` entries only for the specific supported social and browser apps listed in the app.

## 5. Local Storage & Data Deletion
Your preferences, rules, schedules, focus session history, blocked counts, and optional SHA-256 PIN hash are stored exclusively on your device using Android `DataStore` and `Room`. You can permanently delete all local history at any time via **Settings → Clear Local History & Stats** or by uninstalling the app.

## 6. Contact
For questions or issues, open an issue in the StopScroll GitHub repository.
