# Jerrygram — Liquid Glass Integration Guide

Jerrygram is a fork of [Cherrygram](https://github.com/arslan4k1390/Cherrygram) with **pre-built Android View Liquid Glass libraries** integrated across the app's global UI primitives (with **no custom Liquid Glass shaders** written in-repo).

> **Why not Glasmio (`NEORUAA/Glasmio`)?**  
> Glasmio (`v0.1.7`) is exclusively a Jetpack Compose UI framework requiring `minSdk 31`, `compileSdk 37.1`, Java 21, Kotlin `2.4.21`, and NDK `27.1.12297006`. Cherrygram is built on Telegram's Java `View`/`Canvas` UI framework (~82 MB Java, no Compose, `compileSdk 36`, Java 17, `minSdk 24`). Rather than rewriting Telegram's UI in Compose, Jerrygram uses the **native Android View Liquid Glass libraries** selected for View-hierarchy compatibility and Android 15 Go Edition efficiency.

## Pre-built Libraries Integrated

| Library | Coordinate | Status | Role in Jerrygram |
| --- | --- | --- | --- |
| [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android) | `com.github.QWEA0:liquidglass:v2.0.11` | **Active** (`minSdk 24`, Java 11 bytecode, prebuilt `libnativegauss.so` for `arm64-v8a`/`armeabi-v7a`) | Primary single-pass AGSL `RenderEffect` Liquid Glass engine (API 33+, zero bitmap readback, ~0.06 ms CPU record cost) and pre-built widgets (`LiquidGlassView`, `LiquidGlassButton`, `LiquidGlassFab`, `LiquidGlassTabBar`, `LiquidGlassChip`, `LiquidGlassListItem`, `LiquidGlassListGroup`, `LiquidGlassToast`, `ScrollEdgeBlurView`). |
| [styropyr0/Prismal](https://github.com/styropyr0/Prismal) | `com.github.styropyr0:Prismal:v1.0.9` | **Active** (API 25+ guarded, `tools:overrideLibrary="com.matrix.prismal"`, `dynamicanimation` excluded) | Pre-built OpenGL ES 2.0 interactive controls exposed via `JerrygramGlass` (`PrismalSwitch`, `PrismalSlider`, `PrismalIconButton`, `PrismalButton`, `PrismalTabBar`, `PrismalFrameLayout`). Guarded for low-count focal controls to avoid excess `GLSurfaceView` EGL contexts on Android 15 Go Edition. |
| [QmDeve/AndroidLiquidGlassView](https://github.com/QmDeve/AndroidLiquidGlassView) | `com.github.QmDeve:AndroidLiquidGlassView:v1.1.0` | **Deferred / Documented** | Verified AAR inspection showed `minCompileSdk=37`, Java 21 bytecode (major version 65), and transitive `androidx.dynamicanimation:dynamicanimation:1.1.0` (Cherrygram pins `1.0.0` because `1.1.0` breaks Telegram animations). Ready to evaluate once Cherrygram upgrades to `compileSdk 37` + Java 21. |

## Central Integration Layer

All pre-built component creation, styling, and Android 15 Go Edition configuration live in:
- `TMessagesProj/src/main/java/org/telegram/utils/glass/JerrygramGlass.java`

### Global UI Surfaces Wired

- **Bottom Navigation Bar & Search Pill** — `MainTabsActivity.java`: pre-built `LiquidGlassView` (`GlassMaterial.REGULAR`, pill radius) behind `tabsView` and `searchButton` sampling sibling `viewPager` (keeps single-pass GPU pipeline), plus bottom `ScrollEdgeBlurView`.
- **Top Navigation Bar (ActionBar)** — `ActionBar.java`: pre-built `LiquidGlassView` attached inside `setupGlass()` and bound on attach (`setJerrygramBackdrop` available for explicit sibling sources).
- **Popup / Context / Submenus** — `ActionBarPopupWindow.java`: cross-window `LiquidGlassView` attached in `ActionBarPopupWindowLayout` pointing `backdropSource` at the Activity content root, with alpha synchronized in `setBackAlpha()`.
- **Menu Sliders & Inline SeekBars** — `ActionBarMenuSlider.java` (translucent over parent Liquid Glass popup) and `SeekBarView.java` (sliding pre-built `LiquidGlassView` pill lens thumb with press scale).
- **Floating Action Buttons** — `FragmentFloatingButton.java`: pre-built `LiquidGlassView` (`GlassMaterial.CLEAR` / `REGULAR`) behind icon with translucent tint and parent `backdropSource`.
- **Bottom Sheets** — `BottomSheet.java`: cross-window top-rounded `LiquidGlassView` inside `containerView` with live invalidation inside `onContainerTranslationYChanged()`.
- **Alert Dialogs** — `AlertDialog.java`: `FrameLayout` wrapper hosting cross-window `LiquidGlassView` behind `containerView` (`DIALOG_CORNER_RADIUS_DP = 24dp`).
- **Toasts & Bulletins** — `Bulletin.java`: pre-built `LiquidGlassView` pill inside `Bulletin.Layout`, plus `JerrygramGlass.showGlassToast(...)` wrapping `LiquidGlassToast`.
- **Branding** — Display name rebranded to **Jerrygram** (`CG_AppName` & `AppName`/`AppNameBeta`); `APP_PACKAGE=uz.unnarsx.cherrygram` and signing structure remain unchanged for compatibility.

## Android 15 Go Edition (API 35) — Zero Visual Downgrade

- **Full fidelity preserved:**
  - `GlassAccessibilityMode.FORCE_FULL` on all `LiquidGlassView` surfaces so Android Go / low-RAM / battery saver never downgrades glass to opaque.
  - `LiteMode.java`: `FLAG_CHAT_BLUR` and `FLAG_LIQUID_GLASS` enabled across `PRESET_LOW`, `PRESET_MEDIUM`, `PRESET_HIGH`, `PRESET_POWER_SAVER`, `isEnabled()`, and `lite_mode5 -> lite_mode6` migration.
  - `SharedConfig.java`: removed the `PERFORMANCE_CLASS_AVERAGE` block from `canBlurChat()` so Android 15 Go Edition gets identical blur & refraction as flagships.
  - `GlassEngine.java`: keeps `isLiquidGlassEnabled = true` and `isBlurEnabled = LiteMode.isBlurSupported()`.
- **Non-visual Go optimizations:**
  - Single-pass AGSL `RenderEffect` pipeline via `QWEA0/Liquid-Glass-Android` on API 33–35 (zero bitmap readback, zero extra CPU blur buffers).
  - `setCollectFrameStats(false)` and `setEnableOptimizedCapture(true)` on every surface.
  - `GLSurfaceView`-based `Prismal` controls are restricted to low-count focal factories rather than scrolling `RecyclerView` rows, preventing EGL surface exhaustion on 2–4 GB Go devices.
  - `R8` full mode (`android.enableR8.fullMode=true`, `android.r8.optimizedResourceShrinking=true`) strips unused transitive classes automatically in release builds.

## Building

1. Configure `local.properties` (Android SDK 36, NDK `27.2.12479018`, CMake `3.22.1`, Telegram `API_ID` / `API_HASH`) and Firebase `google-services.json` (same as upstream Cherrygram).
2. Run Gradle sync / assemble:
   ```bash
   ./gradlew :TMessagesProj_App:assembleDebug
   ```
   (JitPack is configured in both `settings.gradle` and root `build.gradle`.)
