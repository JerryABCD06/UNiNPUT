package dev.oparlth.uninput.ui;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;

import java.io.File;

import dev.oparlth.uninput.AppearanceConfig;
import dev.oparlth.uninput.R;

/**
 * Preloaded tap sound for the IME. The bundled AOSP key click is loaded from
 * res/raw when selected; a custom file is copied into the app's private
 * storage by the settings screen. SoundPool is created when the keyboard view
 * is built so the first key press does not open/decode the source.
 */
public final class TapSound {

    private static final long MIN_PLAY_GAP_MS = 40L;
    private long lastPlayAt;

    private SoundPool pool;
    private int soundId;
    private boolean loaded;
    private final float volume;

    public TapSound(Context context, AppearanceConfig config) {
        final int mode = config.soundMode;
        this.volume = Math.max(0f, Math.min(1f, config.soundVolume / 100f));
        if (mode == AppearanceConfig.SOUND_OFF) {
            return;
        }
        final File file = config.soundPath.isEmpty() ? null : new File(config.soundPath);
        if (mode == AppearanceConfig.SOUND_CUSTOM
                && (file == null || !file.isFile() || file.length() <= 0L)) {
            return;
        }
        try {
            final AudioAttributes attributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            pool = new SoundPool.Builder()
                    .setMaxStreams(4)
                    .setAudioAttributes(attributes)
                    .build();
            pool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
                @Override
                public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
                    loaded = status == 0;
                }
            });
            if (mode == AppearanceConfig.SOUND_DONG) {
                soundId = pool.load(context, R.raw.keypress_standard, 1);
            } else {
                soundId = pool.load(file.getAbsolutePath(), 1);
            }
        } catch (Throwable ignored) {
            release();
        }
    }

    public void play() {
        if (pool == null || !loaded || soundId == 0) {
            return;
        }
        final long now = SystemClock.uptimeMillis();
        if (now - lastPlayAt < MIN_PLAY_GAP_MS) {
            return;
        }
        lastPlayAt = now;
        try {
            pool.play(soundId, volume, volume, 1, 0, 1f);
        } catch (Throwable ignored) {
            // A malformed file must never break key input.
        }
    }

    public void release() {
        loaded = false;
        soundId = 0;
        if (pool != null) {
            try {
                pool.release();
            } catch (Throwable ignored) {
                // nothing else to release
            }
            pool = null;
        }
    }
}
