package uz.unnarsx.cherrygram.chats.ui;

import androidx.annotation.Nullable;

import org.telegram.ui.ActionBar.ActionBarPopupWindow;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.ItemOptions;

/**
 * Clean native Cherrygram popup glass helper (external Liquid Glass libraries removed).
 */
public final class GlassPopupBackground {

    private GlassPopupBackground() {}

    @Nullable
    public static Theme.ResourcesProvider colors(@Nullable Theme.ResourcesProvider resourcesProvider) {
        return resourcesProvider;
    }

    public static void apply(@Nullable ActionBarPopupWindow.ActionBarPopupWindowLayout layout,
                             @Nullable Theme.ResourcesProvider resourcesProvider) {
        // Pure Cherrygram native popup background
    }

    public static void apply(@Nullable ItemOptions options,
                             @Nullable Theme.ResourcesProvider resourcesProvider) {
        // Pure Cherrygram native popup background
    }
}
