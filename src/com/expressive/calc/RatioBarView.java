package com.expressive.calc;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/* loaded from: classes.dex */
public class RatioBarView extends View {
    private final float density;
    private final Paint paint;
    private int primaryColor;
    private float primaryFraction;
    private final RectF rect;
    private int secondaryColor;

    public RatioBarView(Context context) {
        super(context);
        this.primaryFraction = 0.7f;
        this.primaryColor = -10006364;
        this.secondaryColor = -10010;
        this.paint = new Paint(1);
        this.rect = new RectF();
        this.density = context.getResources().getDisplayMetrics().density;
    }

    public void setData(float f, int i, int i2) {
        this.primaryFraction = Math.max(0.03f, Math.min(0.97f, f));
        this.primaryColor = i;
        this.secondaryColor = i2;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        float f = this.density * 3.5f;
        float f2 = 0.5f * height;
        float f3 = (width - f) * this.primaryFraction;
        this.paint.setColor(this.primaryColor);
        this.rect.set(0.0f, 0.0f, Math.max(f2, f3), height);
        canvas.drawRoundRect(this.rect, f2, f2, this.paint);
        this.paint.setColor(this.secondaryColor);
        this.rect.set(Math.min(width - f2, f3 + f), 0.0f, width, height);
        canvas.drawRoundRect(this.rect, f2, f2, this.paint);
    }
}
