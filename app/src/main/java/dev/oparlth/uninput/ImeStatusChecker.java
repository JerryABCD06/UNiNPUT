package dev.oparlth.uninput;

import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Off-main-thread IME enabled/selected lookup. One request at a time, results
 * are dropped after cancel/shutdown, and the executor is owned by the screen.
 */
final class ImeStatusChecker {

    interface Listener {
        void onResult(boolean enabled, boolean selected);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "ime-status");
        thread.setDaemon(true);
        return thread;
    });
    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicLong generation = new AtomicLong();

    void refresh(final Context context, final Listener listener) {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        final long token = generation.incrementAndGet();
        final Context app = context.getApplicationContext();
        final String packageName = app.getPackageName();
        executor.execute(() -> {
            boolean enabled = false;
            boolean selected = false;
            try {
                InputMethodManager manager =
                        (InputMethodManager) app.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (manager != null) {
                    List<InputMethodInfo> list = manager.getEnabledInputMethodList();
                    if (list != null) {
                        for (InputMethodInfo info : list) {
                            if (packageName.equals(info.getPackageName())) {
                                enabled = true;
                                break;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Keep the UI usable if the system service is unhappy.
            }
            try {
                ComponentName component = ComponentName.unflattenFromString(
                        String.valueOf(Settings.Secure.getString(app.getContentResolver(),
                                Settings.Secure.DEFAULT_INPUT_METHOD)));
                selected = component != null && packageName.equals(component.getPackageName());
            } catch (Throwable ignored) {
                selected = false;
            }
            final boolean enabledResult = enabled || selected;
            final boolean selectedResult = selected;
            main.post(() -> {
                running.set(false);
                if (token == generation.get()) {
                    listener.onResult(enabledResult, selectedResult);
                }
            });
        });
    }

    void cancel() {
        generation.incrementAndGet();
        running.set(false);
    }

    void shutdown() {
        generation.incrementAndGet();
        running.set(false);
        executor.shutdownNow();
    }
}
