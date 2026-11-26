package dev.codepoint.ime.ui;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;

import dev.codepoint.ime.Prefs;

/**
 * Design tokens shared by the keyboard and the settings screen.
 *
 * Three visual systems are planned:
 *   CURRENT      - the original warm paper/ink look (default)
 *   MATERIAL_YOU - Google Material 3 / Material You IME styling
 *   FLAT         - reserved for the next design pass
 *
 * Light/dark mode is orthogonal to the visual system. A palette carries both
 * the resolved colors and a small number of shape/typeface choices so custom
 * Canvas views can switch styles without a second token object.
 */
public final class Theme {

    public static final int INK = 0xFF161511;
    public static final int INK_SOFT = 0xFF25231D;
    public static final int PAPER = 0xFFF2ECDF;
    public static final int PAPER_DEEP = 0xFFE7DFCF;
    public static final int PAPER_KEY = 0xFFF8F3E8;
    public static final int MUTED = 0xFF857D6E;
    public static final int ORANGE = 0xFFFF5B32;
    public static final int ORANGE_DEEP = 0xFFC93615;
    public static final int ACID = 0xFFD8FF43;

    /** rgba(22,21,17,.68) */
    public static final int KEY_STROKE = 0xAD161511;
    /** rgba(22,21,17,.17) */
    public static final int KEY_SHADOW = 0x2B161511;
    /** rgba(242,236,223,.40) */
    public static final int ON_INK_LABEL = 0x66F2ECDF;
    /** rgba(242,236,223,.10) */
    public static final int ON_INK_DIVIDER = 0x1AF2ECDF;
    /** rgba(255,255,255,.075) */
    public static final int ON_INK_INSET = 0x13FFFFFF;
    /** rgba(242,236,223,.055) */
    public static final int ON_INK_SHEEN = 0x0CFFFFFF;

    public static final int SOFT_SHADOW = 0x0E4B391F;
    public static final int SOFT_SHADOW_HOVER = 0x134B391F;
    public static final int SOFT_SHADOW_ENTER = 0x33C93615;

    public enum Style { CURRENT, MATERIAL_YOU, FLAT }

    public static final class Palette {
        public final Style style;
        public final boolean dark;
        public final int ink;
        public final int inkSoft;
        public final int paper;
        public final int paperDeep;
        public final int paperKey;
        public final int muted;
        public final int orange;
        public final int orangeDeep;
        public final int acid;
        public final int keyStroke;
        public final int keyShadow;
        public final int onInkLabel;
        public final int onInkDivider;
        public final int onInkInset;
        public final int onInkSheen;
        public final int softShadow;
        public final int softShadowHover;
        public final int softShadowEnter;
        public final int container;
        public final int onContainer;

        private Palette(Style style, boolean dark, int ink, int inkSoft, int paper,
                        int paperDeep, int paperKey, int muted, int orange,
                        int orangeDeep, int acid, int keyStroke, int keyShadow,
                        int onInkLabel, int onInkDivider, int onInkInset,
                        int onInkSheen, int softShadow, int softShadowHover,
                        int softShadowEnter, int container, int onContainer) {
            this.style = style;
            this.dark = dark;
            this.ink = ink;
            this.inkSoft = inkSoft;
            this.paper = paper;
            this.paperDeep = paperDeep;
            this.paperKey = paperKey;
            this.muted = muted;
            this.orange = orange;
            this.orangeDeep = orangeDeep;
            this.acid = acid;
            this.keyStroke = keyStroke;
            this.keyShadow = keyShadow;
            this.onInkLabel = onInkLabel;
            this.onInkDivider = onInkDivider;
            this.onInkInset = onInkInset;
            this.onInkSheen = onInkSheen;
            this.softShadow = softShadow;
            this.softShadowHover = softShadowHover;
            this.softShadowEnter = softShadowEnter;
            this.container = container;
            this.onContainer = onContainer;
        }

        public boolean material() {
            return style == Style.MATERIAL_YOU;
        }

        public boolean flat() {
            return style == Style.FLAT;
        }

        public boolean current() {
            return style == Style.CURRENT;
        }

        /** Strong inverse surface: selected chips and pressed action keys. */
        public int surface() {
            return material() || flat() ? container : ink;
        }

        public int onSurface() {
            return material() || flat() ? onContainer : paper;
        }

        public int brandBg() {
            return dark ? acid : ink;
        }

        public int brandText() {
            return dark ? INK : acid;
        }

        public int choiceText() {
            return material() || flat() ? onContainer : (dark ? INK : acid);
        }

        public int keyPressedText() {
            return material() || flat() ? onContainer : INK;
        }

        public int digitPressedBg() {
            return material() ? container : acid;
        }

        public int digitPressedText() {
            return material() || flat() ? onContainer : INK;
        }

        public int actionPressedBg() {
            return material() ? container : (flat() ? acid : ink);
        }

        public int actionPressedText() {
            return material() || flat() ? onContainer : (dark ? INK : acid);
        }

        public int primaryPressedBg() {
            return material() ? container : (flat() ? orangeDeep : ink);
        }

        public int primaryText() {
            return material() ? contrastOn(orange) : (flat() ? onContainer : paper);
        }

        public int primaryPressedText() {
            return material() || flat() ? onContainer : (dark ? INK : acid);
        }

        public int primaryHover() {
            return material() || flat() ? orange : 0xFFFF704D;
        }

        /** Preview strip: dark in the current look, tonal in Material You. */
        public int previewBg() {
            if (material() || flat()) {
                return paperKey;
            }
            return dark ? 0xFF1D1E18 : ink;
        }

        public int previewText() {
            return material() || flat() ? ink : PAPER;
        }

        public int keyHover() {
            if (material()) {
                return dark ? 0xFF3B383E : 0xFFE6E0E9;
            }
            if (flat()) {
                return paperKey;
            }
            return dark ? 0xFF2B2C25 : 0xFFFFFAF0;
        }

        public int actionKey() {
            if (material()) {
                return dark ? 0xFF3B383E : 0xFFE6E0E9;
            }
            if (flat()) {
                return paperKey;
            }
            return dark ? 0xFF1F201A : 0xFFE9E1D2;
        }

        public int actionKeyHover() {
            if (material()) {
                return dark ? 0xFF4A474F : 0xFFDED8E1;
            }
            if (flat()) {
                return paperKey;
            }
            return dark ? 0xFF292A23 : 0xFFF0E8DA;
        }

        public int cardFill() {
            return flat() ? paperDeep : paperKey;
        }

        public int cardStroke() {
            return material() || flat() ? keyStroke : (dark ? 0x29F2ECDF : 0x26161511);
        }

        public int cardShadow() {
            return material() || flat() ? 0x00000000 : (dark ? 0x33000000 : 0x14161511);
        }

        public int dotColor() {
            return material() ? muted : (flat() ? acid : (dark ? 0x29F2ECDF : 0x1F161511));
        }

        public int pressInner() {
            return material() ? 0x1F000000 : (flat() ? 0x33000000 : (dark ? 0x33000000 : 0x1F161511));
        }

        public float keyRadiusDp() {
            return flat() ? 10f : (material() ? 12f : 16f);
        }

        public float cardRadiusDp() {
            return flat() ? 14f : (material() ? 20f : 18f);
        }

        public float previewRadiusDp(boolean faithful) {
            if (flat()) {
                return 14f;
            }
            if (material()) {
                return 24f;
            }
            return faithful ? 20f : 18f;
        }

        public float fieldRadiusDp() {
            return flat() ? 10f : (material() ? 16f : 13f);
        }

        public float keyShadowDp() {
            return material() || flat() ? 0f : 3f;
        }

        public float keyBorderDp() {
            return flat() ? 1.5f : (material() ? 0f : 1f);
        }

        public float keyPressSinkDp() {
            return current() ? 2f : 0f;
        }

        public float cardShadowDp() {
            return material() || flat() ? 0f : 2f;
        }

        public boolean keyHighlight() {
            return !material() && !flat();
        }

        public Typeface labelTypeface() {
            return material() ? Theme.sansMedium() : Theme.mono();
        }

        public Typeface keyTypeface() {
            return material() ? Theme.sansMedium() : Theme.mono();
        }

        public Typeface bodyTypeface() {
            return material() ? Theme.sansRegular() : Theme.sansMedium();
        }

        public Typeface glyphTypeface() {
            return material() || flat() ? Theme.sansRegular() : Theme.serif();
        }

        public Typeface buttonTypeface() {
            return material() ? Theme.sansBold() : Theme.monoBold();
        }

        public Typeface codeTypeface() {
            return Theme.mono();
        }

        public static final Palette LIGHT = new Palette(
                Style.CURRENT, false,
                INK, INK_SOFT, PAPER, PAPER_DEEP, PAPER_KEY, MUTED,
                ORANGE, ORANGE_DEEP, ACID, KEY_STROKE, KEY_SHADOW,
                ON_INK_LABEL, ON_INK_DIVIDER, ON_INK_INSET, ON_INK_SHEEN,
                SOFT_SHADOW, SOFT_SHADOW_HOVER, SOFT_SHADOW_ENTER,
                INK, PAPER);

        public static final Palette DARK = new Palette(
                Style.CURRENT, true,
                0xFFF2ECDF, 0xFFD8D1C3, 0xFF151611, 0xFF10110E, 0xFF22231D, 0xFFA19988,
                ORANGE, ORANGE_DEEP, ACID, 0x38F2ECDF, 0x8C000000,
                0x66F2ECDF, 0x1AF2ECDF, 0x1FF2ECDF, 0x0CFFFFFF,
                0x33000000, 0x40000000, 0x33FF5B32,
                0xFFF2ECDF, 0xFF151611);

        public static final Palette FLAT_DARK = new Palette(
                Style.FLAT, true,
                0xFFF1EBDE, 0xFFC9C1B0, 0xFF10110C, 0xFF181914, 0xFF21221E, 0xFFA59E8C,
                0xFFE26E5B, 0xFFB94F3E, 0xFFBFD065, 0xFFBFD065, 0x00000000,
                0xFFA59E8C, 0x66BFD065, 0xBFBFD065, 0x00000000,
                0x00000000, 0x00000000, 0x00000000,
                0xFFBFD065, 0xFF21221E);

        public static final Palette FLAT_LIGHT = new Palette(
                Style.FLAT, false,
                0xFF21221E, 0xFF4B483D, 0xFFF7F2E7, 0xFFFFFFFF, 0xFFF1EBDE, 0xFF746E60,
                0xFFE26E5B, 0xFFB94F3E, 0xFFBFD065, 0xFFBFD065, 0x00000000,
                0xFF746E60, 0x99BFD065, 0xFFBFD065, 0x00000000,
                0x00000000, 0x00000000, 0x00000000,
                0xFFBFD065, 0xFF21221E);
    }

    public enum Mode { LIGHT, DARK }

    public static Style style(Context context) {
        int stored = Prefs.themeStyle(context);
        if (stored == Prefs.STYLE_MATERIAL_YOU) {
            return Style.MATERIAL_YOU;
        }
        if (stored == Prefs.STYLE_FLAT) {
            return Style.FLAT;
        }
        return Style.CURRENT;
    }

    public static Mode resolvedMode(Context context) {
        final int preference = Prefs.themeMode(context);
        if (preference == Prefs.THEME_LIGHT) {
            return Mode.LIGHT;
        }
        if (preference == Prefs.THEME_DARK) {
            return Mode.DARK;
        }
        final int uiMode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return uiMode == Configuration.UI_MODE_NIGHT_YES ? Mode.DARK : Mode.LIGHT;
    }

    public static boolean isDark(Context context) {
        return resolvedMode(context) == Mode.DARK;
    }

    private static volatile Palette materialLight;
    private static volatile Palette materialDark;

    public static Palette palette(Context context) {
        final boolean dark = isDark(context);
        final Style style = style(context);
        if (style == Style.FLAT) {
            return dark ? Palette.FLAT_DARK : Palette.FLAT_LIGHT;
        }
        if (style == Style.MATERIAL_YOU) {
            Palette cached = dark ? materialDark : materialLight;
            if (cached == null) {
                synchronized (Theme.class) {
                    cached = dark ? materialDark : materialLight;
                    if (cached == null) {
                        cached = materialPalette(context, dark);
                        if (dark) {
                            materialDark = cached;
                        } else {
                            materialLight = cached;
                        }
                    }
                }
            }
            return cached;
        }
        return dark ? Palette.DARK : Palette.LIGHT;
    }

    private static Palette materialPalette(Context context, boolean dark) {
        final int primary = dynamicAccent(context, dark);
        final int onPrimary = contrastOn(primary);
        final int primaryContainer = dynamicContainer(context, dark);
        final int onContainer = contrastOn(primaryContainer);

        final int surface = dark ? 0xFF141218 : 0xFFFEF7FF;
        final int surfaceLow = dark ? 0xFF1D1B20 : 0xFFF7F2FA;
        final int surfaceHigh = dark ? 0xFF2B2930 : 0xFFECE6F0;
        final int onSurface = dark ? 0xFFE6E0E9 : 0xFF1D1B20;
        final int onSurfaceVariant = dark ? 0xFFCAC4D0 : 0xFF49454F;
        final int outline = dark ? 0xFF938F99 : 0xFF79747E;
        final int outlineVariant = dark ? 0xFF49454F : 0xFFCAC4D0;

        return new Palette(
                Style.MATERIAL_YOU, dark,
                onSurface, onSurfaceVariant, surface, surfaceLow, surfaceHigh, onSurfaceVariant,
                primary, primaryContainer, primary, outlineVariant, 0x14000000,
                onSurfaceVariant, outlineVariant, withAlpha(outlineVariant, 0x66), 0x00000000,
                dark ? 0x33000000 : 0x14000000,
                dark ? 0x40000000 : 0x1F000000,
                withAlpha(primary, 0x33),
                primaryContainer, onContainer);
    }

    private static int dynamicAccent(Context context, boolean dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                int res = dark ? android.R.color.system_accent1_200
                        : android.R.color.system_accent1_600;
                return context.getColor(res);
            } catch (Throwable ignored) {
                // fall through to the Material baseline below
            }
        }
        return dark ? 0xFFD0BCFF : 0xFF6750A4;
    }

    private static int dynamicContainer(Context context, boolean dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                int res = dark ? android.R.color.system_accent1_700
                        : android.R.color.system_accent1_100;
                return context.getColor(res);
            } catch (Throwable ignored) {
                // fall through
            }
        }
        return dark ? 0xFF4F378B : 0xFFEADDFF;
    }

    private static int contrastOn(int color) {
        final double luminance = 0.2126 * linear(Color.red(color))
                + 0.7152 * linear(Color.green(color))
                + 0.0722 * linear(Color.blue(color));
        // Pick the higher WCAG contrast, not a fixed luminance threshold. Mid
        // tonal colors (common in Material You dark primaries) need black text
        // even when their raw luminance is below 0.5.
        final double whiteContrast = 1.05 / (luminance + 0.05);
        final double blackContrast = (luminance + 0.05) / 0.05;
        return whiteContrast >= blackContrast ? 0xFFFFFFFF : 0xFF000000;
    }

    private static double linear(int channel) {
        final double v = channel / 255.0;
        return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private static Typeface monoRegular;
    private static Typeface monoBold;
    private static boolean fontsInstalled;
    private static Typeface serifRegular;
    private static Typeface sansBold;
    private static Typeface sansMedium;
    private static Typeface sansRegular;
    private static Typeface agtRegular;

    private Theme() {
    }

    public static float dp(Context context, float value) {
        return value * context.getResources().getDisplayMetrics().density;
    }

    public static int dpi(Context context, float value) {
        return Math.round(dp(context, value));
    }

    public static float sp(Context context, float value) {
        return value * context.getResources().getDisplayMetrics().scaledDensity;
    }

    public static synchronized void install(Context context) {
        if (fontsInstalled) {
            return;
        }
        fontsInstalled = true;
        try {
            AssetManager assets = context.getApplicationContext().getAssets();
            monoRegular = Typeface.createFromAsset(assets, "fonts/CascadiaMono-Medium.ttf");
            monoBold = Typeface.createFromAsset(assets, "fonts/CascadiaMono-Bold.ttf");
            agtRegular = Typeface.createFromAsset(assets,
                    "fonts/AbstractGeometricTypeface-Regular.otf");
        } catch (Throwable ignored) {
            monoRegular = null;
            monoBold = null;
        }
    }

    public static synchronized Typeface mono() {
        if (monoRegular == null) {
            monoRegular = Typeface.create("monospace", Typeface.NORMAL);
        }
        return monoRegular;
    }

    public static synchronized Typeface monoBold() {
        if (monoBold == null) {
            monoBold = Typeface.create("monospace", Typeface.BOLD);
        }
        return monoBold;
    }

    public static synchronized Typeface serif() {
        if (serifRegular == null) {
            serifRegular = Typeface.create("serif", Typeface.NORMAL);
        }
        return serifRegular;
    }

    /** Abstract Geometric Typeface; only the Flat keyboard labels use it. */
    public static synchronized Typeface agt() {
        return agtRegular == null ? sansMedium() : agtRegular;
    }

    public static synchronized Typeface sansRegular() {
        if (sansRegular == null) {
            sansRegular = Typeface.create("sans-serif", Typeface.NORMAL);
        }
        return sansRegular;
    }

    public static synchronized Typeface sansBold() {
        if (sansBold == null) {
            sansBold = Typeface.create("sans-serif", Typeface.BOLD);
        }
        return sansBold;
    }

    public static synchronized Typeface sansMedium() {
        if (sansMedium == null) {
            sansMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        }
        return sansMedium;
    }
}
