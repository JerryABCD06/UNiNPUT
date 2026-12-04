package dev.oparlth.uninput;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

/** Toggles the launcher activity-alias without touching the IME or SettingsActivity. */
public final class LauncherIcon {
    private static final String ALIAS = "dev.oparlth.uninput.LauncherAlias";

    private LauncherIcon() {
    }

    public static void apply(Context context, boolean hidden) {
        final PackageManager pm = context.getPackageManager();
        final ComponentName alias = new ComponentName(context.getPackageName(), ALIAS);
        try {
            pm.setComponentEnabledSetting(alias,
                    hidden ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                            : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
        } catch (IllegalArgumentException ignored) {
            // Alias missing in a malformed build; never let settings crash.
        }
    }
}
