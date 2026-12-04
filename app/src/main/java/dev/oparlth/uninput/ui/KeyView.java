package dev.oparlth.uninput.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;

import dev.oparlth.uninput.AppearanceConfig;
import dev.oparlth.uninput.R;

/**
 * One key of the 4x4 hex pad, or the backspace / enter action on the right.
 *
 * Everything is drawn (no layout inflation): the keycap comes from
 * {@link KeycapDrawable}, the label from monospace text, the two action glyphs
 * are vector paths of the original SVG icons.
 *
 * Press and hover are driven by continuous tone/geometry progress instead of a
 * boolean state, so the keycap can sink/raise over time, honouring the system
 * animator duration scale.
 */
public final class KeyView extends View {

    public interface Listener {
        void onKey(KeyView key);

        void onRepeat(KeyView key);
    }

    public static final int TYPE_DIGIT = 0;
    public static final int TYPE_BACKSPACE = 1;
    public static final int TYPE_ENTER = 2;

    private static final int REPEAT_DELAY_MS = 380;
    private static final int REPEAT_INTERVAL_MS = 55;

    private final int type;
    private final String label;
    private final Listener listener;
    private final KeycapDrawable cap;
    private final Theme.Palette palette;
    private final Drawable materialBackspace;
    private final Drawable materialEnter;
    private final Drawable flatBackspace;
    private final Drawable flatEnter;
    private final Drawable currentBackspace;
    private final Drawable currentEnter;
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path iconPath = new Path();
    private final RectF iconBounds = new RectF();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int touchSlop;
    private final float liftPx;
    private final boolean hapticEnabled;
    private final boolean repeatSound;
    private TapSound tapSound;
    private final PressFeedbackController pressFeedback;

    private float labelSizePx;
    private boolean pressed;
    private boolean softShadowEnabled = true;
    private Bitmap softShadowBase;
    private Bitmap softShadowHover;
    private int softShadowWidth;
    private int softShadowHeight;
    private float softShadowPadBase;
    private float softShadowPadHover;
    private final Paint softShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean repeating;
    private float downX;
    private float downY;


    private final Runnable repeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (!pressed) {
                return;
            }
            repeating = true;
            // Repeat cadence follows the haptic repeat; whether each tick also
            // plays the tap sound is user-configurable.
            feedback(repeatSound);
            if (listener != null) {
                listener.onRepeat(KeyView.this);
            }
            handler.postDelayed(this, REPEAT_INTERVAL_MS);
        }
    };

    public KeyView(Context context, int type, String label, AppearanceConfig config,
                   Theme.Palette palette, Listener listener) {
        super(context);
        this.type = type;
        this.label = label;
        this.listener = listener;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.liftPx = Theme.dp(context, 1f);
        this.hapticEnabled = config.haptic;
        this.repeatSound = config.repeatSound;

        this.palette = palette;
        cap = type == TYPE_DIGIT ? KeycapDrawable.digit(density(), palette)
                : type == TYPE_ENTER ? KeycapDrawable.primary(density(), palette)
                : KeycapDrawable.action(density(), palette);
        cap.setProgressDriven(true);
        materialBackspace = context.getDrawable(R.drawable.ic_backspace_material);
        materialEnter = context.getDrawable(R.drawable.ic_enter_material);
        flatBackspace = palette.flat() ? context.getDrawable(R.drawable.flat_backspace) : null;
        flatEnter = palette.flat() ? context.getDrawable(R.drawable.flat_enter) : null;
        currentBackspace = palette.current() ? context.getDrawable(R.drawable.current_backspace) : null;
        currentEnter = palette.current() ? context.getDrawable(R.drawable.current_enter) : null;

        textPaint.setTypeface(palette.flat() ? Theme.agt() : palette.keyTypeface());
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(palette.ink);

        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setStrokeJoin(Paint.Join.ROUND);
        iconPaint.setStrokeWidth(Theme.dp(context, 1.9f));
        iconPaint.setColor(palette.ink);

        pressFeedback = new PressFeedbackController(context, new PressFeedbackController.Host() {
            @Override
            public void onProgress(float pressTone, float hoverTone, float pressGeometry) {
                applyTranslation();
                invalidate();
            }
        });

        setClickable(true);
        setFocusable(true);
        setSoundEffectsEnabled(false);
        labelSizePx = Theme.sp(context, 24f);
    }

    private float density() {
        return getResources().getDisplayMetrics().density;
    }

    public void setTapSound(TapSound sound) {
        this.tapSound = sound;
    }

    private void feedback(boolean withSound) {
        if (hapticEnabled) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
        if (withSound && tapSound != null) {
            tapSound.play();
        }
    }

    public void setLabelSize(float px) {
        this.labelSizePx = px;
        invalidate();
    }

    public void setSoftShadowEnabled(boolean enabled) {
        if (softShadowEnabled != enabled) {
            softShadowEnabled = enabled;
            invalidate();
        }
    }

    public int getKeyType() {
        return type;
    }

    public String getLabel() {
        return label;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        drawSoftShadow(canvas);
        cap.setPressGeometry(Motion.geometry(pressFeedback.pressTone()));
        cap.setPressTone(pressFeedback.pressTone());
        cap.setHoverTone(pressFeedback.hoverTone());
        cap.setBounds(0, 0, getWidth(), getHeight());
        cap.draw(canvas);

        // The cap keeps a constant body height; the press only sinks it 2dp,
        // so content stays centred on the moving body.
        final float bodyHeight = Math.max(0f, getHeight() - cap.getBaseShadowHeight());
        final float sink = Theme.dp(getContext(), palette.keyPressSinkDp())
                * Motion.geometry(pressFeedback.pressTone());
        final float centerY = sink + bodyHeight / 2f;

        final int contentColor = cap.getContentColor();
        textPaint.setColor(contentColor);
        iconPaint.setColor(contentColor);

        if (type == TYPE_DIGIT) {
            float textSize = labelSizePx;
            textPaint.setTextSize(textSize);
            final float availableWidth = Math.max(0f,
                    getWidth() - Theme.dp(getContext(), 8f));
            final float textWidth = textPaint.measureText(label);
            if (availableWidth > 0f && textWidth > availableWidth) {
                textSize = Math.max(Theme.dp(getContext(), 10f),
                        textSize * availableWidth / textWidth);
                textPaint.setTextSize(textSize);
            }
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = centerY - (fm.ascent + fm.descent) / 2f;
            if (palette.flat()) {
                // AGT's cap-height ink sits slightly above the font line-box
                // center. Center the reference glyph's ink box instead of its
                // ascent/descent box; this one offset applies to every label.
                Rect ink = new Rect();
                textPaint.getTextBounds("0", 0, 1, ink);
                baseline = centerY - (ink.top + ink.bottom) / 2f;
            }
            canvas.drawText(label, getWidth() / 2f, baseline, textPaint);
        } else if (type == TYPE_BACKSPACE) {
            if (palette.flat() && flatBackspace != null) {
                drawFlatActionIcon(canvas, flatBackspace, centerY, bodyHeight, contentColor);
            } else if (palette.material() && materialBackspace != null) {
                drawMaterialIcon(canvas, materialBackspace, centerY, bodyHeight, contentColor);
            } else if (currentBackspace != null) {
                drawCurrentIcon(canvas, currentBackspace, centerY, bodyHeight, contentColor);
            } else {
                drawIcon(canvas, buildBackspacePath(), centerY, bodyHeight);
            }
        } else {
            if (palette.flat() && flatEnter != null) {
                drawFlatActionIcon(canvas, flatEnter, centerY, bodyHeight, contentColor);
            } else if (palette.material() && materialEnter != null) {
                drawMaterialIcon(canvas, materialEnter, centerY, bodyHeight, contentColor);
            } else if (currentEnter != null) {
                drawCurrentIcon(canvas, currentEnter, centerY, bodyHeight, contentColor);
            } else {
                drawIcon(canvas, buildEnterPath(), centerY, bodyHeight);
            }
        }
    }

    private void drawFlatActionIcon(Canvas canvas, Drawable icon, float centerY,
                                    float bodyHeight, int contentColor) {
        final float maxWidth = Math.max(1f, getWidth() - Theme.dp(getContext(), 8f));
        final float maxHeight = Math.max(1f, bodyHeight - Theme.dp(getContext(), 8f));
        // The previous Flat icon box was 26dp. The source icon's stroke is a
        // little heavier than AGT; 22dp preserves the exact Oparlth silhouette
        // while matching AGT's ~0.07em stem weight.
        float width = Math.min(Theme.dp(getContext(), 22f), maxWidth);
        float height = width * 20.28f / 28.35f;
        if (height > maxHeight) {
            height = maxHeight;
            width = height * 28.35f / 20.28f;
        }
        final float left = getWidth() / 2f - width / 2f;
        final float top = centerY - height / 2f;
        icon.setTint(contentColor);
        icon.setBounds((int) left, (int) top, (int) (left + width), (int) (top + height));
        icon.draw(canvas);
    }

    private void drawMaterialIcon(Canvas canvas, Drawable icon, float centerY,
                                  float bodyHeight, int contentColor) {
        float size = Theme.dp(getContext(), 24f);
        final float maxSize = Math.max(1f, Math.min(
                getWidth() - Theme.dp(getContext(), 4f),
                bodyHeight - Theme.dp(getContext(), 4f)));
        size = Math.min(size, maxSize);
        final float left = getWidth() / 2f - size / 2f;
        final float top = centerY - size / 2f;
        icon.setTint(contentColor);
        icon.setBounds((int) left, (int) top, (int) (left + size), (int) (top + size));
        icon.draw(canvas);
    }

    /**
     * Current uses the prototype's exact 24-unit SVG paths at the CSS 30px
     * size. The vector's 1.9 stroke is scaled by the drawable, not re-stroked
     * with a hand-approximated path.
     */
    private void drawCurrentIcon(Canvas canvas, Drawable icon, float centerY,
                                 float bodyHeight, int contentColor) {
        float size = Theme.dp(getContext(), 30f);
        final float maxSize = Math.max(1f, Math.min(
                getWidth() - Theme.dp(getContext(), 4f),
                bodyHeight - Theme.dp(getContext(), 4f)));
        size = Math.min(size, maxSize);
        final float left = getWidth() / 2f - size / 2f;
        final float top = centerY - size / 2f;
        icon.setTint(contentColor);
        icon.setBounds((int) left, (int) top, (int) (left + size), (int) (top + size));
        icon.draw(canvas);
    }

    private void drawIcon(Canvas canvas, Path path, float centerY, float bodyHeight) {
        float size = Math.min(getWidth(), bodyHeight) * 0.46f;
        size = Math.max(size, Theme.dp(getContext(), 22f));
        size = Math.min(size, Theme.dp(getContext(), 32f));
        final float maxSize = Math.max(1f, Math.min(
                getWidth() - Theme.dp(getContext(), 4f),
                bodyHeight - Theme.dp(getContext(), 4f)));
        size = Math.min(size, maxSize);

        iconBounds.set(0, 0, 24f, 24f);
        float dx = getWidth() / 2f - 12f * (size / 24f);
        float dy = centerY - 12f * (size / 24f);

        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(size / 24f, size / 24f);
        canvas.drawPath(path, iconPaint);
        canvas.restore();
    }

    private Path buildBackspacePath() {
        iconPath.reset();
        // M8.7 5.5h9.3a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H8.7L2.5 12l6.2-6.5Z
        iconPath.moveTo(8.7f, 5.5f);
        iconPath.lineTo(18f, 5.5f);
        iconPath.quadTo(20f, 5.5f, 20f, 7.5f);
        iconPath.lineTo(20f, 16.5f);
        iconPath.quadTo(20f, 18.5f, 18f, 18.5f);
        iconPath.lineTo(8.7f, 18.5f);
        iconPath.lineTo(2.5f, 12f);
        iconPath.close();
        // m10.5 9 6 6m0-6-6 6
        iconPath.moveTo(10.5f, 9f);
        iconPath.lineTo(16.5f, 15f);
        iconPath.moveTo(16.5f, 9f);
        iconPath.lineTo(10.5f, 15f);
        return iconPath;
    }

    private Path buildEnterPath() {
        iconPath.reset();
        // M20 4.5v7.2a4.3 4.3 0 0 1-4.3 4.3H4.5
        iconPath.moveTo(20f, 4.5f);
        iconPath.lineTo(20f, 11.7f);
        iconPath.quadTo(20f, 16f, 15.7f, 16f);
        iconPath.lineTo(4.5f, 16f);
        // m9.3 11.6-4.8 4.4 4.8 4.4
        iconPath.moveTo(9.3f, 11.6f);
        iconPath.lineTo(4.5f, 16f);
        iconPath.lineTo(9.3f, 20.4f);
        return iconPath;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                pressed = true;
                repeating = false;
                animatePress(1f);
                feedback(true);
                if (type == TYPE_BACKSPACE) {
                    handler.postDelayed(repeatRunnable, REPEAT_DELAY_MS);
                }
                return true;

            case MotionEvent.ACTION_MOVE:
                if (pressed) {
                    float dx = Math.abs(event.getX() - downX);
                    float dy = Math.abs(event.getY() - downY);
                    if (dx > touchSlop * 2f || dy > touchSlop * 2f) {
                        release();
                    }
                }
                return true;

            case MotionEvent.ACTION_UP:
                if (pressed) {
                    handler.removeCallbacks(repeatRunnable);
                    pressed = false;
                    animatePress(0f);
                    if (!repeating) {
                        performClick();
                    }
                }
                return true;

            case MotionEvent.ACTION_CANCEL:
                release();
                return true;

            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean onHoverEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_HOVER_ENTER:
            case MotionEvent.ACTION_HOVER_MOVE:
                animateHover(1f);
                return true;

            case MotionEvent.ACTION_HOVER_EXIT:
                animateHover(0f);
                return true;

            default:
                return super.onHoverEvent(event);
        }
    }

    private void release() {
        handler.removeCallbacks(repeatRunnable);
        if (pressed) {
            pressed = false;
            animatePress(0f);
        }
    }

    private void animatePress(float target) {
        pressFeedback.animatePress(target);
    }

    private void animateHover(float target) {
        pressFeedback.animateHover(target);
    }

    /**
     * The hover lift is applied to the view itself (all parents are
     * clipChildren=false). Pressing cancels the lift, matching :active taking
     * precedence over :hover in the prototype.
     */
    private void applyTranslation() {
        final float pressGeometry = Motion.geometry(pressFeedback.pressTone());
        final float hoverGeometry = Motion.geometry(pressFeedback.hoverTone());
        setTranslationY(palette.current()
                ? -liftPx * hoverGeometry * (1f - pressGeometry) : 0f);
    }

    /**
     * Pre-rendered soft shadow, cached per key size. The bitmap is drawn before
     * the keycap so the hard 3dp shadow and body paint over it. Parent rows use
     * clipChildren=false, which lets the blur extend into the key gaps.
     */
    private void drawSoftShadow(Canvas canvas) {
        if (!softShadowEnabled) {
            return;
        }
        final int width = getWidth();
        final int height = getHeight();
        final float bodyHeight = height - cap.getBaseShadowHeight();
        if (width <= 0 || bodyHeight <= 0) {
            return;
        }
        ensureSoftShadow(width, bodyHeight);

        final float pressTone = pressFeedback.pressTone();
        final float hoverTone = pressFeedback.hoverTone();
        final float pressFade = Math.max(0f, 1f - pressTone);
        final float baseAlpha = Color.alpha(palette.softShadow) * (1f - hoverTone) * pressFade;
        final float hoverTokenAlpha = type == TYPE_ENTER
                ? Color.alpha(palette.softShadowEnter) : Color.alpha(palette.softShadowHover);
        final float hoverAlpha = hoverTokenAlpha * hoverTone * pressFade;

        if (baseAlpha > 0.5f) {
            softShadowPaint.setAlpha((int) Math.min(255f, baseAlpha));
            canvas.drawBitmap(softShadowBase,
                    -softShadowPadBase, -softShadowPadBase + Theme.dp(getContext(), 5f),
                    softShadowPaint);
        }
        if (hoverAlpha > 0.5f) {
            final float offset = type == TYPE_ENTER
                    ? Theme.dp(getContext(), 8f) : Theme.dp(getContext(), 7f);
            softShadowPaint.setAlpha((int) Math.min(255f, hoverAlpha));
            canvas.drawBitmap(softShadowHover,
                    -softShadowPadHover, -softShadowPadHover + offset,
                    softShadowPaint);
        }
    }

    private void ensureSoftShadow(int width, float bodyHeight) {
        final int bodyH = Math.round(bodyHeight);
        if (softShadowBase != null && width == softShadowWidth && bodyH == softShadowHeight) {
            return;
        }
        if (softShadowBase != null) {
            softShadowBase.recycle();
            softShadowBase = null;
        }
        if (softShadowHover != null) {
            softShadowHover.recycle();
            softShadowHover = null;
        }
        softShadowWidth = width;
        softShadowHeight = bodyH;
        final float baseBlur = Theme.dp(getContext(), 8f);
        final float hoverBlur = Theme.dp(getContext(), type == TYPE_ENTER ? 16f : 12f);
        softShadowPadBase = baseBlur * 2f + Theme.dp(getContext(), 10f);
        softShadowPadHover = hoverBlur * 2f + Theme.dp(getContext(), 10f);
        softShadowBase = makeSoftShadow(width, bodyH, baseBlur, palette.softShadow);
        softShadowHover = makeSoftShadow(width, bodyH, hoverBlur,
                type == TYPE_ENTER ? palette.softShadowEnter : palette.softShadowHover);
    }

    private Bitmap makeSoftShadow(int width, int height, float blur, int token) {
        final int padPx = (int) Math.ceil(blur * 2f + Theme.dp(getContext(), 10f));
        final Bitmap bitmap = Bitmap.createBitmap(width + padPx * 2,
                height + padPx * 2, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.rgb(Color.red(token), Color.green(token), Color.blue(token)));
        paint.setMaskFilter(new BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL));
        canvas.drawRoundRect(padPx, padPx, padPx + width, padPx + height,
                Theme.dp(getContext(), 16f), Theme.dp(getContext(), 16f), paint);
        return bitmap;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        if (listener != null) {
            listener.onKey(this);
        }
        return true;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Button");
        if (getContentDescription() == null && label != null) {
            info.setText(label);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(repeatRunnable);
        if (softShadowBase != null) {
            softShadowBase.recycle();
            softShadowBase = null;
        }
        if (softShadowHover != null) {
            softShadowHover.recycle();
            softShadowHover = null;
        }
        pressFeedback.cancel();
        super.onDetachedFromWindow();
    }
}
