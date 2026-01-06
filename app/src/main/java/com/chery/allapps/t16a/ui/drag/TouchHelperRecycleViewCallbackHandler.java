
// TouchHelperCallbackHandler.java
package com.chery.allapps.t16a.ui.drag;

import android.content.Context;
import android.graphics.Canvas;
import android.view.View;

import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.ui.AppsContainerView;
import com.chery.allapps.t16a.ui.AppsRecycleViewFragment;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.List;

public class TouchHelperRecycleViewCallbackHandler {
    private static final String TAG = "ljd down drag TouchHelperCallbackHandler";
    private static boolean hasMoved = false; // 标记是否已经开始移动
    private static AppInfo currentDraggedApp = null; // 记录当前拖拽的应用

    public static void handleSelectedChanged(Context context, RecyclerView.ViewHolder viewHolder,
                                             int actionState, int pageIndex,
                                             CrossPageRecycleViewDragManager crossPageDragManager,
                                             AppsRecyclerAdapter appsRecyclerAdapter, DragController dragController,
                                             AppsContainerView appsRecycleViewFragment) {
        LogUtils.d(TAG, "=== onSelectedChanged START ===");
        LogUtils.d(TAG, "ActionState: " + actionState + ", Page: " + pageIndex);
        LogUtils.d(TAG, "CrossPageDragManager: " + (crossPageDragManager != null ? "initialized" : "NULL"));

        if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
            appsRecycleViewFragment.hideLongPressOverlay();
            hasMoved = false; // 重置移动标记

            if (viewHolder != null) {
                viewHolder.itemView.setAlpha(0.7f);
                int position = viewHolder.getAdapterPosition();
                LogUtils.d(TAG, "handleSelectedChanged viewHolder layout position: " + viewHolder.getAdapterPosition());
                LogUtils.d(TAG, "handleSelectedChanged viewHolder adapter position: " + viewHolder.getAdapterPosition());

                // 记录当前拖拽的应用，但不立即显示加号，等实际移动时再显示
                if (position != RecyclerView.NO_POSITION) {
                    AppInfo app = appsRecyclerAdapter.getAppAt(position);
                    if (app != null) {
                        currentDraggedApp = app;
                        LogUtils.d(TAG, "handleSelectedChanged Drag started for app: " + app.title + ", waiting for movement to show badges");

                        // 只有当 crossPageDragManager 不为 null 时才启动跨页面拖拽
                        if (crossPageDragManager != null) {
                            crossPageDragManager.startCrossPageDrag(pageIndex, position, app);
                        }
                    } else {
                        LogUtils.d(TAG, "handleSelectedChanged App is null at position: " + position);
                    }
                }
            }
        } else if (actionState == ItemTouchHelper.ACTION_STATE_IDLE) {
            LogUtils.d(TAG, "handleSelectedChanged Drag ended");

            if (viewHolder != null) {
                viewHolder.itemView.setAlpha(1.0f);
            }

            // 通知AppsContainerView拖拽结束
            appsRecycleViewFragment.onDragEnd();

            if (appsRecyclerAdapter != null) {
//                appsRecycleViewFragment.syncPageData(pageIndex, (List<AppInfo>) appsRecycleAdapter.dataList);

                if (dragController != null) {
                    dragController.saveAppOrder(appsRecycleViewFragment.allApps);
                    LogUtils.d(TAG, "handleSelectedChanged Data saved after drag end");
                }

                LogUtils.d(TAG, "handleSelectedChanged Page " + pageIndex + " final state: " + appsRecyclerAdapter.dataList.size() + " apps");
                for (int i = 0; i < appsRecyclerAdapter.dataList.size(); i++) {
                    LogUtils.d(TAG, "handleSelectedChanged  - Position " + i + ": " + ((AppInfo) (appsRecyclerAdapter.dataList.get(i))).title);
                }
            }

//            appsRecyclerAdapter.resetAllDragStates();
//
//            // 隐藏加号（这会调用 notifyDataSetChanged 来刷新所有 ViewHolders）
//            appsRecycleViewFragment.hideAddBadges();
            appsRecyclerAdapter.onPhysicalDragEnded();
            if (crossPageDragManager != null && crossPageDragManager.isCrossPageDragging()) {
                LogUtils.d(TAG, "handleSelectedChanged Ending cross page drag");
                crossPageDragManager.endCrossPageDrag();
            } else {
                LogUtils.d(TAG, "handleSelectedChanged Not in cross page drag state");
            }

            hasMoved = false; // 重置移动标记
            currentDraggedApp = null; // 重置拖拽应用
        }

//        appsRecycleViewFragment.validateDataConsistency();
        LogUtils.d(TAG, "===handleSelectedChanged onSelectedChanged END ===");
    }

    public static void handleClearView(RecyclerView.ViewHolder viewHolder, int pageIndex, AppsRecyclerAdapter appsRecyclerAdapter) {
        LogUtils.d(TAG, "=== clearView START ===");
        LogUtils.d(TAG, "handleClearView Page: " + pageIndex + ", Position: " + viewHolder.getAdapterPosition());

        viewHolder.itemView.setAlpha(1.0f);

        if (appsRecyclerAdapter != null) {
            LogUtils.d(TAG, "handleClearView Current apps in adapter: " + appsRecyclerAdapter.getItemCount());
            for (int i = 0; i < appsRecyclerAdapter.getItemCount(); i++) {
                AppInfo app = appsRecyclerAdapter.getAppAt(i);
                LogUtils.d(TAG, "handleClearView Position " + i + ": " + (app != null ? app.title : "null"));
            }
        }

        LogUtils.d(TAG, "=== handleClearView clearView END ===");
    }

    public static void handleChildDraw(Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
                                       float dX, float dY, boolean isCurrentlyActive,
                                       CrossPageRecycleViewDragManager crossPageDragManager) {
        LogUtils.d(TAG, "handleChildDraw onChildDraw - dX: " + dX + ", dY: " + dY + ", isCurrentlyActive: " + isCurrentlyActive);

        // 检测到实际移动时，显示加号
        if (isCurrentlyActive && !hasMoved) {
            float moveDistance = (float) Math.sqrt(dX * dX + dY * dY);
            if (moveDistance > 10) { // 移动超过10像素才显示加号
                LogUtils.d(TAG, "handleChildDraw Movement detected, showing badges for app: " + (currentDraggedApp != null ? currentDraggedApp.title : "null"));
                hasMoved = true;

                // 需要从 viewHolder 获取 AppsContainerView 来调用 onDragStart
                if (viewHolder instanceof AppsRecyclerAdapter.AppViewHolder) {
                    AppsRecyclerAdapter.AppViewHolder appHolder = (AppsRecyclerAdapter.AppViewHolder) viewHolder;
                    AppsContainerView containerView = appHolder.appsRecycleViewFragment;
                    LogUtils.d(TAG, "handleChildDraw containerView = " + (containerView != null ? "not null" : "NULL"));
                    if (containerView != null && currentDraggedApp != null) {
                        containerView.onDragStart(currentDraggedApp);
                        LogUtils.d(TAG, "handleChildDraw onDragStart called");
                    }
                }
            }
        }

        if (isCurrentlyActive && crossPageDragManager != null && crossPageDragManager.isCrossPageDragging()) {
            LogUtils.d(TAG, "handleChildDraw Updating cross page drag position");

            View itemView = viewHolder.itemView;

            float currentLeft = itemView.getLeft() + dX;
            float currentTop = itemView.getTop() + dY;
            float localX = currentLeft + itemView.getWidth() / 2;
            float localY = currentTop + itemView.getHeight() / 2;
            LogUtils.d(TAG, "handleChildDraw Screen position - X: " + localX + ", Y: " + localY);

            crossPageDragManager.updateDragPosition(localX, localY);
        }
    }
}
