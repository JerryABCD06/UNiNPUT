package dev.oparlth.uninput.ui;

import android.content.Context;
import android.graphics.Insets;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.WindowInsets;

/**
 * Safe-area values for the IME and the settings window.
 *
 * The IME must keep its bottom row above the navigation bar, the OEM IME
 * toolbar, display cutouts and gesture handles. Android exposes these through
 * several inset types, so take the union instead of relying on navigationBars
 * alone. No OEM-specific padding is added: when a system bar or IME toolbar is
 * hidden, its inset disappears and the safe area collapses with it.
 */
public final class SafeInsets {

    public final int left;
    public final int top;
    public final int right;
    public final int bottom;

    private SafeInsets(int left, int top, int right, int bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    public static SafeInsets forIme(Context context, WindowInsets insets) {
        return from(context, insets, true);
    }

    public static SafeInsets forWindow(Context context, WindowInsets insets) {
        return from(context, insets, false);
    }

    private static SafeInsets from(Context context, WindowInsets insets, boolean ime) {
        if (insets == null) {
            return new SafeInsets(0, 0, 0, 0);
        }
        int left = 0;
        int top = 0;
        int right = 0;
        int bottom = 0;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            final Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            final Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
            final Insets gestures = insets.getInsets(WindowInsets.Type.mandatorySystemGestures());
            final Insets overlays = insets.getInsets(WindowInsets.Type.systemOverlays());
            final Insets tappable = insets.getInsets(WindowInsets.Type.tappableElement());

            left = Math.max(bars.left, Math.max(cutout.left, overlays.left));
            right = Math.max(bars.right, Math.max(cutout.right, overlays.right));
            bottom = Math.max(bars.bottom, Math.max(cutout.bottom,
                    Math.max(gestures.bottom, Math.max(overlays.bottom, tappable.bottom))));
            // The IME window is anchored at the bottom; status-bar top inset is
            // not part of its safe area. Cutout top still matters in landscape.
            top = ime ? cutout.top : Math.max(bars.top, cutout.top);
        } else {
            left = Math.max(insets.getSystemWindowInsetLeft(), cutoutLeft(insets));
            right = Math.max(insets.getSystemWindowInsetRight(), cutoutRight(insets));
            bottom = Math.max(insets.getSystemWindowInsetBottom(), cutoutBottom(insets));
            top = ime ? cutoutTop(insets)
                    : Math.max(insets.getSystemWindowInsetTop(), cutoutTop(insets));
        }

        return new SafeInsets(left, top, right, bottom);
    }

    private static int cutoutLeft(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                return cutout.getSafeInsetLeft();
            }
        }
        return 0;
    }

    private static int cutoutTop(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                return cutout.getSafeInsetTop();
            }
        }
        return 0;
    }

    private static int cutoutRight(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                return cutout.getSafeInsetRight();
            }
        }
        return 0;
    }

    private static int cutoutBottom(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            final DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout != null) {
                return cutout.getSafeInsetBottom();
            }
        }
        return 0;
    }
}
