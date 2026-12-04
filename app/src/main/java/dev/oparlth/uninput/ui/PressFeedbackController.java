package dev.oparlth.uninput.ui;

import android.content.Context;

/**
 * Shared press/hover progress driver for keyboard keys and settings buttons.
 * The view supplies a host callback; this class owns only the two motion
 * players and the continuous tone values.
 */
final class PressFeedbackController {

    interface Host {
        void onProgress(float pressTone, float hoverTone, float pressGeometry);
    }

    private final Context context;
    private final Host host;
    private float pressTone;
    private float hoverTone;
    private Motion.Player pressPlayer;
    private Motion.Player hoverPlayer;

    PressFeedbackController(Context context, Host host) {
        this.context = context;
        this.host = host;
    }

    float pressTone() {
        return pressTone;
    }

    float hoverTone() {
        return hoverTone;
    }

    void animatePress(float target) {
        if (pressPlayer != null) {
            pressPlayer.cancel();
            pressPlayer = null;
        }
        if (!Motion.enabled(context)) {
            pressTone = clamp01(target);
            publish();
            return;
        }
        pressPlayer = Motion.animate(context, pressTone, target, new Motion.Listener() {
            @Override
            public void onUpdate(float value) {
                pressTone = value;
                publish();
            }
        });
        pressPlayer.start();
    }

    void animateHover(float target) {
        if (hoverPlayer != null) {
            hoverPlayer.cancel();
            hoverPlayer = null;
        }
        if (!Motion.enabled(context)) {
            hoverTone = clamp01(target);
            publish();
            return;
        }
        hoverPlayer = Motion.animate(context, hoverTone, target, new Motion.Listener() {
            @Override
            public void onUpdate(float value) {
                hoverTone = value;
                publish();
            }
        });
        hoverPlayer.start();
    }

    void cancel() {
        if (pressPlayer != null) {
            pressPlayer.cancel();
            pressPlayer = null;
        }
        if (hoverPlayer != null) {
            hoverPlayer.cancel();
            hoverPlayer = null;
        }
    }

    private void publish() {
        host.onProgress(pressTone, hoverTone, Motion.geometry(pressTone));
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
