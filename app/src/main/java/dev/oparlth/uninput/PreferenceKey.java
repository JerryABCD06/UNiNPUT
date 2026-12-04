package dev.oparlth.uninput;

import android.content.Context;

/**
 * One keyboard preference row: its labels, stored values, read/write path and
 * whether changing it needs an Activity recreation. This replaces the old
 * integer "type" bus in SettingsActivity.
 */
enum PreferenceKey {
    THEME_STYLE(R.string.pref_theme_style_title,
            new int[]{R.string.pref_theme_style_current, R.string.pref_theme_style_material,
                    R.string.pref_theme_style_monet, R.string.pref_theme_style_flat},
            new int[]{Prefs.STYLE_CURRENT, Prefs.STYLE_MATERIAL_YOU,
                    Prefs.STYLE_MATERIAL_MONET, Prefs.STYLE_FLAT}, true),
    THEME_MODE(R.string.pref_theme_mode_title,
            new int[]{R.string.pref_theme_system, R.string.pref_theme_light,
                    R.string.pref_theme_dark},
            new int[]{Prefs.THEME_SYSTEM, Prefs.THEME_LIGHT, Prefs.THEME_DARK}, true),
    HIDE_LAUNCHER(R.string.pref_hide_launcher_title,
            new int[]{R.string.pref_hide_launcher_show, R.string.pref_hide_launcher_hide},
            new int[]{0, 1}, false),
    LOGO_GEAR(R.string.pref_logo_title,
            new int[]{R.string.pref_logo_mark, R.string.pref_logo_gear},
            new int[]{0, 1}, false),
    PREVIEW_MODE(R.string.pref_preview_title,
            new int[]{R.string.pref_preview_compact, R.string.pref_preview_faithful},
            new int[]{Prefs.PREVIEW_COMPACT, Prefs.PREVIEW_FAITHFUL}, false),
    KEY_HEIGHT(R.string.pref_height_title,
            new int[]{R.string.pref_height_compact, R.string.pref_height_normal,
                    R.string.pref_height_tall, R.string.pref_height_square},
            new int[]{Prefs.HEIGHT_COMPACT, Prefs.HEIGHT_NORMAL, Prefs.HEIGHT_TALL,
                    Prefs.HEIGHT_SQUARE}, false),
    SOFT_SHADOW(R.string.pref_shadow_title,
            new int[]{R.string.pref_shadow_on, R.string.pref_shadow_off},
            new int[]{1, 0}, false),
    PRESS_ANIMATION(R.string.pref_animation_title,
            new int[]{R.string.pref_animation_system, R.string.pref_animation_on,
                    R.string.pref_animation_off},
            new int[]{Prefs.MOTION_SYSTEM, Prefs.MOTION_ON, Prefs.MOTION_OFF}, false),
    HAPTIC(R.string.pref_haptic_title,
            new int[]{R.string.pref_haptic_off, R.string.pref_haptic_on},
            new int[]{0, 1}, false),
    REPEAT_SOUND(R.string.pref_repeat_sound_title,
            new int[]{R.string.pref_repeat_sound_off, R.string.pref_repeat_sound_on},
            new int[]{0, 1}, false),
    SOUND(R.string.pref_sound_title,
            new int[]{R.string.pref_sound_off, R.string.pref_sound_dong,
                    R.string.pref_sound_custom},
            new int[]{Prefs.SOUND_OFF, Prefs.SOUND_DONG, Prefs.SOUND_CUSTOM}, false);

    final int titleRes;
    final int[] labelRes;
    final int[] values;
    final boolean recreate;

    PreferenceKey(int titleRes, int[] labelRes, int[] values, boolean recreate) {
        this.titleRes = titleRes;
        this.labelRes = labelRes;
        this.values = values;
        this.recreate = recreate;
    }

    int read(Context context) {
        switch (this) {
            case THEME_STYLE:
                return Prefs.themeStyle(context);
            case THEME_MODE:
                return Prefs.themeMode(context);
            case HIDE_LAUNCHER:
                return Prefs.hideLauncher(context) ? 1 : 0;
            case LOGO_GEAR:
                return Prefs.logoAsGear(context) ? 1 : 0;
            case PREVIEW_MODE:
                return Prefs.previewMode(context);
            case KEY_HEIGHT:
                return Prefs.heightMode(context);
            case SOFT_SHADOW:
                return Prefs.softShadow(context) ? 1 : 0;
            case PRESS_ANIMATION:
                return Prefs.pressAnimation(context);
            case HAPTIC:
                return Prefs.hapticEnabled(context) ? 1 : 0;
            case REPEAT_SOUND:
                return Prefs.repeatSound(context) ? 1 : 0;
            case SOUND:
                return Prefs.soundMode(context);
            default:
                return 0;
        }
    }

    void write(Context context, int value) {
        switch (this) {
            case THEME_STYLE:
                Prefs.setThemeStyle(context, value);
                break;
            case THEME_MODE:
                Prefs.setThemeMode(context, value);
                break;
            case HIDE_LAUNCHER:
                Prefs.setHideLauncher(context, value != 0);
                break;
            case LOGO_GEAR:
                Prefs.setLogoAsGear(context, value != 0);
                break;
            case PREVIEW_MODE:
                Prefs.setPreviewMode(context, value);
                break;
            case KEY_HEIGHT:
                Prefs.setHeightMode(context, value);
                break;
            case SOFT_SHADOW:
                Prefs.setSoftShadow(context, value != 0);
                break;
            case PRESS_ANIMATION:
                Prefs.setPressAnimation(context, value);
                break;
            case HAPTIC:
                Prefs.setHapticEnabled(context, value != 0);
                break;
            case REPEAT_SOUND:
                Prefs.setRepeatSound(context, value != 0);
                break;
            case SOUND:
                Prefs.setSoundMode(context, value);
                break;
            default:
                break;
        }
    }
}
