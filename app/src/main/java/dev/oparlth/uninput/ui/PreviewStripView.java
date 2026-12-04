package dev.oparlth.uninput.ui;

import dev.oparlth.uninput.AppearanceConfig;
import dev.oparlth.uninput.R;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;

import dev.oparlth.uninput.core.Codepoint;
import dev.oparlth.uninput.core.InputState;

/**
 * The dark "suggestion" strip of the prototype, rebuilt as the keyboard's
 * live code-point preview:
 *
 *   U+ badge | CODE POINT / 码点  U+1F600 (typed slots + dim placeholders)
 *            | divider | GLYPH / 字符  😀
 *
 * The glyph is rendered by Android itself (system serif + color emoji), which
 * is exactly what the target app will display when the code point is
 * committed -- the preview is not a picture of a font, it is the character.
 */
public final class PreviewStripView extends View {

    public interface OnLogoClickListener {
        void onLogoClick();
    }

    private final float density;
    private final Paint mono = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint codePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint namePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Theme.Palette palette;
    private final RectF rect = new RectF();
    private final RectF logoRect = new RectF();
    private final Path clipPath = new Path();
    private final Path logoClip = new Path();
    private final Drawable logo;
    private final Drawable gear;
    private final boolean logoAsGear;
    private final int touchSlop;

    private OnLogoClickListener logoClickListener;
    private float downX;
    private float downY;
    private boolean logoPressed;

    private InputState state = InputState.empty();
    private String digits = "";
    private int mode = 0;
    private int codePoint = -1;
    private boolean valid;
    private boolean invisible;
    private float flash;

    private ValueAnimator flashAnimator;

    public void setMode(int mode) {
        this.mode = mode == AppearanceConfig.PREVIEW_FAITHFUL
                ? AppearanceConfig.PREVIEW_FAITHFUL : 0;
        invalidate();
    }

    public int getMode() {
        return mode;
    }

    public PreviewStripView(Context context, int previewMode, Theme.Palette palette,
                            boolean logoAsGear) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        this.logoAsGear = logoAsGear;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.mode = previewMode == AppearanceConfig.PREVIEW_FAITHFUL
                ? AppearanceConfig.PREVIEW_FAITHFUL : 0;
        this.palette = palette;
        logo = context.getDrawable(R.drawable.logo_mark);
        gear = context.getDrawable(R.drawable.ic_settings_gear);

        mono.setTypeface(Theme.mono());
        mono.setTextAlign(Paint.Align.LEFT);
        labelPaint.setTypeface(palette.labelTypeface());
        labelPaint.setColor(palette.onInkLabel);
        labelPaint.setLetterSpacing(0.16f);
        codePaint.setTypeface(palette.codeTypeface());
        codePaint.setColor(palette.previewText());
        glyphPaint.setTypeface(palette.glyphTypeface());
        glyphPaint.setColor(palette.acid);
        glyphPaint.setTextAlign(Paint.Align.CENTER);

        namePaint.setTypeface(palette.labelTypeface());
        namePaint.setColor(palette.acid);
        namePaint.setTextAlign(Paint.Align.CENTER);
        namePaint.setLetterSpacing(0.02f);
        paint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(palette.acid);

        setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setClickable(true);
        setFocusable(true);
        setContentDescription(describe(getContext().getString(R.string.preview_empty)));
    }

    public void setOnLogoClickListener(OnLogoClickListener listener) {
        logoClickListener = listener;
    }

    private String describe(String base) {
        return base + getContext().getString(R.string.a11y_join)
                + getContext().getString(R.string.preview_open_settings);
    }

    /** Feed the current input snapshot; parsing lives in InputState. */
    public void setInputState(InputState next) {
        if (next == null) {
            next = InputState.empty();
        }
        if (next.equals(state)) {
            return;
        }
        state = next;
        digits = next.digits;
        codePoint = next.codePoint;
        valid = next.valid;
        invisible = next.invisible;
        invalidate();
        announce();
    }

    private void announce() {
        if (digits.isEmpty()) {
            setContentDescription(describe(getContext().getString(R.string.preview_empty)));
            return;
        }
        String code = "U+" + Codepoint.displayCode(codePoint < 0 ? 0 : codePoint);
        if (!valid) {
            setContentDescription(describe(getContext().getString(R.string.preview_incomplete)));
        } else if (invisible) {
            String name = InvisibleNames.of(codePoint);
            setContentDescription(describe(getContext().getString(R.string.preview_invisible,
                    code, name == null ? "" : name)));
        } else {
            setContentDescription(describe(getContext().getString(R.string.preview_character,
                    code, Codepoint.toText(codePoint))));
        }

    }

    /** Orange border flash: the prototype's "buffer reset" feedback. */
    public void flashReset() {
        if (flashAnimator != null) {
            flashAnimator.cancel();
        }
        flashAnimator = ValueAnimator.ofFloat(1f, 0f);
        flashAnimator.setDuration(360L);
        flashAnimator.setInterpolator(new DecelerateInterpolator());
        flashAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                flash = (float) animation.getAnimatedValue();
                invalidate();
            }
        });
        flashAnimator.start();
    }

    private void drawGearBadge(Canvas canvas, RectF bounds) {
        if (gear == null) {
            return;
        }
        final float radius = palette.material()
                ? bounds.width() / 2f : dp(10f);
        if (palette.material()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.container);
            canvas.drawCircle(bounds.centerX(), bounds.centerY(), bounds.width() / 2f, paint);
            gear.setTint(palette.onContainer);
        } else if (palette.flat()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.paperKey);
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.5f));
            paint.setColor(palette.keyStroke);
            canvas.drawRoundRect(bounds, radius, radius, paint);
            gear.setTint(palette.ink);
        } else {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(withAlpha(palette.ink, 0x33));
            RectF shadow = new RectF(bounds);
            shadow.offset(0f, dp(2f));
            canvas.drawRoundRect(shadow, radius, radius, paint);
            paint.setColor(palette.paperKey);
            canvas.drawRoundRect(bounds, radius, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density));
            paint.setColor(palette.onInkInset);
            canvas.drawRoundRect(bounds, radius, radius, paint);
            gear.setTint(palette.ink);
        }
        final float size = bounds.width() * 0.56f;
        final float left = bounds.centerX() - size / 2f;
        final float top = bounds.centerY() - size / 2f;
        gear.setBounds((int) left, (int) top, (int) (left + size), (int) (top + size));
        gear.draw(canvas);
        paint.setStyle(Paint.Style.FILL);
    }

    private void updateLogoRect() {
        final boolean faithful = mode == AppearanceConfig.PREVIEW_FAITHFUL;
        final float pad = dp(faithful ? 17f : 13f);
        final float badge = dp(34f);
        final float top = (getHeight() - badge) / 2f;
        logoRect.set(pad, top, pad + badge, top + badge);
    }

    private boolean insideLogo(float x, float y) {
        updateLogoRect();
        return logoRect.contains(x, y);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (!insideLogo(event.getX(), event.getY())) {
                    return false;
                }
                downX = event.getX();
                downY = event.getY();
                logoPressed = true;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (logoPressed
                        && (Math.abs(event.getX() - downX) > touchSlop
                        || Math.abs(event.getY() - downY) > touchSlop)) {
                    logoPressed = false;
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (logoPressed && insideLogo(event.getX(), event.getY())) {
                    performClick();
                }
                logoPressed = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                logoPressed = false;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        if (logoClickListener != null) {
            logoClickListener.onLogoClick();
        }
        return true;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.addAction(AccessibilityNodeInfo.ACTION_CLICK);
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle arguments) {
        if (action == AccessibilityNodeInfo.ACTION_CLICK) {
            performClick();
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (flashAnimator != null) {
            flashAnimator.cancel();
            flashAnimator = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        if (w == 0 || h == 0) {
            return;
        }
        final boolean faithful = mode == AppearanceConfig.PREVIEW_FAITHFUL;
        final float radius = dp(palette.previewRadiusDp(faithful));
        final float pad = dp(faithful ? 17f : 13f);

        rect.set(0, 0, w, h);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(palette.previewBg());
        canvas.drawRoundRect(rect, radius, radius, paint);

        // 120deg sheen from the top-left. Material and Flat use none.
        if (palette.onInkSheen != 0) {
            paint.setShader(new LinearGradient(0, 0, w * 0.62f, h,
                    palette.onInkSheen, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setShader(null);
        }

        // inset hairline
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, density));
        paint.setColor(palette.onInkInset);
        rect.set(density * 0.5f, density * 0.5f, w - density * 0.5f, h - density * 0.5f);
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setStyle(Paint.Style.FILL);

        final float labelSize = faithful ? dp(7.5f)
                : dp(Math.max(7f, h / density * 0.115f));
        final float codeSize = faithful ? dp(28f) : dp(h / density * 0.38f);
        final float glyphSize = faithful ? dp(43f) : dp(h / density * 0.42f);
        labelPaint.setTextSize(labelSize);
        labelPaint.setLetterSpacing(faithful ? 0.18f : 0.16f);
        codePaint.setTextSize(codeSize);
        glyphPaint.setTextSize(glyphSize);

        final float labelBaseline = faithful ? dp(36f) : pad + labelSize * 1.02f;
        final float codeBaseline = faithful ? dp(73f) : h - dp(11f);
        final float glyphBaselineLocal = faithful ? dp(84f) : h - dp(9f);

        // ---------------------------------------------------------- badge --
        final float badge = dp(34f);
        final float badgeTop = (h - badge) / 2f;
        rect.set(pad, badgeTop, pad + badge, badgeTop + badge);
        logoRect.set(rect);
        if (logoAsGear) {
            drawGearBadge(canvas, rect);
        } else if (logo != null) {
            logoClip.reset();
            logoClip.addRoundRect(logoRect, dp(10f), dp(10f), Path.Direction.CW);
            canvas.save();
            canvas.clipPath(logoClip);
            logo.setBounds((int) logoRect.left, (int) logoRect.top,
                    (int) logoRect.right, (int) logoRect.bottom);
            logo.draw(canvas);
            canvas.restore();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density));
            paint.setColor(palette.onInkInset);
            canvas.drawRoundRect(rect, dp(10f), dp(10f), paint);
            paint.setStyle(Paint.Style.FILL);
        } else {
            paint.setColor(palette.previewBadgeBg());
            canvas.drawRoundRect(rect, dp(10f), dp(10f), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(palette.previewBadgeStroke());
            canvas.drawRoundRect(rect, dp(10f), dp(10f), paint);
            paint.setStyle(Paint.Style.FILL);
            mono.setTypeface(Theme.monoBold());
            mono.setTextSize(dp(12.5f));
            mono.setColor(palette.acid);
            mono.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics badgeFm = mono.getFontMetrics();
            canvas.drawText("U+", rect.centerX(), rect.centerY() - (badgeFm.ascent + badgeFm.descent) / 2f, mono);
            mono.setTextAlign(Paint.Align.LEFT);
        }

        // ------------------------------------------------- right glyph block --
        final float rightWidth = dp(faithful ? 92f : 86f);
        final float rightLeft = w - pad - rightWidth;
        final float dividerX = rightLeft - dp(9f);

        paint.setColor(palette.onInkDivider);
        canvas.drawRect(dividerX, pad + dp(2f), dividerX + Math.max(1f, density), h - pad - dp(2f), paint);

        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setColor(palette.onInkLabel);
        labelPaint.setTextSize(labelSize);
        String charLabel = digits.isEmpty() ? getContext().getString(R.string.preview_label_glyph)
                : !valid ? getContext().getString(R.string.preview_label_no_glyph)
                : invisible ? getContext().getString(R.string.preview_label_invisible)
                : getContext().getString(R.string.preview_label_glyph);
        charLabel = fitLabel(charLabel, labelPaint, rightWidth - dp(4f));
        canvas.drawText(charLabel, rightLeft + rightWidth / 2f, labelBaseline, labelPaint);
        labelPaint.setTextAlign(Paint.Align.LEFT);

        final float glyphCenterX = rightLeft + rightWidth / 2f;
        // Keep the glyph inside the strip: never above the label, never below
        // the rounded corner. The label baseline and the glyph block share the
        // remaining height.
        final float glyphCenterY = (labelBaseline + dp(2f) + glyphBaselineLocal) / 2f;
        if (digits.isEmpty()) {
            glyphPaint.setTypeface(Theme.serif());
            glyphPaint.setColor(withAlpha(palette.previewText(), 0x26));
            glyphPaint.setTextSize(dp(h / density * 0.34f));
            canvas.drawText("U+", glyphCenterX, glyphBaselineLocal - dp(3f), glyphPaint);
            glyphPaint.setColor(palette.acid);
        } else if (!valid) {
            Paint monoPaint = mono;
            monoPaint.setTypeface(Theme.mono());
            monoPaint.setTextSize(faithful ? dp(32f) : dp(h / density * 0.40f));
            monoPaint.setColor(palette.orange);
            monoPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("\u00D7", glyphCenterX, glyphBaselineLocal - dp(2f), monoPaint);
            monoPaint.setTextAlign(Paint.Align.LEFT);
        } else if (invisible) {
            String name = InvisibleNames.of(codePoint);
            if (name != null) {
                // Center the name on the big empty-state U+ watermark, not on
                // the gap directly below the label.
                float ghostSize = dp(h / density * 0.34f);
                glyphPaint.setTypeface(Theme.serif());
                glyphPaint.setTextSize(ghostSize);
                Paint.FontMetrics ghostFm = glyphPaint.getFontMetrics();
                float ghostBaseline = glyphBaselineLocal - dp(3f);
                float ghostCenterY = ghostBaseline + (ghostFm.ascent + ghostFm.descent) / 2f;
                drawInvisibleName(canvas, name, glyphCenterX, labelBaseline,
                        h - dp(4f), rightWidth, faithful, ghostCenterY);
            } else {
                drawInvisibleSwatch(canvas, glyphCenterX, glyphCenterY + dp(2f), faithful, rightWidth);
            }
        } else {
            String glyph = Codepoint.toText(codePoint);
            glyphPaint.setTypeface(Theme.serif());
            glyphPaint.setColor(palette.acid);
            drawFittedGlyph(canvas, glyph, glyphPaint, glyphCenterX,
                    labelBaseline + dp(3f), h - dp(4f), rightWidth, glyphSize);
        }

        // ------------------------------------------------------- left code --
        final float leftX = pad + badge + dp(11f);
        final float leftWidth = Math.max(0, dividerX - dp(6f) - leftX);

        // dot + label
        dotPaint.setColor(!digits.isEmpty() && !valid ? palette.orange : palette.acid);
        canvas.drawCircle(leftX + dp(2f), labelBaseline - dp(3f), dp(2f), dotPaint);
        labelPaint.setTextSize(labelSize);
        String codeLabel = digits.isEmpty()
                ? getContext().getString(R.string.preview_label_code)
                : valid ? getContext().getString(R.string.preview_label_code)
                : getContext().getString(R.string.preview_label_invalid);
        codeLabel = fitLabel(codeLabel, labelPaint, leftWidth - dp(8f));
        canvas.drawText(codeLabel, leftX + dp(8f), labelBaseline, labelPaint);

        // U+ + a fixed six-slot, right-aligned code field.
        // Typed digits keep their normal order; leading virtual zeros fill the
        // slots immediately to their left. The two left-most slots stay dots.
        float x = leftX;
        mono.setTypeface(Theme.mono());
        // Keep U+ plus the six slots inside the left block. On a very narrow
        // window the faithful 28dp field would otherwise run under the divider.
        float codeFontSize = codeSize;
        mono.setTextSize(codeFontSize * 0.62f);
        float uplusWidth = mono.measureText("U+");
        mono.setTextSize(codeFontSize);
        float stepAtSize = mono.measureText("0");
        float desiredFieldWidth = uplusWidth + dp(2f) + stepAtSize * Codepoint.MAX_DIGITS;
        if (desiredFieldWidth > leftWidth && desiredFieldWidth > 0f) {
            codeFontSize = Math.max(dp(8f), codeFontSize * leftWidth / desiredFieldWidth);
        }

        mono.setTextSize(codeFontSize * 0.62f);
        mono.setColor(palette.orange);
        mono.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("U+", x, codeBaseline, mono);
        x += mono.measureText("U+") + dp(2f);

        mono.setTypeface(Theme.mono());
        mono.setTextSize(codeFontSize);
        Paint.FontMetrics codeFm = mono.getFontMetrics();
        final float digitStep = mono.measureText("0");
        final float slotsWidth = digitStep * Codepoint.MAX_DIGITS;
        float fieldStart = x;
        if (fieldStart + slotsWidth > leftX + leftWidth) {
            fieldStart = Math.max(x, leftX + leftWidth - slotsWidth);
        }

        final String shown = digits;
        final int virtualZeros = valid && !shown.isEmpty() && shown.length() < 4
                ? 4 - shown.length() : 0;
        final int displayLength = virtualZeros + shown.length();
        final int leadingDots = Math.max(0, Codepoint.MAX_DIGITS - displayLength);
        final float dotY = codeBaseline - codeFsHeight(codeFm) * 0.32f;

        // Empty slots: left-most first, deliberately brighter.
        for (int i = 0; i < leadingDots; i++) {
            paint.setColor(withAlpha(palette.previewText(), i == 0 ? 0x40 : 0x2E));
            float cx = fieldStart + digitStep * i + digitStep * 0.5f;
            canvas.drawCircle(cx, dotY, dp(1.35f), paint);
        }

        // Completion zeros are virtual: dim, never part of the input buffer.
        if (virtualZeros > 0) {
            char[] zeros = new char[virtualZeros];
            java.util.Arrays.fill(zeros, '0');
            mono.setColor(withAlpha(palette.previewText(), 0x66));
            canvas.drawText(new String(zeros),
                    fieldStart + leadingDots * digitStep, codeBaseline, mono);
        }

        // User-entered digits stay full paper; invalid codes keep the salmon tint.
        if (!shown.isEmpty()) {
            mono.setColor(valid ? palette.previewText() : palette.invalidText());
            canvas.drawText(shown,
                    fieldStart + (leadingDots + virtualZeros) * digitStep,
                    codeBaseline, mono);
        }

        // ------------------------------------------------------ reset flash --
        if (flash > 0f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2f));
            paint.setColor(withAlpha(palette.orange, (int) (255 * flash * 0.9f)));
            rect.set(density, density, w - density, h - density);
            canvas.drawRoundRect(rect, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private static float codeFsHeight(Paint.FontMetrics fm) {
        return Math.abs(fm.ascent) + Math.abs(fm.descent);
    }

    private String fitLabel(String text, Paint paint, float maxWidth) {
        if (maxWidth <= 0f || paint.measureText(text) <= maxWidth) {
            return text;
        }
        final String ellipsis = "…";
        final float ellipsisWidth = paint.measureText(ellipsis);
        final int count = paint.breakText(text, true,
                Math.max(1f, maxWidth - ellipsisWidth), null);
        if (count <= 0) {
            return ellipsis;
        }
        return text.substring(0, count) + ellipsis;
    }

    private void drawFittedGlyph(Canvas canvas, String text, Paint paint, float centerX,
                                 float boxTop, float boxBottom, float boxWidth,
                                 float desiredSize) {
        if (text == null || text.isEmpty()) {
            return;
        }
        paint.setTextAlign(Paint.Align.CENTER);
        final float maxWidth = Math.max(1f, boxWidth - dp(4f));
        final float maxHeight = Math.max(1f, boxBottom - boxTop);
        float size = desiredSize;
        paint.setTextSize(size);
        float width = paint.measureText(text);
        Paint.FontMetrics fm = paint.getFontMetrics();
        float height = fm.descent - fm.ascent;
        float scale = 1f;
        if (width > maxWidth && width > 0f) {
            scale = Math.min(scale, maxWidth / width);
        }
        if (height > maxHeight && height > 0f) {
            scale = Math.min(scale, maxHeight / height);
        }
        if (scale < 1f) {
            size = Math.max(dp(6f), size * scale);
            paint.setTextSize(size);
            fm = paint.getFontMetrics();
        }
        float baseline = (boxTop + boxBottom) / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(text, centerX, baseline, paint);
    }

    private void drawInvisibleName(Canvas canvas, String name, float centerX,
                                   float labelBaseline, float bottom, float blockWidth,
                                   boolean faithful, float centerY) {
        final float maxWidth = blockWidth - dp(4f);
        final float top = labelBaseline + dp(2f);
        final float available = bottom - top;
        if (available <= 0f) {
            return;
        }

        final float maxSize = faithful ? 16f : 14f;
        final float minSize = faithful ? 10f : 9f;
        float chosenSize = minSize;
        java.util.List<String> chosenLines = null;
        float chosenLineHeight = 0f;
        for (float size = maxSize; size >= minSize; size -= 0.5f) {
            namePaint.setTextSize(dp(size));
            java.util.List<String> lines = wrapName(name, maxWidth);
            Paint.FontMetrics fm = namePaint.getFontMetrics();
            float lineHeight = (fm.descent - fm.ascent) + dp(1f);
            if (lines.size() * lineHeight <= available) {
                chosenSize = size;
                chosenLines = lines;
                chosenLineHeight = lineHeight;
                break;
            }
            if (size == minSize) {
                chosenLines = lines;
                chosenLineHeight = lineHeight;
            }
        }
        if (chosenLines == null) {
            return;
        }

        namePaint.setTextSize(dp(chosenSize));
        canvas.save();
        canvas.clipRect(centerX - blockWidth / 2f, top,
                centerX + blockWidth / 2f, bottom);
        Paint.FontMetrics fm = namePaint.getFontMetrics();
        float totalHeight = chosenLines.size() * chosenLineHeight;
        float blockTop = centerY - totalHeight / 2f;
        blockTop = Math.max(top, Math.min(bottom - totalHeight, blockTop));
        float y = blockTop - fm.ascent;
        for (String line : chosenLines) {
            canvas.drawText(line, centerX, y, namePaint);
            y += chosenLineHeight;
        }
        canvas.restore();
    }

    private java.util.List<String> wrapName(String name, float maxWidth) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        String[] words = name.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (namePaint.measureText(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }
            if (line.length() > 0) {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            } else {
                line.append(word);
            }
            // A single word wider than the block: split by characters.
            while (namePaint.measureText(line.toString()) > maxWidth && line.length() > 1) {
                int count = namePaint.breakText(line.toString(), true, maxWidth, null);
                if (count <= 0) {
                    break;
                }
                lines.add(line.substring(0, count));
                line.delete(0, count);
            }
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    private void drawInvisibleSwatch(Canvas canvas, float centerX, float centerY,
                                     boolean faithful, float blockWidth) {
        final float cell = faithful ? dp(7f) : dp(5.5f);
        final int cols = faithful ? Math.max(1, (int) (blockWidth / cell)) : 7;
        final int rows = faithful ? 6 : 3;
        final float w = cols * cell;
        final float h = rows * cell;
        final float left = centerX - w / 2f;
        final float top = centerY - h / 2f;
        final float dot = faithful ? dp(1f) : dp(1.1f);

        clipPath.reset();
        clipPath.addRoundRect(new RectF(left, top, left + w, top + h), dp(5f), dp(5f), Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);
        paint.setColor(withAlpha(palette.acid, faithful ? 0x80 : 0x40));
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                float cx = left + cell * (col + 0.5f);
                float cy = top + cell * (row + 0.5f);
                canvas.drawCircle(cx, cy, dot, paint);
            }
        }
        canvas.restore();
        if (!faithful) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density));
            paint.setColor(withAlpha(palette.acid, 0x24));
            canvas.drawRoundRect(new RectF(left, top, left + w, top + h), dp(5f), dp(5f), paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(Math.max(0, Math.min(255, alpha)), Color.red(color), Color.green(color), Color.blue(color));
    }

    private float dp(float value) {
        return value * density;
    }

}
