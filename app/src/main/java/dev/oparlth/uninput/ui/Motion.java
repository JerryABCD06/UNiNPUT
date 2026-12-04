package dev.oparlth.uninput.ui;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.animation.DecelerateInterpolator;

import dev.oparlth.uninput.Prefs;

/**
 * Shared timing for key press / hover feedback.
 *
 * The tone progress runs for 120ms (matching the CSS background/box-shadow
 * transitions) and geometry completes at ~80ms. The user-facing preference is
 * SYSTEM / ON / OFF:
 *
 * - SYSTEM honours Android's animator duration scale and "Remove animations".
 * - ON always runs the full 120ms animation, even when the system disables
 *   animators.
 * - OFF snaps directly to the target state.
 *
 * For SYSTEM we cannot keep using ValueAnimator with its automatic duration
 * scaling and also support ON overriding a global scale of zero, so this class
 * owns a tiny frame-driven Player. It also makes the three-way setting
 * deterministic across Android versions.
 */
final class Motion {

    static final long DURATION_MS = 120L;
    private static final float GEOMETRY_SCALE = 1.5f; // 80ms / 120ms
    private static final long FRAME_MS = 16L;

    interface Listener {
        void onUpdate(float value);
    }

    private Motion() {
    }

    static float geometry(float tone) {
        return clamp01(tone * GEOMETRY_SCALE);
    }

    static boolean enabled(Context context) {
        final int mode = Prefs.pressAnimation(context);
        if (mode == Prefs.MOTION_ON) {
            return true;
        }
        if (mode == Prefs.MOTION_OFF) {
            return false;
        }
        return animatorScale(context) > 0f;
    }

    static Player animate(Context context, float from, float to, Listener listener) {
        return new Player(from, to, durationMs(context), listener);
    }

    private static long durationMs(Context context) {
        final int mode = Prefs.pressAnimation(context);
        if (mode == Prefs.MOTION_ON) {
            return DURATION_MS;
        }
        if (mode == Prefs.MOTION_OFF) {
            return 0L;
        }
        return Math.round(DURATION_MS * animatorScale(context));
    }

    private static float animatorScale(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !android.animation.ValueAnimator.areAnimatorsEnabled()) {
            return 0f;
        }
        try {
            return Math.max(0f, Settings.Global.getFloat(context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE, 1f));
        } catch (Throwable ignored) {
            return 1f;
        }
    }

    static final class Player {
        private final float from;
        private final float to;
        private final long duration;
        private final Listener listener;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final DecelerateInterpolator interpolator = new DecelerateInterpolator();
        private long startedAt;
        private boolean cancelled;

        private final Runnable frame = new Runnable() {
            @Override
            public void run() {
                if (cancelled) {
                    return;
                }
                final long elapsed = SystemClock.uptimeMillis() - startedAt;
                final float t = duration <= 0L ? 1f : Math.min(1f, elapsed / (float) duration);
                final float value = from + (to - from) * interpolator.getInterpolation(t);
                listener.onUpdate(value);
                if (t < 1f) {
                    handler.postDelayed(this, FRAME_MS);
                }
            }
        };

        private Player(float from, float to, long duration, Listener listener) {
            this.from = from;
            this.to = to;
            this.duration = duration;
            this.listener = listener;
        }

        void start() {
            if (duration <= 0L) {
                listener.onUpdate(to);
                return;
            }
            startedAt = SystemClock.uptimeMillis();
            handler.post(frame);
        }

        void cancel() {
            cancelled = true;
            handler.removeCallbacks(frame);
        }
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
