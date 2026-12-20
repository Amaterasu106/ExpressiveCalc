package com.expressive.calc;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.OvershootInterpolator;
import android.view.animation.DecelerateInterpolator;

/**
 * Signature Material 3 Expressive Key View:
 * - Bouncy damped-spring shape morphing on press (pill <-> squircle <-> rounded rect)
 * - Soft clipped ink highlight / tonal shift
 * - Crisp text or geometric vector icons (backspace, divide, multiply, etc.)
 * - Optional top-right secondary hint label (e.g. inverse trig function)
 * - Long-press support and haptic feedback
 */
public class ExpressiveKeyView extends View {
    public enum Role { DIGIT, OPERATOR, CLEAR, EQUALS, SCI, UTILITY }

    private String label = "";
    private String hint = null;
    private String iconName = null;
    private Role role = Role.DIGIT;
    private int bgColor = 0xFFFFFFFF;
    private int fgColor = 0xFF111111;
    private int shapeStyle = PrefsStore.SHAPE_EXPRESSIVE;
    private float baseTextSp = 28f;
    private boolean hapticsEnabled = true;
    private boolean isKeyEnabled = true;

    // Animation state: 0f = resting, 1f = pressed
    private float pressProgress = 0f;
    private ValueAnimator animator;
    private Runnable onClick;
    private Runnable onLongClick;
    private boolean longPressTriggered = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable longPressRunnable = () -> {
        if (onLongClick != null && isKeyEnabled) {
            longPressTriggered = true;
            if (hapticsEnabled) performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            onLongClick.run();
        }
    };

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path iconPath = new Path();

    private final float density;

    public ExpressiveKeyView(Context ctx) {
        super(ctx);
        this.density = ctx.getResources().getDisplayMetrics().density;
        setClickable(true);
        setFocusable(true);
        bgPaint.setStyle(Paint.Style.FILL);
        overlayPaint.setStyle(Paint.Style.FILL);
        textPaint.setTextAlign(Paint.Align.CENTER);
        hintPaint.setTextAlign(Paint.Align.RIGHT);
        iconPaint.setStyle(Paint.Style.STROKE);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setStrokeJoin(Paint.Join.ROUND);
    }

    public ExpressiveKeyView setLabel(String text) {
        this.label = text != null ? text : "";
        setContentDescription(this.label);
        invalidate();
        return this;
    }

    public ExpressiveKeyView setIcon(String iconName, String contentDesc) {
        this.iconName = iconName;
        setContentDescription(contentDesc);
        invalidate();
        return this;
    }

    public ExpressiveKeyView setHint(String hint) {
        this.hint = hint;
        invalidate();
        return this;
    }

    public ExpressiveKeyView setRole(Role r) {
        this.role = r;
        updateTypeface();
        invalidate();
        return this;
    }

    public ExpressiveKeyView setTextSizeSp(float sp) {
        this.baseTextSp = sp;
        invalidate();
        return this;
    }

    public ExpressiveKeyView setColors(int bg, int fg) {
        this.bgColor = bg;
        this.fgColor = fg;
        invalidate();
        return this;
    }

    public ExpressiveKeyView setShapeStyle(int style) {
        this.shapeStyle = style;
        invalidate();
        return this;
    }

    public ExpressiveKeyView setHaptics(boolean on) {
        this.hapticsEnabled = on;
        return this;
    }

    public ExpressiveKeyView setKeyEnabled(boolean enabled) {
        this.isKeyEnabled = enabled;
        setAlpha(enabled ? 1f : 0.30f);
        invalidate();
        return this;
    }

    public ExpressiveKeyView setOnKeyClick(Runnable r) {
        this.onClick = r;
        return this;
    }

    public ExpressiveKeyView setOnKeyLongClick(Runnable r) {
        this.onLongClick = r;
        return this;
    }

    public String getLabel() { return label; }
    public Role getRole() { return role; }

    private void updateTypeface() {
        switch (role) {
            case DIGIT:
                textPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
                break;
            case EQUALS:
            case CLEAR:
            case OPERATOR:
                textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                break;
            default:
                textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                break;
        }
        hintPaint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isKeyEnabled) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                longPressTriggered = false;
                if (hapticsEnabled) {
                    performHapticFeedback(role == Role.EQUALS
                            ? HapticFeedbackConstants.VIRTUAL_KEY
                            : HapticFeedbackConstants.KEYBOARD_TAP);
                }
                animatePress(1f, false);
                if (onLongClick != null) {
                    handler.postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                float x = event.getX(), y = event.getY();
                if (x < -12 || x > getWidth() + 12 || y < -12 || y > getHeight() + 12) {
                    handler.removeCallbacks(longPressRunnable);
                    animatePress(0f, true);
                }
                return true;
            case MotionEvent.ACTION_UP:
                handler.removeCallbacks(longPressRunnable);
                animatePress(0f, true);
                if (!longPressTriggered) {
                    float ux = event.getX(), uy = event.getY();
                    if (ux >= -12 && ux <= getWidth() + 12 && uy >= -12 && uy <= getHeight() + 12) {
                        if (onClick != null) onClick.run();
                    }
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                handler.removeCallbacks(longPressRunnable);
                animatePress(0f, true);
                return true;
        }
        return super.onTouchEvent(event);
    }

    private void animatePress(float target, boolean bounce) {
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(pressProgress, target);
        animator.setDuration(bounce ? 260 : 95);
        animator.setInterpolator(bounce ? new OvershootInterpolator(2.1f) : new DecelerateInterpolator(2.0f));
        animator.addUpdateListener(a -> {
            pressProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float p = pressProgress;
        float clampedP = Math.max(0f, Math.min(1f, p));
        float minDim = Math.min(w, h);

        // Compute resting & pressed corner radii based on Material 3 Expressive shape style
        float restR, pressR;
        if (shapeStyle == PrefsStore.SHAPE_PILL) {
            restR = minDim * 0.50f;
            pressR = minDim * 0.34f;
        } else if (shapeStyle == PrefsStore.SHAPE_SQUIRCLE) {
            restR = minDim * 0.28f;
            pressR = minDim * 0.16f;
        } else {
            // EXPRESSIVE: signature Google M3 Expressive morphing!
            if (role == Role.EQUALS) {
                restR = minDim * 0.34f;
                pressR = minDim * 0.50f;
            } else if (role == Role.OPERATOR || role == Role.CLEAR) {
                restR = minDim * 0.50f;
                pressR = minDim * 0.26f;
            } else if (role == Role.SCI || role == Role.UTILITY) {
                restR = minDim * 0.50f;
                pressR = minDim * 0.28f;
            } else {
                // Digits: soft rounded squircle morphing toward rounder pill on tap
                restR = minDim * 0.44f;
                pressR = minDim * 0.24f;
            }
        }
        float radius = restR + (pressR - restR) * p;
        radius = Math.max(4f, Math.min(minDim * 0.50f, radius));

        // Subtle tactile squash-scale on press
        float inset = Math.max(-1.5f * density, 2.2f * density * p);
        rect.set(inset, inset, w - inset, h - inset);

        bgPaint.setColor(bgColor);
        canvas.drawRoundRect(rect, radius, radius, bgPaint);

        // Soft tonal ripple overlay
        if (clampedP > 0.01f) {
            int alpha = Math.round(clampedP * (role == Role.EQUALS ? 38f : 26f));
            overlayPaint.setColor(Color.argb(alpha, Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor)));
            canvas.drawRoundRect(rect, radius, radius, overlayPaint);
        }

        // Secondary hint label (e.g. inverse trig)
        if (hint != null && !hint.isEmpty()) {
            hintPaint.setTextSize(9.5f * density);
            hintPaint.setColor(Color.argb(135, Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor)));
            canvas.drawText(hint, w - 10f * density, 13f * density, hintPaint);
        }

        // Draw crisp vector icon or text
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float textScale = 1f - 0.045f * clampedP;

        if (iconName != null) {
            drawVectorIcon(canvas, iconName, cx, cy, minDim * 0.34f * textScale, fgColor);
        } else if (!label.isEmpty()) {
            float targetPx = baseTextSp * density * textScale;
            // Shrink automatically if label is wide
            float maxTextW = w - 14f * density;
            textPaint.setTextSize(targetPx);
            float measured = textPaint.measureText(label);
            if (measured > maxTextW && measured > 0) {
                textPaint.setTextSize(targetPx * (maxTextW / measured));
            }
            textPaint.setColor(fgColor);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(label, cx, baseline, textPaint);
        }
    }

    private void drawVectorIcon(Canvas c, String name, float cx, float cy, float size, int color) {
        iconPaint.setColor(color);
        float stroke = Math.max(2.0f * density, size * 0.115f);
        iconPaint.setStrokeWidth(stroke);
        float r = size * 0.5f;

        if ("backspace".equals(name)) {
            float bw = r * 1.15f;
            float bh = r * 0.72f;
            iconPath.reset();
            iconPath.moveTo(cx - bw * 1.05f, cy);
            iconPath.lineTo(cx - bw * 0.45f, cy - bh);
            iconPath.lineTo(cx + bw * 0.92f, cy - bh);
            iconPath.lineTo(cx + bw * 0.92f, cy + bh);
            iconPath.lineTo(cx - bw * 0.45f, cy + bh);
            iconPath.close();
            c.drawPath(iconPath, iconPaint);
            float xr = r * 0.28f;
            float ox = cx + bw * 0.22f;
            c.drawLine(ox - xr, cy - xr, ox + xr, cy + xr, iconPaint);
            c.drawLine(ox + xr, cy - xr, ox - xr, cy + xr, iconPaint);
        } else if ("expand".equals(name)) {
            float d = r * 0.42f;
            c.drawLine(cx - d, cy - d * 0.5f, cx, cy - d * 1.4f, iconPaint);
            c.drawLine(cx + d, cy - d * 0.5f, cx, cy - d * 1.4f, iconPaint);
            c.drawLine(cx - d, cy + d * 0.5f, cx, cy + d * 1.4f, iconPaint);
            c.drawLine(cx + d, cy + d * 0.5f, cx, cy + d * 1.4f, iconPaint);
        } else if ("collapse".equals(name)) {
            float d = r * 0.42f;
            c.drawLine(cx - d, cy - d * 1.3f, cx, cy - d * 0.4f, iconPaint);
            c.drawLine(cx + d, cy - d * 1.3f, cx, cy - d * 0.4f, iconPaint);
            c.drawLine(cx - d, cy + d * 1.3f, cx, cy + d * 0.4f, iconPaint);
            c.drawLine(cx + d, cy + d * 1.3f, cx, cy + d * 0.4f, iconPaint);
        } else if ("history".equals(name)) {
            iconPaint.setStrokeWidth(Math.max(1.9f * density, size * 0.12f));
            RectF arc = new RectF(cx - r * 0.85f, cy - r * 0.85f, cx + r * 0.85f, cy + r * 0.85f);
            c.drawArc(arc, -155f, 300f, false, iconPaint);
            // Arrow head
            c.drawLine(cx - r * 0.90f, cy - r * 0.42f, cx - r * 0.72f, cy - r * 0.80f, iconPaint);
            c.drawLine(cx - r * 0.90f, cy - r * 0.42f, cx - r * 0.48f, cy - r * 0.38f, iconPaint);
            // Clock hands
            c.drawLine(cx, cy, cx, cy - r * 0.42f, iconPaint);
            c.drawLine(cx, cy, cx + r * 0.32f, cy + r * 0.18f, iconPaint);
        } else if ("palette".equals(name)) {
            iconPaint.setStrokeWidth(Math.max(1.85f * density, size * 0.115f));
            c.drawCircle(cx, cy, r * 0.85f, iconPaint);
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(color);
            float dr = Math.max(1.8f * density, r * 0.16f);
            c.drawCircle(cx - r * 0.32f, cy - r * 0.28f, dr, dot);
            c.drawCircle(cx + r * 0.26f, cy - r * 0.30f, dr, dot);
            c.drawCircle(cx - r * 0.36f, cy + r * 0.24f, dr, dot);
            c.drawCircle(cx + r * 0.26f, cy + r * 0.26f, dr * 1.15f, dot);
        } else if ("swap".equals(name)) {
            float d = r * 0.58f;
            float ox = r * 0.34f;
            c.drawLine(cx - ox, cy + d, cx - ox, cy - d, iconPaint);
            c.drawLine(cx - ox - r * 0.26f, cy - d + r * 0.26f, cx - ox, cy - d, iconPaint);
            c.drawLine(cx - ox + r * 0.26f, cy - d + r * 0.26f, cx - ox, cy - d, iconPaint);

            c.drawLine(cx + ox, cy - d, cx + ox, cy + d, iconPaint);
            c.drawLine(cx + ox - r * 0.26f, cy + d - r * 0.26f, cx + ox, cy + d, iconPaint);
            c.drawLine(cx + ox + r * 0.26f, cy + d - r * 0.26f, cx + ox, cy + d, iconPaint);
        } else if ("copy".equals(name)) {
            iconPaint.setStrokeWidth(Math.max(1.7f * density, size * 0.11f));
            RectF front = new RectF(cx - r * 0.3f, cy - r * 0.2f, cx + r * 0.65f, cy + r * 0.78f);
            c.drawRoundRect(front, 2.5f * density, 2.5f * density, iconPaint);
            iconPath.reset();
            iconPath.moveTo(cx + r * 0.3f, cy - r * 0.4f);
            iconPath.lineTo(cx + r * 0.3f, cy - r * 0.75f);
            iconPath.lineTo(cx - r * 0.65f, cy - r * 0.75f);
            iconPath.lineTo(cx - r * 0.65f, cy + r * 0.35f);
            iconPath.lineTo(cx - r * 0.45f, cy + r * 0.35f);
            c.drawPath(iconPath, iconPaint);
        } else if ("close".equals(name)) {
            float d = r * 0.55f;
            c.drawLine(cx - d, cy - d, cx + d, cy + d, iconPaint);
            c.drawLine(cx + d, cy - d, cx - d, cy + d, iconPaint);
        } else if ("trash".equals(name)) {
            iconPaint.setStrokeWidth(Math.max(1.75f * density, size * 0.11f));
            float tw = r * 0.68f;
            c.drawLine(cx - tw, cy - r * 0.42f, cx + tw, cy - r * 0.42f, iconPaint);
            c.drawLine(cx - r * 0.28f, cy - r * 0.68f, cx + r * 0.28f, cy - r * 0.68f, iconPaint);
            RectF body = new RectF(cx - tw * 0.78f, cy - r * 0.35f, cx + tw * 0.78f, cy + r * 0.72f);
            c.drawRoundRect(body, 2f * density, 2f * density, iconPaint);
        } else if ("plus".equals(name)) {
            float d = r * 0.62f;
            c.drawLine(cx - d, cy, cx + d, cy, iconPaint);
            c.drawLine(cx, cy - d, cx, cy + d, iconPaint);
        } else if ("minus".equals(name)) {
            float d = r * 0.62f;
            c.drawLine(cx - d, cy, cx + d, cy, iconPaint);
        } else if ("multiply".equals(name)) {
            float d = r * 0.52f;
            c.drawLine(cx - d, cy - d, cx + d, cy + d, iconPaint);
            c.drawLine(cx + d, cy - d, cx - d, cy + d, iconPaint);
        } else if ("divide".equals(name)) {
            float d = r * 0.62f;
            c.drawLine(cx - d, cy, cx + d, cy, iconPaint);
            Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
            dot.setColor(color);
            c.drawCircle(cx, cy - r * 0.48f, stroke * 0.72f, dot);
            c.drawCircle(cx, cy + r * 0.48f, stroke * 0.72f, dot);
        } else if ("equals".equals(name)) {
            float d = r * 0.62f;
            float gap = r * 0.28f;
            c.drawLine(cx - d, cy - gap, cx + d, cy - gap, iconPaint);
            c.drawLine(cx - d, cy + gap, cx + d, cy + gap, iconPaint);
        }
    }
}
