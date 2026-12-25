/**
 * This is the source code of Cherrygram for Android.
 *
 * We do not and cannot prevent the use of our code,
 * but be respectful and credit the original author.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 *
 * Licensed under the GNU GPL v. 3 or later, with the additional terms
 * in ADDITIONAL_TERMS.md at the root of the repository.
 */

package uz.unnarsx.cherrygram.chats.ui;

import android.app.Activity;
import android.view.Window;

public class WindowBlurHelper {

    public static void applyBlur(Activity activity, float progress) {

    }

    public static void applyBlur(Activity activity, float progress, float radiusMultiplier, float dim) {

    }

    public static void setWindowBlur(Activity activity, boolean enabled, boolean animated) {
        applyBlur(activity, enabled ? 1f : 0f);
    }

    public static void setWindowBlur(Activity activity, boolean enabled, boolean animated, float radiusDp, float dim) {
        applyBlur(activity, enabled ? 1f : 0f, radiusDp, dim);
    }

    public static void hideStatusBar(Window window, boolean hide) {

    }

}
