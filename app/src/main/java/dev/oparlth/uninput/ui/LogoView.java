package dev.oparlth.uninput.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import dev.oparlth.uninput.R;

/**
 * The framed U+ logo. The new SVG is drawn at the exact drawable bounds inside
 * the existing rounded frame and border; only the logo artwork changes.
 */
public final class LogoView extends View {

    private final Drawable mark;
    private final Path clip = new Path();
    private final RectF rect = new RectF();
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radiusPx;
    private final int borderColor;

    public LogoView(Context context, float radiusDp) {
        super(context);
        mark = context.getDrawable(R.drawable.logo_mark);
        radiusPx = Theme.dp(context, radiusDp);
        Theme.Palette palette = Theme.palette(context);
        borderColor = palette.logoBorder();
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(Math.max(1f, getResources().getDisplayMetrics().density));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mark == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        rect.set(0f, 0f, getWidth(), getHeight());
        clip.reset();
        clip.addRoundRect(rect, radiusPx, radiusPx, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(clip);
        mark.setBounds(0, 0, getWidth(), getHeight());
        mark.draw(canvas);
        canvas.restore();

        border.setColor(borderColor);
        canvas.drawRoundRect(rect, radiusPx, radiusPx, border);
    }
}
