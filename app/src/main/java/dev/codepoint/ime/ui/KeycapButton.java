package dev.codepoint.ime.ui;

import android.content.Context;
import android.view.MotionEvent;
import android.widget.TextView;

/**
 * A TextView that wears {@link KeycapDrawable} and animates it exactly like the
 * keyboard keys: 120ms tone progress (geometry completes in ~80ms), pressed
 * sink, hover lift, and the inner top highlight/shadow. The platform animator
 * duration scale is honoured through {@link Motion}.
 */
public final class KeycapButton extends TextView {

    private final KeycapDrawable cap;
    private final Theme.Palette palette;
    private final float liftPx;

    private float pressTone;
    private float hoverTone;
    private Motion.Player pressAnimator;
    private Motion.Player hoverAnimator;

    public KeycapButton(Context context, boolean primary) {
        super(context);
        palette = Theme.palette(context);
        cap = primary ? KeycapDrawable.primary(getResources().getDisplayMetrics().density, palette)
                : KeycapDrawable.action(getResources().getDisplayMetrics().density, palette);
        cap.setProgressDriven(true);
        liftPx = Theme.dp(context, 1f);

        setBackground(cap);
        setClickable(true);
        setFocusable(true);
        applyProgress();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            animatePress(1f);
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            animatePress(0f);
        }
        return super.onTouchEvent(event);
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

    private void animatePress(float target) {
        if (pressAnimator != null) {
            pressAnimator.cancel();
        }
        if (!Motion.enabled(getContext())) {
            pressTone = target;
            applyProgress();
            return;
        }
        pressAnimator = Motion.animate(getContext(), pressTone, target,
                new Motion.Listener() {
                    @Override
                    public void onUpdate(float value) {
                        pressTone = value;
                        applyProgress();
                    }
                });
        pressAnimator.start();
    }

    private void animateHover(float target) {
        if (hoverAnimator != null) {
            hoverAnimator.cancel();
        }
        if (!Motion.enabled(getContext())) {
            hoverTone = target;
            applyProgress();
            return;
        }
        hoverAnimator = Motion.animate(getContext(), hoverTone, target,
                new Motion.Listener() {
                    @Override
                    public void onUpdate(float value) {
                        hoverTone = value;
                        applyProgress();
                    }
                });
        hoverAnimator.start();
    }

    private void applyProgress() {
        final float pressGeometry = Motion.geometry(pressTone);
        cap.setPressGeometry(pressGeometry);
        cap.setPressTone(pressTone);
        cap.setHoverTone(hoverTone);
        setTextColor(cap.getContentColor());
        setTranslationY(palette.current()
                ? -liftPx * Motion.geometry(hoverTone) * (1f - pressGeometry) : 0f);
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (pressAnimator != null) {
            pressAnimator.cancel();
            pressAnimator = null;
        }
        if (hoverAnimator != null) {
            hoverAnimator.cancel();
            hoverAnimator = null;
        }
        super.onDetachedFromWindow();
    }
}
