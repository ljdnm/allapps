package com.chery.allapps.t16a.ui.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.t16a.utils.LogUtils;

public class PageRecyclerView extends RecyclerView {
    private static final String TAG = "ljd drag test PageRecyclerView";
    private Context mContext = null;

    private AppsRecyclerAdapter myAdapter = null;

    private int shortestDistance; // 超过此距离的滑动才有效
    private float downX = 0; // 手指按下的X轴坐标


    private float startX, startY;
    private final int MOVE_THRESHOLD = 20;
    private boolean isMoveTriggered = false;


    private float slideDistance = 0; // 滑动的距离
    private float scrollX = 0; // X轴当前的位置

    private int spanRow = 1; // 行数
    private int spanColumn = 3; // 每页列数
    private int totalPage = 0; // 总页数
    private int currentPage = 1; // 当前页

    private int pageMargin = 0; // 页间距

    private PageIndicatorView mIndicatorView = null; // 指示器布局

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
        setLayoutManager(new HorizontalPager6Col3RowLayoutManager(mContext));
        setOverScrollMode(OVER_SCROLL_NEVER);
    }

    /**
     * 设置行数和每页列数
     *
     * @param spanRow    行数，<=0表示使用默认的行数
     * @param spanColumn 每页列数，<=0表示使用默认每页列数
     */
    public void setPageSize(int spanRow, int spanColumn) {
        this.spanRow = spanRow <= 0 ? this.spanRow : spanRow;
        this.spanColumn = spanColumn <= 0 ? this.spanColumn : spanColumn;
//        setLayoutManager(new AutoGridLayoutManager(
//                mContext, this.spanRow, AutoGridLayoutManager.HORIZONTAL, false));
        setLayoutManager(new HorizontalPager6Col3RowLayoutManager(mContext));
    }

    //    /**
//     * 设置页间距
//     *
//     * @param pageMargin 间距(px)
//     */
//    public void setPageMargin(int pageMargin) {
//        this.pageMargin = pageMargin;
//    }
    @Override
    public void setAdapter(Adapter adapter) {
        super.setAdapter(adapter);
        this.myAdapter = (AppsRecyclerAdapter) adapter;
        // 移除原Adapter中与pageMargin相关的逻辑（如下）
        update();
    }


    /**
     * 设置指示器
     *
     * @param indicatorView 指示器布局
     */
    public void setIndicator(PageIndicatorView indicatorView) {
        this.mIndicatorView = indicatorView;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        super.onMeasure(widthSpec, heightSpec);
        shortestDistance = getMeasuredWidth() / 9;//3
    }

    // 更新页码指示器和相关数据
    public void update() {
        // 计算总页数
        int temp = ((int) Math.ceil(myAdapter.dataList.size() / (double) (spanRow * spanColumn)));
        if (temp != totalPage) {
            mIndicatorView.initIndicator(temp);
            // 页码减少且当前页为最后一页
            if (temp < totalPage && currentPage == totalPage) {
                currentPage = temp;
                // 执行滚动
                smoothScrollBy(-getWidth(), 0);
            }
            mIndicatorView.setSelectedPage(currentPage - 1);
            totalPage = temp;
        }
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {

        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                LogUtils.d(TAG, "PageRecyclerView ACTION_MOVE, isMoveTriggered="+isMoveTriggered);
                if (!isMoveTriggered) {
                    float deltaX = Math.abs(event.getX() - startX);
                    float deltaY = Math.abs(event.getY() - startY);

                    if (deltaX > MOVE_THRESHOLD || deltaY > MOVE_THRESHOLD) {
                        LogUtils.d(TAG, "Move detected, starting drag setupMoveDetection");
                        isMoveTriggered = true;
                        if(moveDragListener!=null){
                            moveDragListener.onMoveDragStart();
                        }
                        return super.onTouchEvent(event);
                    }
                }
                break;
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                startX = event.getX();
                startY = event.getY();
                isMoveTriggered = false;
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                LogUtils.d(TAG, "PageRecyclerView ACTION_UP, isMoveTriggered="+isMoveTriggered);
                if(isMoveTriggered&&moveDragListener!=null){
                    moveDragListener.onMoveDragEnd();
                    removeMoveDragListener();
                }
                isMoveTriggered=false;

                HorizontalPager6Col3RowLayoutManager layoutManager = (HorizontalPager6Col3RowLayoutManager) getLayoutManager();
                if (layoutManager != null) {
                    layoutManager.onScrollStateChanged(RecyclerView.SCROLL_STATE_IDLE); // 强制触发对齐
                }


                return  super.onTouchEvent(event);
            default:
                break;
        }

        return super.onTouchEvent(event);
    }

    @Override
    public void onScrolled(int dx, int dy) {
        scrollX += dx;
        super.onScrolled(dx, dy);
    }

    public void setMoveDragListener(MoveDragListener moveDragListener) {
        this.moveDragListener = moveDragListener;
    }
    MoveDragListener moveDragListener;
    public void removeMoveDragListener() {
        this.moveDragListener = null;
    }

    public interface MoveDragListener {
        void onMoveDragStart();
        void onMoveDragEnd();
    }

    // 在defaultInit或setLayoutManager后设置
    private void setupLayoutManagerListener() {
        HorizontalPager6Col3RowLayoutManager layoutManager = (HorizontalPager6Col3RowLayoutManager) getLayoutManager();
        if (layoutManager != null) {
            layoutManager.setOnPageChangeListener(new HorizontalPager6Col3RowLayoutManager.OnPageChangeListener() {
                @Override
                public void onPageChanged(int currentPage, int totalPages) {
                    // 同步指示器（currentPage从0开始，指示器需-1）
                    LogUtils.d(TAG, "页码变化：" + currentPage + "/" + totalPages); // 打印日志排查
                    mIndicatorView.post(()->{
                        if (mIndicatorView != null) {
                            LogUtils.d(TAG, "页码变化：mIndicatorView != null"); // 打印日志排查
                            mIndicatorView.initIndicator(totalPages);
                            mIndicatorView.setSelectedPage(currentPage);
                        }
                    });

                }
            });
        }
    }

    // 重写setLayoutManager，确保监听生效
    @Override
    public void setLayoutManager(@Nullable LayoutManager layout) {
        super.setLayoutManager(layout);
        if (layout instanceof HorizontalPager6Col3RowLayoutManager) {
            setupLayoutManagerListener();
        }
    }
}