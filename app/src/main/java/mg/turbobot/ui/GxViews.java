package mg.turbobot.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;

public final class GxViews {
    private GxViews() {
    }

    public static int withAlpha(int color, int a) {
        return (16777215 & color) | (Math.max(0, Math.min(255, a)) << 24);
    }

    public static final class CutDrawable extends Drawable {
        private final float cut;
        private final int fillA;
        private final int fillColor;
        private final int fillEnd;
        private final int strokeA;
        private final float strokeW;
        private final Paint fillP = new Paint(1);
        private final Paint strokeP = new Paint(1);
        private final Path path = new Path();
        private int alpha = 255;

        public CutDrawable(int fill, int fillEnd, int stroke, float strokeW, float cut) {
            this.fillColor = fill;
            this.fillEnd = fillEnd;
            this.fillA = Color.alpha(fill);
            this.strokeA = Color.alpha(stroke);
            this.strokeW = strokeW;
            this.cut = cut;
            this.fillP.setStyle(Paint.Style.FILL);
            this.fillP.setColor(fill);
            this.strokeP.setStyle(Paint.Style.STROKE);
            this.strokeP.setStrokeWidth(strokeW);
            this.strokeP.setStrokeJoin(Paint.Join.ROUND);
            this.strokeP.setColor(stroke);
        }

        private void applyAlpha() {
            this.fillP.setAlpha((this.fillA * this.alpha) / 255);
            this.strokeP.setAlpha((this.strokeA * this.alpha) / 255);
        }

        @Override
        protected void onBoundsChange(Rect b) {
            float h = this.strokeW / 2.0f;
            float l = b.left + h;
            float t = b.top + h;
            float r = b.right - h;
            float bt = b.bottom - h;
            float k = Math.max(0.0f, Math.min(this.cut * 1.15f, Math.min(r - l, bt - t) / 2.0f));
            this.path.reset();
            this.path.addRoundRect(new RectF(l, t, r, bt), k, k, Path.Direction.CW);
            if (this.fillEnd != this.fillColor) {
                this.fillP.setShader(new LinearGradient(b.left, 0.0f, b.right, 0.0f, this.fillColor, this.fillEnd, Shader.TileMode.CLAMP));
            } else {
                this.fillP.setShader(null);
            }
            applyAlpha();
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(this.path, this.fillP);
            if (this.strokeW > 0.0f) {
                canvas.drawPath(this.path, this.strokeP);
            }
        }

        @Override
        public void setAlpha(int a) {
            this.alpha = a;
            applyAlpha();
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter cf) {
            this.fillP.setColorFilter(cf);
            this.strokeP.setColorFilter(cf);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    public static float lum(int c) {
        return (((((c >> 16) & 255) * 0.299f) + (((c >> 8) & 255) * 0.587f)) + ((c & 255) * 0.114f)) / 255.0f;
    }

    public static int shadeC(int color, float f) {
        int r;
        int g;
        int b;
        int r2 = (color >> 16) & 255;
        int g2 = (color >> 8) & 255;
        int b2 = color & 255;
        if (f >= 0.0f) {
            r = r2 + ((int) ((255 - r2) * f));
            g = g2 + ((int) ((255 - g2) * f));
            b = b2 + ((int) ((255 - b2) * f));
        } else {
            r = (int) (r2 * (f + 1.0f));
            g = (int) (g2 * (f + 1.0f));
            b = (int) (b2 * (1.0f + f));
        }
        return Math.max(0, Math.min(255, b)) | (Math.max(0, Math.min(255, r)) << 16) | (-16777216) | (Math.max(0, Math.min(255, g)) << 8);
    }

    public static final class ClayCutDrawable extends Drawable {
        private final int base;
        private final float cut;
        private final float depth;
        private final Paint shadowP = new Paint(1);
        private final Paint bodyP = new Paint(1);
        private final Paint glossP = new Paint(1);
        private final Paint edgeP = new Paint(1);
        private final Path shadowPath = new Path();
        private final Path bodyPath = new Path();
        private final Path glossPath = new Path();

        public ClayCutDrawable(int base, float cut, float depth) {
            this.base = base;
            this.cut = cut;
            this.depth = depth;
            boolean pale = GxViews.lum(base) > 0.72f;
            this.shadowP.setStyle(Paint.Style.FILL);
            this.shadowP.setColor(GxViews.shadeC(base, pale ? -0.17f : -0.55f));
            this.bodyP.setStyle(Paint.Style.FILL);
            this.glossP.setStyle(Paint.Style.FILL);
            this.edgeP.setStyle(Paint.Style.STROKE);
            this.edgeP.setStrokeWidth(Math.max(1.0f, depth / 4.0f));
            this.edgeP.setStrokeJoin(Paint.Join.ROUND);
            this.edgeP.setColor(GxViews.shadeC(base, pale ? -0.09f : 0.42f));
        }

        private void poly(Path p, float l, float t, float r, float b, float big, float small) {
            p.reset();
            p.addRoundRect(new RectF(l, t, r, b), big, big, Path.Direction.CW);
        }

        @Override
        protected void onBoundsChange(Rect b) {
            float h = this.edgeP.getStrokeWidth() / 2.0f;
            float l = b.left + h;
            float t = b.top + h;
            float r = b.right - h;
            float bt = b.bottom - h;
            float bodyB = Math.max(t + 2.0f, bt - this.depth);
            float k = Math.max(0.0f, Math.min(this.cut * 1.15f, Math.min(r - l, bodyB - t) / 2.0f));
            float sm = k * 0.38f;
            poly(this.shadowPath, l, t + this.depth, r, bt, k, sm);
            poly(this.bodyPath, l, t, r, bodyB, k, sm);
            float gh = Math.max(2.0f, (bodyB - t) * 0.42f);
            poly(this.glossPath, l + h + 2.0f, t + h + 2.0f, (r - h) - 2.0f, t + gh, Math.max(0.0f, k - 3.0f), sm);
            this.bodyP.setShader(new LinearGradient(0.0f, t, 0.0f, bodyB, new int[]{GxViews.shadeC(this.base, 0.26f), this.base, GxViews.shadeC(this.base, -0.14f)}, new float[]{0.0f, 0.45f, 1.0f}, Shader.TileMode.CLAMP));
            this.glossP.setShader(new LinearGradient(0.0f, t, 0.0f, t + gh, 1442840575, 16777215, Shader.TileMode.CLAMP));
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(this.shadowPath, this.shadowP);
            canvas.drawPath(this.bodyPath, this.bodyP);
            canvas.drawPath(this.glossPath, this.glossP);
            canvas.drawPath(this.bodyPath, this.edgeP);
        }

        @Override
        public void setAlpha(int a) {
            this.shadowP.setAlpha(a);
            this.bodyP.setAlpha(a);
            this.glossP.setAlpha(a);
            this.edgeP.setAlpha(a);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter cf) {
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    public static final class PowerButton extends View {
        private static final int BODY_COLOR = -15461348;
        private static final int OFF_COLOR = -385458;
        private static final int ON_COLOR = -15079796;
        private int bodyColor = BODY_COLOR;
        private int offColor = OFF_COLOR;
        private int onColor = ON_COLOR;
        private int offIconColor = -723720;
        private int onIconColor = ON_COLOR;
        private boolean on;
        private final RectF oval;
        private final Paint p;
        private final int[] glowColors = new int[2];
        private final float[] glowStops = {0.45f, 1.0f};
        private RadialGradient glow;
        private int glowBase = Integer.MIN_VALUE;
        private int glowAlpha = -1;
        private float glowCx;
        private float glowCy;
        private float glowRadius = -1.0f;

        public PowerButton(Context c) {
            super(c);
            this.p = new Paint(1);
            this.oval = new RectF();
            setClickable(true);
            setFocusable(true);
        }

        public void setOn(boolean v) {
            if (v != this.on) {
                this.on = v;
                invalidate();
            }
        }

        public void setPalette(int body, int off, int active, int offIcon, int activeIcon) {
            this.bodyColor = body;
            this.offColor = off;
            this.onColor = active;
            this.offIconColor = offIcon;
            this.onIconColor = activeIcon;
            this.glowBase = Integer.MIN_VALUE;
            invalidate();
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            boolean pressed = isPressed();
            float scale = pressed ? 0.94f : 1.0f;
            animate().scaleX(scale).scaleY(scale).setDuration(pressed ? 90L : 140L).start();
            invalidate();
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int d = Math.round(getResources().getDisplayMetrics().density * 220.0f);
            int s = Math.min(resolveSize(d, widthSpec), resolveSize(d, heightSpec));
            setMeasuredDimension(s, s);
        }

        @Override
        protected void onDraw(Canvas cv) {
            float w = getWidth();
            float h = getHeight();
            float cx = w / 2.0f;
            float cy = h / 2.0f;
            float dens = getResources().getDisplayMetrics().density;
            float big = Math.min(w, h) / 2.0f;
            float r = 0.6f * big * (isPressed() ? 0.96f : 1.0f);
            boolean z = this.on;
            int col = z ? this.onColor : this.offColor;
            this.p.setStyle(Paint.Style.FILL);
            int alpha = this.on ? 102 : 56;
            if (this.glow == null || this.glowBase != col || this.glowAlpha != alpha
                    || this.glowCx != cx || this.glowCy != cy || this.glowRadius != big) {
                this.glowColors[0] = GxViews.withAlpha(col, alpha);
                this.glowColors[1] = GxViews.withAlpha(col, 0);
                this.glow = new RadialGradient(cx, cy, big, this.glowColors, this.glowStops, Shader.TileMode.CLAMP);
                this.glowBase = col;
                this.glowAlpha = alpha;
                this.glowCx = cx;
                this.glowCy = cy;
                this.glowRadius = big;
            }
            this.p.setShader(this.glow);
            cv.drawCircle(cx, cy, big, this.p);
            this.p.setShader(null);
            if (this.on) {
                long t = SystemClock.uptimeMillis();
                this.p.setStyle(Paint.Style.STROKE);
                this.p.setStrokeWidth(2.0f * dens);
                for (int i2 = 0; i2 < 2; i2++) {
                    float ph = (((((long) i2) * 1000) + t) % 2000) / 2000.0f;
                    this.p.setColor(GxViews.withAlpha(col, Math.round((1.0f - ph) * 112.0f)));
                    cv.drawCircle(cx, cy, ((0.5f * ph) + 1.0f) * r, this.p);
                }
            }
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(this.bodyColor);
            cv.drawCircle(cx, cy, r, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(5.0f * dens);
            this.p.setColor(col);
            cv.drawCircle(cx, cy, r, this.p);
            this.p.setStrokeWidth(1.5f * dens);
            this.p.setColor(GxViews.withAlpha(col, 102));
            cv.drawCircle(cx, cy, 0.84f * r, this.p);
            float ir = r * 0.4f;
            float oy = r * 0.05f;
            this.p.setStrokeWidth(6.0f * dens);
            this.p.setStrokeCap(Paint.Cap.ROUND);
            Paint paint = this.p;
            paint.setColor(this.on ? this.onIconColor : this.offIconColor);
            this.oval.set(cx - ir, (cy - ir) + oy, cx + ir, cy + ir + oy);
            cv.drawArc(this.oval, -60.0f, 300.0f, false, this.p);
            cv.drawLine(cx, (cy - (1.12f * ir)) + oy, cx, (cy - (0.1f * ir)) + oy, this.p);
            this.p.setStrokeCap(Paint.Cap.BUTT);
            if (this.on) {
                postInvalidateOnAnimation();
            }
        }
    }

    public static final class GearButton extends View {
        private int bodyColor = 0xE6101D30;
        private int outlineColor = 0xFFFFC96B;
        private int gearColor = 0xFFF5F8FF;
        private int centerColor = 0xFF36D9F4;
        private final Paint p;
        private final RectF tooth;

        public GearButton(Context c) {
            super(c);
            this.p = new Paint(1);
            this.tooth = new RectF();
            setClickable(true);
            setFocusable(true);
        }

        public void setPalette(int body, int outline, int gear, int center) {
            this.bodyColor = body;
            this.outlineColor = outline;
            this.gearColor = gear;
            this.centerColor = center;
            invalidate();
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override
        protected void onDraw(Canvas cv) {
            float cx = getWidth() / 2.0f;
            float cy = getHeight() / 2.0f;
            float dens = getResources().getDisplayMetrics().density;
            float big = (Math.min(getWidth(), getHeight()) / 2.0f) - (1.5f * dens);
            float rr = (isPressed() ? 0.94f : 1.0f) * big;
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(this.bodyColor);
            cv.drawCircle(cx, cy, rr, this.p);
            this.p.setStyle(Paint.Style.STROKE);
            this.p.setStrokeWidth(dens * 2.0f);
            this.p.setColor(this.outlineColor);
            cv.drawCircle(cx, cy, rr, this.p);
            float body = 0.4f * rr;
            this.p.setStyle(Paint.Style.FILL);
            this.p.setColor(this.gearColor);
            cv.drawCircle(cx, cy, body, this.p);
            float tw = 0.22f * rr;
            for (int i = 0; i < 8; i++) {
                cv.save();
                cv.rotate(i * 45.0f, cx, cy);
                this.tooth.set(cx - (tw / 2.0f), (cy - body) - (0.17f * rr), (tw / 2.0f) + cx, (cy - body) + (0.06f * rr));
                cv.drawRoundRect(this.tooth, dens, dens, this.p);
                cv.restore();
            }
            this.p.setColor(this.centerColor);
            cv.drawCircle(cx, cy, 0.17f * rr, this.p);
        }
    }
}
