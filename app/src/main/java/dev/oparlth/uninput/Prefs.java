package dev.oparlth.uninput;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;

/**
 * Small, synchronous preference store shared by the settings screen and the
 * IME process. Values are read when the input view is (re)built; there is no
 * live IPC needed.
 */
public final class Prefs {

    private static final String FILE = "uninput_prefs";

    public static final String KEY_PREVIEW_MODE = "preview_mode";
    public static final String KEY_HEIGHT_MODE = "height_mode";
    public static final String KEY_SOFT_SHADOW = "soft_shadow";
    public static final String KEY_THEME_MODE = "theme_mode";
    public static final String KEY_PRESS_ANIMATION = "press_animation";
    public static final String KEY_THEME_STYLE = "theme_style";
    public static final String KEY_HAPTIC = "haptic";
    public static final String KEY_SOUND_MODE = "sound_mode";
    public static final String KEY_SOUND_PATH = "sound_path";
    public static final String KEY_SOUND_VOLUME = "sound_volume";
    public static final String KEY_LOGO_GEAR = "logo_gear";
    public static final String KEY_REPEAT_SOUND = "repeat_sound";
    public static final String KEY_HIDE_LAUNCHER = "hide_launcher";

    public static final int PREVIEW_COMPACT = 0;
    public static final int PREVIEW_FAITHFUL = 1;

    public static final int HEIGHT_COMPACT = 0;
    public static final int HEIGHT_NORMAL = 1;
    public static final int HEIGHT_TALL = 2;
    public static final int HEIGHT_SQUARE = 3;

    /** Follow the system night mode (default). */
    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;

    /** Follow the system animator scale (default). */
    public static final int MOTION_SYSTEM = 0;
    public static final int MOTION_ON = 1;
    public static final int MOTION_OFF = 2;

    /** Visual design system: 立体, Material You Blue, Material Monet, Flat. */
    public static final int STYLE_CURRENT = 0;
    public static final int STYLE_MATERIAL_YOU = 1;
    public static final int STYLE_FLAT = 2;
    public static final int STYLE_MATERIAL_MONET = 3;

    /** Bundled AOSP key click, or a user-supplied audio file. */
    public static final int SOUND_OFF = 0;
    public static final int SOUND_CUSTOM = 1;
    public static final int SOUND_DONG = 2;

    private Prefs() {
    }

    public static SharedPreferences get(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static int previewMode(Context context) {
        return clamp(get(context).getInt(KEY_PREVIEW_MODE, PREVIEW_COMPACT),
                PREVIEW_COMPACT, PREVIEW_FAITHFUL);
    }

    public static void setPreviewMode(Context context, int mode) {
        get(context).edit().putInt(KEY_PREVIEW_MODE,
                clamp(mode, PREVIEW_COMPACT, PREVIEW_FAITHFUL)).apply();
    }

    public static int heightMode(Context context) {
        return clamp(get(context).getInt(KEY_HEIGHT_MODE, HEIGHT_NORMAL),
                HEIGHT_COMPACT, HEIGHT_SQUARE);
    }

    public static void setHeightMode(Context context, int mode) {
        get(context).edit().putInt(KEY_HEIGHT_MODE,
                clamp(mode, HEIGHT_COMPACT, HEIGHT_SQUARE)).apply();
    }

    /** Vertical scale for the keypad only; the preview strip never scales. */
    public static float heightScale(int mode) {
        switch (mode) {
            case HEIGHT_COMPACT:
                return 0.85f;
            case HEIGHT_TALL:
                return 1.20f;
            case HEIGHT_SQUARE:
            case HEIGHT_NORMAL:
            default:
                return 1.00f;
        }
    }

    public static boolean softShadow(Context context) {
        return get(context).getBoolean(KEY_SOFT_SHADOW, true);
    }

    public static void setSoftShadow(Context context, boolean enabled) {
        get(context).edit().putBoolean(KEY_SOFT_SHADOW, enabled).apply();
    }

    public static int themeMode(Context context) {
        return clamp(get(context).getInt(KEY_THEME_MODE, THEME_SYSTEM),
                THEME_SYSTEM, THEME_DARK);
    }

    public static void setThemeMode(Context context, int mode) {
        get(context).edit().putInt(KEY_THEME_MODE,
                clamp(mode, THEME_SYSTEM, THEME_DARK)).apply();
    }

    public static int pressAnimation(Context context) {
        return clamp(get(context).getInt(KEY_PRESS_ANIMATION, MOTION_SYSTEM),
                MOTION_SYSTEM, MOTION_OFF);
    }

    public static void setPressAnimation(Context context, int mode) {
        get(context).edit().putInt(KEY_PRESS_ANIMATION,
                clamp(mode, MOTION_SYSTEM, MOTION_OFF)).apply();
    }

    public static boolean hapticEnabled(Context context) {
        return get(context).getBoolean(KEY_HAPTIC, true);
    }

    public static void setHapticEnabled(Context context, boolean enabled) {
        get(context).edit().putBoolean(KEY_HAPTIC, enabled).apply();
    }

    public static int soundMode(Context context) {
        return clamp(get(context).getInt(KEY_SOUND_MODE, SOUND_OFF),
                SOUND_OFF, SOUND_DONG);
    }

    public static void setSoundMode(Context context, int mode) {
        get(context).edit().putInt(KEY_SOUND_MODE,
                clamp(mode, SOUND_OFF, SOUND_DONG)).apply();
    }

    public static int soundVolume(Context context) {
        return clamp(get(context).getInt(KEY_SOUND_VOLUME, 100), 0, 100);
    }

    public static void setSoundVolume(Context context, int volume) {
        get(context).edit().putInt(KEY_SOUND_VOLUME, clamp(volume, 0, 100)).apply();
    }

    public static boolean logoAsGear(Context context) {
        return get(context).getBoolean(KEY_LOGO_GEAR, false);
    }

    public static void setLogoAsGear(Context context, boolean enabled) {
        get(context).edit().putBoolean(KEY_LOGO_GEAR, enabled).apply();
    }

    public static boolean repeatSound(Context context) {
        return get(context).getBoolean(KEY_REPEAT_SOUND, false);
    }

    public static void setRepeatSound(Context context, boolean enabled) {
        get(context).edit().putBoolean(KEY_REPEAT_SOUND, enabled).apply();
    }

    public static boolean hideLauncher(Context context) {
        return get(context).getBoolean(KEY_HIDE_LAUNCHER, false);
    }

    public static void setHideLauncher(Context context, boolean hidden) {
        get(context).edit().putBoolean(KEY_HIDE_LAUNCHER, hidden).apply();
        LauncherIcon.apply(context, hidden);
    }

    public static String soundPath(Context context) {
        return get(context).getString(KEY_SOUND_PATH, "");
    }

    public static void setSoundPath(Context context, String path) {
        get(context).edit().putString(KEY_SOUND_PATH,
                path == null ? "" : path).apply();
    }

    public static File soundFile(Context context) {
        final String path = soundPath(context);
        return path.isEmpty() ? null : new File(path);
    }

    public static int themeStyle(Context context) {
        return clamp(get(context).getInt(KEY_THEME_STYLE, STYLE_CURRENT),
                STYLE_CURRENT, STYLE_MATERIAL_MONET);
    }

    public static void setThemeStyle(Context context, int style) {
        get(context).edit().putInt(KEY_THEME_STYLE,
                clamp(style, STYLE_CURRENT, STYLE_MATERIAL_MONET)).apply();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
