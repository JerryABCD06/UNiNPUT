package dev.oparlth.uninput.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import dev.oparlth.uninput.R;

/**
 * Theme-aware volume control. Current is a recessed groove with a paper
 * keycap thumb, Material is a tonal pill with a ringed circular thumb, and
 * Flat is an outlined bar with a square acid thumb.
 */
public final class VolumeSlider extends View {

    public interface OnVolumeChangeListener {
        void onVolumeChanged(int volume, boolean fromUser);
    }

    private static final int MAX = 100;
    private static final int STEP = 5;

    private final Theme.Palette palette;
    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final RectF thumb = new RectF();

    private int progress = MAX;
    private boolean dragging;
    private OnVolumeChangeListener listener;

    public VolumeSlider(Context context, Theme.Palette palette) {
        super(context);
        this.palette = palette;
        this.density = getResources().getDisplayMetrics().density;
        setFocusable(true);
        setClickable(true);
        setContentDescription(context.getString(R.string.sound_volume_accessibility, progress));
    }

    public void setOnVolumeChangeListener(OnVolumeChangeListener listener) {
        this.listener = listener;
    }

    public int getProgress() {
        return progress;
    }

    /** Programmatic update; does not report a user gesture. */
    public void setProgress(int value) {
        setProgress(value, false);
    }

    private void setProgress(int value, boolean fromUser) {
        final int next = Math.max(0, Math.min(MAX, value));
        if (next == progress) {
            return;
        }
        progress = next;
        setContentDescription(getContext().getString(
                R.string.sound_volume_accessibility, progress));
        invalidate();
        if (listener != null) {
            listener.onVolumeChanged(progress, fromUser);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int width = resolveSize(dpi(180f), widthMeasureSpec);
        final int height = resolveSize(dpi(40f), heightMeasureSpec);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int width = getWidth();
        final int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        final float thumbSize = dpi(palette.material() ? 22f : (palette.flat() ? 18f : 24f));
        final float halfThumb = thumbSize / 2f;
        final float edgeInset = thumbEdgeInset();
        final float left = getPaddingLeft() + halfThumb + edgeInset;
        final float right = width - getPaddingRight() - halfThumb - edgeInset;
        final float centerY = height / 2f;
        if (right <= left) {
            return;
        }

        final float trackHeight = dpi(palette.material() ? 4f : (palette.flat() ? 2f : 7f));
        final float radius = trackHeight / 2f;
        track.set(left, centerY - trackHeight / 2f, right, centerY + trackHeight / 2f);

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(null);
        if (palette.flat()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.5f));
            paint.setColor(palette.keyStroke);
            canvas.drawLine(left, centerY, right, centerY, paint);
        } else if (palette.material()) {
            paint.setColor(withAlpha(palette.ink, 0x24));
            canvas.drawRoundRect(track, radius, radius, paint);
        } else {
            paint.setColor(withAlpha(palette.keyStroke, 0x66));
            canvas.drawRoundRect(track, radius, radius, paint);
            // A quiet inner top highlight gives the Current groove its paper depth.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1f));
            paint.setColor(withAlpha(palette.paper, 0x26));
            canvas.drawLine(left + radius, track.top + dp(1f),
                    right - radius, track.top + dp(1f), paint);
        }

        final float activeRight = left + (right - left) * progress / (float) MAX;
        if (activeRight > left) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.material() ? palette.orange : palette.acid);
            if (palette.flat()) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2f));
                canvas.drawLine(left, centerY, activeRight, centerY, paint);
            } else {
                RectF active = new RectF(left, track.top, activeRight, track.bottom);
                canvas.drawRoundRect(active, radius, radius, paint);
            }
        }

        final float thumbCenter = left + (right - left) * progress / (float) MAX;
        if (palette.material()) {
            final float size = thumbSize;
            thumb.set(thumbCenter - size / 2f, centerY - size / 2f,
                    thumbCenter + size / 2f, centerY + size / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.paperKey);
            canvas.drawOval(thumb, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2f));
            paint.setColor(palette.orange);
            canvas.drawOval(thumb, paint);
        } else if (palette.flat()) {
            final float size = thumbSize;
            thumb.set(thumbCenter - size / 2f, centerY - size / 2f,
                    thumbCenter + size / 2f, centerY + size / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.acid);
            canvas.drawRoundRect(thumb, dp(3f), dp(3f), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1.5f));
            paint.setColor(palette.ink);
            canvas.drawRoundRect(thumb, dp(3f), dp(3f), paint);
        } else {
            final float size = thumbSize;
            thumb.set(thumbCenter - size / 2f, centerY - size / 2f,
                    thumbCenter + size / 2f, centerY + size / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(withAlpha(palette.ink, 0x33));
            RectF shadow = new RectF(thumb);
            shadow.offset(0f, dp(2f));
            canvas.drawRoundRect(shadow, dp(5f), dp(5f), paint);
            paint.setColor(palette.paperKey);
            canvas.drawRoundRect(thumb, dp(5f), dp(5f), paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1f));
            paint.setColor(palette.ink);
            canvas.drawRoundRect(thumb, dp(5f), dp(5f), paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                setProgressFromX(event.getX(), true);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging) {
                    setProgressFromX(event.getX(), true);
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    setProgressFromX(event.getX(), true);
                    performClick();
                }
                dragging = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void setProgressFromX(float x, boolean fromUser) {
        final float thumbSize = dpi(palette.material() ? 22f : (palette.flat() ? 18f : 24f));
        final float edgeInset = thumbEdgeInset();
        final float left = getPaddingLeft() + thumbSize / 2f + edgeInset;
        final float right = getWidth() - getPaddingRight() - thumbSize / 2f - edgeInset;
        if (right <= left) {
            return;
        }
        final int value = Math.round((x - left) / (right - left) * MAX);
        setProgress(value, fromUser);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_DOWN
                || keyCode == KeyEvent.KEYCODE_MINUS) {
            setProgress(progress - STEP, true);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_UP
                || keyCode == KeyEvent.KEYCODE_PLUS) {
            setProgress(progress + STEP, true);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
        info.addAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
    }

    @Override
    public boolean performAccessibilityAction(int action, android.os.Bundle arguments) {
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
            setProgress(progress + STEP, true);
            return true;
        }
        if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
            setProgress(progress - STEP, true);
            return true;
        }
        return super.performAccessibilityAction(action, arguments);
    }

    /** Keep the thumb's stroke/shadow inside the View at 0% and 100%. */
    private float thumbEdgeInset() {
        if (palette.material()) {
            return dp(1.5f);
        }
        if (palette.flat()) {
            return dp(1.25f);
        }
        return dp(1.5f);
    }

    private int dpi(float value) {
        return Math.round(value * density);
    }

    private float dp(float value) {
        return value * density;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
