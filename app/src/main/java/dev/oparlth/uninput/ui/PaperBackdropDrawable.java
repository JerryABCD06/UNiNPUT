package dev.oparlth.uninput.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * The paper desk from the prototype's phone screen:
 *   radial white glow at 82% / 22% over a 145deg cream gradient, plus a
 *   hairline ink border -- the keyboard plate itself.
 */
public final class PaperBackdropDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private final Theme.Palette palette;
    private LinearGradient base;
    private LinearGradient grounding;
    private RadialGradient glow;
    private int builtWidth = -1;
    private int builtHeight = -1;

    public PaperBackdropDrawable(float density, Theme.Palette palette) {
        this.density = density;
        this.palette = palette;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        int w = bounds.width();
        int h = bounds.height();
        if (w <= 0 || h <= 0) {
            return;
        }
        // Guarantee an opaque base even if a shader fails to initialise on a
        // particular GPU: the IME window itself is transparent, so a skipped
        // background would let the app behind the keyboard show through.
        canvas.drawColor(palette.paper);
        if (w != builtWidth || h != builtHeight) {
            if (palette.flat()) {
                base = null;
                glow = null;
                grounding = null;
            } else if (palette.material()) {
                base = new LinearGradient(0, 0, 0, h,
                        new int[]{palette.backdropStart(), palette.backdropEnd()},
                        new float[]{0f, 1f}, Shader.TileMode.CLAMP);
                glow = null;
                grounding = null;
            } else if (palette.dark) {
                base = new LinearGradient(0, 0, w * 0.72f, h,
                        new int[]{palette.backdropStart(), palette.paper, palette.backdropEnd()},
                        new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP);
                glow = new RadialGradient(w * 0.82f, h * 0.18f, Math.max(w, h) * 0.46f,
                        new int[]{palette.backdropGlow(), 0x00000000}, null, Shader.TileMode.CLAMP);
                grounding = new LinearGradient(0f, h - 40f * density, 0f, (float) h,
                        new int[]{0x00000000, palette.backdropGrounding()}, null, Shader.TileMode.CLAMP);
            } else {
                base = new LinearGradient(0, 0, w * 0.72f, h,
                        new int[]{palette.backdropStart(), palette.paper, palette.backdropEnd()},
                        new float[]{0f, 0.52f, 1f}, Shader.TileMode.CLAMP);
                glow = new RadialGradient(w * 0.82f, h * 0.18f, Math.max(w, h) * 0.46f,
                        new int[]{palette.backdropGlow(), 0x00000000}, null, Shader.TileMode.CLAMP);
                grounding = new LinearGradient(0f, h - 40f * density, 0f, (float) h,
                        new int[]{0x00000000, palette.backdropGrounding()}, null, Shader.TileMode.CLAMP);
            }
            builtWidth = w;
            builtHeight = h;
        }

        paint.setStyle(Paint.Style.FILL);
        if (base != null) {
            paint.setShader(base);
        } else {
            paint.setShader(null);
            paint.setColor(palette.paper);
        }
        canvas.drawRect(bounds, paint);

        if (glow != null) {
            paint.setShader(glow);
            canvas.drawRect(bounds, paint);
        }
        if (grounding != null) {
            paint.setShader(grounding);
            canvas.drawRect(bounds, paint);
        }
        paint.setShader(null);

        // screen::after -- inset hairline. Material surfaces are borderless.
        if (!palette.material() && !palette.flat()) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density));
            paint.setColor(palette.backdropHairline());
            canvas.drawRect(bounds.left + 0.5f, bounds.top + 0.5f,
                    bounds.right - 0.5f, bounds.bottom - 0.5f, paint);

            paint.setColor(palette.backdropHairlineTop());
            canvas.drawLine(bounds.left, bounds.top + density * 0.5f,
                    bounds.right, bounds.top + density * 0.5f, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
