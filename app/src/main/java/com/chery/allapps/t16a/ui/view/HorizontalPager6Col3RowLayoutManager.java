package com.chery.allapps.t16a.ui.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.t16a.utils.LogUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HorizontalPager6Col3RowLayoutManager extends RecyclerView.LayoutManager {
    private static final String TAG = "ljd drag test PagerLayoutManager";
    private static final int MAX_COLUMNS = 6; // 每页6列
    private static final int MAX_ROWS = 3;    // 每页3行
    private static final int ITEMS_PER_PAGE = MAX_COLUMNS * MAX_ROWS;
    private static final int BUFFER_PAGE_COUNT = 3;
    private static final int PAGE_MARGIN_EXTRA_DP = 100; // 页边距比页内边距大100dp

    // 新增：页内列间距（默认16dp，可自定义）
    private int innerColumnSpacing;
    // 页面两侧总边距（= 页内列间距 + 100dp）
    private int pageSideMargin;

    private int mLastPage = -1; // 缓存上一次页码

    // 构造方法
    public HorizontalPager6Col3RowLayoutManager(Context context) {
        this(context, null);
    }

    public HorizontalPager6Col3RowLayoutManager(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }
    private boolean disableAutoAlign = false;

    public void setDisableAutoAlign(boolean disable) {
        this.disableAutoAlign = disable;
    }

    public HorizontalPager6Col3RowLayoutManager(Context context, AttributeSet attrs, int defStyleAttr) {
        super();
        this.verticalSpacing = dpToPx(context, 16); // 行间距默认16dp
        this.innerColumnSpacing = dpToPx(context, 16); // 页内列间距默认16dp
        this.pageSideMargin = innerColumnSpacing + dpToPx(context, PAGE_MARGIN_EXTRA_DP); // 页边距=16+100=116dp
    }

    // 新增：支持外部自定义页内列间距（可选）
    public void setInnerColumnSpacingDp(Context context, int dp) {
        this.innerColumnSpacing = dpToPx(context, dp);
        this.pageSideMargin = innerColumnSpacing + dpToPx(context, PAGE_MARGIN_EXTRA_DP); // 同步更新页边距
        requestLayout();
    }

    @Override
    public void onLayoutChildren(@NonNull RecyclerView.Recycler recycler, @NonNull RecyclerView.State state) {
        if (state.getItemCount() == 0) {
            detachAndScrapAttachedViews(recycler);
            laidOutViews.clear();
            mScrollOffsetX = 0;
            notifyPageChange(0, 0);
            return;
        }

        // 1. 计算RecyclerView可用宽高（包含页面两侧边距）
        int recyclerViewWidth = getWidth();
        int recyclerViewHeight = getHeight();
        mPageWidth = recyclerViewWidth; // 页面宽度=RecyclerView宽度（包含两侧边距）

        // 2. 计算Item宽度：可用宽度 = 总宽度 - 2*页面两侧边距 - (列数-1)*页内列间距
        int availableWidth = recyclerViewWidth - 2 * pageSideMargin - (MAX_COLUMNS - 1) * innerColumnSpacing;
        mItemWidth = availableWidth / MAX_COLUMNS; // 6列平均分配宽度
        // 计算Item高度（行间距默认16dp，不影响页边距需求）
        int availableHeight = recyclerViewHeight - getPaddingTop() - getPaddingBottom() - (MAX_ROWS - 1) * verticalSpacing;
        mItemHeight = availableHeight / MAX_ROWS;

        LogUtils.d(TAG, "页面宽=" + mPageWidth + ", 页边距=" + pageSideMargin + "dp(" + dpToPxReverse(mRecyclerView.getContext(), pageSideMargin) + "), " +
                "页内列间距=" + innerColumnSpacing + "dp(" + dpToPxReverse(mRecyclerView.getContext(), innerColumnSpacing) + "), Item宽=" + mItemWidth);

        // 3. 回收所有Item，重新布局
        detachAndScrapAttachedViews(recycler);
        laidOutViews.clear();

        // 4. 计算布局范围（当前页±缓冲页）
        int totalItemCount = state.getItemCount();
        int totalPages = (int) Math.ceil((float) totalItemCount / ITEMS_PER_PAGE);
        int currentPage = getCurrentPage(totalItemCount);
        int startPage = Math.max(0, currentPage - BUFFER_PAGE_COUNT);
        int endPage = Math.min(totalPages - 1, currentPage + BUFFER_PAGE_COUNT);

        // 5. 布局当前页+缓冲页的Item
        for (int page = startPage; page <= endPage; page++) {
            int startItemIndex = page * ITEMS_PER_PAGE;
            int endItemIndex = Math.min(startItemIndex + ITEMS_PER_PAGE - 1, totalItemCount - 1);

            for (int itemIndex = startItemIndex; itemIndex <= endItemIndex; itemIndex++) {
                int indexInPage = itemIndex - startItemIndex;
                int row = indexInPage / MAX_COLUMNS;
                int col = indexInPage % MAX_COLUMNS;

                View itemView = recycler.getViewForPosition(itemIndex);
                if (itemView.getParent() == null) {
                    addView(itemView);
                }
                laidOutViews.add(itemView);

                // 设置Item宽高
                RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) itemView.getLayoutParams();
                lp.width = mItemWidth;
                lp.height = mItemHeight;
                itemView.setLayoutParams(lp);

                // 测量Item
                measureChildWithMargins(itemView, 0, 0);

                // 计算Item位置：左侧 = 页面左侧边距 + 列索引*(Item宽+页内列间距) + 页面偏移
                int pageOffsetX = page * mPageWidth;
                int left = pageSideMargin + col * (mItemWidth + innerColumnSpacing) + pageOffsetX;
                int top = getPaddingTop() + row * (mItemHeight + verticalSpacing);
                int right = left + mItemWidth;
                int bottom = top + mItemHeight;

                // 布局Item（减去滚动偏移）
                layoutDecorated(itemView, left - mScrollOffsetX, top, right - mScrollOffsetX, bottom);
            }
        }

        // 6. 回收超出缓冲范围的Item
        List<View> viewsToRecycle = new ArrayList<>();
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int childPage = getPosition(child) / ITEMS_PER_PAGE;
            if (childPage < startPage || childPage > endPage) {
                viewsToRecycle.add(child);
            }
        }
        for (View view : viewsToRecycle) {
            removeView(view);
            recycler.recycleView(view);
        }

        notifyPageChange(currentPage, totalPages);
    }

    // 新增：dp转px（原有方法保留，确保统一）
    private int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    // 新增：px转dp（用于日志调试，可选）
    private float dpToPxReverse(Context context, int px) {
        float density = context.getResources().getDisplayMetrics().density;
        return px / density;
    }


    private final List<View> laidOutViews = new ArrayList<>();
    private int mScrollOffsetX = 0;
    private int mPageWidth = 0;
    @Nullable
    private RecyclerView mRecyclerView;
    private int mItemWidth = 0;
    private int mItemHeight = 0;
    private int horizontalSpacing;
    private int verticalSpacing;


    // 页码变化回调
    public interface OnPageChangeListener {
        void onPageChanged(int currentPage, int totalPages);
    }

    @Nullable
    private OnPageChangeListener mOnPageChangeListener;

    public void setOnPageChangeListener(@Nullable OnPageChangeListener listener) {
        mOnPageChangeListener = listener;
    }


    @Override
    public RecyclerView.LayoutParams generateDefaultLayoutParams() {
        return new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    @Override
    public void onAttachedToWindow(@NonNull RecyclerView view) {
        super.onAttachedToWindow(view);
        mRecyclerView = view;
        LogUtils.d(TAG, "onAttachedToWindow: 关联RecyclerView成功");
    }

    @Override
    public void onDetachedFromWindow(RecyclerView view, @NonNull RecyclerView.Recycler recycler) {
        super.onDetachedFromWindow(view, recycler);
        mRecyclerView = null;
        mScrollOffsetX = 0;
        mPageWidth = 0;
        laidOutViews.clear();
        LogUtils.d(TAG, "onDetachedFromWindow: 释放资源");
    }

    // 核心滚动逻辑（重点修复：从右往左滑时左侧缓冲页的提前布局）
    @Override
    public int scrollHorizontallyBy(int dx, @NonNull RecyclerView.Recycler recycler, @NonNull RecyclerView.State state) {
        if (laidOutViews.isEmpty() || state.getItemCount() == 0 || mPageWidth == 0) {
            LogUtils.d(TAG, "scrollHorizontallyBy: 无法滚动");
            return 0;
        }

        int totalItemCount = state.getItemCount();
        int totalPages =  getTotalPages();//(int) Math.ceil((float) totalItemCount / ITEMS_PER_PAGE);
        int maxScrollOffset = Math.max(0, (totalPages - 1) * mPageWidth);// (totalPages - 1) * mPageWidth;

        // 计算新偏移量
        int newScrollOffsetX = mScrollOffsetX + dx;
        newScrollOffsetX = Math.max(0, Math.min(newScrollOffsetX, maxScrollOffset));
        int actualScrollDx = newScrollOffsetX - mScrollOffsetX;

        // 实时更新偏移量
        if (actualScrollDx != 0) {
            mScrollOffsetX = newScrollOffsetX;
            offsetChildrenHorizontal(-actualScrollDx);
            LogUtils.d(TAG, "滚动距离=" + actualScrollDx + ", 当前偏移=" + mScrollOffsetX + ", 最大偏移=" + maxScrollOffset);
        }

        // 核心修复：检查缓冲页是否完整（左右两侧都要覆盖）
        int currentPage = getCurrentPage(totalItemCount);
        int requiredStartPage = Math.max(0, currentPage - BUFFER_PAGE_COUNT); // 左侧缓冲起始页
        int requiredEndPage = Math.min(totalPages - 1, currentPage + BUFFER_PAGE_COUNT); // 右侧缓冲结束页

        // 1. 获取当前已布局的所有页面
        Set<Integer> laidOutPages = new HashSet<>();
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            int childPage = getPosition(child) / ITEMS_PER_PAGE;
            laidOutPages.add(childPage);
        }

        // 2. 检查是否缺少必要的缓冲页（左侧或右侧）
        boolean needRelayout = false;
        // 检查左侧缓冲页（从右往左滑时需要的左侧2页）
        for (int page = requiredStartPage; page <= currentPage; page++) {
            if (!laidOutPages.contains(page)) {
                needRelayout = true;
                LogUtils.d(TAG, "缺少左侧缓冲页：" + page + "，需要重新布局");
                break;
            }
        }
        // 检查右侧缓冲页（从左往右滑时需要的右侧2页）
        if (!needRelayout) {
            for (int page = currentPage + 1; page <= requiredEndPage; page++) {
                if (!laidOutPages.contains(page)) {
                    needRelayout = true;
                    LogUtils.d(TAG, "缺少右侧缓冲页：" + page + "，需要重新布局");
                    break;
                }
            }
        }
        // 检查是否有超出缓冲范围的页面（需要回收）
        if (!needRelayout) {
            for (int page : laidOutPages) {
                if (page < requiredStartPage || page > requiredEndPage) {
                    needRelayout = true;
                    LogUtils.d(TAG, "存在超出缓冲范围的页面：" + page + "，需要回收并重新布局");
                    break;
                }
            }
        }

        // 3. 需要时触发布局，补充缓冲页或回收多余页面
        if (needRelayout) {
            requestLayout();
            LogUtils.d(TAG, "滚动时缓冲页不完整，触发布局补充");
        }

        if (dx < 0) { // 左滑
            int halfPage = mPageWidth / 2;
            if (mScrollOffsetX % mPageWidth < halfPage && mScrollOffsetX > 0) {
                // 左滑超过半页，直接跳转到上一页
                mScrollOffsetX = (currentPage - 1) * mPageWidth;
                offsetChildrenHorizontal(-(mScrollOffsetX - (newScrollOffsetX - actualScrollDx)));
                LogUtils.d(TAG, "左滑过半页，强制跳转到上一页：" + (currentPage - 1));
            }
        }
        return actualScrollDx;
    }

    // 滑动停止后对齐整页
    @Override
    public void onScrollStateChanged(int state) {
//        if (disableAutoAlign) return; // 禁用自动对齐
        super.onScrollStateChanged(state);

        if (state == RecyclerView.SCROLL_STATE_IDLE && mPageWidth > 0 && mRecyclerView != null) {
            int totalItemCount = getItemCount();
            int totalPages = (int) Math.ceil((float) totalItemCount / ITEMS_PER_PAGE);
            int currentPage = getCurrentPage(totalItemCount);
            int targetOffsetX = currentPage * mPageWidth;

            if (mScrollOffsetX != targetOffsetX) {
                LogUtils.d(TAG, "mScrollOffsetX = " + mScrollOffsetX);
                mRecyclerView.smoothScrollBy(targetOffsetX - mScrollOffsetX, 0);
                mScrollOffsetX = targetOffsetX;
                LogUtils.d(TAG, "对齐到第" + currentPage + "页");
            }

            // 对齐后强制布局，确保缓冲页完整
            requestLayout();
            notifyPageChange(currentPage, totalPages);
        }
        // 只确保缓冲页完整
//        if (state == RecyclerView.SCROLL_STATE_IDLE) {
//            requestLayout();
//        }
    }

    private int getCurrentPage(int totalItemCount) {
        if (mPageWidth == 0 || totalItemCount == 0) return 0;
       // 新逻辑：Math.round（偏移过半就切换页码）
        int page = (int) Math.round((float) mScrollOffsetX / mPageWidth);
        return Math.min(page, getTotalPages() - 1);
    }
    // 直接跳转到最后一页（跳转后强制布局缓冲页）
    public void scrollToLastPage() {
        if (mPageWidth == 0 || mRecyclerView == null) return;
        int totalItemCount = getItemCount();
        int totalPages = (int) Math.ceil((float) totalItemCount / ITEMS_PER_PAGE);
        if (totalPages == 0) return;
        int lastPage = totalPages - 1;
        scrollToPage(lastPage);
        // 跳转后强制布局，确保左侧2页缓冲完整
        requestLayout();
    }

    // 对外切换页面（跳转后强制布局缓冲页）
    public void scrollToPage(int targetPage) {
        if (mPageWidth == 0 || targetPage < 0 || mRecyclerView == null) return;
        int totalItemCount = getItemCount();
        int totalPages = (int) Math.ceil((float) totalItemCount / ITEMS_PER_PAGE);
        targetPage = Math.min(targetPage, totalPages - 1);
        int targetOffsetX = targetPage * mPageWidth;
        int scrollDistance = targetOffsetX - mScrollOffsetX;

        if (scrollDistance != 0) {

            mRecyclerView.smoothScrollBy(scrollDistance, 0);
            mScrollOffsetX = targetOffsetX;
            LogUtils.d(TAG, "scrollDistance = " + scrollDistance + "mScrollOffsetX="+mScrollOffsetX);
            // 强制布局，确保目标页+前后2页缓冲完整显示
            requestLayout();
            notifyPageChange(targetPage, totalPages);
        }
    }

    // 获取Item总数
    public int getItemCount() {
        if (mRecyclerView != null && mRecyclerView.getAdapter() != null) {
            return mRecyclerView.getAdapter().getItemCount();
        }
        return 0;
    }


    // 支持横向滚动
    @Override
    public boolean canScrollHorizontally() {
        return true;
    }

    // 禁用纵向滚动
    @Override
    public boolean canScrollVertically() {
        return false;
    }

    // 通知页码变化
    private void notifyPageChange(int currentPage, int totalPages) {
        if (mOnPageChangeListener != null&& (currentPage != mLastPage || totalPages != getTotalPages())) {
            mLastPage = currentPage; // 更新缓存页码
            mOnPageChangeListener.onPageChanged(currentPage, totalPages);
            LogUtils.d(TAG, "通知页码变化：当前页=" + currentPage + ", 总页数=" + totalPages);
        }
    }

    @Nullable
    @Override
    public View findViewByPosition(int position) {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (getPosition(child) == position) {
                return child;
            }
        }
        return null;
    }


    // 获取当前页（从0开始）
    public int getCurrentPage() {
        return getCurrentPage(getItemCount());
    }

    // 获取总页数
    public int getTotalPages() {
        int itemCount = getItemCount();
        return itemCount == 0 ? 0 : (int) Math.ceil((float) itemCount / ITEMS_PER_PAGE);
    }

    // 获取页面宽度
    public int getPageWidth() {
        return mPageWidth;
    }

    // 获取当前滚动偏移
    public int getScrollOffsetX() {
        return mScrollOffsetX;
    }

}