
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

            if (viewHolder != null) {
                viewHolder.itemView.setAlpha(0.7f);
                int position = viewHolder.getAdapterPosition();
                LogUtils.d(TAG, "handleSelectedChanged Drag started in page " + pageIndex + " at position " + position);
                LogUtils.d(TAG, "handleSelectedChanged viewHolder layout position: " + viewHolder.getAdapterPosition());
                LogUtils.d(TAG, "handleSelectedChanged viewHolder adapter position: " + viewHolder.getAdapterPosition());

                if (position != RecyclerView.NO_POSITION && crossPageDragManager != null) {
                    AppInfo app = appsRecyclerAdapter.getAppAt(position);
                    if (app != null) {
                        LogUtils.d(TAG, "handleSelectedChanged Starting cross page drag for app: " + app.title);
                        // 通知AppsContainerView开始拖拽
                        appsRecycleViewFragment.onDragStart(app);
                        crossPageDragManager.startCrossPageDrag(pageIndex, position, app);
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
//                appsRecycleViewFragment.syncPageData(pageIndex, (List<AppInfo>) appsRecyclerAdapter.dataList);

                if (dragController != null) {
                    dragController.saveAppOrder(appsRecycleViewFragment.allApps);
                    LogUtils.d(TAG, "handleSelectedChanged Data saved after drag end");
                }

                LogUtils.d(TAG, "handleSelectedChanged Page " + pageIndex + " final state: " + appsRecyclerAdapter.dataList.size() + " apps");
                for (int i = 0; i < appsRecyclerAdapter.dataList.size(); i++) {
                    LogUtils.d(TAG, "handleSelectedChanged  - Position " + i + ": " + ((AppInfo) (appsRecyclerAdapter.dataList.get(i))).title);
                }
            }

            appsRecyclerAdapter.resetAllDragStates();

            if (crossPageDragManager != null && crossPageDragManager.isCrossPageDragging()) {
                LogUtils.d(TAG, "handleSelectedChanged Ending cross page drag");
                crossPageDragManager.endCrossPageDrag();
            } else {
                LogUtils.d(TAG, "handleSelectedChanged Not in cross page drag state");
            }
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
        LogUtils.d(TAG, "handleClearView onChildDraw - dX: " + dX + ", dY: " + dY + ", isCurrentlyActive: " + isCurrentlyActive);

        if (isCurrentlyActive && crossPageDragManager != null && crossPageDragManager.isCrossPageDragging()) {
            LogUtils.d(TAG, "handleClearView Updating cross page drag position");

            View itemView = viewHolder.itemView;

            float currentLeft = itemView.getLeft() + dX;
            float currentTop = itemView.getTop() + dY;
            float localX = currentLeft + itemView.getWidth() / 2;
            float localY = currentTop + itemView.getHeight() / 2;
            LogUtils.d(TAG, "handleClearView Screen position - X: " + localX + ", Y: " + localY);

            crossPageDragManager.updateDragPosition(localX, localY);
        }
    }
}