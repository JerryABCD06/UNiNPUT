package dev.oparlth.uninput;

import android.content.Context;

import dev.oparlth.uninput.ui.Theme;

/**
 * Immutable snapshot of everything the keyboard view needs. The service keeps
 * the applied instance and rebuilds the panel when a fresh snapshot differs.
 *
 * Keeping this separate from {@link Prefs} means views no longer reach into
 * SharedPreferences while constructing or drawing themselves.
 */
public final class AppearanceConfig {

    public static final int PREVIEW_FAITHFUL = Prefs.PREVIEW_FAITHFUL;
    public static final int HEIGHT_SQUARE = Prefs.HEIGHT_SQUARE;
    public static final int SOUND_OFF = Prefs.SOUND_OFF;
    public static final int SOUND_CUSTOM = Prefs.SOUND_CUSTOM;
    public static final int SOUND_DONG = Prefs.SOUND_DONG;

    public static float heightScale(int mode) {
        return Prefs.heightScale(mode);
    }

    public final int previewMode;
    public final int heightMode;
    public final boolean softShadow;
    public final int themeMode;
    public final boolean dark;
    public final int pressAnimation;
    public final int themeStyle;
    public final boolean haptic;
    public final int soundMode;
    public final int soundVolume;
    public final String soundPath;
    public final boolean logoAsGear;
    public final boolean repeatSound;

    private AppearanceConfig(int previewMode, int heightMode, boolean softShadow,
                             int themeMode, boolean dark, int pressAnimation,
                             int themeStyle, boolean haptic, int soundMode,
                             int soundVolume, String soundPath,
                             boolean logoAsGear, boolean repeatSound) {
        this.previewMode = previewMode;
        this.heightMode = heightMode;
        this.softShadow = softShadow;
        this.themeMode = themeMode;
        this.dark = dark;
        this.pressAnimation = pressAnimation;
        this.themeStyle = themeStyle;
        this.haptic = haptic;
        this.soundMode = soundMode;
        this.soundVolume = soundVolume;
        this.soundPath = soundPath;
        this.logoAsGear = logoAsGear;
        this.repeatSound = repeatSound;
    }

    public static AppearanceConfig load(Context context) {
        return new AppearanceConfig(
                Prefs.previewMode(context),
                Prefs.heightMode(context),
                Prefs.softShadow(context),
                Prefs.themeMode(context),
                Theme.isDark(context),
                Prefs.pressAnimation(context),
                Prefs.themeStyle(context),
                Prefs.hapticEnabled(context),
                Prefs.soundMode(context),
                Prefs.soundVolume(context),
                Prefs.soundPath(context),
                Prefs.logoAsGear(context),
                Prefs.repeatSound(context));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AppearanceConfig)) {
            return false;
        }
        AppearanceConfig that = (AppearanceConfig) other;
        return previewMode == that.previewMode
                && heightMode == that.heightMode
                && softShadow == that.softShadow
                && themeMode == that.themeMode
                && dark == that.dark
                && pressAnimation == that.pressAnimation
                && themeStyle == that.themeStyle
                && haptic == that.haptic
                && soundMode == that.soundMode
                && soundVolume == that.soundVolume
                && soundPath.equals(that.soundPath)
                && logoAsGear == that.logoAsGear
                && repeatSound == that.repeatSound;
    }

    @Override
    public int hashCode() {
        int result = previewMode;
        result = 31 * result + heightMode;
        result = 31 * result + (softShadow ? 1 : 0);
        result = 31 * result + themeMode;
        result = 31 * result + (dark ? 1 : 0);
        result = 31 * result + pressAnimation;
        result = 31 * result + themeStyle;
        result = 31 * result + (haptic ? 1 : 0);
        result = 31 * result + soundMode;
        result = 31 * result + soundVolume;
        result = 31 * result + soundPath.hashCode();
        result = 31 * result + (logoAsGear ? 1 : 0);
        result = 31 * result + (repeatSound ? 1 : 0);
        return result;
    }
}
