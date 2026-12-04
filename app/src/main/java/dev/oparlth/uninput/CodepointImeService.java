package dev.oparlth.uninput;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.ColorDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import dev.oparlth.uninput.core.Codepoint;
import dev.oparlth.uninput.core.InputSession;
import dev.oparlth.uninput.core.InputState;
import dev.oparlth.uninput.ui.ImePanelView;
import dev.oparlth.uninput.ui.Theme;

/**
 * UNiNPUT -- a real Android input method.
 *
 * Sixteen hex values, backspace and enter. Type a Unicode code point (1 to 6
 * hex digits), the preview strip shows the scalar and the glyph Android will
 * actually render, enter commits the character.
 *
 * Behaviour mirrors the HTML prototype exactly:
 *   - up to 6 digits, a 7th digit discards the buffer (orange flash)
 *   - enter with a buffer commits; invalid scalars (surrogates, > U+10FFFF)
 *     are rejected and the buffer is discarded
 *   - enter with an empty buffer inserts a newline / triggers the editor action
 *   - backspace removes a digit, or a character when the buffer is empty
 *   - long-press backspace repeats (a real keyboard needs this)
 */
public class CodepointImeService extends InputMethodService implements ImePanelView.Callback {

    private final InputSession input = new InputSession();
    private ImePanelView panel;
    private int lastOrientation = Configuration.ORIENTATION_UNDEFINED;
    private AppearanceConfig appliedConfig;
    private String panelLocaleTag;

    // ------------------------------------------------------------ lifecycle --

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleSupport.wrap(newBase));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Theme.install(this);
        setCandidatesViewShown(false);
        lastOrientation = getResources().getConfiguration().orientation;
    }

    @Override
    public View onCreateInputView() {
        panel = buildPanel();
        rememberPreferences();
        return panel;
    }

    private ImePanelView buildPanel() {
        final AppearanceConfig config = AppearanceConfig.load(this);
        final Context ui = LocaleSupport.wrap(this);
        panelLocaleTag = LocaleSupport.currentTag(this);
        ImePanelView view = new ImePanelView(ui, config, Theme.palette(ui), this);
        view.setInputState(input.state());
        return view;
    }

    private boolean panelLocaleChanged() {
        final String current = LocaleSupport.currentTag(this);
        return current == null ? panelLocaleTag != null : !current.equals(panelLocaleTag);
    }

    private void rememberPreferences() {
        appliedConfig = AppearanceConfig.load(this);
    }

    private boolean preferencesChanged() {
        return appliedConfig == null
                || !appliedConfig.equals(AppearanceConfig.load(this));
    }

    private void replacePanel() {
        final ImePanelView old = panel;
        panel = buildPanel();
        rememberPreferences();
        setInputView(panel);
        if (old != null && old != panel) {
            old.releaseSound();
        }
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        input.clear();
        if (panel == null) {
            panel = buildPanel();
            rememberPreferences();
            setInputView(panel);
        } else if (preferencesChanged() || panelLocaleChanged()) {
            replacePanel();
        }
        panel.setInputState(input.state());
        applyWindowInsets();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        input.clear();
        if (panel != null) {
            panel.setInputState(input.state());
        }
        super.onFinishInputView(finishingInput);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        final boolean orientationChanged = newConfig.orientation != lastOrientation;
        final boolean themeChanged = appliedConfig != null
                && appliedConfig.dark != Theme.isDark(this);
        if (orientationChanged || themeChanged || panelLocaleChanged()) {
            if (orientationChanged) {
                input.clear();
            }
            lastOrientation = newConfig.orientation;
            Theme.invalidateMaterialPalettes();
            replacePanel();
            applyWindowInsets();
            applyOpaqueWindowBackground();
        }
    }

    @Override
    public boolean onEvaluateInputViewShown() {
        // A codepoint keypad is useful even when a hardware keyboard is
        // attached (the emulator, tablets, Chromebooks). The platform default
        // hides the soft keyboard in that case, which is not what we want.
        return true;
    }


    @Override
    public boolean onEvaluateFullscreenMode() {
        // A six digit keypad never needs the landscape extract view.
        return false;
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
        applyOpaqueWindowBackground();
        applyWindowInsets();
    }

    /**
     * The platform creates the IME window with a transparent surface; only the
     * input view paints. If the window is a few dp taller/wider than the view
     * (navigation bar, OEM keyboard chrome, insets arriving after the first
     * layout) the leftover strip shows the app behind the keyboard. Painting
     * the window and decor with the paper colour makes the backdrop opaque in
     * every case.
     */
    private void applyOpaqueWindowBackground() {
        if (getWindow() == null) {
            return;
        }
        Window window = getWindow().getWindow();
        if (window == null) {
            return;
        }
        final Theme.Palette palette = Theme.palette(this);
        window.setBackgroundDrawable(new ColorDrawable(palette.paper));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.setNavigationBarColor(palette.paper);
        }
        View decor = window.getDecorView();
        if (decor != null) {
            decor.setBackgroundColor(palette.paper);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int flags = decor.getSystemUiVisibility();
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                if (!palette.dark) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        }
    }

    // --------------------------------------------------------------- insets --

    private void applyWindowInsets() {
        if (panel == null) {
            return;
        }
        // ImePanelView.onApplyWindowInsets() is the primary path. Querying the
        // decor as well covers the first layout pass on OEMs (including vivo)
        // that deliver the keyboard chrome inset after onCreateInputView().
        panel.requestApplyInsets();
        View decor = getWindow() == null ? null : getWindow().getWindow().getDecorView();
        if (decor != null) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                panel.applyImeInsets(insets);
            }
            decor.requestApplyInsets();
        }
        panel.post(new Runnable() {
            @Override
            public void run() {
                if (panel != null) {
                    panel.requestApplyInsets();
                }
            }
        });
    }

    // ---------------------------------------------------------------- input --

    @Override
    public void onDigit(char value) {
        if (!input.append(value)) {
            reject();
            return;
        }
        if (panel != null) {
            panel.setInputState(input.state());
        }
    }

    @Override
    public void onBackspace() {
        deleteOne();
    }

    @Override
    public void onBackspaceRepeat() {
        deleteOne();
    }

    private void deleteOne() {
        if (input.backspace()) {
            if (panel != null) {
                panel.setInputState(input.state());
            }
            return;
        }
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
    }

    @Override
    public void onEnter() {
        final InputState state = input.state();
        if (state.isEmpty()) {
            performEnterOrAction();
            return;
        }
        InputConnection connection = getCurrentInputConnection();
        if (!state.valid || connection == null) {
            reject();
            return;
        }
        connection.commitText(Codepoint.toText(state.codePoint), 1);
        input.clear();
        if (panel != null) {
            panel.setInputState(input.state());
        }
    }

    private void reject() {
        input.clear();
        if (panel != null) {
            panel.setInputState(input.state());
            panel.flashReset();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                panel.performHapticFeedback(HapticFeedbackConstants.REJECT);
            } else {
                panel.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            }
        }
    }

    /** The enter key: respect "search / send / go / done" when the app asks for it. */
    private void performEnterOrAction() {
        InputConnection connection = getCurrentInputConnection();
        if (connection == null) {
            return;
        }
        EditorInfo info = getCurrentInputEditorInfo();
        if (info != null) {
            int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
            boolean noEnterAction = (info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
            boolean multiline = (info.inputType & android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
            if (!noEnterAction && !multiline
                    && action != EditorInfo.IME_ACTION_NONE
                    && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                connection.performEditorAction(action);
                return;
            }
        }
        sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
    }

    /** Tap the logo/settings slot in the preview strip. */
    @Override
    public void onOpenSettings() {
        Intent intent = new Intent(this, SettingsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
    }

    @Override
    public void onUnbindInput() {
        input.clear();
        if (panel != null) {
            panel.setInputState(input.state());
        }
        super.onUnbindInput();
    }

    @Override
    public void onDestroy() {
        if (panel != null) {
            panel.releaseSound();
            panel = null;
        }
        super.onDestroy();
    }
}