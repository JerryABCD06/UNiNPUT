package dev.codepoint.ime;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


import dev.codepoint.ime.ui.FieldDrawable;
import dev.codepoint.ime.ui.KeycapButton;
import dev.codepoint.ime.ui.KeycapDrawable;
import dev.codepoint.ime.ui.LogoView;
import dev.codepoint.ime.ui.PaperBackdropDrawable;
import dev.codepoint.ime.ui.SafeInsets;
import dev.codepoint.ime.ui.Theme;
import dev.codepoint.ime.ui.VolumeSlider;

/**
 * Launcher screen: enable the IME, pick it, and try it in a live text field.
 * Built in code so the whole app stays dependency free.
 */
public class SettingsActivity extends Activity {

    private static final int REQUEST_SOUND_FILE = 0x51;

    private float density;
    private Theme.Palette palette;
    private FrameLayout root;
    private ScrollView scroll;

    private TextView enabledDot;
    private TextView enabledText;
    private TextView selectedDot;
    private TextView selectedText;
    private TextView chooseButton;
    private TextView enableButton;
    private final ImeStatusChecker statusChecker = new ImeStatusChecker();
    private final Runnable statusRefresh = new Runnable() {
        @Override
        public void run() {
            refreshStatus();
        }
    };
    private EditText testField;
    private final List<TextView> themeChoices = new ArrayList<>();
    private final List<TextView> previewChoices = new ArrayList<>();
    private final List<TextView> logoChoices = new ArrayList<>();
    private final List<TextView> hideLauncherChoices = new ArrayList<>();
    private final List<TextView> heightChoices = new ArrayList<>();
    private final List<TextView> shadowChoices = new ArrayList<>();
    private final List<TextView> animationChoices = new ArrayList<>();
    private final List<TextView> styleChoices = new ArrayList<>();
    private final List<TextView> hapticChoices = new ArrayList<>();
    private final List<TextView> repeatSoundChoices = new ArrayList<>();
    private final List<TextView> soundChoices = new ArrayList<>();
    private TextView soundFileButton;
    private TextView soundVolumeLabel;
    private VolumeSlider soundVolumeBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Theme.install(this);
        density = getResources().getDisplayMetrics().density;
        palette = Theme.palette(this);
        LauncherIcon.apply(this, Prefs.hideLauncher(this));

        root = new FrameLayout(this);
        root.setBackground(new PaperBackdropDrawable(density, palette));
        setContentView(root);
        getWindow().setBackgroundDrawable(new ColorDrawable(palette.paper));

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        root.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        int side = dpi(22f);
        column.setPadding(side, dpi(20f), side, dpi(30f));
        scroll.addView(column, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        buildHeader(column);
        buildIntro(column);
        buildStatusCard(column);
        buildKeyboardCard(column);
        buildTestCard(column);
        buildGuideCard(column);
        buildFooter(column);

        applyInsets();
    }

    // ------------------------------------------------------------ builders --

    private void buildHeader(LinearLayout column) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LogoView badge = new LogoView(this, 13f);
        header.addView(badge, new LinearLayout.LayoutParams(dpi(46f), dpi(46f)));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        copyParams.leftMargin = dpi(13f);

        TextView title = new TextView(this);
        title.setText(getString(R.string.settings_title));
        title.setTypeface(Theme.sansBold());
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(21f));
        title.setTextColor(palette.ink);
        title.setIncludeFontPadding(false);

        TextView subtitle = new TextView(this);
        subtitle.setText(getString(R.string.settings_subtitle));
        subtitle.setTypeface(palette.labelTypeface());
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(8f));
        subtitle.setLetterSpacing(0.18f);
        subtitle.setTextColor(palette.muted);
        subtitle.setIncludeFontPadding(false);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subParams.topMargin = dpi(5f);

        copy.addView(title);
        copy.addView(subtitle, subParams);
        header.addView(copy, copyParams);
        column.addView(header);
    }

    private void buildIntro(LinearLayout column) {
        TextView intro = new TextView(this);
        intro.setText(R.string.settings_intro);
        intro.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(12.5f));
        intro.setTextColor(withAlpha(palette.ink, 0xC0));
        intro.setTypeface(palette.bodyTypeface());
        intro.setLineSpacing(dp(5f), 1f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dpi(16f);
        column.addView(intro, params);
    }

    private void buildStatusCard(LinearLayout column) {
        LinearLayout card = card(column, 16f, 16f);

        enabledDot = dot();
        enabledText = new TextView(this);
        styleBody(enabledText, 13f);
        enabledText.setText(R.string.status_checking_keyboard);

        LinearLayout enabledRow = new LinearLayout(this);
        enabledRow.setOrientation(LinearLayout.HORIZONTAL);
        enabledRow.setGravity(Gravity.CENTER_VERTICAL);
        enabledRow.addView(enabledDot, new LinearLayout.LayoutParams(dpi(9f), dpi(9f)));
        LinearLayout.LayoutParams enabledTextParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        enabledTextParams.leftMargin = dpi(9f);
        enabledRow.addView(enabledText, enabledTextParams);
        card.addView(enabledRow);

        selectedDot = dot();
        selectedText = new TextView(this);
        styleBody(selectedText, 13f);
        selectedText.setText(R.string.status_checking_current);

        LinearLayout selectedRow = new LinearLayout(this);
        selectedRow.setOrientation(LinearLayout.HORIZONTAL);
        selectedRow.setGravity(Gravity.CENTER_VERTICAL);
        selectedRow.addView(selectedDot, new LinearLayout.LayoutParams(dpi(9f), dpi(9f)));
        LinearLayout.LayoutParams selectedTextParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        selectedTextParams.leftMargin = dpi(9f);
        selectedRow.addView(selectedText, selectedTextParams);
        LinearLayout.LayoutParams selectedRowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        selectedRowParams.topMargin = dpi(9f);
        card.addView(selectedRow, selectedRowParams);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setClipChildren(false);
        LinearLayout.LayoutParams buttonsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        buttonsParams.topMargin = dpi(16f);

        enableButton = button(getString(R.string.action_enable_keyboard), false);
        enableButton.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            } catch (Exception ignored) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        LinearLayout.LayoutParams enableParams = new LinearLayout.LayoutParams(
                0, dpi(46f), 1f);
        buttons.addView(enableButton, enableParams);

        chooseButton = button(getString(R.string.action_choose_keyboard), true);
        chooseButton.setOnClickListener(v -> {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showInputMethodPicker();
            }
        });
        LinearLayout.LayoutParams chooseParams = new LinearLayout.LayoutParams(
                0, dpi(46f), 1f);
        chooseParams.leftMargin = dpi(8f);
        buttons.addView(chooseButton, chooseParams);

        card.addView(buttons, buttonsParams);

        TextView note = new TextView(this);
        note.setText(R.string.status_enable_note);
        note.setTypeface(palette.labelTypeface());
        note.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(9f));
        note.setLetterSpacing(0.02f);
        note.setTextColor(palette.muted);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dpi(12f);
        card.addView(note, noteParams);
    }

    private void buildKeyboardCard(LinearLayout parent) {
        LinearLayout card = card(parent, 16f, 16f);
        card.addView(micro(getString(R.string.section_keyboard)));

        addChoiceRow(card, PreferenceKey.THEME_STYLE, styleChoices);
        addChoiceRow(card, PreferenceKey.THEME_MODE, themeChoices);
        addChoiceRow(card, PreferenceKey.LOGO_GEAR, logoChoices);
        addChoiceRow(card, PreferenceKey.HIDE_LAUNCHER, hideLauncherChoices);
        TextView launcherNote = micro(getString(R.string.hide_launcher_note));
        LinearLayout.LayoutParams launcherNoteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        launcherNoteParams.topMargin = dpi(6f);
        card.addView(launcherNote, launcherNoteParams);
        addChoiceRow(card, PreferenceKey.PREVIEW_MODE, previewChoices);
        addChoiceRow(card, PreferenceKey.KEY_HEIGHT, heightChoices);
        addChoiceRow(card, PreferenceKey.SOFT_SHADOW, shadowChoices);
        addChoiceRow(card, PreferenceKey.PRESS_ANIMATION, animationChoices);
        addChoiceRow(card, PreferenceKey.HAPTIC, hapticChoices);
        addChoiceRow(card, PreferenceKey.SOUND, soundChoices);
        buildVolumeRow(card);
        addChoiceRow(card, PreferenceKey.REPEAT_SOUND, repeatSoundChoices);

        soundFileButton = button(getString(R.string.action_select_audio), false);
        LinearLayout.LayoutParams soundButtonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        soundButtonParams.topMargin = dpi(8f);
        soundFileButton.setVisibility(View.GONE);
        soundFileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickSoundFile();
            }
        });
        card.addView(soundFileButton, soundButtonParams);

        TextView note = micro(getString(R.string.note_reopen_keyboard));
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dpi(10f);
        card.addView(note, noteParams);
        refreshChoices();
    }

    private void buildVolumeRow(LinearLayout card) {
        soundVolumeLabel = micro(getString(R.string.sound_volume, Prefs.soundVolume(this)));
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = dpi(12f);
        card.addView(soundVolumeLabel, labelParams);

        soundVolumeBar = new VolumeSlider(this, palette);
        soundVolumeBar.setProgress(Prefs.soundVolume(this));
        soundVolumeBar.setOnVolumeChangeListener((volume, fromUser) -> {
            if (soundVolumeLabel != null) {
                soundVolumeLabel.setText(getString(R.string.sound_volume, volume));
            }
            if (fromUser) {
                Prefs.setSoundVolume(SettingsActivity.this, volume);
            }
        });
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        barParams.topMargin = dpi(2f);
        card.addView(soundVolumeBar, barParams);
    }

    private void addChoiceRow(LinearLayout card, PreferenceKey key, List<TextView> out) {
        TextView title = micro(getString(key.titleRes));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dpi(14f);
        card.addView(title, titleParams);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < key.labelRes.length; i++) {
            TextView choice = new TextView(this);
            choice.setText(key.labelRes[i]);
            choice.setGravity(Gravity.CENTER);
            choice.setTypeface(palette.buttonTypeface());
            choice.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(9f));
            choice.setLetterSpacing(0.02f);
            choice.setPadding(dpi(8f), dpi(9f), dpi(8f), dpi(9f));
            choice.setTag(key.values[i]);
            choice.setContentDescription(getString(key.labelRes[i]));
            choice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyChoice(key, (Integer) v.getTag());
                    refreshChoices();
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) {
                params.leftMargin = dpi(6f);
            }
            row.addView(choice, params);
            out.add(choice);
        }
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dpi(7f);
        card.addView(row, rowParams);
    }

    private void applyChoice(PreferenceKey key, int value) {
        key.write(this, value);
        if (key == PreferenceKey.HIDE_LAUNCHER) {
            Toast.makeText(this, value != 0 ? R.string.toast_hide_icon : R.string.toast_show_icon,
                    Toast.LENGTH_SHORT).show();
        }
        if (key.recreate) {
            Theme.invalidateMaterialPalettes();
            recreate();
        } else {
            if (key == PreferenceKey.SOUND) {
                updateSoundFileButton();
            }
        }
    }

    private void refreshChoices() {
        markChoices(styleChoices, PreferenceKey.THEME_STYLE.read(this));
        markChoices(themeChoices, PreferenceKey.THEME_MODE.read(this));
        markChoices(logoChoices, PreferenceKey.LOGO_GEAR.read(this));
        markChoices(hideLauncherChoices, PreferenceKey.HIDE_LAUNCHER.read(this));
        markChoices(previewChoices, PreferenceKey.PREVIEW_MODE.read(this));
        markChoices(heightChoices, PreferenceKey.KEY_HEIGHT.read(this));
        markChoices(shadowChoices, PreferenceKey.SOFT_SHADOW.read(this));
        markChoices(animationChoices, PreferenceKey.PRESS_ANIMATION.read(this));
        markChoices(hapticChoices, PreferenceKey.HAPTIC.read(this));
        markChoices(repeatSoundChoices, PreferenceKey.REPEAT_SOUND.read(this));
        markChoices(soundChoices, PreferenceKey.SOUND.read(this));
        if (soundVolumeBar != null) {
            int volume = Prefs.soundVolume(this);
            if (soundVolumeBar.getProgress() != volume) {
                soundVolumeBar.setProgress(volume);
            }
            if (soundVolumeLabel != null) {
                soundVolumeLabel.setText(getString(R.string.sound_volume, volume));
            }
        }
        updateSoundFileButton();
    }

    private void updateSoundFileButton() {
        if (soundFileButton != null) {
            soundFileButton.setVisibility(Prefs.soundMode(this) == Prefs.SOUND_CUSTOM
                    ? View.VISIBLE : View.GONE);
        }
    }

    private void pickSoundFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQUEST_SOUND_FILE);
        } catch (ActivityNotFoundException first) {
            Intent fallback = new Intent(Intent.ACTION_GET_CONTENT);
            fallback.addCategory(Intent.CATEGORY_OPENABLE);
            fallback.setType("audio/*");
            fallback.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                startActivityForResult(fallback, REQUEST_SOUND_FILE);
            } catch (ActivityNotFoundException second) {
                Toast.makeText(this, R.string.error_no_file_manager,
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SOUND_FILE && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            importSound(data.getData());
        }
    }

    private void importSound(final Uri uri) {
        if (soundFileButton != null) {
            soundFileButton.setEnabled(false);
        }
        Toast.makeText(this, R.string.toast_importing_audio, Toast.LENGTH_SHORT).show();
        SoundFileImporter.importAsync(this, uri, new SoundFileImporter.Callback() {
            @Override
            public void onImported(String path) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (soundFileButton != null) {
                    soundFileButton.setEnabled(true);
                }
                refreshChoices();
                Toast.makeText(SettingsActivity.this,
                        R.string.toast_audio_saved, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (soundFileButton != null) {
                    soundFileButton.setEnabled(true);
                }
                Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void markChoices(List<TextView> choices, int selected) {
        for (TextView choice : choices) {
            boolean on = (Integer) choice.getTag() == selected;
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(palette.material() ? 8f : 10f));
            bg.setColor(on ? palette.surface() : palette.paperKey);
            bg.setStroke(Math.max(1, dpi(1f)), on ? palette.surface() : palette.keyStroke);
            choice.setBackground(bg);
            choice.setTextColor(on ? palette.choiceText() : palette.ink);
        }
    }

    private void buildTestCard(LinearLayout column) {
        LinearLayout card = card(column, 16f, 15f);

        TextView label = micro(getString(R.string.section_test_field));
        card.addView(label);

        testField = new EditText(this);
        testField.setBackground(new FieldDrawable(density, palette));
        testField.setHint(R.string.test_field_hint);
        testField.setHintTextColor(withAlpha(palette.muted, 0x99));
        testField.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(15f));
        testField.setTextColor(palette.ink);
        testField.setTypeface(palette.bodyTypeface());
        testField.setPadding(dpi(13f), dpi(11f), dpi(13f), dpi(11f));
        testField.setGravity(Gravity.TOP | Gravity.START);
        testField.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        testField.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION);
        testField.setMinLines(2);
        testField.setMaxLines(5);
        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpi(92f));
        fieldParams.topMargin = dpi(10f);
        card.addView(testField, fieldParams);

        testField.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                InputMethodManager imm =
                        (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(testField, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        });

        TextView hint = new TextView(this);
        hint.setText(R.string.test_field_note);
        hint.setTypeface(palette.labelTypeface());
        hint.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(9f));
        hint.setTextColor(palette.muted);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dpi(9f);
        card.addView(hint, hintParams);
    }

    private void buildGuideCard(LinearLayout column) {
        LinearLayout card = card(column, 16f, 15f);
        card.addView(micro(getString(R.string.section_how_to)));

        addGuideRow(card, "01", getString(R.string.guide_01));
        addGuideRow(card, "02", getString(R.string.guide_02));
        addGuideRow(card, "03", getString(R.string.guide_03));
        addGuideRow(card, "04", getString(R.string.guide_04));
        addGuideRow(card, "05", getString(R.string.guide_05));
        addGuideRow(card, "06", getString(R.string.guide_06));
    }

    private void addGuideRow(LinearLayout card, String index, String text) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        TextView number = new TextView(this);
        number.setText(index);
        number.setTypeface(palette.labelTypeface());
        number.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(9f));
        number.setTextColor(palette.orange);
        number.setIncludeFontPadding(false);
        LinearLayout.LayoutParams numberParams = new LinearLayout.LayoutParams(
                dpi(26f), LinearLayout.LayoutParams.WRAP_CONTENT);
        numberParams.topMargin = dpi(2f);
        row.addView(number, numberParams);

        TextView body = new TextView(this);
        body.setText(text.toString());
        body.setTypeface(palette.bodyTypeface());
        body.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(12f));
        body.setTextColor(withAlpha(palette.ink, 0xC0));
        body.setLineSpacing(dp(4f), 1f);
        row.addView(body, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.setPadding(0, dpi(7f), 0, 0);
        card.addView(row);
    }

    private void buildFooter(LinearLayout column) {
        TextView footer = new TextView(this);
        footer.setText(R.string.settings_footer);
        footer.setTypeface(palette.labelTypeface());
        footer.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(7.5f));
        footer.setLetterSpacing(0.06f);
        footer.setTextColor(withAlpha(palette.muted, 0x8A));
        footer.setGravity(Gravity.CENTER);
        footer.setLineSpacing(dp(3f), 1f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dpi(20f);
        column.addView(footer, params);

        TextView licenses = new TextView(this);
        licenses.setText(R.string.licenses_entry);
        licenses.setTypeface(palette.labelTypeface());
        licenses.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(7.5f));
        licenses.setLetterSpacing(0.08f);
        licenses.setTextColor(withAlpha(palette.muted, 0xCC));
        licenses.setGravity(Gravity.CENTER);
        licenses.setPadding(0, dpi(10f), 0, 0);
        licenses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLicenses();
            }
        });
        column.addView(licenses, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private String readAsset(String name) {
        try (InputStream in = getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
            return out.toString("UTF-8");
        } catch (Throwable error) {
            return "[" + name + " unavailable]";
        }
    }

    private void showLicenses() {
        final String[] assets = {
                "licenses/Apache-2.0.txt",
                "licenses/AOSP-KeypressStandard-NOTICE.txt",
                "licenses/AbstractGeometricTypeface-NOTICE.txt",
                "licenses/CascadiaMono-OFL.txt"
        };
        final StringBuilder text = new StringBuilder();
        for (String asset : assets) {
            if (text.length() > 0) {
                text.append("\n\n----------------\n\n");
            }
            text.append(asset);
            text.append("\n\n");
            text.append(readAsset(asset));
        }

        TextView body = new TextView(this);
        body.setText(text);
        body.setTypeface(Typeface.MONOSPACE);
        body.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(10f));
        body.setTextColor(palette.ink);
        body.setTextIsSelectable(true);
        body.setPadding(dpi(18f), dpi(14f), dpi(18f), dpi(14f));

        ScrollView scroller = new ScrollView(this);
        scroller.addView(body);
        int dialogTheme = palette.dark
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert;
        new AlertDialog.Builder(this, dialogTheme)
                .setTitle(R.string.licenses_title)
                .setView(scroller)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    // ------------------------------------------------------------- helpers --

    private LinearLayout card(LinearLayout column, float topMarginDp, float paddingDp) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipChildren(false);
        KeycapDrawable cap = KeycapDrawable.card(density, palette);
        card.setBackground(cap);
        int pad = dpi(paddingDp);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dpi(topMarginDp);
        column.addView(card, params);
        return card;
    }

    private TextView dot() {
        TextView view = new TextView(this);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(palette.muted);
        bg.setStroke(Math.max(1, dpi(1f)), palette.ink);
        view.setBackground(bg);
        return view;
    }

    private void setDot(TextView dot, boolean on) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(on ? palette.acid : (palette.material() || palette.flat() ? palette.muted : palette.orange));
        bg.setStroke(Math.max(1, dpi(1f)), palette.ink);
        dot.setBackground(bg);
    }

    private TextView micro(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTypeface(palette.labelTypeface());
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(8f));
        view.setLetterSpacing(0.16f);
        view.setTextColor(palette.muted);
        return view;
    }

    private void styleBody(TextView view, float sizeDp) {
        view.setTypeface(palette.bodyTypeface());
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(sizeDp));
        view.setTextColor(palette.ink);
    }

    private TextView button(String text, boolean primary) {
        KeycapButton button = new KeycapButton(this, primary);
        button.setText(text);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(palette.buttonTypeface());
        button.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(11f));
        button.setLetterSpacing(0.04f);
        button.setPadding(dpi(10f), dpi(11f), dpi(10f), dpi(14f));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    // -------------------------------------------------------------- status --

    @Override
    protected void onResume() {
        super.onResume();
        if (root == null) {
            return;
        }
        root.removeCallbacks(statusRefresh);
        root.post(statusRefresh);
        root.postDelayed(statusRefresh, 350L);
    }

    @Override
    protected void onPause() {
        if (root != null) {
            root.removeCallbacks(statusRefresh);
        }
        statusChecker.cancel();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (root != null) {
            root.removeCallbacks(statusRefresh);
        }
        statusChecker.shutdown();
        super.onDestroy();
    }

    /**
     * Checks enabled/selected state off the main thread: this app also hosts
     * the active IME in the same process, and a blocking binder round-trip to
     * system_server while it is binding us can wedge both sides. Also, the
     * ENABLED_INPUT_METHODS secure setting is unreadable for targetSdk > 33,
     * so the InputMethodManager API is the only portable source.
     */
    private void refreshStatus() {
        if (enabledText == null || isFinishing() || isDestroyed()) {
            return;
        }
        statusChecker.refresh(this, (enabled, selected) -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            applyStatus(enabled, selected);
        });
    }

    private void applyStatus(boolean enabled, boolean selected) {
        if (enabledText == null) {
            return;
        }
        setDot(enabledDot, enabled);
        enabledText.setText(enabled ? R.string.status_enabled : R.string.status_disabled);
        setDot(selectedDot, selected);
        selectedText.setText(selected ? R.string.status_current : R.string.status_not_current);
        if (enableButton != null) {
            enableButton.setText(enabled ? R.string.action_keyboard_settings : R.string.action_enable_keyboard);
        }
        if (chooseButton != null) {
            chooseButton.setText(selected ? R.string.action_switch_keyboard : R.string.action_choose_keyboard);
        }
    }
    // -------------------------------------------------------------- insets --

    private void applyInsets() {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            final SafeInsets safe = SafeInsets.forWindow(this, insets);
            root.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(palette.paper);
        getWindow().setNavigationBarColor(palette.paper);
        View decor = getWindow().getDecorView();
        int flags = decor.getSystemUiVisibility();
        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        if (!palette.dark) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        decor.setSystemUiVisibility(flags);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private int dpi(float value) {
        return Theme.dpi(this, value);
    }

    private float dp(float value) {
        return Theme.dp(this, value);
    }
}
