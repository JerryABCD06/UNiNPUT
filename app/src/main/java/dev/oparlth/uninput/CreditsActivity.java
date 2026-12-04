package dev.oparlth.uninput;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import dev.oparlth.uninput.ui.KeycapButton;
import dev.oparlth.uninput.ui.KeycapDrawable;
import dev.oparlth.uninput.ui.LogoView;
import dev.oparlth.uninput.ui.PaperBackdropDrawable;
import dev.oparlth.uninput.ui.SafeInsets;
import dev.oparlth.uninput.ui.Theme;

/** A small themed "about" page for the people and licenses behind UNiNPUT. */
public final class CreditsActivity extends Activity {

    private float density;
    private Theme.Palette palette;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Theme.install(this);
        density = getResources().getDisplayMetrics().density;
        palette = Theme.palette(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackground(new PaperBackdropDrawable(density, palette));
        getWindow().setBackgroundDrawable(new ColorDrawable(palette.paper));
        setContentView(root);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        root.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(22f), dp(18f), dp(22f), dp(22f));
        scroll.addView(column, new FrameLayout.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));

        buildHeader(column);
        buildAuthors(column);
        buildLicense(column);
        buildActions(column);

        TextView footer = new TextView(this);
        footer.setText(R.string.settings_footer);
        footer.setTypeface(palette.labelTypeface());
        footer.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(7.5f));
        footer.setLetterSpacing(0.06f);
        footer.setTextColor(withAlpha(palette.muted, 0x8A));
        footer.setGravity(Gravity.CENTER);
        footer.setLineSpacing(dp(3f), 1f);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        footerParams.topMargin = dp(22f);
        column.addView(footer, footerParams);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            SafeInsets safe = SafeInsets.forWindow(this, insets);
            root.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    private void buildHeader(LinearLayout column) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LogoView badge = new LogoView(this, 13f);
        header.addView(badge, new LinearLayout.LayoutParams(dp(46f), dp(46f)));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams copyParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        copyParams.leftMargin = dp(13f);

        TextView title = new TextView(this);
        title.setText(R.string.credits_title);
        title.setTypeface(palette.buttonTypeface());
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(24f));
        title.setTextColor(palette.ink);
        title.setLetterSpacing(0.06f);
        copy.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(R.string.credits_subtitle);
        subtitle.setTypeface(palette.labelTypeface());
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(9f));
        subtitle.setTextColor(palette.muted);
        subtitle.setLetterSpacing(0.16f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(3f);
        copy.addView(subtitle, subtitleParams);

        header.addView(copy, copyParams);
        column.addView(header);

        TextView intro = new TextView(this);
        intro.setText(R.string.credits_intro);
        intro.setTypeface(palette.bodyTypeface());
        intro.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(13f));
        intro.setTextColor(palette.muted);
        intro.setLineSpacing(dp(4f), 1f);
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        introParams.topMargin = dp(18f);
        column.addView(intro, introParams);
    }

    private void buildAuthors(LinearLayout column) {
        LinearLayout card = card(column, 16f);
        card.addView(micro(getString(R.string.credits_authors_title)));

        TextView names = new TextView(this);
        names.setText(getString(R.string.credits_author_1) + "\n"
                + getString(R.string.credits_author_2));
        names.setTypeface(palette.bodyTypeface());
        names.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(17f));
        names.setTextColor(palette.ink);
        names.setLineSpacing(dp(7f), 1f);
        LinearLayout.LayoutParams namesParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        namesParams.topMargin = dp(12f);
        card.addView(names, namesParams);
    }

    private void buildLicense(LinearLayout column) {
        LinearLayout card = card(column, 14f);
        card.addView(micro(getString(R.string.credits_license_title)));

        TextView license = new TextView(this);
        license.setText(R.string.credits_license_value);
        license.setTypeface(palette.buttonTypeface());
        license.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(16f));
        license.setTextColor(palette.ink);
        LinearLayout.LayoutParams licenseParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        licenseParams.topMargin = dp(9f);
        card.addView(license, licenseParams);

        TextView note = new TextView(this);
        note.setText(R.string.credits_license_note);
        note.setTypeface(palette.bodyTypeface());
        note.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(11f));
        note.setTextColor(palette.muted);
        note.setLineSpacing(dp(3f), 1f);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(5f);
        card.addView(note, noteParams);
    }

    private void buildActions(LinearLayout column) {
        KeycapButton oss = new KeycapButton(this, true);
        oss.setText(R.string.credits_oss);
        oss.setGravity(Gravity.CENTER);
        oss.setTypeface(palette.buttonTypeface());
        oss.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(11f));
        oss.setLetterSpacing(0.03f);
        oss.setPadding(dp(12f), dp(15f), dp(12f), dp(17f));
        oss.setMinHeight(dp(54f));
        oss.setOnClickListener(v -> Licenses.show(this));
        LinearLayout.LayoutParams ossParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ossParams.topMargin = dp(18f);
        column.addView(oss, ossParams);

        KeycapButton back = new KeycapButton(this, false);
        back.setText(R.string.credits_back);
        back.setGravity(Gravity.CENTER);
        back.setTypeface(palette.buttonTypeface());
        back.setTextSize(TypedValue.COMPLEX_UNIT_PX, dp(11f));
        back.setLetterSpacing(0.03f);
        back.setPadding(dp(12f), dp(12f), dp(12f), dp(14f));
        back.setMinHeight(dp(46f));
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        backParams.topMargin = dp(9f);
        column.addView(back, backParams);
    }

    private LinearLayout card(LinearLayout column, float topMarginDp) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(KeycapDrawable.card(density, palette));
        card.setPadding(dp(15f), dp(15f), dp(15f), dp(15f));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(topMarginDp);
        column.addView(card, params);
        return card;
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

    private int dp(float value) {
        return Math.round(value * density);
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
