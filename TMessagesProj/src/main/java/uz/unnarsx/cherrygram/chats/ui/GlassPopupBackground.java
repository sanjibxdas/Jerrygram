package uz.unnarsx.cherrygram.chats.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.view.ViewGroup;

import androidx.annotation.Nullable;

import com.example.liquidglass.GlassMaterial;

import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.ItemOptions;
import org.telegram.utils.glass.JerrygramGlass;

/**
 * Jerrygram popup glass styling helper delegating directly to the pre-built
 * QWEA0/Liquid-Glass-Android engine via {@link JerrygramGlass}.
 */
public final class GlassPopupBackground {

    private GlassPopupBackground() {}

    @Nullable
    public static Theme.ResourcesProvider colors(@Nullable Theme.ResourcesProvider resourcesProvider) {
        return resourcesProvider;
    }

    public static void apply(@Nullable ActionBarPopupWindow.ActionBarPopupWindowLayout layout,
                             @Nullable Theme.ResourcesProvider resourcesProvider) {
        if (layout == null || !JerrygramGlass.isLiquidGlassEnabled()) {
            return;
        }
        JerrygramGlass.attachCrossWindowGlass(
                layout,
                GlassMaterial.REGULAR,
                dp(JerrygramGlass.POPUP_CORNER_RADIUS_DP),
                JerrygramGlass.isDarkTheme(resourcesProvider)
        );
    }

    public static void apply(@Nullable ItemOptions options,
                             @Nullable Theme.ResourcesProvider resourcesProvider) {
        if (options == null || !JerrygramGlass.isLiquidGlassEnabled()) {
            return;
        }
        ViewGroup layout = options.getLayout();
        if (layout instanceof ActionBarPopupWindow.ActionBarPopupWindowLayout) {
            apply((ActionBarPopupWindow.ActionBarPopupWindowLayout) layout, resourcesProvider);
        } else if (layout != null) {
            JerrygramGlass.attachCrossWindowGlass(
                    layout,
                    GlassMaterial.REGULAR,
                    dp(JerrygramGlass.POPUP_CORNER_RADIUS_DP),
                    JerrygramGlass.isDarkTheme(resourcesProvider)
            );
        }
    }
}
