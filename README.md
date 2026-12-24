<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/images/jerrygram-banner-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset="docs/images/jerrygram-banner-light.svg">
    <img alt="Jerrygram — Cherrygram with real-time native Android Liquid Glass" src="docs/images/jerrygram-banner-dark.svg" width="100%">
  </picture>
</p>

<h1 align="center">Jerrygram</h1>

<p align="center">
  <strong>Get real-time iOS-style Liquid Glass across Cherrygram's navigation bars, menus, sliders, sheets, dialogs, FABs, and toasts — zero custom shaders, zero Compose bloat, full fidelity on Android 15 Go Edition.</strong>
</p>

<p align="center">
  <a href="https://github.com/sanjibxdas/Jerrygram/releases/latest"><img src="https://img.shields.io/github/v/release/sanjibxdas/Jerrygram?label=release&color=0ea5e9" alt="Latest release"></a>
  <a href="https://github.com/sanjibxdas/Jerrygram/actions/workflows/build-release-apk.yml"><img src="https://img.shields.io/github/actions/workflow/status/sanjibxdas/Jerrygram/build-release-apk.yml?label=APK%20build" alt="Release APK build status"></a>
  <a href="https://github.com/sanjibxdas/Jerrygram/releases"><img src="https://img.shields.io/github/downloads/sanjibxdas/Jerrygram/total?label=downloads&color=6366f1" alt="Total APK downloads"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20%7C%20AGSL%20API%2033--35-0d9488" alt="Android 7.0+ with AGSL pipeline on API 33 to 35">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0--or--later-475569" alt="License: GPL-3.0-or-later"></a>
</p>

<p align="center">
  <a href="https://github.com/sanjibxdas/Jerrygram/releases/latest"><strong>⬇ Download Release APK</strong></a> ·
  <a href="#liquid-glass-surfaces">Surfaces</a> ·
  <a href="#quick-install">Install</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="JERRYGRAM_LIQUID_GLASS.md">Integration Notes</a> ·
  <a href="#faq--troubleshooting">FAQ</a>
</p>

---

## Why Jerrygram?

Upstream [Cherrygram](https://github.com/arslan4k1390/Cherrygram) uses Telegram's classic Java `View`/`Canvas` UI (~82 MB Java, no Jetpack Compose), and low-RAM presets silently disable blur and Liquid Glass on budget phones.

- **Real pre-built Liquid Glass:** Powered strictly by native Android `View` libraries (`QWEA0/Liquid-Glass-Android` and `styropyr0/Prismal`) — no hand-rolled shaders and no Compose rewrite.
- **Zero Android 15 Go downgrade:** `GlassAccessibilityMode.FORCE_FULL` plus updated `LiteMode`, `SharedConfig`, and `GlassEngine` gates keep full refraction, dispersion, and blur active even on low-RAM Go Edition devices.
- **Lean runtime pipeline:** Single-pass AGSL `RenderEffect` on Android 13–15+ delivers real-time SDF refraction with zero extra bitmap readback and ~0.06 ms CPU record cost per frame.

---

## Liquid Glass Surfaces

| UI Surface | Pre-Built Component | Implementation |
| :--- | :--- | :--- |
| **Bottom Navigation & Search Pill** | `LiquidGlassView` + `ScrollEdgeBlurView` | [`MainTabsActivity.java`](TMessagesProj/src/main/java/org/telegram/ui/MainTabsActivity.java) sampling sibling `viewPager` |
| **Top ActionBar / Headers** | `LiquidGlassView` | [`ActionBar.java`](TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ActionBar.java) attached in `setupGlass()` |
| **Popup, Context & Submenus** | Cross-window `LiquidGlassView` | [`ActionBarPopupWindow.java`](TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ActionBarPopupWindow.java) synced with fade alpha |
| **Menu Sliders & SeekBars** | Translucent glass + sliding `LiquidGlassView` thumb | [`ActionBarMenuSlider.java`](TMessagesProj/src/main/java/org/telegram/ui/ActionBar/ActionBarMenuSlider.java) & [`SeekBarView.java`](TMessagesProj/src/main/java/org/telegram/ui/Components/SeekBarView.java) |
| **Floating Action Buttons** | `LiquidGlassView` (`CLEAR` / `REGULAR`) | [`FragmentFloatingButton.java`](TMessagesProj/src/main/java/org/telegram/ui/Components/FragmentFloatingButton.java) |
| **Bottom Sheets** | Top-rounded cross-window `LiquidGlassView` | [`BottomSheet.java`](TMessagesProj/src/main/java/org/telegram/ui/ActionBar/BottomSheet.java) invalidated live on drag |
| **Alert Dialogs** | Cross-window `LiquidGlassView` wrapper | [`AlertDialog.java`](TMessagesProj/src/main/java/org/telegram/ui/ActionBar/AlertDialog.java) |
| **Toasts & Bulletins** | `LiquidGlassView` + `LiquidGlassToast` | [`Bulletin.java`](TMessagesProj/src/main/java/org/telegram/ui/Components/Bulletin.java) & [`JerrygramGlass.java`](TMessagesProj/src/main/java/org/telegram/utils/glass/JerrygramGlass.java) |

### Library Stack

| Library | Coordinate | Status | Role |
| :--- | :--- | :---: | :--- |
| **[QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)** | `com.github.QWEA0:liquidglass:v2.0.11` | Active | Primary single-pass AGSL `RenderEffect` engine (`minSdk 24`, prebuilt `arm64-v8a`/`armeabi-v7a` `.so`, zero bitmap readback) |
| **[styropyr0/Prismal](https://github.com/styropyr0/Prismal)** | `com.github.styropyr0:Prismal:v1.0.9` | Active | Pre-built OpenGL ES 2.0 interactive controls (`PrismalSwitch`, `PrismalSlider`, `PrismalIconButton`, `PrismalTabBar`) guarded at API 25+ for focal use |
| **[QmDeve/AndroidLiquidGlassView](https://github.com/QmDeve/AndroidLiquidGlassView)** | `v1.1.0` | Deferred | Requires `minCompileSdk=37`, Java 21 bytecode, and `dynamicanimation:1.1.0` (conflicts with Telegram's pinned `1.0.0`) |
| **[NEORUAA/Glasmio](https://github.com/NEORUAA/Glasmio)** | `v0.1.7` | Not used | Jetpack Compose-only (`minSdk 31`, `compileSdk 37.1`, Java 21) — incompatible with Cherrygram's Java View UI |

---

## Quick Install

1. Open **[GitHub Releases](https://github.com/sanjibxdas/Jerrygram/releases/latest)** (or the latest artifact in **[Actions](https://github.com/sanjibxdas/Jerrygram/actions/workflows/build-release-apk.yml)**).
2. Download the standalone APK matching your device:
   - `arm64-v8a` — most modern Android 9–15 phones (smallest size)
   - `armeabi-v7a` — 32-bit / entry-level Android Go devices
   - `universal` — works on both ABIs
3. Enable **Install unknown apps** for your browser or file manager, then install.

> [!IMPORTANT]
> Jerrygram keeps the upstream application ID (`uz.unnarsx.cherrygram`) for compatibility, so Android will reject installing it over an official Cherrygram build signed with a different key. Uninstall any conflicting build first if you see *"App not installed as package conflicts"*.

---

## Architecture

```mermaid
flowchart LR
    A["Activity Content / ViewPager"] --> B["JerrygramGlass Bridge"]
    B --> C["QWEA0 LiquidGlassView (Single-Pass AGSL, API 33+)"]
    B --> D["Prismal Controls (GLES 2.0, API 25+)"]
    C --> E["Bars, Menus, Sliders, Sheets, Dialogs, FABs, Toasts"]
    D --> F["Focal Switches, Sliders & Icon Buttons"]
    G["LiteMode / SharedConfig / GlassEngine"] -. "FORCE_FULL (no Go downgrade)" .-> B
```

---

## FAQ & Troubleshooting

<details>
<summary><strong>Does Jerrygram downgrade Liquid Glass on Android 15 Go Edition?</strong></summary>

No. Every `LiquidGlassView` uses `GlassAccessibilityMode.FORCE_FULL`, `LiteMode` keeps `FLAG_CHAT_BLUR | FLAG_LIQUID_GLASS` enabled across `PRESET_LOW`, `PRESET_MEDIUM`, `PRESET_HIGH`, and `PRESET_POWER_SAVER`, and `SharedConfig.canBlurChat()` no longer blocks low-RAM performance classes. Performance comes from non-visual choices: single-pass AGSL `RenderEffect` (zero bitmap readback), `collectFrameStats = false`, `enableOptimizedCapture = true`, and keeping `GLSurfaceView`-based Prismal widgets out of scrolling list rows.
</details>

<details>
<summary><strong>Why wasn't Glasmio used directly?</strong></summary>

Glasmio (`v0.1.7`) is strictly a Jetpack Compose framework targeting `compileSdk 37.1`, `minSdk 31`, and Java 21. Cherrygram's UI is ~82 MB of Java `View`/`Canvas` code on `compileSdk 36` and Java 17. Using native Android View Liquid Glass libraries gives real SDF refraction and dispersion across the existing app without rewriting Telegram's frontend.
</details>

<details>
<summary><strong>Build Locally & GitHub Actions Secrets</strong></summary>

The [`build-release-apk.yml`](.github/workflows/build-release-apk.yml) workflow builds `:TMessagesProj_AppStandalone:assembleAfatStandalone` on `ubuntu-latest` with JDK 17, Android SDK 36, NDK `27.2.12479018`, CMake `3.22.1`, and recursive shallow submodules.

Optional repository secrets for custom signing and API credentials:
- `TG_APP_ID` / `TG_APP_HASH` — your own Telegram API credentials from [my.telegram.org](https://my.telegram.org) (defaults to Telegram's fallback constants in `BuildVars.java` if unset)
- `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` — persistent release signing keystore (generates a temporary keystore on the runner if unset)

To build locally:
```bash
git clone --recursive --shallow-submodules https://github.com/sanjibxdas/Jerrygram.git
cd Jerrygram
cp secrets_for_ci.env.example secrets_for_ci.env
./gradlew :TMessagesProj_AppStandalone:assembleAfatStandalone --stacktrace
```
See [JERRYGRAM_LIQUID_GLASS.md](JERRYGRAM_LIQUID_GLASS.md) for full integration details.
</details>

---

## Contributing

1. **Fork & branch** from `main` (e.g., `git checkout -b feat/glass-chat-input`).
2. **Integrate pre-built widgets** via [`JerrygramGlass.java`](TMessagesProj/src/main/java/org/telegram/utils/glass/JerrygramGlass.java) — avoid adding custom blur/shader code or Compose overhead.
3. **Open a Pull Request** describing the surface changed and verifying Android 13–15 / Go Edition behavior.

## Credits & License

- Built on **[Cherrygram](https://github.com/arslan4k1390/Cherrygram)** and **[Telegram for Android](https://github.com/DrKLO/Telegram)**.
- Liquid Glass components by **[QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)** (MIT) and **[styropyr0/Prismal](https://github.com/styropyr0/Prismal)** (MIT).
- Licensed under **[GNU GPL v3.0 or later](LICENSE)**, with **[additional attribution terms](ADDITIONAL_TERMS.md)** from Cherrygram.
