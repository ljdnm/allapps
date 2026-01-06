package com.chery.allapps.t16a.ui.view;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.R;

/**
 * 简化的 RecyclerView，使用 GridLayoutManager 实现竖向滚动
 * 6列3行网格布局，支持竖向滚动和拖拽
 */
public class PageRecyclerView extends RecyclerView {
    private static final String TAG = "PageRecyclerView";
    private Context mContext = null;

    private AppsRecyclerAdapter myAdapter = null;

    private float startX, startY;
    private final int MOVE_THRESHOLD = 20;
    private boolean isMoveTriggered = false;

    private int spanRow = 3;    // 行数（用于计算，GridLayoutManager按列布局）
    private int spanColumn = 6; // 列数

    public PageRecyclerView(Context context) {
        this(context, null);
    }

    public PageRecyclerView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PageRecyclerView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        defaultInit(context);
    }

    // 默认初始化
    private void defaultInit(Context context) {
        this.mContext = context;
        // 使用 GridLayoutManager，6列布局
        setLayoutManager(new GridLayoutManager(mContext, spanColumn));
        // 显示竖向滚动条
//        setVerticalScrollbarThumbDrawable(new ColorDrawable(getContext().getColor(android.R.color.darker_gray)));
//        setVerticalScrollbarThumbDrawable(getContext().getDrawable(R.drawable.scrollbar_thumb_shape));

        // 1. 将DP单位转换为像素(px)，因为绘制需要用像素单位
        float thumbWidthPx = 4 * getResources().getDisplayMetrics().density;
        float thumbHeightPx = 80 * getResources().getDisplayMetrics().density; // 80dp

        // 2. 创建我们自己的Drawable实例
        FixedLengthScrollBarDrawable thumbDrawable = new FixedLengthScrollBarDrawable(
                android.R.color.darker_gray, // 颜色
                thumbWidthPx,               // 宽度(px)
                thumbHeightPx               // 固定高度(px)
        );

        // 3. 将我们自定义的Drawable设置为滑块
        setVerticalScrollbarThumbDrawable(thumbDrawable);


        setVerticalScrollbarTrackDrawable(new ColorDrawable(getContext().getColor(android.R.color.transparent)));

        setVerticalScrollBarEnabled(true);
        setScrollbarFadingEnabled(true); // 不隐藏滚动条
        setScrollBarFadeDuration(2000);
    }

    /**
     * 设置行数和每页列数
     * 注意：GridLayoutManager 按列布局，所以列数是 spanCount
     *
     * @param spanRow    行数（保留用于计算，GridLayoutManager按列布局）
     * @param spanColumn 列数，决定网格列数
     */
    public void setPageSize(int spanRow, int spanColumn) {
        this.spanRow = spanRow <= 0 ? this.spanRow : spanRow;
        this.spanColumn = spanColumn <= 0 ? this.spanColumn : spanColumn;
        // 重新设置 LayoutManager
        setLayoutManager(new GridLayoutManager(mContext, this.spanColumn));
    }

    @Override
    public void setAdapter(Adapter adapter) {
        super.setAdapter(adapter);
        this.myAdapter = (AppsRecyclerAdapter) adapter;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                if (!isMoveTriggered) {
                    float deltaX = Math.abs(event.getX() - startX);
                    float deltaY = Math.abs(event.getY() - startY);

                    if (deltaX > MOVE_THRESHOLD || deltaY > MOVE_THRESHOLD) {
                        isMoveTriggered = true;
                        if (moveDragListener != null) {
                            moveDragListener.onMoveDragStart();
                        }
                        return super.onTouchEvent(event);
                    }
                }
                break;
            case MotionEvent.ACTION_DOWN:
                startX = event.getX();
                startY = event.getY();
                isMoveTriggered = false;
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (isMoveTriggered && moveDragListener != null) {
                    moveDragListener.onMoveDragEnd();
                    removeMoveDragListener();
                }
                isMoveTriggered = false;
                return super.onTouchEvent(event);
            default:
                break;
        }

        return super.onTouchEvent(event);
    }

    public void setMoveDragListener(MoveDragListener moveDragListener) {
        this.moveDragListener = moveDragListener;
    }

    private MoveDragListener moveDragListener;

    public void removeMoveDragListener() {
        this.moveDragListener = null;
    }

    public interface MoveDragListener {
        void onMoveDragStart();
        void onMoveDragEnd();
    }
}