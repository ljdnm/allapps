// DragStateHelper.java
package com.chery.allapps.t16a.ui.drag;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.utils.LogUtils;

public class DragStateRecyclerViewHelper {
    private static final String TAG = "DragStateHelper";

    public static void resetAllDragStates(RecyclerView recyclerView, AppsRecyclerAdapter adapter) {
        LogUtils.d(TAG, "Resetting all drag states");

        for (int i = 0; i < recyclerView.getChildCount(); i++) {
            View child = recyclerView.getChildAt(i);
            RecyclerView.ViewHolder viewHolder = recyclerView.getChildViewHolder(child);
            if (viewHolder instanceof AppsRecyclerAdapter.AppViewHolder) {
                ((AppsRecyclerAdapter.AppViewHolder) viewHolder).resetDragState();
            }
        }

        // 不在这里调用 notifyDataSetChanged()，避免在 RecyclerView 布局过程中崩溃
        // adapter 将在合适的时候（如拖拽结束后的 hideAddBadges 中）调用 notifyDataSetChanged()
        LogUtils.d(TAG, "All drag states reset completed");
    }

    public static void resetViewHolderDragState(AppsRecyclerAdapter.AppViewHolder viewHolder,
                                                boolean isDragging, View.OnTouchListener touchListener,
                                                View itemView) {
        isDragging = false;
        if (touchListener != null) {
            itemView.setOnTouchListener(touchListener);
        }
        itemView.setAlpha(1.0f);
        LogUtils.d(TAG, "Drag state reset for position: " + viewHolder.getAdapterPosition());
    }
}