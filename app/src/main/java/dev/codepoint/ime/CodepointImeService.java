package dev.codepoint.ime;

import android.content.Context;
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
import android.view.inputmethod.InputMethodManager;

import dev.codepoint.ime.core.Codepoint;
import dev.codepoint.ime.ui.ImePanelView;
import dev.codepoint.ime.ui.Theme;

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

    private final StringBuilder digits = new StringBuilder(Codepoint.MAX_DIGITS);
    private ImePanelView panel;
    private int lastOrientation = Configuration.ORIENTATION_UNDEFINED;
    private int appliedPreviewMode = -1;
    private int appliedHeightMode = -1;
    private boolean appliedSoftShadow;
    private int appliedThemeMode = -1;
    private boolean appliedDark;
    private int appliedPressAnimation = -1;
    private int appliedThemeStyle = -1;
    private boolean appliedHaptic;
    private int appliedSoundMode = -1;
    private String appliedSoundPath = "";

    // ------------------------------------------------------------ lifecycle --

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
        ImePanelView view = new ImePanelView(this, this);
        view.setDigits(digits.toString());
        return view;
    }

    private void rememberPreferences() {
        appliedPreviewMode = Prefs.previewMode(this);
        appliedHeightMode = Prefs.heightMode(this);
        appliedSoftShadow = Prefs.softShadow(this);
        appliedThemeMode = Prefs.themeMode(this);
        appliedDark = Theme.isDark(this);
        appliedPressAnimation = Prefs.pressAnimation(this);
        appliedThemeStyle = Prefs.themeStyle(this);
        appliedHaptic = Prefs.hapticEnabled(this);
        appliedSoundMode = Prefs.soundMode(this);
        appliedSoundPath = Prefs.soundPath(this);
    }

    private boolean preferencesChanged() {
        return appliedPreviewMode != Prefs.previewMode(this)
                || appliedHeightMode != Prefs.heightMode(this)
                || appliedSoftShadow != Prefs.softShadow(this)
                || appliedThemeMode != Prefs.themeMode(this)
                || appliedDark != Theme.isDark(this)
                || appliedPressAnimation != Prefs.pressAnimation(this)
                || appliedThemeStyle != Prefs.themeStyle(this)
                || appliedHaptic != Prefs.hapticEnabled(this)
                || appliedSoundMode != Prefs.soundMode(this)
                || !appliedSoundPath.equals(Prefs.soundPath(this));
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        digits.setLength(0);
        if (panel == null) {
            panel = buildPanel();
            rememberPreferences();
            setInputView(panel);
        } else if (preferencesChanged()) {
            panel = buildPanel();
            rememberPreferences();
            setInputView(panel);
        }
        panel.setDigits("");
        applyWindowInsets();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        digits.setLength(0);
        if (panel != null) {
            panel.setDigits("");
        }
        super.onFinishInputView(finishingInput);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        final boolean orientationChanged = newConfig.orientation != lastOrientation;
        final boolean themeChanged = appliedDark != Theme.isDark(this);
        if (orientationChanged || themeChanged) {
            if (orientationChanged) {
                digits.setLength(0);
            }
            lastOrientation = newConfig.orientation;
            panel = buildPanel();
            rememberPreferences();
            setInputView(panel);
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
        if (digits.length() >= Codepoint.MAX_DIGITS) {
            reject();
            return;
        }
        digits.append(Codepoint.toHex(value));
        panel.setDigits(digits.toString());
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
        if (digits.length() > 0) {
            digits.deleteCharAt(digits.length() - 1);
            if (panel != null) {
                panel.setDigits(digits.toString());
            }
            return;
        }
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
    }

    @Override
    public void onEnter() {
        if (digits.length() == 0) {
            performEnterOrAction();
            return;
        }
        int codePoint = Codepoint.parse(digits.toString());
        InputConnection connection = getCurrentInputConnection();
        if (codePoint < 0 || !Codepoint.isScalar(codePoint) || connection == null) {
            reject();
            return;
        }
        connection.commitText(Codepoint.toText(codePoint), 1);
        digits.setLength(0);
        if (panel != null) {
            panel.setDigits("");
        }
    }

    private void reject() {
        digits.setLength(0);
        if (panel != null) {
            panel.setDigits("");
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

    /** Long-press on the preview strip: hand over to another keyboard. */
    @Override
    public void onSwitchKeyboard() {
        // switchToNextInputMethod() is the API designed for an IME; the picker
        // is only a fallback (some platforms ignore the picker call when it
        // originates from an input method window).
        if (switchToNextInputMethod(false)) {
            return;
        }
        InputMethodManager manager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) {
            manager.showInputMethodPicker();
        }
    }

    @Override
    public void onUnbindInput() {
        digits.setLength(0);
        if (panel != null) {
            panel.setDigits("");
        }
        super.onUnbindInput();
    }
}