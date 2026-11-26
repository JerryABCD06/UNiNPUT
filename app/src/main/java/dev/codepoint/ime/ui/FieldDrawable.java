package dev.codepoint.ime.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/** Soft rounded field used behind the settings screen's test EditText. */
public final class FieldDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float density;
    private final Theme.Palette palette;

    public FieldDrawable(float density, Theme.Palette palette) {
        this.density = density;
        this.palette = palette;
    }

    @Override
    public void draw(Canvas canvas) {
        RectF bounds = new RectF(getBounds());
        if (bounds.isEmpty()) {
            return;
        }
        float radius = palette.fieldRadiusDp() * density;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(palette.material() || palette.flat() ? palette.paperKey : (palette.dark ? 0xFF1E1F19 : 0xFFEDE5D6));
        canvas.drawRoundRect(bounds, radius, radius, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, density));
        paint.setColor(palette.material() || palette.flat() ? palette.keyStroke : (palette.dark ? 0x33F2ECDF : 0x26161511));
        rect.set(bounds.left + 0.5f, bounds.top + 0.5f, bounds.right - 0.5f, bounds.bottom - 0.5f);
        canvas.drawRoundRect(rect, radius, radius, paint);

        // inner top shadow, like the paper fields of the prototype
        paint.setColor(palette.material() || palette.flat() ? 0x00000000 : (palette.dark ? 0x33000000 : 0x0F161511));
        paint.setStrokeWidth(density * 2f);
        canvas.drawLine(bounds.left + radius, bounds.top + density * 1.6f,
                bounds.right - radius, bounds.top + density * 1.6f, paint);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
