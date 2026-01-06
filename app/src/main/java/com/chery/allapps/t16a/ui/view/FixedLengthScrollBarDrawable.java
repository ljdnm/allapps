package com.chery.allapps.t16a.ui.view; // 确保包名正确

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 一个可以绘制固定长度滚动条滑块的Drawable。
 * 它不依赖于level属性，直接在给定的边界内绘制一个固定高度的矩形。
 */
public class FixedLengthScrollBarDrawable extends Drawable {

    private final Paint mPaint;
    private final float mThumbWidth;
    private final float mThumbFixedHeigh;
    private final RectF mThumbRect;

    /**
     * @param color      滑块的颜色
     * @param widthDp    滑块的宽度 (dp)
     * @param fixedHeightDp 滑块的固定高度 (dp)
     */
    public FixedLengthScrollBarDrawable(int color, float widthDp, float fixedHeightDp) {
        mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPaint.setColor(color);

        mThumbWidth = widthDp;
        mThumbFixedHeigh = fixedHeightDp;
        mThumbRect = new RectF();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        // 获取系统为我们分配的整个滚动条轨道的边界
        final Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }

        // 计算滑块应该在的位置
        // bounds.top 是滑块在轨道中的Y轴位置，由RecyclerView自动计算
        // bounds.right 是轨道的右边界
        float left = bounds.right - mThumbWidth;
        float top = bounds.top;
        float right = bounds.right;
        float bottom = top + mThumbFixedHeigh; // 关键：底部 = 顶部 + 我们的固定高度

        mThumbRect.set(left, top, right, bottom);

        // 绘制一个带圆角的矩形
        canvas.drawRoundRect(mThumbRect, mThumbWidth / 2, mThumbWidth / 2, mPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        mPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        mPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
