package org.telegram.utils.glass;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

import com.example.liquidglass.GlassAccessibilityMode;
import com.example.liquidglass.GlassMaterial;
import com.example.liquidglass.LiquidGlassButton;
import com.example.liquidglass.LiquidGlassChip;
import com.example.liquidglass.LiquidGlassFab;
import com.example.liquidglass.LiquidGlassListGroup;
import com.example.liquidglass.LiquidGlassListItem;
import com.example.liquidglass.LiquidGlassTabBar;
import com.example.liquidglass.LiquidGlassToast;
import com.example.liquidglass.LiquidGlassView;
import com.example.liquidglass.ScrollEdgeBlurView;
import com.matrix.prismal.PrismalButton;
import com.matrix.prismal.PrismalFrameLayout;
import com.matrix.prismal.PrismalIconButton;
import com.matrix.prismal.PrismalLiquidGlass;
import com.matrix.prismal.PrismalSlider;
import com.matrix.prismal.PrismalSwitch;
import com.matrix.prismal.PrismalTabBar;

import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.Theme;

import kotlin.Unit;

/**
 * Central Jerrygram integration layer for pre-built Android Liquid Glass View libraries:
 * <ul>
 *     <li><b>QWEA0/Liquid-Glass-Android</b> ({@code com.example.liquidglass.*}) — primary
 *     single-pass AGSL RenderEffect lens engine (API 33+, zero bitmap readback, ~0.06ms CPU
 *     record cost per frame) and ready-made widgets (panels, buttons, FABs, tab bars, chips,
 *     list items/groups, toasts, progressive scroll-edge blur).</li>
 *     <li><b>styropyr0/Prismal</b> ({@code com.matrix.prismal.*}) — pre-built OpenGL ES 2.0
 *     interactive controls ({@link PrismalSwitch}, {@link PrismalSlider},
 *     {@link PrismalIconButton}, {@link PrismalTabBar}, {@link PrismalButton}) guarded at
 *     runtime for API 25+ and intended for low-count focal controls to protect EGL memory on
 *     Android 15 Go Edition devices.</li>
 * </ul>
 * <p>
 * No custom Liquid Glass shaders or blur pipelines are implemented in this class; it strictly
 * instantiates and configures the pre-built library components with full visual fidelity
 * (including {@link GlassAccessibilityMode#FORCE_FULL} so Android 15 Go Edition / low-RAM /
 * power-saver modes never downgrade the frontend).
 */
public final class JerrygramGlass {

    public static final int DEFAULT_CORNER_RADIUS_DP = 24;
    public static final int POPUP_CORNER_RADIUS_DP = 18;
    public static final int SHEET_CORNER_RADIUS_DP = 28;
    public static final int DIALOG_CORNER_RADIUS_DP = 24;
    public static final int PILL_CORNER_RADIUS_DP = 999;

    // Pre-built optical lens defaults passed straight to QWEA0/Liquid-Glass-Android.
    private static final float DEFAULT_REFRACTION_FALLOFF = 2.0f;
    private static final float DEFAULT_DISPERSION_STRENGTH = 0.12f;
    private static final float DEFAULT_SATURATION = 145f;
    private static final float DEFAULT_BLUR_AMOUNT = 0.0625f;
    private static final float DEFAULT_PRESS_SCALE = 1.03f;
    private static final float DEFAULT_ELASTICITY = 0.15f;

    private JerrygramGlass() {}

    /**
     * Full Liquid Glass is enabled on API 31+ (full single-pass AGSL SDF refraction + dispersion
     * on API 33+, including Android 15 Go Edition API 35). Never downgraded for low-RAM devices.
     */
    public static boolean isLiquidGlassEnabled() {
        return true;
    }

    public static boolean isAgslPipelineAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    public static boolean isPrismalAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1;
    }

    public static boolean isDarkTheme(@Nullable Theme.ResourcesProvider resourcesProvider) {
        int bg = Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider);
        return ColorUtils.calculateLuminance(bg) < 0.5;
    }

    /**
     * Applies full-fidelity pre-built QWEA0 Liquid Glass configuration with non-visual
     * Android 15 Go Edition optimizations (no frame-stats overhead, optimized GPU capture,
     * zero bitmap readback on API 33+, and {@link GlassAccessibilityMode#FORCE_FULL}).
     */
    public static void configureGlassSurface(
            @NonNull LiquidGlassView glass,
            @NonNull GlassMaterial material,
            float cornerRadiusPx,
            boolean dynamicBackground,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        // Never downgrade glass appearance under Android Go / low-RAM / battery saver flags.
        glass.setAccessibilityMode(GlassAccessibilityMode.FORCE_FULL);

        // Single-pass GPU AGSL pipeline on API 33+ (Android 15 Go = API 35) — zero readback.
        glass.setUseShaderPipeline(true);
        glass.setUseHardwareBlurWhenPossible(true);
        glass.setEnableBackdropBlur(true);
        glass.setEnableEdgeHighlight(true);
        glass.setEnablePressEffect(true);
        glass.setPressScale(DEFAULT_PRESS_SCALE);
        glass.setElasticity(DEFAULT_ELASTICITY);
        glass.setEnableAdaptiveTint(true);
        glass.setEnableSensorHighlight(true);
        glass.setAdaptiveLensScale(true);

        // Non-visual production optimizations for Android 15 Go Edition.
        glass.setCollectFrameStats(false);
        glass.setEnableOptimizedCapture(true);

        glass.setMaterial(material);
        glass.setCornerRadius(cornerRadiusPx);
        glass.setBevelWidth(dp(18));
        glass.setRefractionHeight(dp(44));
        glass.setRefractionFalloff(DEFAULT_REFRACTION_FALLOFF);
        glass.setDispersionStrength(DEFAULT_DISPERSION_STRENGTH);
        glass.setSaturation(DEFAULT_SATURATION);
        glass.setBlurAmount(DEFAULT_BLUR_AMOUNT);
        glass.setEdgeHighlightBorderWidth(Math.max(1f, dp(1)));
        glass.setEdgeHighlightOpacity(isDark ? 72f : 88f);
        glass.setEnableShadow(false);

        int tintColor = resolveGlassTintColor(isDark, material);
        float tintStrength = material == GlassMaterial.CLEAR ? (isDark ? 0.14f : 0.12f) : (isDark ? 0.34f : 0.42f);
        glass.setGlassTint(tintColor, tintStrength);

        glass.setEnableDynamicBackground(dynamicBackground);
        if (backdropSource != null) {
            glass.setBackdropSource(backdropSource);
        }
    }

    public static void configureCornerRadii(
            @NonNull LiquidGlassView glass,
            float topLeftPx,
            float topRightPx,
            float bottomRightPx,
            float bottomLeftPx
    ) {
        glass.setCornerRadii(topLeftPx, topRightPx, bottomRightPx, bottomLeftPx);
    }

    public static int resolveGlassTintColor(boolean isDark, @NonNull GlassMaterial material) {
        if (material == GlassMaterial.CLEAR) {
            return isDark ? Color.argb(0xFF, 0x1A, 0x1E, 0x26) : Color.argb(0xFF, 0xF7, 0xF9, 0xFC);
        }
        return isDark ? Color.argb(0xFF, 0x1C, 0x20, 0x28) : Color.argb(0xFF, 0xFF, 0xFF, 0xFF);
    }

    /**
     * Updates the tint and rim highlight of an existing glass surface after a theme switch.
     */
    public static void updateTheme(@Nullable LiquidGlassView glass, boolean isDark, @NonNull GlassMaterial material) {
        if (glass == null) {
            return;
        }
        glass.setEdgeHighlightOpacity(isDark ? 72f : 88f);
        float tintStrength = material == GlassMaterial.CLEAR ? (isDark ? 0.14f : 0.12f) : (isDark ? 0.34f : 0.42f);
        glass.setGlassTint(resolveGlassTintColor(isDark, material), tintStrength);
        glass.invalidate();
    }

    /**
     * Finds the hosting {@link Activity} from any wrapped view {@link Context}.
     */
    @Nullable
    public static Activity findActivity(@Nullable Context context) {
        Context current = context;
        int guard = 0;
        while (current instanceof ContextWrapper && guard++ < 12) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    /**
     * Returns the Activity's root content view so cross-window overlays (PopupWindow, Dialog,
     * BottomSheet) keep the GPU AGSL pipeline via {@link LiquidGlassView#setBackdropSource(View)}.
     */
    @Nullable
    public static View findActivityBackdrop(@Nullable Context context) {
        Activity activity = findActivity(context);
        if (activity == null) {
            return null;
        }
        View content = activity.findViewById(android.R.id.content);
        if (content != null) {
            return content;
        }
        Window window = activity.getWindow();
        return window != null ? window.getDecorView() : null;
    }

    /**
     * Creates a pre-built {@link LiquidGlassView} configured with full Jerrygram optical defaults.
     */
    @NonNull
    public static LiquidGlassView createGlassSurface(
            @NonNull Context context,
            @NonNull GlassMaterial material,
            float cornerRadiusPx,
            boolean dynamicBackground,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassView glass = new LiquidGlassView(context);
        configureGlassSurface(glass, material, cornerRadiusPx, dynamicBackground, isDark, backdropSource);
        return glass;
    }

    /**
     * Creates a pre-built {@link LiquidGlassView} wired for non-interactive background backing
     * inside an existing Telegram {@link ViewGroup} (touch events pass straight through).
     */
    @NonNull
    public static LiquidGlassView createBackdropPanel(
            @NonNull Context context,
            @NonNull GlassMaterial material,
            float cornerRadiusPx,
            boolean dynamicBackground,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassView glass = createGlassSurface(context, material, cornerRadiusPx, dynamicBackground, isDark, backdropSource);
        glass.setEnablePressEffect(false);
        glass.setClickable(false);
        glass.setFocusable(false);
        glass.setOnTouchListener((v, event) -> false);
        glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return glass;
    }

    /**
     * Inserts a pre-built {@link LiquidGlassView} at index 0 inside {@code container} behind its
     * existing content so every ViewGroup (tabs, menus, sheets, dialogs, sliders, bulletins)
     * receives real-time SDF refraction without rebuilding its child hierarchy.
     */
    @Nullable
    public static LiquidGlassView attachBackdropPanel(
            @Nullable ViewGroup container,
            @NonNull GlassMaterial material,
            float cornerRadiusPx,
            boolean dynamicBackground,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        if (container == null) {
            return null;
        }
        try {
            LiquidGlassView glass = createBackdropPanel(
                    container.getContext(), material, cornerRadiusPx, dynamicBackground, isDark, backdropSource);
            ViewGroup.LayoutParams lp;
            if (container instanceof FrameLayout) {
                lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
            } else {
                lp = new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                );
            }
            container.addView(glass, 0, lp);
            return glass;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Attaches a cross-window {@link LiquidGlassView} inside a PopupWindow, Dialog, or BottomSheet
     * using the Activity content root as {@code backdropSource} (keeping the GPU AGSL pipeline).
     */
    @Nullable
    public static LiquidGlassView attachCrossWindowGlass(
            @Nullable ViewGroup container,
            @NonNull GlassMaterial material,
            float cornerRadiusPx,
            boolean isDark
    ) {
        if (container == null) {
            return null;
        }
        View backdrop = findActivityBackdrop(container.getContext());
        if (backdrop == null) {
            return null;
        }
        return attachBackdropPanel(container, material, cornerRadiusPx, true, isDark, backdrop);
    }

    /**
     * Inserts a pre-built {@link ScrollEdgeBlurView} for progressive top/bottom edge blur tied to
     * a scrollable view (RecyclerView, ScrollView, ListView, etc.).
     */
    @Nullable
    public static ScrollEdgeBlurView createScrollEdgeBlur(
            @NonNull Context context,
            @NonNull ScrollEdgeBlurView.Edge edge,
            float maxBlurRadiusPx,
            @Nullable View scrollView
    ) {
        try {
            ScrollEdgeBlurView edgeBlur = new ScrollEdgeBlurView(context);
            edgeBlur.setEdge(edge);
            edgeBlur.setMaxBlurRadius(maxBlurRadiusPx);
            if (scrollView != null) {
                edgeBlur.bindScrollView(scrollView);
            }
            return edgeBlur;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Creates a pre-built {@link LiquidGlassButton} styled with Jerrygram Liquid Glass defaults.
     */
    @NonNull
    public static LiquidGlassButton createGlassButton(
            @NonNull Context context,
            @Nullable CharSequence label,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassButton button = new LiquidGlassButton(context);
        configureGlassSurface(button, GlassMaterial.REGULAR, dp(PILL_CORNER_RADIUS_DP), true, isDark, backdropSource);
        if (label != null) {
            button.getTextView().setText(label);
        }
        button.getTextView().setTextColor(isDark ? Color.WHITE : Color.BLACK);
        return button;
    }

    /**
     * Creates a pre-built {@link LiquidGlassFab} styled with Jerrygram Liquid Glass defaults.
     */
    @NonNull
    public static LiquidGlassFab createGlassFab(
            @NonNull Context context,
            @DrawableRes int iconRes,
            int iconTint,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassFab fab = new LiquidGlassFab(context);
        configureGlassSurface(fab, GlassMaterial.CLEAR, dp(PILL_CORNER_RADIUS_DP), true, isDark, backdropSource);
        fab.setIconResource(iconRes);
        fab.setIconTint(iconTint);
        return fab;
    }

    /**
     * Creates a pre-built {@link LiquidGlassTabBar} styled with Jerrygram Liquid Glass defaults.
     */
    @NonNull
    public static LiquidGlassTabBar createGlassTabBar(
            @NonNull Context context,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassTabBar tabBar = new LiquidGlassTabBar(context);
        configureGlassSurface(tabBar, GlassMaterial.REGULAR, dp(PILL_CORNER_RADIUS_DP), true, isDark, backdropSource);
        return tabBar;
    }

    /**
     * Creates a pre-built {@link LiquidGlassChip} styled with Jerrygram Liquid Glass defaults.
     */
    @NonNull
    public static LiquidGlassChip createGlassChip(
            @NonNull Context context,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassChip chip = new LiquidGlassChip(context);
        configureGlassSurface(chip, GlassMaterial.REGULAR, dp(PILL_CORNER_RADIUS_DP), true, isDark, backdropSource);
        return chip;
    }

    /**
     * Creates a pre-built {@link LiquidGlassListGroup} container for grouped Liquid Glass rows.
     */
    @NonNull
    public static LiquidGlassListGroup createGlassListGroup(@NonNull Context context) {
        return new LiquidGlassListGroup(context);
    }

    /**
     * Creates a pre-built {@link LiquidGlassListItem} row styled with Jerrygram Liquid Glass defaults.
     */
    @NonNull
    public static LiquidGlassListItem createGlassListItem(
            @NonNull Context context,
            boolean isDark,
            @Nullable View backdropSource
    ) {
        LiquidGlassListItem item = new LiquidGlassListItem(context);
        configureGlassSurface(item, GlassMaterial.REGULAR, dp(DEFAULT_CORNER_RADIUS_DP), true, isDark, backdropSource);
        return item;
    }

    /**
     * Shows a pre-built {@link LiquidGlassToast} in its own glass overlay window.
     */
    @Nullable
    public static LiquidGlassToast showGlassToast(
            @NonNull Context context,
            @NonNull CharSequence text,
            int duration
    ) {
        try {
            LiquidGlassToast toast = LiquidGlassToast.makeText(context, text, duration);
            configureGlassSurface(
                    toast.getGlass(),
                    GlassMaterial.REGULAR,
                    dp(PILL_CORNER_RADIUS_DP),
                    true,
                    isDarkTheme(null),
                    findActivityBackdrop(context)
            );
            toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, dp(88));
            toast.show();
            return toast;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Pre-built Prismal OpenGL ES 2.0 interactive controls (API 25+)
    // -------------------------------------------------------------------------

    /**
     * Creates a pre-built {@link PrismalSwitch} (OpenGL ES 2.0 Liquid Glass toggle with spring
     * physics and haptics). Returns {@code null} below API 25.
     */
    @Nullable
    public static PrismalSwitch createPrismalSwitch(
            @NonNull Context context,
            boolean initialChecked,
            int onColor,
            int offColor,
            @Nullable OnCheckedChangeListener listener
    ) {
        if (!isPrismalAvailable()) {
            return null;
        }
        try {
            PrismalSwitch sw = new PrismalSwitch(context);
            sw.setOnColor(onColor);
            sw.setOffColor(offColor);
            sw.setOn(initialChecked, false);
            if (listener != null) {
                sw.setOnToggleChangedListener(checked -> {
                    listener.onCheckedChanged(checked);
                    return Unit.INSTANCE;
                });
            }
            return sw;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Creates a pre-built {@link PrismalSlider} (OpenGL ES 2.0 Liquid Glass slider with spring
     * physics thumb). Returns {@code null} below API 25.
     */
    @Nullable
    public static PrismalSlider createPrismalSlider(
            @NonNull Context context,
            float initialValue,
            float maxValue,
            int accentColor,
            @Nullable OnSliderChangeListener listener
    ) {
        if (!isPrismalAvailable()) {
            return null;
        }
        try {
            PrismalSlider slider = new PrismalSlider(context);
            slider.setAccentColor(accentColor);
            slider.setMaxValue(maxValue);
            slider.setValue(initialValue);
            if (listener != null) {
                slider.setOnValueChangedListener(value -> {
                    listener.onValueChanged(value);
                    return Unit.INSTANCE;
                });
            }
            return slider;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Creates a pre-built {@link PrismalIconButton}. Returns {@code null} below API 25.
     */
    @Nullable
    public static PrismalIconButton createPrismalIconButton(
            @NonNull Context context,
            @DrawableRes int iconRes
    ) {
        if (!isPrismalAvailable()) {
            return null;
        }
        try {
            PrismalIconButton btn = new PrismalIconButton(context);
            btn.setIcon(iconRes);
            return btn;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Creates a pre-built {@link PrismalFrameLayout} configured with Prismal's canonical
     * {@link PrismalLiquidGlass#applyBase(PrismalFrameLayout)} optical recipe.
     */
    @Nullable
    public static PrismalFrameLayout createPrismalSurface(@NonNull Context context) {
        if (!isPrismalAvailable()) {
            return null;
        }
        try {
            PrismalFrameLayout layout = new PrismalFrameLayout(context);
            PrismalLiquidGlass.applyBase(layout);
            return layout;
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Creates a pre-built {@link PrismalButton}. Returns {@code null} below API 25.
     */
    @Nullable
    public static PrismalButton createPrismalButton(@NonNull Context context) {
        if (!isPrismalAvailable()) {
            return null;
        }
        try {
            return new PrismalButton(context);
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Creates a pre-built {@link PrismalTabBar}. Returns {@code null} below API 25.
     */
    @Nullable
    public static PrismalTabBar createPrismalTabBar(@NonNull Context context) {
        if (!isPrismalAvailable()) {
            return null;
        }
        try {
            return new PrismalTabBar(context);
        } catch (Throwable e) {
            FileLog.e(e);
            return null;
        }
    }

    /**
     * Safely triggers a backdrop refresh on a LiquidGlassView or ViewTree when parent geometry
     * shifts via offsetTopAndBottom (e.g. BottomSheet drags).
     */
    public static void invalidateGlass(@Nullable LiquidGlassView glass) {
        if (glass != null) {
            glass.invalidate();
        }
    }

    public interface OnCheckedChangeListener {
        void onCheckedChanged(boolean checked);
    }

    public interface OnSliderChangeListener {
        void onValueChanged(float value);
    }
}
