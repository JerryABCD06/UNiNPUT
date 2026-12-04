package dev.oparlth.uninput;

import android.app.LocaleManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

/**
 * InputMethodService is a bound service: its base resources can keep the
 * system locale even when the app has a per-app locale. Build a context that
 * explicitly applies LocaleManager's app locale before inflating the keyboard.
 */
public final class LocaleSupport {
    private LocaleSupport() {
    }

    /** Current per-app BCP 47 tag, or null when the app follows the system. */
    public static String currentTag(Context base) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return null;
        }
        return Api33.tag(base);
    }

    public static Context wrap(Context base) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return base;
        }
        return Api33.wrap(base);
    }

    private static final class Api33 {
        static String tag(Context base) {
            try {
                LocaleManager manager = base.getSystemService(LocaleManager.class);
                LocaleList locales = manager == null ? null : manager.getApplicationLocales();
                return locales == null || locales.isEmpty()
                        ? null : locales.get(0).toLanguageTag();
            } catch (Throwable ignored) {
                return null;
            }
        }

        static Context wrap(Context base) {
            try {
                LocaleManager manager = base.getSystemService(LocaleManager.class);
                if (manager == null) {
                    return base;
                }
                LocaleList locales = manager.getApplicationLocales();
                if (locales == null || locales.isEmpty()) {
                    return base;
                }
                Locale locale = locales.get(0);
                Configuration configuration =
                        new Configuration(base.getResources().getConfiguration());
                configuration.setLocale(locale);
                configuration.setLocales(new LocaleList(locale));
                return base.createConfigurationContext(configuration);
            } catch (Throwable ignored) {
                return base;
            }
        }
    }
}
