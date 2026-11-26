package dev.codepoint.ime;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.webkit.MimeTypeMap;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


import dev.codepoint.ime.ui.FieldDrawable;
import dev.codepoint.ime.ui.KeycapButton;
import dev.codepoint.ime.ui.KeycapDrawable;
import dev.codepoint.ime.ui.LogoView;
import dev.codepoint.ime.ui.PaperBackdropDrawable;
import dev.codepoint.ime.ui.SafeInsets;
import dev.codepoint.ime.ui.Theme;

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
    private volatile boolean statusCheckRunning;
    private EditText testField;
    private final List<TextView> themeChoices = new ArrayList<>();
    private final List<TextView> previewChoices = new ArrayList<>();
    private final List<TextView> heightChoices = new ArrayList<>();
    private final List<TextView> shadowChoices = new ArrayList<>();
    private final List<TextView> animationChoices = new ArrayList<>();
    private final List<TextView> styleChoices = new ArrayList<>();
    private final List<TextView> hapticChoices = new ArrayList<>();
    private final List<TextView> soundChoices = new ArrayList<>();
    private TextView soundFileButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Theme.install(this);
        density = getResources().getDisplayMetrics().density;
        palette = Theme.palette(this);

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
        intro.setText("十六个值，六位上限。Unicode 原样编码，回车落字。\n"
                + "不是候选词，没有联想 —— 一个码点，一个字符。");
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
        enabledText.setText("正在检查键盘状态…");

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
        selectedText.setText("正在检查当前键盘…");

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

        enableButton = button("01  启用键盘", false);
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

        chooseButton = button("02  选择键盘", true);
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
        note.setText("启用后，在系统键盘列表里选中「UNiNPUT」。");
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
        card.addView(micro("KEYBOARD / 键盘"));

        addChoiceRow(card, "THEME STYLE / 主题风格",
                new String[]{"当前 CURRENT", "Material You", "平面 FLAT"},
                new int[]{Prefs.STYLE_CURRENT, Prefs.STYLE_MATERIAL_YOU, Prefs.STYLE_FLAT},
                styleChoices, 5);
        addChoiceRow(card, "THEME / 主题",
                new String[]{"跟随系统", "浅色 LIGHT", "深色 DARK"},
                new int[]{Prefs.THEME_SYSTEM, Prefs.THEME_LIGHT, Prefs.THEME_DARK},
                themeChoices, 3);
        addChoiceRow(card, "PREVIEW / 预览条",
                new String[]{"紧凑 COMPACT", "忠实 FAITHFUL"},
                new int[]{Prefs.PREVIEW_COMPACT, Prefs.PREVIEW_FAITHFUL},
                previewChoices, 0);
        addChoiceRow(card, "KEY HEIGHT / 键区高度",
                new String[]{"紧凑", "标准", "高", "方形"},
                new int[]{Prefs.HEIGHT_COMPACT, Prefs.HEIGHT_NORMAL, Prefs.HEIGHT_TALL,
                        Prefs.HEIGHT_SQUARE},
                heightChoices, 1);
        addChoiceRow(card, "SOFT SHADOW / 柔和阴影",
                new String[]{"开 ON", "关 OFF"},
                new int[]{1, 0}, shadowChoices, 2);
        addChoiceRow(card, "PRESS ANIMATION / 按压动画",
                new String[]{"跟随系统", "开 ON", "关 OFF"},
                new int[]{Prefs.MOTION_SYSTEM, Prefs.MOTION_ON, Prefs.MOTION_OFF},
                animationChoices, 4);
        addChoiceRow(card, "HAPTIC / 按键震动",
                new String[]{"关 OFF", "开 ON"},
                new int[]{0, 1}, hapticChoices, 6);
        addChoiceRow(card, "TAP SOUND / 点按音效",
                new String[]{"关 OFF", "咚咚声", "自定义 CUSTOM"},
                new int[]{Prefs.SOUND_OFF, Prefs.SOUND_DONG, Prefs.SOUND_CUSTOM},
                soundChoices, 7);

        soundFileButton = button("选择音频文件", false);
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

        TextView note = micro("修改后重新打开键盘生效 / REOPEN THE KEYBOARD TO APPLY");
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dpi(10f);
        card.addView(note, noteParams);
        refreshChoices();
    }

    private void addChoiceRow(LinearLayout card, String label, String[] labels,
                              int[] values, List<TextView> out, int type) {
        TextView title = micro(label);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dpi(14f);
        card.addView(title, titleParams);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            TextView choice = new TextView(this);
            choice.setText(labels[i]);
            choice.setGravity(Gravity.CENTER);
            choice.setTypeface(palette.buttonTypeface());
            choice.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(9f));
            choice.setLetterSpacing(0.02f);
            choice.setPadding(dpi(8f), dpi(9f), dpi(8f), dpi(9f));
            choice.setTag(new int[]{type, values[i]});
            choice.setContentDescription(labels[i]);
            choice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int[] tag = (int[]) v.getTag();
                    applyChoice(tag[0], tag[1]);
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

    private void applyChoice(int type, int value) {
        switch (type) {
            case 0:
                Prefs.setPreviewMode(this, value);
                break;
            case 1:
                Prefs.setHeightMode(this, value);
                break;
            case 2:
                Prefs.setSoftShadow(this, value != 0);
                break;
            case 3:
                Prefs.setThemeMode(this, value);
                recreate();
                break;
            case 4:
                Prefs.setPressAnimation(this, value);
                break;
            case 5:
                Prefs.setThemeStyle(this, value);
                recreate();
                break;
            case 6:
                Prefs.setHapticEnabled(this, value != 0);
                break;
            case 7:
                Prefs.setSoundMode(this, value);
                updateSoundFileButton();
                break;
            default:
                break;
        }
    }

    private void refreshChoices() {
        styleChoices(styleChoices, Prefs.themeStyle(this), 5);
        styleChoices(themeChoices, Prefs.themeMode(this), 3);
        styleChoices(previewChoices, Prefs.previewMode(this), 0);
        styleChoices(heightChoices, Prefs.heightMode(this), 1);
        styleChoices(shadowChoices, Prefs.softShadow(this) ? 1 : 0, 2);
        styleChoices(animationChoices, Prefs.pressAnimation(this), 4);
        styleChoices(hapticChoices, Prefs.hapticEnabled(this) ? 1 : 0, 6);
        styleChoices(soundChoices, Prefs.soundMode(this), 7);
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
                Toast.makeText(this, "没有可用的文件管理器",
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

    private void importSound(Uri uri) {
        String displayName = null;
        try (Cursor cursor = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                displayName = cursor.getString(0);
            }
        } catch (Throwable ignored) {
            // The extension fallback below still works for most providers.
        }
        String extension = "";
        if (displayName != null) {
            int dot = displayName.lastIndexOf('.');
            if (dot >= 0 && dot < displayName.length() - 1) {
                extension = displayName.substring(dot).toLowerCase(Locale.US);
            }
        }
        if (!extension.matches("\\.[a-z0-9]{1,5}")) {
            final String mime = getContentResolver().getType(uri);
            final String fromMime = mime == null ? null
                    : MimeTypeMap.getSingleton().getExtensionFromMimeType(mime);
            extension = fromMime == null ? "" : "." + fromMime;
        }
        final File destination = new File(getFilesDir(),
                "tap_sound" + (extension.isEmpty() ? ".audio" : extension));
        final File temporary = new File(getFilesDir(), "tap_sound.tmp");
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(temporary)) {
            if (in == null) {
                throw new IllegalArgumentException("no stream");
            }
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        } catch (Throwable error) {
            temporary.delete();
            Toast.makeText(this, "无法读取该音频文件", Toast.LENGTH_SHORT).show();
            return;
        }

        // Reject files that are not decodable audio before replacing the
        // previously selected sound.
        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
        try {
            retriever.setDataSource(temporary.getAbsolutePath());
            String hasAudio = retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO);
            if (!"yes".equals(hasAudio)) {
                throw new IllegalArgumentException("no audio track");
            }
        } catch (Throwable error) {
            temporary.delete();
            Toast.makeText(this, "这个文件不是可用的音频", Toast.LENGTH_SHORT).show();
            return;
        } finally {
            try {
                retriever.release();
            } catch (Throwable ignored) {
                // nothing else to release
            }
        }

        if (destination.exists() && !destination.delete()) {
            temporary.delete();
            Toast.makeText(this, "无法替换旧音频", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!temporary.renameTo(destination)) {
            temporary.delete();
            Toast.makeText(this, "无法保存音频", Toast.LENGTH_SHORT).show();
            return;
        }
        final String previousPath = Prefs.soundPath(this);
        if (!previousPath.isEmpty()) {
            File previous = new File(previousPath);
            if (!previous.equals(destination) && previous.isFile()) {
                previous.delete();
            }
        }
        Prefs.setSoundPath(this, destination.getAbsolutePath());
        Prefs.setSoundMode(this, Prefs.SOUND_CUSTOM);
        refreshChoices();
        Toast.makeText(this, "音频已保存，重新打开键盘后生效",
                Toast.LENGTH_SHORT).show();
    }

    private void styleChoices(List<TextView> choices, int selected, int type) {
        for (TextView choice : choices) {
            int[] tag = (int[]) choice.getTag();
            boolean on = tag[1] == selected;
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

        TextView label = micro("TEST FIELD / 试打");
        card.addView(label);

        testField = new EditText(this);
        testField.setBackground(new FieldDrawable(density, palette));
        testField.setHint("试试 4F60 → 你，1F600 → 😀");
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
        hint.setText("轻点输入框，呼出码点键盘。");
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
        card.addView(micro("HOW TO / 用法"));

        addGuideRow(card, "01", "输入 1–6 位十六进制码点。预览条右侧显示 Android 实际渲染的字符。");
        addGuideRow(card, "02", "回车落字。空栏时回车 = 换行，或触发应用的搜索 / 发送 / 完成。");
        addGuideRow(card, "03", "退格删一位；空栏时删字符，长按连续删除。");
        addGuideRow(card, "04", "U+0000 — U+10FFFF 之外，以及代理区间 D800–DFFF，会被拒绝。");
        addGuideRow(card, "05", "码点直接写入光标处，不经过候选词，也不改变输入框里的其他文本。");
        addGuideRow(card, "06", "长按预览条：切换到下一个键盘；只剩一个键盘时打开系统选择器。");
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
        body.setText(text);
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
        footer.setText("v2.5.2  ·  UNiNPUT  ·  PORTED FROM THE 16-KEY HTML PROTOTYPE  ·  NO NETWORK / NO THIRD-PARTY LIBS");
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
        licenses.setText("OPEN SOURCE LICENSES / 开源许可");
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

    private void showLicenses() {
        String text;
        try (InputStream in = getAssets().open("licenses/CascadiaMono-OFL.txt")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
            text = out.toString("UTF-8");
        } catch (Throwable error) {
            text = "Unable to load the license text.";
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
                .setTitle("OPEN SOURCE / 开源许可")
                .setView(scroller)
                .setPositiveButton("关闭", null)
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
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            refreshStatus();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
        root.postDelayed(this::refreshStatus, 350L);
    }

    /**
     * Checks enabled/selected state off the main thread: this app also hosts
     * the active IME in the same process, and a blocking binder round-trip to
     * system_server while it is binding us can wedge both sides. Also, the
     * ENABLED_INPUT_METHODS secure setting is unreadable for targetSdk > 33,
     * so the InputMethodManager API is the only portable source.
     */
    private void refreshStatus() {
        if (enabledText == null) {
            return;
        }
        if (statusCheckRunning) {
            return;
        }
        statusCheckRunning = true;
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                boolean enabled = false;
                boolean selected = false;
                try {
                    InputMethodManager manager = (InputMethodManager)
                            getApplicationContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (manager != null) {
                        java.util.List<android.view.inputmethod.InputMethodInfo> list =
                                manager.getEnabledInputMethodList();
                        if (list != null) {
                            for (android.view.inputmethod.InputMethodInfo info : list) {
                                if (getPackageName().equals(info.getPackageName())) {
                                    enabled = true;
                                    break;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // Keep the UI usable even if the system service is unhappy.
                }
                try {
                    ComponentName component = ComponentName.unflattenFromString(
                            String.valueOf(Settings.Secure.getString(getContentResolver(),
                                    Settings.Secure.DEFAULT_INPUT_METHOD)));
                    selected = component != null
                            && getPackageName().equals(component.getPackageName());
                } catch (Throwable ignored) {
                    selected = false;
                }
                final boolean enabledFinal = enabled || selected;
                final boolean selectedFinal = selected;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        statusCheckRunning = false;
                        applyStatus(enabledFinal, selectedFinal);
                    }
                });
            }
        }, "ime-status");
        worker.setDaemon(true);
        worker.start();
    }

    private void applyStatus(boolean enabled, boolean selected) {
        if (enabledText == null) {
            return;
        }
        setDot(enabledDot, enabled);
        enabledText.setText(enabled ? "键盘已启用" : "键盘尚未启用");
        setDot(selectedDot, selected);
        selectedText.setText(selected ? "当前键盘：UNiNPUT" : "当前键盘：不是 UNiNPUT");
        if (enableButton != null) {
            enableButton.setText(enabled ? "01  键盘设置" : "01  启用键盘");
        }
        if (chooseButton != null) {
            chooseButton.setText(selected ? "02  切换键盘" : "02  选择键盘");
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
