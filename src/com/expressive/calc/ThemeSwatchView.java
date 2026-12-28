package com.expressive.calc;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/* loaded from: classes.dex */
public class ThemeSwatchView extends View {
    private ValueAnimator animator;
    private int checkColor;
    private final Paint checkPaint;
    private final Path checkPath;
    private int colorBottomLeft;
    private int colorBottomRight;
    private int colorTop;
    private final float density;
    private final RectF oval;
    private final Paint paint;
    private int ringColor;
    private final Paint ringPaint;
    private float selectAnim;
    private boolean selected;

    public ThemeSwatchView(Context context, int i, int i2, int i3) {
        super(context);
        this.ringColor = -10006364;
        this.checkColor = -1;
        this.selected = false;
        this.selectAnim = 0.0f;
        this.paint = new Paint(1);
        this.ringPaint = new Paint(1);
        this.checkPaint = new Paint(1);
        this.oval = new RectF();
        this.checkPath = new Path();
        this.density = context.getResources().getDisplayMetrics().density;
        this.colorTop = i;
        this.colorBottomLeft = i2;
        this.colorBottomRight = i3;
        this.ringPaint.setStyle(Paint.Style.STROKE);
        this.ringPaint.setStrokeWidth(this.density * 2.6f);
        this.checkPaint.setStyle(Paint.Style.STROKE);
        this.checkPaint.setStrokeCap(Paint.Cap.ROUND);
        this.checkPaint.setStrokeJoin(Paint.Join.ROUND);
        this.checkPaint.setStrokeWidth(this.density * 2.4f);
    }

    public void setRingAndCheck(int i, int i2) {
        this.ringColor = i;
        this.checkColor = i2;
        invalidate();
    }

    public void setSelectedState(boolean z, boolean z2) {
        this.selected = z;
        float f = z ? 1.0f : 0.0f;
        if (this.animator != null) {
            this.animator.cancel();
        }
        if (!z2) {
            this.selectAnim = f;
            invalidate();
            return;
        }
        this.animator = ValueAnimator.ofFloat(this.selectAnim, f);
        this.animator.setDuration(240L);
        this.animator.setInterpolator(new OvershootInterpolator(1.6f));
        this.animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.expressive.calc.ThemeSwatchView.0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                ThemeSwatchView.this.lambda$setSelectedState$0(valueAnimator);
            }
        });
        this.animator.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setSelectedState$0(ValueAnimator valueAnimator) {
        this.selectAnim = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float f = width * 0.5f;
        float f2 = height * 0.5f;
        float min = (Math.min(width, height) * 0.5f) - (this.density * 2.5f);
        float f3 = min - (this.density * (this.selected ? 4.8f : 2.0f));
        if (this.selectAnim > 0.01f) {
            this.ringPaint.setColor(this.ringColor);
            this.ringPaint.setAlpha(Math.round(Math.min(1.0f, this.selectAnim) * 255.0f));
            canvas.drawCircle(f, f2, min, this.ringPaint);
        }
        this.oval.set(f - f3, f2 - f3, f + f3, f2 + f3);
        this.paint.setColor(this.colorTop);
        canvas.drawArc(this.oval, 180.0f, 180.0f, true, this.paint);
        this.paint.setColor(this.colorBottomLeft);
        canvas.drawArc(this.oval, 90.0f, 90.0f, true, this.paint);
        this.paint.setColor(this.colorBottomRight);
        canvas.drawArc(this.oval, 0.0f, 90.0f, true, this.paint);
        if (this.selectAnim > 0.05f) {
            float min2 = f3 * 0.44f * Math.min(1.1f, this.selectAnim);
            this.paint.setColor(this.ringColor);
            canvas.drawCircle(f, f2, min2, this.paint);
            this.checkPaint.setColor(this.checkColor);
            float f4 = min2 * 0.48f;
            this.checkPath.reset();
            float f5 = 0.95f * f4;
            this.checkPath.moveTo(f - f5, (0.05f * f4) + f2);
            this.checkPath.lineTo(f - (0.15f * f4), (0.78f * f4) + f2);
            this.checkPath.lineTo(f + f5, f2 - (f4 * 0.65f));
            canvas.drawPath(this.checkPath, this.checkPaint);
        }
    }
}
