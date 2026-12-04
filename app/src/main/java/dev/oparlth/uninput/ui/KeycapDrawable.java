package dev.oparlth.uninput.ui;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.StateSet;

/**
 * The physical keycap from the prototype, as a progress-driven Drawable.
 *
 *   background    #f8f3e8 (hover #fffaf0), 1px ink border, 16dp radius
 *   shadow        hard 3dp offset (#161511 @ 17%), 4dp while hovered
 *   pressed       sinks 2dp, fill turns acid (ink for actions), inner top
 *                 shadow rgba(22,21,17,.09) for digits /
 *                 rgba(0,0,0,.35) for actions
 *   highlight     1px inset white line clipped to the rounded top edge
 *   dot           4dp ink dot near the top-left corner, grows 1.2x on press
 *
 * The drawable is deliberately dumb about time: callers push a continuous
 * press/hover progress, which is how the keyboard and the settings buttons
 * animate without depending on View state transitions.
 */
public final class KeycapDrawable extends Drawable {

    public static final int VARIANT_DIGIT = 0;
    public static final int VARIANT_ACTION = 1;
    public static final int VARIANT_PRIMARY = 2;
    public static final int VARIANT_CARD = 3;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF viewBounds = new RectF();
    private final RectF body = new RectF();
    private final RectF shadowRect = new RectF();
    private final RectF inner = new RectF();
    private final Path clipPath = new Path();

    private final int variant;
    private final float density;
    private final Theme.Palette palette;
    private final int fill;
    private final int hoverFill;
    private final int pressedFill;
    private final int stroke;
    private final int shadowColor;
    private final int content;
    private final int pressedContent;
    private final int pressShadowColor;
    private float radiusDp;
    private float shadowDp;
    private float pressSinkDp;
    private float borderDp;
    private float highlightBase;
    private float highlightHover;
    private final float pressShadowAlpha;
    private final float pressShadowHeightDp;
    private boolean dot;

    private boolean progressDriven;
    private boolean pressed;
    private float pressGeometry;
    private float pressTone;
    private float hoverTone;

    private KeycapDrawable(int variant, float density, Theme.Palette palette) {
        this.variant = variant;
        this.density = density;
        this.palette = palette;
        switch (variant) {
            case VARIANT_ACTION:
                fill = palette.actionKey();
                hoverFill = palette.actionKeyHover();
                pressedFill = palette.actionPressedBg();
                stroke = palette.keyStroke;
                shadowColor = palette.keyShadow;
                content = palette.ink;
                pressedContent = palette.actionPressedText();
                pressShadowColor = 0xFF000000;
                radiusDp = 16f;
                shadowDp = 3f;
                pressSinkDp = 2f;
                highlightBase = 0.8f;
                highlightHover = 0.8f;
                pressShadowAlpha = 0.35f;
                pressShadowHeightDp = 5f;
                dot = false;
                break;
            case VARIANT_PRIMARY:
                fill = palette.orange;
                hoverFill = palette.primaryHover();
                pressedFill = palette.primaryPressedBg();
                stroke = palette.primaryStroke();
                shadowColor = palette.orangeDeep;
                content = palette.primaryText();
                pressedContent = palette.primaryPressedText();
                pressShadowColor = 0xFF000000;
                radiusDp = 16f;
                shadowDp = 3f;
                pressSinkDp = 2f;
                highlightBase = 0.2f;
                highlightHover = 0.2f;
                pressShadowAlpha = 0.35f;
                pressShadowHeightDp = 5f;
                dot = false;
                break;
            case VARIANT_CARD:
                fill = palette.cardFill();
                hoverFill = palette.cardFill();
                pressedFill = palette.cardFill();
                stroke = palette.cardStroke();
                shadowColor = palette.cardShadow();
                content = palette.ink;
                pressedContent = palette.ink;
                pressShadowColor = 0x00000000;
                radiusDp = 18f;
                shadowDp = 2f;
                pressSinkDp = 0f;
                highlightBase = 0.7f;
                highlightHover = 0.7f;
                pressShadowAlpha = 0f;
                pressShadowHeightDp = 0f;
                dot = false;
                break;
            case VARIANT_DIGIT:
            default:
                fill = palette.paperKey;
                hoverFill = palette.keyHover();
                pressedFill = palette.digitPressedBg();
                stroke = palette.keyStroke;
                shadowColor = palette.keyShadow;
                content = palette.ink;
                pressedContent = palette.digitPressedText();
                pressShadowColor = palette.pressInner();
                radiusDp = 16f;
                shadowDp = 3f;
                pressSinkDp = 2f;
                highlightBase = 0.8f;
                highlightHover = 0.9f;
                pressShadowAlpha = 0.09f;
                pressShadowHeightDp = 4f;
                dot = true;
                break;
        }
        if (variant == VARIANT_CARD) {
            radiusDp = palette.cardRadiusDp();
            shadowDp = palette.cardShadowDp();
        } else {
            radiusDp = palette.keyRadiusDp();
            shadowDp = palette.keyShadowDp();
            pressSinkDp = palette.keyPressSinkDp();
        }
        borderDp = palette.keyBorderDp();
        if (palette.material() || palette.flat()) {
            dot = false;
        }
        if (!palette.keyHighlight()) {
            highlightBase = 0f;
            highlightHover = 0f;
        } else if (palette.dark) {
            // A dark key already has a light border and a hard shadow; the top
            // sheen only needs a whisper of light, otherwise it reads as a
            // detached bright stripe.
            highlightBase *= 0.18f;
            highlightHover *= 0.18f;
        }
    }

    public static KeycapDrawable digit(float density, Theme.Palette palette) {
        return new KeycapDrawable(VARIANT_DIGIT, density, palette);
    }

    public static KeycapDrawable action(float density, Theme.Palette palette) {
        return new KeycapDrawable(VARIANT_ACTION, density, palette);
    }

    public static KeycapDrawable primary(float density, Theme.Palette palette) {
        return new KeycapDrawable(VARIANT_PRIMARY, density, palette);
    }

    public static KeycapDrawable card(float density, Theme.Palette palette) {
        return new KeycapDrawable(VARIANT_CARD, density, palette);
    }

    public int getVariant() {
        return variant;
    }

    /** Hosts that animate themselves must stop the framework state from snapping values. */
    public void setProgressDriven(boolean value) {
        progressDriven = value;
    }

    public void setPressGeometry(float value) {
        value = clamp01(value);
        if (pressGeometry != value) {
            pressGeometry = value;
            invalidateSelf();
        }
    }

    public void setPressTone(float value) {
        value = clamp01(value);
        if (pressTone != value) {
            pressTone = value;
            invalidateSelf();
        }
    }

    public void setHoverTone(float value) {
        value = clamp01(value);
        if (hoverTone != value) {
            hoverTone = value;
            invalidateSelf();
        }
    }

    /** Instant state change, used when this drawable backs a plain TextView. */
    public void setPressedState(boolean value) {
        pressed = value;
        if (!progressDriven) {
            pressGeometry = value ? 1f : 0f;
            pressTone = value ? 1f : 0f;
        }
        invalidateSelf();
    }

    public boolean isPressedState() {
        return pressed;
    }

    public float getBaseShadowHeight() {
        return shadowDp * density;
    }

    public int getContentColor() {
        return blend(content, pressedContent, pressTone);
    }

    public int getContentColor(float tone) {
        return blend(content, pressedContent, tone);
    }

    /** Color state list for a plain TextView wearing this drawable. */
    public ColorStateList contentColors() {
        int[] states = new int[]{android.R.attr.state_pressed};
        int[] colors = new int[]{pressedContent, content};
        return new ColorStateList(new int[][]{states, StateSet.WILD_CARD}, colors);
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean isPressed = false;
        boolean isHovered = false;
        for (int s : state) {
            if (s == android.R.attr.state_pressed) {
                isPressed = true;
            } else if (s == android.R.attr.state_hovered) {
                isHovered = true;
            }
        }
        pressed = isPressed;
        if (!progressDriven) {
            pressGeometry = isPressed ? 1f : 0f;
            pressTone = isPressed ? 1f : 0f;
            hoverTone = isHovered ? 1f : 0f;
        }
        invalidateSelf();
        return true;
    }

    @Override
    public void draw(Canvas canvas) {
        viewBounds.set(getBounds());
        if (viewBounds.isEmpty()) {
            return;
        }

        final float radius = radiusDp * density;
        final float border = Math.max(0f, borderDp * density);
        final float baseShadow = shadowDp * density;
        final float bodyHeight = Math.max(0f, viewBounds.height() - baseShadow);
        final float sink = pressSinkDp * density * pressGeometry;

        body.set(viewBounds.left, viewBounds.top + sink,
                viewBounds.right, viewBounds.top + sink + bodyHeight);
        if (body.width() <= 0f || body.height() <= 0f) {
            return;
        }

        // Hard drop shadow. Box-shadow transitions with .12s, so the offset uses
        // the tone progress, while the sinking motion uses the faster geometry.
        final float hoverOffset = palette.current() ? hoverTone : 0f;
        final float hardOffset = (shadowDp + hoverOffset) * (1f - pressTone) * density;
        if (hardOffset > 0.25f) {
            shadowRect.set(body);
            shadowRect.offset(0f, hardOffset);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            paint.setColor(shadowColor);
            canvas.drawRoundRect(shadowRect, radius, radius, paint);
        }

        // Body fill: base -> hover -> pressed.
        int fillColor = blend(fill, hoverFill, hoverTone);
        fillColor = blend(fillColor, pressedFill, pressTone);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        paint.setColor(fillColor);
        canvas.drawRoundRect(body, radius, radius, paint);

        // Border (the current theme uses 1px ink; Material is borderless).
        inner.set(body);
        if (border > 0f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(border);
            paint.setColor(stroke);
            inner.inset(border * 0.5f, border * 0.5f);
            canvas.drawRoundRect(inner, radius, radius, paint);
            inner.set(body);
        }

        // Inset top highlight, clipped to the rounded top edge.
        final float highlight = (highlightBase + (highlightHover - highlightBase) * hoverTone)
                * (1f - pressTone);
        if (highlight > 0.01f) {
            drawTopHighlight(canvas, radius, highlight);
        }

        // Pressed inner shadow, a clipped vertical gradient approximating the
        // CSS inset blur (4dp for digits, 5dp for actions).
        final float shadowAlpha = pressShadowAlpha * pressTone;
        if (palette.current() && shadowAlpha > 0.01f) {
            drawTopInnerShadow(canvas, radius, shadowAlpha);
        }

        // The little ink dot stays at the same place on the keycap while the
        // keycap sinks; it never gets its own offset.
        if (dot) {
            final float cx = viewBounds.left + Math.max(9f * density, viewBounds.width() * 0.14f);
            final float cy = body.top + Math.max(8f * density, bodyHeight * 0.12f);
            final float dotRadius = 2f * density * (1f + 0.2f * pressTone);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            paint.setColor(blend(palette.dotColor(), palette.keyPressedText(), pressTone));
            canvas.drawCircle(cx, cy, dotRadius, paint);
        }
    }

    private void drawTopHighlight(Canvas canvas, float radius, float alpha) {
        final float border = Math.max(1f, density);
        inner.set(body);
        inner.inset(border, border);
        if (inner.width() <= 0f || inner.height() <= 0f) {
            return;
        }
        final float innerRadius = Math.max(0f, radius - border);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.WHITE);
        paint.setAlpha((int) (255f * clamp01(alpha)));

        if (palette.dark) {
            // Clip to the rounded inner path as well as the top band. A plain
            // rectangular clip lets the hairline peek outside the rounded
            // corners, which reads as a detached highlight on the top row.
            clipPath.reset();
            clipPath.addRoundRect(inner, innerRadius, innerRadius, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(clipPath);
            canvas.clipRect(inner.left, inner.top, inner.right,
                    Math.min(inner.bottom, inner.top + Math.max(2.5f * density, innerRadius * 0.3f)));
            paint.setStrokeWidth(Math.max(1f, density));
            canvas.drawRoundRect(inner, innerRadius, innerRadius, paint);
            canvas.restore();
            paint.setAlpha(255);
            return;
        }

        clipPath.reset();
        clipPath.addRoundRect(inner, innerRadius, innerRadius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);
        canvas.clipRect(inner.left, inner.top, inner.right,
                Math.min(inner.bottom, inner.top + Math.max(2.5f * density, innerRadius * 0.3f)));
        paint.setStrokeWidth(2f * density);
        canvas.drawRoundRect(inner, innerRadius, innerRadius, paint);
        canvas.restore();
        paint.setAlpha(255);
    }

    private void drawTopInnerShadow(Canvas canvas, float radius, float alpha) {
        final float border = Math.max(1f, density);
        inner.set(body);
        inner.inset(border, border);
        if (inner.width() <= 0f || inner.height() <= 0f) {
            return;
        }
        final float innerRadius = Math.max(0f, radius - border);
        clipPath.reset();
        clipPath.addRoundRect(inner, innerRadius, innerRadius, Path.Direction.CW);

        final float height = Math.max(1f, pressShadowHeightDp * density);
        LinearGradient gradient = new LinearGradient(0f, inner.top, 0f, inner.top + height,
                pressShadowColor, 0x00000000, Shader.TileMode.CLAMP);

        canvas.save();
        canvas.clipPath(clipPath);
        paint.setShader(gradient);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setAlpha((int) (255f * clamp01(alpha)));
        canvas.drawRect(inner.left, inner.top, inner.right, inner.top + height, paint);
        canvas.restore();
        paint.setShader(null);
        paint.setAlpha(255);
    }

    private static int blend(int from, int to, float t) {
        t = clamp01(t);
        if (t <= 0f) {
            return from;
        }
        if (t >= 1f) {
            return to;
        }
        final float inv = 1f - t;
        return Color.argb(
                Math.round(Color.alpha(from) * inv + Color.alpha(to) * t),
                Math.round(Color.red(from) * inv + Color.red(to) * t),
                Math.round(Color.green(from) * inv + Color.green(to) * t),
                Math.round(Color.blue(from) * inv + Color.blue(to) * t));
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    @Override
    public void setAlpha(int alpha) {
        // The keycap is never faded by the framework.
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return Math.round(58f * density);
    }

    @Override
    public int getIntrinsicHeight() {
        return Math.round(58f * density);
    }
}
