package dev.oparlth.uninput.ui;

import dev.oparlth.uninput.AppearanceConfig;
import dev.oparlth.uninput.R;
import dev.oparlth.uninput.core.InputState;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The whole keyboard plate: dark preview strip on top, then the 4x4 hex pad
 * with the backspace / enter column on its right, then a micro footer.
 *
 * Sizing is deliberately explicit (dp, not wrap_content) so the IME reports a
 * stable height to the system. Landscape switches to an 8x2 pad.
 */
public final class ImePanelView extends FrameLayout {

    public interface Callback {
        void onDigit(char value);

        void onBackspace();

        void onBackspaceRepeat();

        void onEnter();

        void onOpenSettings();
    }

    private static final int MAX_PANEL_WIDTH_DP = 620;

    private final Callback callback;
    private final float density;
    private final PreviewStripView preview;
    private final LinearLayout column;
    private View pad;
    private final int previewMode;
    private final int heightMode;
    private final boolean softShadow;
    private final Theme.Palette palette;
    private final TapSound tapSound;
    private final AppearanceConfig config;

    private int baseSidePadding;
    private int baseTopPadding;
    private int baseBottomPadding;
    private int safeLeft;
    private int safeTop;
    private int safeRight;
    private int safeBottom;
    private int panelWidthLimit;

    private final boolean compact;
    private final int columns;
    private final int rows;
    private final int actionWidth;
    private final int spacerWidth;

    public ImePanelView(Context context, AppearanceConfig config, Theme.Palette palette,
                        Callback callback) {
        super(context);
        this.callback = callback;
        this.density = getResources().getDisplayMetrics().density;
        this.compact = context.getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        this.columns = compact ? 8 : 4;
        this.rows = compact ? 2 : 4;
        this.actionWidth = dpi(compact ? 62f : 64f);
        this.spacerWidth = dpi(compact ? 6f : 8f);
        this.panelWidthLimit = dpi(MAX_PANEL_WIDTH_DP);
        this.previewMode = config.previewMode;
        this.heightMode = config.heightMode;
        this.softShadow = config.softShadow;
        this.palette = palette;
        this.config = config;
        this.tapSound = new TapSound(context, config);

        setClipChildren(false);
        setClipToPadding(false);
        setBackground(new PaperBackdropDrawable(density, palette));

        column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setClipChildren(false);
        column.setClipToPadding(false);

        FrameLayout.LayoutParams columnParams = new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        columnParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        addView(column, columnParams);

        baseSidePadding = dpi(compact ? 9f : 10f);
        baseTopPadding = dpi(compact ? 6f : 8f);
        // Safe-area insets are added separately; Material/Flat no longer need
        // the extra footer-sized strip because they have no footer.
        baseBottomPadding = dpi(compact ? 5f : 8f);
        column.setPadding(baseSidePadding, baseTopPadding, baseSidePadding, baseBottomPadding);

        preview = new PreviewStripView(context, previewMode, palette, config.logoAsGear);
        preview.setMode(previewMode);
        preview.setElevation(dp(palette.material() || palette.flat() ? 0f : 6f));
        preview.setFocusable(true);
        preview.setClickable(true);
        preview.setOnLogoClickListener(() -> {
            if (config.haptic) {
                preview.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
            }
            if (callback != null) {
                callback.onOpenSettings();
            }
        });
        final boolean faithful = previewMode == AppearanceConfig.PREVIEW_FAITHFUL;
        final float previewRadius = palette.previewRadiusDp(faithful);
        preview.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(),
                        dp(previewRadius));
            }
        });
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dpi(faithful ? 102f : (compact ? 54f : 58f)));
        previewParams.bottomMargin = dpi(faithful ? 9f : (compact ? 7f : 8f));
        column.addView(preview, previewParams);

        pad = buildPad(context);
        column.addView(pad, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, buildPadHeight()));

        if (!compact && !palette.material() && !palette.flat()) {
            TextView footer = buildFooter(context);
            LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            footerParams.topMargin = dpi(3f);
            column.addView(footer, footerParams);
        }
    }

    private View buildPad(Context context) {
        final int rowHeight = rowHeightPx();
        final int gap = rowGapPx();
        final int halfGap = Math.round(gap / 2f);
        final float labelScale = AppearanceConfig.heightScale(heightMode);

        LinearLayout keyboardRow = new LinearLayout(context);
        keyboardRow.setOrientation(LinearLayout.HORIZONTAL);
        keyboardRow.setClipChildren(false);

        LinearLayout grid = new LinearLayout(context);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setClipChildren(false);

        String[] labels = {"0", "1", "2", "3", "4", "5",
                "6", "7", "8", "9", "A", "B",
                "C", "D", "E", "F"};

        int index = 0;
        for (int row = 0; row < rows; row++) {
            LinearLayout line = new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setClipChildren(false);
            for (int col = 0; col < columns; col++) {
                KeyView key = new KeyView(context, KeyView.TYPE_DIGIT, labels[index],
                        config, palette, keyListener);
                if (palette.flat()) {
                    // The AGT file is the only typeface used by Flat key labels.
                    // Keep its optical size fixed across the three key heights.
                    key.setLabelSize(Theme.dp(context, 32f));
                } else {
                    key.setLabelSize(Math.max(dp(16f), dp((compact ? (palette.material() ? 18f : 20f)
                            : (palette.material() ? 22f : 24f)) * labelScale)));
                }
                key.setSoftShadowEnabled(softShadow);
                key.setTapSound(tapSound);
                key.setContentDescription(getContext().getString(R.string.key_input, labels[index]));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
                params.setMargins(halfGap, halfGap, halfGap, halfGap);
                line.addView(key, params);
                index++;
            }
            grid.addView(line, new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, 0, 1f));
        }

        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(
                0, LayoutParams.MATCH_PARENT, 1f);
        keyboardRow.addView(grid, gridParams);

        View spacer = new View(context);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(
                spacerWidth, 1);
        keyboardRow.addView(spacer, spacerParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setClipChildren(false);

        KeyView backspace = new KeyView(context, KeyView.TYPE_BACKSPACE, null,
                config, palette, keyListener);
        backspace.setSoftShadowEnabled(softShadow);
        backspace.setTapSound(tapSound);
        backspace.setContentDescription(getContext().getString(R.string.key_backspace));
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, 0, 1f);
        backParams.setMargins(halfGap, halfGap, halfGap, halfGap);
        actions.addView(backspace, backParams);

        KeyView enter = new KeyView(context, KeyView.TYPE_ENTER, null,
                config, palette, keyListener);
        enter.setSoftShadowEnabled(softShadow);
        enter.setTapSound(tapSound);
        enter.setContentDescription(getContext().getString(R.string.key_enter));
        LinearLayout.LayoutParams enterParams = new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, 0, 1f);
        enterParams.setMargins(halfGap, halfGap, halfGap, halfGap);
        actions.addView(enter, enterParams);

        keyboardRow.addView(actions, new LinearLayout.LayoutParams(
                actionWidth, LayoutParams.MATCH_PARENT));

        return keyboardRow;
    }

    private int rowHeightPx() {
        final float base = compact ? 44f : (palette.material() ? 48f : 45f);
        return Math.round(dpi(base) * AppearanceConfig.heightScale(heightMode));
    }

    private int rowGapPx() {
        final float base = compact ? 5f : (palette.material() ? 4f : 6f);
        return Math.max(dpi(1f),
                Math.round(dpi(base) * AppearanceConfig.heightScale(heightMode)));
    }

    private int buildPadHeight() {
        return rows * rowHeightPx() + (rows - 1) * rowGapPx() + rowGapPx();
    }

    /** Release the SoundPool when the service replaces/destroys this panel. */
    public void releaseSound() {
        tapSound.release();
    }

    private TextView buildFooter(Context context) {
        TextView footer = new TextView(context);
        footer.setText(R.string.keyboard_footer);
        footer.setTypeface(palette.labelTypeface());
        footer.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(7f));
        footer.setLetterSpacing(0.12f);
        footer.setTextColor(withAlpha(palette.muted, 0xCC));
        footer.setGravity(Gravity.CENTER);
        footer.setIncludeFontPadding(false);
        footer.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        return footer;
    }

    private final KeyView.Listener keyListener = new KeyView.Listener() {
        @Override
        public void onKey(KeyView key) {
            dispatch(key, false);
        }

        @Override
        public void onRepeat(KeyView key) {
            dispatch(key, true);
        }
    };

    private void dispatch(KeyView key, boolean repeat) {
        if (callback == null) {
            return;
        }
        switch (key.getKeyType()) {
            case KeyView.TYPE_BACKSPACE:
                if (repeat) {
                    callback.onBackspaceRepeat();
                } else {
                    callback.onBackspace();
                }
                break;
            case KeyView.TYPE_ENTER:
                if (!repeat) {
                    callback.onEnter();
                }
                break;
            case KeyView.TYPE_DIGIT:
            default:
                if (!repeat) {
                    callback.onDigit(key.getLabel().charAt(0));
                }
                break;
        }
    }

    /** Update the live preview from the single input-session snapshot. */
    public void setInputState(InputState state) {
        preview.setInputState(state);
    }

    /** Orange pulse when a buffer is discarded (invalid codepoint / 7th digit). */
    public void flashReset() {
        preview.flashReset();
    }

    /** Apply the current safe-area values from the IME window. */
    public void applyImeInsets(WindowInsets insets) {
        final SafeInsets safe = SafeInsets.forIme(getContext(), insets);
        setSafeInsets(safe.left, safe.top, safe.right, safe.bottom);
    }

    private void setSafeInsets(int left, int top, int right, int bottom) {
        if (safeLeft == left && safeTop == top && safeRight == right && safeBottom == bottom) {
            return;
        }
        safeLeft = left;
        safeTop = top;
        safeRight = right;
        safeBottom = bottom;
        column.setPadding(baseSidePadding + left, baseTopPadding + top,
                baseSidePadding + right, baseBottomPadding + bottom);
        requestLayout();
    }

    @Override
    public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        applyImeInsets(insets);
        return insets;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        requestApplyInsets();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        final int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        final int contentWidth = compact ? widthSize : Math.min(widthSize, panelWidthLimit);
        final ViewGroup.LayoutParams padParams = pad.getLayoutParams();
        final int padWidth = Math.max(0, contentWidth
                - column.getPaddingLeft() - column.getPaddingRight());
        final int desiredPadHeight = heightMode == AppearanceConfig.HEIGHT_SQUARE
                ? squarePadHeight(padWidth) : buildPadHeight();
        if (padParams.height != desiredPadHeight) {
            padParams.height = desiredPadHeight;
        }
        column.measure(MeasureSpec.makeMeasureSpec(contentWidth, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int desiredHeight = column.getMeasuredHeight();
        final int measuredWidth = widthMode == MeasureSpec.UNSPECIFIED
                ? contentWidth : widthSize;
        final int measuredHeight = MeasureSpec.getMode(heightMeasureSpec)
                == MeasureSpec.UNSPECIFIED
                ? desiredHeight : resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(measuredWidth, measuredHeight);
    }

    /**
     * "Square" means the digit key's visible body (inside the outer border)
     * has equal width and height. Width is still decided by the normal weight
     * layout; this only derives the row height from that same width.
     */
    private int squarePadHeight(int padWidth) {
        final int gap = rowGapPx();
        final int halfGap = Math.round(gap / 2f);
        final int gridWidth = Math.max(0, padWidth - actionWidth - spacerWidth);
        // LinearLayout weight distribution subtracts horizontal margins first.
        final int keyViewWidth = Math.max(0,
                (gridWidth - columns * 2 * halfGap) / columns);
        // The keycap fills the KeyView; horizontal margins live outside it.
        // Therefore the visible body width is the KeyView width, not width
        // minus another gap.
        final int bodyWidth = keyViewWidth;
        // Current has a hard drop shadow below the body; the visible body is
        // shorter than the view by that offset. Material/Flat have no offset.
        final int bodyHeight = bodyWidth + Math.round(palette.keyShadowDp() * density);
        final int body = Math.max(1, bodyHeight);
        return rows * (body + gap);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        final int columnWidth = column.getMeasuredWidth();
        final int x = (getWidth() - columnWidth) / 2;
        column.layout(x, 0, x + columnWidth, column.getMeasuredHeight());
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private int dpi(float value) {
        return Theme.dpi(getContext(), value);
    }

    private float dp(float value) {
        return Theme.dp(getContext(), value);
    }
}
