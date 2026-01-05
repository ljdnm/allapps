package com.chery.allapps.t16a.ui.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * 纯垂直从下往上填充的进度条（无扩散、无转圈）
 */
public class PureVerticalProgressBar extends View {
    // 进度值（0-100）
    private int progress = 0;
    // 圆角半径（8dp，可自定义）
    private final int cornerRadius;
    // 背景画笔（黑灰色）
    private final Paint bgPaint;
    // 进度画笔（白灰色）
    private final Paint progressPaint;

    public PureVerticalProgressBar(Context context) {
        super(context);
        cornerRadius = dp2px(8);
        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        initPaint();
    }

    public PureVerticalProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        cornerRadius = dp2px(8);
        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        initPaint();
    }

    /**
     * 初始化画笔颜色
     */
    private void initPaint() {
        // 黑灰色背景（#333333）
        bgPaint.setColor(Color.parseColor("#333333"));
        // 白灰色进度（#E0E0E0）
        progressPaint.setColor(Color.parseColor("#E0E0E0"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // 1. 绘制背景：圆角矩形，占满整个View
        RectF bgRect = new RectF(0, 0, getWidth(), getHeight());
        canvas.drawRoundRect(bgRect, cornerRadius, cornerRadius, bgPaint);

        // 2. 绘制进度：仅从下往上垂直填充，无任何左右扩散
        float progressHeight = (progress / 100f) * getHeight(); // 进度高度（随进度变化）
        RectF progressRect = new RectF(
                0,                  // 左：贴View左边缘，无扩散
                getHeight() - progressHeight, // 上：从底部向上计算
                getWidth(),         // 右：贴View右边缘，无扩散
                getHeight()         // 下：贴View底部
        );
        // 绘制进度圆角矩形（和背景圆角一致）
        canvas.drawRoundRect(progressRect, cornerRadius, cornerRadius, progressPaint);
    }

    /**
     * 外部设置进度的方法（核心）
     * @param progress 0-100的进度值
     */
    public void setProgress(int progress) {
        // 边界值保护
        if (progress < 0) progress = 0;
        if (progress > 100) progress = 100;
        this.progress = progress;
        invalidate(); // 触发重绘，更新进度显示
    }

    /**
     * dp转px（适配不同屏幕）
     */
    private int dp2px(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }
}