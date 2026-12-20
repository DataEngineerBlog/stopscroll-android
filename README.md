# StopScroll 🛡️

A **Google Play Store compliant**, **100% offline**, all-in-one Android anti-scroll app that **blocks YouTube Shorts, Instagram Reels, TikTok, Facebook Reels, Snapchat Spotlight, and browser `/shorts` or `/reels`** while **explicitly allowing regular YouTube videos, search, subscriptions, and DMs**.

Built by synthesizing the best features from **ScrollGuard, NoScroll, ShortBlocker, WallHabit, one sec, ScreenZen, Stay Focused, AppBlock, StayFree, Regain, Opal, and Freedom** into a single lightweight Jetpack Compose app with zero ads, zero tracking, and zero `INTERNET` permission.

---

## Features

- **Surgical YouTube Shorts Blocking (Normal Videos Allowed)**
  - Explicitly allowlists regular YouTube playback (`watch_player`, `next_gen_watch`, `watch_while_time_bar_view`, `youtube.com/watch`).
  - Blocks active Shorts players (`reel_player_page_container`, `reel_recycler`, `shorts_player`, `youtube.com/shorts`).
  - Does **not** falsely exit when scrolling past a Shorts shelf preview on the YouTube Home feed.
- **Multi-Platform Coverage**
  - YouTube Shorts · Instagram Reels · TikTok · Facebook Reels · Snapchat Spotlight · Reddit Watch · X / Twitter vertical video · Mobile Browsers (Chrome, Firefox, Brave, Edge).
- **4 Intervention Modes per Platform**
  - **Block All** — Immediate exit (`GLOBAL_ACTION_BACK`) or calm screen.
  - **One Reel Mode** — Watch 1 short intentionally; blocks on the very next scroll.
  - **Daily Quota** — Configurable daily short-video allowance (`1–25/day`).
  - **Mindful Pause** — *one sec*-style animated breathing orb (`4–15s`).
- **Friend-Shared DM Exception** — Optional single-reel allowance when opening an Instagram Reel directly from DMs.
- **Focus & Commitment Suite**
  - Built-in **Pomodoro / Deep Focus Timer** (`15 / 25 / 45 / 60 / 90 min`).
  - **Recurring Schedules** (Work Hours, Bedtime Wind-Down with overnight support, Morning Detox, custom windows).
  - **Strict Mode Lock** (`30m / 1h / 4h / 24h`) with *WallHabit*-style **Hold-to-Unlock (5s)**, **Grounding Phrase**, or **SHA-256 4-Digit PIN**.
  - **Daily Break Passes** & **Quick Settings Tile**.
- **On-Device Insights**
  - Blocked attempts, estimated time reclaimed, No-Scroll streak, 7-day bar chart, platform breakdown, peak trigger hour, and optional `UsageStatsManager` app-time comparison.

---

## Google Play Store Compliance

See [docs/PLAY_STORE_COMPLIANCE.md](docs/PLAY_STORE_COMPLIANCE.md) and [docs/PRIVACY_POLICY.md](docs/PRIVACY_POLICY.md):

- Targets **Android 16 (API 36)**, `minSdk 26`, full edge-to-edge UI.
- `android:isAccessibilityTool="false"` explicitly set.
- Mandatory **in-app Prominent Disclosure** before every Accessibility or Usage Access prompt.
- **Zero `INTERNET` permission** — impossible to collect or transmit user data.
- **No `QUERY_ALL_PACKAGES`** — uses explicit `<queries>` entries only.
- **No `SYSTEM_ALERT_WINDOW` overlays** and **no `BIND_DEVICE_ADMIN` lock-in**.
- **No unnecessary `specialUse` Foreground Service**.

---

## Architecture & Tech Stack

- **Kotlin 2.2.20** · **Jetpack Compose (BOM 2025.12.00)** · **Material 3** · **Navigation Compose**
- **Room 2.8.0** (local event & focus session storage) · **DataStore Preferences 1.1.7**
- **Gradle 8.13** · **AGP 8.13.0** · **KSP 2.2.20-2.0.3**
- Pure-Kotlin decoupled detection & rule engines (`FeedDetector`, `RuleEngine`, `ScheduleEvaluator`) with JVM unit tests.

```
app/src/main/java/com/stopscroll/app/
├── core/
│   ├── detection/   # NodeSnapshot, PlatformSignatures, FeedDetector
│   ├── engine/      # RuleEngine, ScheduleEvaluator
│   ├── security/    # PinHasher (local SHA-256)
│   └── usage/       # Optional UsageStatsHelper
├── data/
│   ├── db/          # Room Entities, DAOs, StopScrollDatabase
│   ├── model/       # Platform, BlockingMode, PlatformRule, BlockSchedule
│   └── prefs/       # PreferencesRepository (DataStore)
├── service/         # StopScrollAccessibilityService, StopScrollTileService
└── ui/              # Material 3 theme, Disclosures, Friction Challenges, 6 screens
```

---

## Build & Test

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Run Android Lint checks
./gradlew lintDebug
```

> **Note for sideloaded testing (Android 13–16):** Android blocks Accessibility toggles for non-Play APKs by default. Open **App Info → ⋮ → Allow restricted settings**, then enable StopScroll under **Accessibility**. Apps installed from Google Play do not hit this prompt.

## License

MIT — see [LICENSE](LICENSE).
