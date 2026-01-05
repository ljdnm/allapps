// CrossPageDragManager.java - 修复版本
package com.chery.allapps.t16a.ui.drag;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.ui.view.HorizontalPager6Col3RowLayoutManager;
import com.chery.allapps.t16a.ui.view.PageRecyclerView;
import com.chery.allapps.t16a.ui.view.VerticalPager6Col3RowLayoutManager;
import com.chery.allapps.t16a.utils.LogUtils;

public class CrossPageRecycleViewDragManager {
    private static final String TAG = "drag debug CrossPageDragManager";

    private PageRecyclerView pageRecyclerView;
    private AppsRecyclerAdapter appsRecyclerAdapter;

    // 拖拽状态
    private boolean isCrossPageDragging = false;
    private int dragStartPage = -1;
    private int dragStartPosition = -1;
    private AppInfo draggingApp = null;

    // 边缘检测 - 调整参数
    private static final int EDGE_THRESHOLD = 50; // 增加阈值，避免误触发
    private static final int SCROLL_DELAY = 50;   // 减少延迟，让切换更灵敏
    private long lastScrollTime = 0;

    // ViewPager原始设置保存
    private boolean originalUserInputEnabled;

    public CrossPageRecycleViewDragManager(PageRecyclerView pageRecyclerView, AppsRecyclerAdapter appsRecyclerAdapter) {
        this.pageRecyclerView = pageRecyclerView;
        this.appsRecyclerAdapter = appsRecyclerAdapter;

    }
    
    // 开始跨页拖拽
// CrossPageDragManager.java - 添加详细调试
    public void startCrossPageDrag(int pageIndex, int position, AppInfo app) {
        LogUtils.d(TAG, "=== START CROSS PAGE DRAG ===");
        LogUtils.d(TAG, "Page: " + pageIndex + ", Position: " + position + ", App: " + app.title);
        LogUtils.d(TAG, "ViewPager: " + (pageRecyclerView != null ? "initialized" : "NULL"));
        LogUtils.d(TAG, "Adapter: " + (appsRecyclerAdapter != null ? "initialized" : "NULL"));

        if (pageRecyclerView == null) {
            LogUtils.d(TAG, "pageRecyclerView is null, cannot start cross page drag");
            return;
        }

        if (appsRecyclerAdapter == null) {
            LogUtils.d(TAG, "appsRecyclerAdapter is null, cannot start cross page drag");
            return;
        }

        this.isCrossPageDragging = true;
        this.dragStartPage = pageIndex;
        this.dragStartPosition = position;
        this.draggingApp = app;
        this.lastScrollTime = 0;

        // 禁用ViewPager手势滑动
        disableViewPagerScrolling();

        LogUtils.d(TAG, "Cross page drag started successfully. isCrossPageDragging: " + isCrossPageDragging);
    }
    private int lastScrollOffset = 0;
    private static final int OFFSET_THRESHOLD = 100;
    // 在 updateDragPosition 中添加调试
    public void updateDragPosition(float x, float y) {
        LogUtils.d(TAG, "updateDragPosition - x: " + x + ", y: " + y + ", isCrossPageDragging: " + isCrossPageDragging);

        if (!isCrossPageDragging) {
            LogUtils.d(TAG, "Not in cross page drag state, skipping");
            return;
        }

// 获取屏幕高度比例（以1080p为基准，适配2560高度）
        float screenRatio = (float) pageRecyclerView.getHeight() / 1080f;
//        int EDGE_THRESHOLD = (int) (150 * screenRatio); // 2560高度下≈348px
        int SCROLL_STEP = (int) (150 * screenRatio);    // 2560高度下≈348px

        int recyclerViewHeight = pageRecyclerView.getHeight();
        // 2. 获取LayoutManager页面信息
        VerticalPager6Col3RowLayoutManager layoutManager =
                (VerticalPager6Col3RowLayoutManager) pageRecyclerView.getLayoutManager();
        if (layoutManager == null) return;
        if (y < EDGE_THRESHOLD) {
//            pageRecyclerView.smoothScrollBy(0, -SCROLL_STEP);
            layoutManager.scrollToPage(layoutManager.getCurrentPage() - 1);
        } else if (y > recyclerViewHeight - EDGE_THRESHOLD) {
//            pageRecyclerView.smoothScrollBy(0, SCROLL_STEP);
            layoutManager.scrollToPage(layoutManager.getCurrentPage() + 1);
        }

    }
    
    // 禁用ViewPager滑动
    private void disableViewPagerScrolling() {
        if (pageRecyclerView != null) {
            LogUtils.d(TAG, "ViewPager scrolling disabled");
        }
    }
    
    // 恢复ViewPager滑动
    private void enableViewPagerScrolling() {
        if (pageRecyclerView != null) {
            LogUtils.d(TAG, "ViewPager scrolling enabled");
        }
    }
    
    // 更新拖拽位置

    private void checkEdgeAndScroll(float x, float y) {
        if (pageRecyclerView == null) return;

        int recyclerViewHeight = pageRecyclerView.getHeight();
        int scrollY = pageRecyclerView.getScrollY();
        int maxScrollY = ((VerticalPager6Col3RowLayoutManager) pageRecyclerView.getLayoutManager()).getTotalPages() * recyclerViewHeight - recyclerViewHeight;


        // 上边缘：拖拽到上侧150px内，且可上滚
        if (y < EDGE_THRESHOLD && scrollY > 0) {
            pageRecyclerView.smoothScrollBy(0, -50); // 上滚50px（步长可调）
        }
        // 下边缘：拖拽到下侧150px内，且可下滚
        else if (y > recyclerViewHeight - EDGE_THRESHOLD && scrollY < maxScrollY) {
            pageRecyclerView.smoothScrollBy(0, 50); // 下滚50px
        }
    }
    // 边缘检测和自动滚动 - 简化逻辑
    private void checkEdgeAndScroll11(float x, float y) {
        if (pageRecyclerView == null) {
            LogUtils.d(TAG, "ViewPager is null");
            return;
        }

    }
    
    // 结束跨页拖拽
    public void endCrossPageDrag() {
        if (!isCrossPageDragging) return;
        
        try {


        } catch (Exception e) {
            LogUtils.d(TAG, "Error ending cross page drag: " + e.getMessage());
        } finally {
            // 恢复ViewPager滑动
            enableViewPagerScrolling();
            resetDragState();
        }
    }
    
    // 取消跨页拖拽
    public void cancelCrossPageDrag() {
        LogUtils.d(TAG, "=== CANCEL CROSS PAGE DRAG ===");
        enableViewPagerScrolling();
        resetDragState();
    }
    
    private void resetDragState() {
        isCrossPageDragging = false;
        dragStartPage = -1;
        dragStartPosition = -1;
        draggingApp = null;
        lastScrollTime = 0;
    }
    
    public boolean isCrossPageDragging() {
        return isCrossPageDragging;
    }
    
    public int getDragStartPage() {
        return dragStartPage;
    }
}