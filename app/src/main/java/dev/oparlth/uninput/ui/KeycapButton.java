package dev.oparlth.uninput.ui;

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

    private final PressFeedbackController feedback;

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
        feedback = new PressFeedbackController(context, new PressFeedbackController.Host() {
            @Override
            public void onProgress(float pressTone, float hoverTone, float pressGeometry) {
                applyProgress();
            }
        });
        applyProgress();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            feedback.animatePress(1f);
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            feedback.animatePress(0f);
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean onHoverEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_HOVER_ENTER:
            case MotionEvent.ACTION_HOVER_MOVE:
                feedback.animateHover(1f);
                return true;
            case MotionEvent.ACTION_HOVER_EXIT:
                feedback.animateHover(0f);
                return true;
            default:
                return super.onHoverEvent(event);
        }
    }

    private void applyProgress() {
        final float pressTone = feedback.pressTone();
        final float hoverTone = feedback.hoverTone();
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
        feedback.cancel();
        super.onDetachedFromWindow();
    }
}
