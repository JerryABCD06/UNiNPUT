package dev.oparlth.uninput;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import dev.oparlth.uninput.ui.Theme;

/** The bundled third-party notices shown from the credits screen. */
public final class Licenses {
    private static final String[] ASSETS = {
            "licenses/Apache-2.0.txt",
            "licenses/AOSP-KeypressStandard-NOTICE.txt",
            "licenses/AbstractGeometricTypeface-NOTICE.txt",
            "licenses/CascadiaMono-OFL.txt"
    };

    private Licenses() {
    }

    public static void show(Activity activity) {
        Theme.Palette palette = Theme.palette(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        StringBuilder text = new StringBuilder();
        for (String asset : ASSETS) {
            if (text.length() > 0) {
                text.append("\n\n----------------\n\n");
            }
            text.append(asset).append("\n\n").append(readAsset(activity, asset));
        }

        TextView body = new TextView(activity);
        body.setText(text);
        body.setTypeface(Typeface.MONOSPACE);
        body.setTextSize(TypedValue.COMPLEX_UNIT_PX, density * 10f);
        body.setTextColor(palette.ink);
        body.setTextIsSelectable(true);
        body.setPadding(Math.round(density * 18f), Math.round(density * 14f),
                Math.round(density * 18f), Math.round(density * 14f));

        ScrollView scroller = new ScrollView(activity);
        scroller.addView(body);
        int dialogTheme = palette.dark
                ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert;
        new AlertDialog.Builder(activity, dialogTheme)
                .setTitle(R.string.licenses_title)
                .setView(scroller)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private static String readAsset(Activity activity, String name) {
        try (InputStream in = activity.getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
            return out.toString("UTF-8");
        } catch (Throwable error) {
            return "Could not read " + name;
        }
    }
}
