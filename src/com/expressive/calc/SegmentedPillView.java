package com.expressive.calc;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/* loaded from: classes.dex */
public class SegmentedPillView extends View {
    private int activeBgColor;
    private int activeFgColor;
    private ValueAnimator anim;
    private final Paint bgPaint;
    private int containerColor;
    private final float density;
    private boolean haptics;
    private int inactiveFgColor;
    private float indicatorPos;
    private String[] items;
    private OnSelectListener listener;
    private final Paint pillPaint;
    private final RectF rect;
    private int selectedIndex;
    private final Paint textPaint;
    private float textSizeSp;

    public interface OnSelectListener {
        void onSelected(int i);
    }

    public SegmentedPillView(Context context) {
        super(context);
        this.items = new String[0];
        this.selectedIndex = 0;
        this.indicatorPos = 0.0f;
        this.haptics = true;
        this.containerColor = -1712401;
        this.activeBgColor = -1;
        this.activeFgColor = -14935772;
        this.inactiveFgColor = -11975594;
        this.bgPaint = new Paint(1);
        this.pillPaint = new Paint(1);
        this.textPaint = new Paint(1);
        this.rect = new RectF();
        this.textSizeSp = 13.0f;
        this.density = context.getResources().getDisplayMetrics().density;
        this.textPaint.setTextAlign(Paint.Align.CENTER);
        this.textPaint.setTypeface(Typeface.create("sans-serif-medium", 0));
    }

    public SegmentedPillView setItems(String[] strArr) {
        this.items = strArr;
        if (this.selectedIndex >= strArr.length) {
            this.selectedIndex = 0;
        }
        this.indicatorPos = this.selectedIndex;
        invalidate();
        return this;
    }

    public SegmentedPillView setTextSizeSp(float f) {
        this.textSizeSp = f;
        invalidate();
        return this;
    }

    public SegmentedPillView setColors(int i, int i2, int i3, int i4) {
        this.containerColor = i;
        this.activeBgColor = i2;
        this.activeFgColor = i3;
        this.inactiveFgColor = i4;
        invalidate();
        return this;
    }

    public SegmentedPillView setHaptics(boolean z) {
        this.haptics = z;
        return this;
    }

    public SegmentedPillView setOnSelectListener(OnSelectListener onSelectListener) {
        this.listener = onSelectListener;
        return this;
    }

    public int getSelectedIndex() {
        return this.selectedIndex;
    }

    public void setSelectedIndex(int i, boolean z) {
        if (i < 0 || i >= this.items.length) {
            return;
        }
        this.selectedIndex = i;
        if (this.anim != null) {
            this.anim.cancel();
        }
        if (!z) {
            this.indicatorPos = i;
            invalidate();
            return;
        }
        this.anim = ValueAnimator.ofFloat(this.indicatorPos, i);
        this.anim.setDuration(280L);
        this.anim.setInterpolator(new OvershootInterpolator(1.05f));
        this.anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.expressive.calc.SegmentedPillView.0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator) {
                SegmentedPillView.this.lambda$setSelectedIndex$0(valueAnimator);
            }
        });
        this.anim.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setSelectedIndex$0(ValueAnimator valueAnimator) {
        this.indicatorPos = ((Float) valueAnimator.getAnimatedValue()).floatValue();
        invalidate();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.items.length == 0) {
            return false;
        }
        if (motionEvent.getActionMasked() != 1) {
            return true;
        }
        int max = Math.max(0, Math.min(this.items.length - 1, (int) (motionEvent.getX() / (getWidth() / this.items.length))));
        if (max != this.selectedIndex) {
            if (this.haptics) {
                performHapticFeedback(4);
            }
            setSelectedIndex(max, true);
            if (this.listener != null) {
                this.listener.onSelected(max);
            }
        }
        return true;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.items.length == 0) {
            return;
        }
        float width = getWidth();
        float height = getHeight();
        float f = height * 0.5f;
        this.rect.set(0.0f, 0.0f, width, height);
        this.bgPaint.setColor(this.containerColor);
        canvas.drawRoundRect(this.rect, f, f, this.bgPaint);
        float f2 = this.density * 3.5f;
        float f3 = 2.0f * f2;
        float length = (width - f3) / this.items.length;
        float max = (Math.max(0.0f, Math.min(this.items.length - 1, this.indicatorPos)) * length) + f2;
        this.rect.set(max, f2, max + length, height - f2);
        this.pillPaint.setColor(this.activeBgColor);
        float f4 = (height - f3) * 0.5f;
        canvas.drawRoundRect(this.rect, f4, f4, this.pillPaint);
        this.textPaint.setTextSize(this.textSizeSp * this.density);
        Paint.FontMetrics fontMetrics = this.textPaint.getFontMetrics();
        float f5 = f - ((fontMetrics.ascent + fontMetrics.descent) * 0.5f);
        for (int i = 0; i < this.items.length; i++) {
            float f6 = i;
            float f7 = (f6 * length) + f2 + (length * 0.5f);
            this.textPaint.setColor(Math.min(1.0f, Math.abs(this.indicatorPos - f6)) < 0.45f ? this.activeFgColor : this.inactiveFgColor);
            canvas.drawText(this.items[i], f7, f5, this.textPaint);
        }
    }
}
