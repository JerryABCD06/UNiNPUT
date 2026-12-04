package dev.oparlth.uninput;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Copies a user-picked audio file into private storage off the main thread,
 * validates it, and only then replaces the previous sound. The previous file
 * is kept as a backup until the new file is in place.
 */
final class SoundFileImporter {

    interface Callback {
        void onImported(String path);

        void onError(String message);
    }

    private static final String DESTINATION = "tap_sound.audio";
    private static final String TEMP = "tap_sound.import";
    private static final String BACKUP = "tap_sound.backup";
    private static final long MAX_BYTES = 32L * 1024L * 1024L;

    private SoundFileImporter() {
    }

    static void importAsync(final Context context, final Uri uri, final Callback callback) {
        final Context app = context.getApplicationContext();
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final String path = importBlocking(app, uri);
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onImported(path);
                        }
                    });
                } catch (Exception error) {
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(error.getMessage() == null
                                    ? context.getString(R.string.error_audio_unreadable) : error.getMessage());
                        }
                    });
                }
            }
        }, "tap-sound-import").start();
    }

    private static String importBlocking(Context context, Uri uri) throws Exception {
        final File dir = context.getFilesDir();
        final File temporary = new File(dir, TEMP);
        final File destination = new File(dir, DESTINATION);
        final File backup = new File(dir, BACKUP);

        try {
            copy(context, uri, temporary);
            validate(context, temporary);
        } catch (Exception error) {
            deleteQuietly(temporary);
            throw error;
        }

        final String previousPath = Prefs.soundPath(context);
        final File previous = previousPath.isEmpty() ? null : new File(previousPath);
        deleteQuietly(backup);

        boolean backedUp = false;
        if (previous != null && previous.isFile()) {
            if (!previous.renameTo(backup)) {
                deleteQuietly(temporary);
                throw new IllegalStateException(context.getString(R.string.error_audio_replace));
            }
            backedUp = true;
            if (!previous.equals(destination)) {
                deleteQuietly(destination);
            }
        } else if (destination.isFile()) {
            if (!destination.renameTo(backup)) {
                deleteQuietly(temporary);
                throw new IllegalStateException(context.getString(R.string.error_audio_replace));
            }
            backedUp = true;
        }

        if (!temporary.renameTo(destination)) {
            if (backedUp) {
                backup.renameTo(previous != null && !previous.equals(destination)
                        ? previous : destination);
            }
            deleteQuietly(temporary);
            throw new IllegalStateException(context.getString(R.string.error_audio_save));
        }

        deleteQuietly(backup);
        if (previous != null && !previous.equals(destination)) {
            deleteQuietly(previous);
        }
        Prefs.setSoundPath(context, destination.getAbsolutePath());
        Prefs.setSoundMode(context, Prefs.SOUND_CUSTOM);
        return destination.getAbsolutePath();
    }

    private static void copy(Context context, Uri uri, File target) throws Exception {
        InputStream in = context.getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IllegalArgumentException(context.getString(R.string.error_audio_unreadable));
        }
        try (InputStream source = in; OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            long total = 0L;
            int read;
            while ((read = source.read(buffer)) != -1) {
                total += read;
                if (total > MAX_BYTES) {
                    throw new IllegalArgumentException(context.getString(R.string.error_audio_too_large));
                }
                out.write(buffer, 0, read);
            }
        }
    }

    private static void validate(Context context, File file) throws Exception {
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(file.getAbsolutePath());
            String hasAudio = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);
            if (!"yes".equals(hasAudio)) {
                throw new IllegalArgumentException(context.getString(R.string.error_audio_invalid));
            }
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
                // nothing else to release
            }
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
