package dev.oparlth.uninput.ui;

import android.content.Context;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;

import dev.oparlth.uninput.Prefs;

/**
 * Design tokens shared by the keyboard and the settings screen.
 *
 * Four visual systems:
 *   CURRENT         - warm paper/ink look, shown as 立体
 *   MATERIAL_YOU    - fixed Material 3 blue baseline
 *   MATERIAL_MONET  - full system Monet roles on Android 12+
 *   FLAT            - Abstract Geometric Typeface + outline look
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

    public enum Style { CURRENT, MATERIAL_YOU, MATERIAL_MONET, FLAT }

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

        private Palette(Builder builder) {
            this.style = builder.style;
            this.dark = builder.dark;
            this.ink = builder.ink;
            this.inkSoft = builder.inkSoft;
            this.paper = builder.paper;
            this.paperDeep = builder.paperDeep;
            this.paperKey = builder.paperKey;
            this.muted = builder.muted;
            this.orange = builder.orange;
            this.orangeDeep = builder.orangeDeep;
            this.acid = builder.acid;
            this.keyStroke = builder.keyStroke;
            this.keyShadow = builder.keyShadow;
            this.onInkLabel = builder.onInkLabel;
            this.onInkDivider = builder.onInkDivider;
            this.onInkInset = builder.onInkInset;
            this.onInkSheen = builder.onInkSheen;
            this.softShadow = builder.softShadow;
            this.softShadowHover = builder.softShadowHover;
            this.softShadowEnter = builder.softShadowEnter;
            this.container = builder.container;
            this.onContainer = builder.onContainer;
        }

        /** Named construction; avoids a 22-position argument list. */
        public static final class Builder {
            private Style style;
            private boolean dark;
            private int ink;
            private int inkSoft;
            private int paper;
            private int paperDeep;
            private int paperKey;
            private int muted;
            private int orange;
            private int orangeDeep;
            private int acid;
            private int keyStroke;
            private int keyShadow;
            private int onInkLabel;
            private int onInkDivider;
            private int onInkInset;
            private int onInkSheen;
            private int softShadow;
            private int softShadowHover;
            private int softShadowEnter;
            private int container;
            private int onContainer;

            public Builder style(Style value) { style = value; return this; }
            public Builder dark(boolean value) { dark = value; return this; }
            public Builder ink(int value) { ink = value; return this; }
            public Builder inkSoft(int value) { inkSoft = value; return this; }
            public Builder paper(int value) { paper = value; return this; }
            public Builder paperDeep(int value) { paperDeep = value; return this; }
            public Builder paperKey(int value) { paperKey = value; return this; }
            public Builder muted(int value) { muted = value; return this; }
            public Builder orange(int value) { orange = value; return this; }
            public Builder orangeDeep(int value) { orangeDeep = value; return this; }
            public Builder acid(int value) { acid = value; return this; }
            public Builder keyStroke(int value) { keyStroke = value; return this; }
            public Builder keyShadow(int value) { keyShadow = value; return this; }
            public Builder onInkLabel(int value) { onInkLabel = value; return this; }
            public Builder onInkDivider(int value) { onInkDivider = value; return this; }
            public Builder onInkInset(int value) { onInkInset = value; return this; }
            public Builder onInkSheen(int value) { onInkSheen = value; return this; }
            public Builder softShadow(int value) { softShadow = value; return this; }
            public Builder softShadowHover(int value) { softShadowHover = value; return this; }
            public Builder softShadowEnter(int value) { softShadowEnter = value; return this; }
            public Builder container(int value) { container = value; return this; }
            public Builder onContainer(int value) { onContainer = value; return this; }

            public Palette build() {
                return new Palette(this);
            }
        }

        public boolean material() {
            return style == Style.MATERIAL_YOU || style == Style.MATERIAL_MONET;
        }

        public boolean monet() {
            return style == Style.MATERIAL_MONET;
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

        public int primaryStroke() {
            return flat() ? keyStroke : (dark ? 0xFFFF6A45 : ink);
        }

        public int logoBorder() {
            return dark ? 0x33F2ECDF : 0x24161511;
        }

        public int cardShadow() {
            return material() || flat() ? 0x00000000 : (dark ? 0x33000000 : 0x14161511);
        }

        public int fieldFill() {
            return material() || flat() ? paperKey : (dark ? 0xFF1E1F19 : 0xFFEDE5D6);
        }

        public int fieldStroke() {
            return material() || flat() ? keyStroke : (dark ? 0x33F2ECDF : 0x26161511);
        }

        public int fieldInnerShadow() {
            return material() || flat() ? 0x00000000 : (dark ? 0x33000000 : 0x0F161511);
        }

        public int previewBadgeBg() {
            return 0x14F2ECDF;
        }

        public int previewBadgeStroke() {
            return 0x1FFFFFFF;
        }

        public int invalidText() {
            return material() ? orange : 0xFFFFB39A;
        }

        public int backdropStart() {
            if (material() || flat()) {
                return paper;
            }
            return dark ? 0xFF1D1E18 : 0xFFF7F2E7;
        }

        public int backdropEnd() {
            if (material()) {
                return paperDeep;
            }
            if (flat()) {
                return paper;
            }
            return dark ? paperDeep : 0xFFEBE3D3;
        }

        public int backdropGlow() {
            if (material() || flat()) {
                return 0x00000000;
            }
            return dark ? 0x10D8FF43 : 0x44FFFFFF;
        }

        public int backdropGrounding() {
            if (material() || flat()) {
                return 0x00000000;
            }
            return dark ? 0x40000000 : 0x0A2A1D0D;
        }

        public int backdropHairline() {
            return dark ? 0x24F2ECDF : 0x17161511;
        }

        public int backdropHairlineTop() {
            return dark ? 0x33F2ECDF : 0x24161511;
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

        public static final Palette LIGHT = new Builder()
                .style(Style.CURRENT).dark(false)
                .ink(INK).inkSoft(INK_SOFT).paper(PAPER).paperDeep(PAPER_DEEP)
                .paperKey(PAPER_KEY).muted(MUTED).orange(ORANGE).orangeDeep(ORANGE_DEEP)
                .acid(ACID).keyStroke(KEY_STROKE).keyShadow(KEY_SHADOW)
                .onInkLabel(ON_INK_LABEL).onInkDivider(ON_INK_DIVIDER)
                .onInkInset(ON_INK_INSET).onInkSheen(ON_INK_SHEEN)
                .softShadow(SOFT_SHADOW).softShadowHover(SOFT_SHADOW_HOVER)
                .softShadowEnter(SOFT_SHADOW_ENTER).container(INK).onContainer(PAPER)
                .build();

        public static final Palette DARK = new Builder()
                .style(Style.CURRENT).dark(true)
                .ink(0xFFF2ECDF).inkSoft(0xFFD8D1C3).paper(0xFF151611)
                .paperDeep(0xFF10110E).paperKey(0xFF22231D).muted(0xFFA19988)
                .orange(ORANGE).orangeDeep(ORANGE_DEEP).acid(ACID)
                .keyStroke(0x38F2ECDF).keyShadow(0x8C000000)
                .onInkLabel(0x66F2ECDF).onInkDivider(0x1AF2ECDF)
                .onInkInset(0x1FF2ECDF).onInkSheen(0x0CFFFFFF)
                .softShadow(0x33000000).softShadowHover(0x40000000)
                .softShadowEnter(0x33FF5B32).container(0xFFF2ECDF)
                .onContainer(0xFF151611).build();

        public static final Palette FLAT_DARK = new Builder()
                .style(Style.FLAT).dark(true)
                .ink(0xFFF1EBDE).inkSoft(0xFFC9C1B0).paper(0xFF10110C)
                .paperDeep(0xFF181914).paperKey(0xFF21221E).muted(0xFFA59E8C)
                .orange(0xFFE26E5B).orangeDeep(0xFFB94F3E).acid(0xFFBFD065)
                .keyStroke(0xFFBFD065).keyShadow(0x00000000)
                .onInkLabel(0xFFA59E8C).onInkDivider(0x66BFD065)
                .onInkInset(0xBFBFD065).onInkSheen(0x00000000)
                .softShadow(0x00000000).softShadowHover(0x00000000)
                .softShadowEnter(0x00000000).container(0xFFBFD065)
                .onContainer(0xFF21221E).build();

        public static final Palette FLAT_LIGHT = new Builder()
                .style(Style.FLAT).dark(false)
                .ink(0xFF21221E).inkSoft(0xFF4B483D).paper(0xFFF7F2E7)
                .paperDeep(0xFFFFFFFF).paperKey(0xFFF1EBDE).muted(0xFF746E60)
                .orange(0xFFE26E5B).orangeDeep(0xFFB94F3E).acid(0xFFBFD065)
                .keyStroke(0xFFBFD065).keyShadow(0x00000000)
                .onInkLabel(0xFF746E60).onInkDivider(0x99BFD065)
                .onInkInset(0xFFBFD065).onInkSheen(0x00000000)
                .softShadow(0x00000000).softShadowHover(0x00000000)
                .softShadowEnter(0x00000000).container(0xFFBFD065)
                .onContainer(0xFF21221E).build();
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
        if (stored == Prefs.STYLE_MATERIAL_MONET) {
            return Style.MATERIAL_MONET;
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

    /** Kept as a no-op so existing callers stay valid; Monet is resolved live. */
    public static void invalidateMaterialPalettes() {
    }

    public static Palette palette(Context context) {
        final boolean dark = isDark(context);
        final Style style = style(context);
        if (style == Style.FLAT) {
            return dark ? Palette.FLAT_DARK : Palette.FLAT_LIGHT;
        }
        if (style == Style.MATERIAL_YOU || style == Style.MATERIAL_MONET) {
            return materialPalette(context, dark, style == Style.MATERIAL_MONET);
        }
        return dark ? Palette.DARK : Palette.LIGHT;
    }

    private static Palette materialPalette(Context context, boolean dark, boolean monet) {
        final int primary;
        final int primaryContainer;
        final int secondary;
        final int secondaryContainer;
        final int tertiary;
        final int surface;
        int surfaceLow;
        int surfaceHigh;
        final int onSurface;
        final int onSurfaceVariant;
        final int outline;
        final int outlineVariant;
        if (monet) {
            primary = monet(context, dark, android.R.color.system_accent1_600,
                    android.R.color.system_accent1_200, 0xFF4B5D8B);
            primaryContainer = monet(context, dark, android.R.color.system_accent1_100,
                    android.R.color.system_accent1_700, 0xFFD9E2FF);
            secondary = monet(context, dark, android.R.color.system_accent2_600,
                    android.R.color.system_accent2_200, 0xFF535F70);
            secondaryContainer = monet(context, dark, android.R.color.system_accent2_100,
                    android.R.color.system_accent2_700, 0xFFD7E3F7);
            tertiary = monet(context, dark, android.R.color.system_accent3_600,
                    android.R.color.system_accent3_200, 0xFF6A567F);
            surface = monet(context, dark, android.R.color.system_neutral1_0,
                    android.R.color.system_neutral1_900, 0xFFFEF7FF);
            surfaceLow = monet(context, dark, android.R.color.system_neutral1_50,
                    android.R.color.system_neutral1_800, 0xFFF7F2FA);
            surfaceHigh = monet(context, dark, android.R.color.system_neutral1_100,
                    android.R.color.system_neutral1_700, 0xFFECE6F0);
            onSurface = monet(context, dark, android.R.color.system_neutral1_900,
                    android.R.color.system_neutral1_100, 0xFF1D1B20);
            onSurfaceVariant = monet(context, dark, android.R.color.system_neutral2_700,
                    android.R.color.system_neutral2_300, 0xFF49454F);
            outline = monet(context, dark, android.R.color.system_neutral2_500,
                    android.R.color.system_neutral2_500, 0xFF79747E);
            outlineVariant = monet(context, dark, android.R.color.system_neutral2_200,
                    android.R.color.system_neutral2_700, 0xFFCAC4D0);
        } else {
            // Fixed Material 3 blue baseline; deliberately independent of the
            // wallpaper so it remains the stable "Material You Blue" choice.
            primary = dark ? 0xFFB3C6F9 : 0xFF4B5D8B;
            primaryContainer = dark ? 0xFF33456A : 0xFFD9E2FF;
            secondary = dark ? 0xFFBCC7DB : 0xFF535F70;
            secondaryContainer = dark ? 0xFF37474F : 0xFFD7E3F7;
            tertiary = dark ? 0xFFD5BDEC : 0xFF6A567F;
            surface = dark ? 0xFF141218 : 0xFFFEF7FF;
            surfaceLow = dark ? 0xFF1D1B20 : 0xFFF7F2FA;
            surfaceHigh = dark ? 0xFF2B2930 : 0xFFECE6F0;
            onSurface = dark ? 0xFFE6E0E9 : 0xFF1D1B20;
            onSurfaceVariant = dark ? 0xFFCAC4D0 : 0xFF49454F;
            outline = dark ? 0xFF938F99 : 0xFF79747E;
            outlineVariant = dark ? 0xFF49454F : 0xFFCAC4D0;
        }

        final int onPrimary = contrastOn(primary);
        // The system palette exposes 0/50/100, not the M3 98/96/92 surface
        // container tones. Mix adjacent neutral tones for a softer card/key
        // ladder instead of jumping from pure white to a heavy gray.
        if (monet && !dark) {
            surfaceLow = blend(surface, surfaceLow, 0.5f);
            surfaceHigh = blend(surfaceLow, surfaceHigh, 0.5f);
        }
        // Selected tonal controls use secondaryContainer in Material 3, not
        // primaryContainer; keeping the primary container for enter accents
        // avoids the "everything is blue" look of the first Monet pass.
        final int containerColor = monet ? secondaryContainer : primaryContainer;
        final int onContainer = contrastOn(containerColor);
        final int shadow = withAlpha(onSurface, dark ? 0x33 : 0x14);

        return new Palette.Builder()
                .style(monet ? Style.MATERIAL_MONET : Style.MATERIAL_YOU).dark(dark)
                .ink(onSurface).inkSoft(onSurfaceVariant).paper(surface)
                .paperDeep(surfaceLow).paperKey(surfaceHigh).muted(onSurfaceVariant)
                .orange(primary).orangeDeep(primaryContainer).acid(tertiary)
                // Dark surfaces already sit close to the tonal button fill;
                // use the stronger outline role so settings options keep a
                // readable edge instead of dissolving into the card.
                .keyStroke(dark ? outline : outlineVariant).keyShadow(shadow)
                .onInkLabel(onSurfaceVariant).onInkDivider(outlineVariant)
                .onInkInset(withAlpha(outlineVariant, 0x66)).onInkSheen(0x00000000)
                .softShadow(shadow)
                .softShadowHover(withAlpha(onSurface, dark ? 0x40 : 0x1F))
                .softShadowEnter(withAlpha(primary, 0x33))
                .container(containerColor).onContainer(onContainer).build();
    }

    /** Linear RGB-ish mix used only to hit the missing surface-container tones. */
    private static int blend(int from, int to, float amount) {
        final float t = Math.max(0f, Math.min(1f, amount));
        final int a = Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * t);
        final int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * t);
        final int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * t);
        final int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t);
        return Color.argb(a, r, g, b);
    }

    /** Resolve one system Monet tone, or the pre-S fallback. */
    private static int monet(Context context, boolean dark, int lightRes,
                             int darkRes, int fallback) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return context.getColor(dark ? darkRes : lightRes);
            } catch (Throwable ignored) {
                // Fall through to the Material baseline.
            }
        }
        return fallback;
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
        try {
            AssetManager assets = context.getApplicationContext().getAssets();
            monoRegular = Typeface.createFromAsset(assets, "fonts/CascadiaMono-Medium.ttf");
            monoBold = Typeface.createFromAsset(assets, "fonts/CascadiaMono-Bold.ttf");
            agtRegular = Typeface.createFromAsset(assets,
                    "fonts/AbstractGeometricTypeface-Regular.otf");
            fontsInstalled = true;
        } catch (Throwable ignored) {
            // Keep the install flag false so a later call can retry; mono() and
            // agt() already have system-typeface fallbacks.
            monoRegular = null;
            monoBold = null;
            agtRegular = null;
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
