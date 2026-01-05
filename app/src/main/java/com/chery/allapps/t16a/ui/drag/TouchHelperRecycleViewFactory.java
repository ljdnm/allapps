// TouchHelperFactory.java - ItemTouchHelper工厂类
package com.chery.allapps.t16a.ui.drag;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.t16a.ui.AppsRecycleViewFragment;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.ui.view.HorizontalPager6Col3RowLayoutManager;
import com.chery.allapps.t16a.ui.view.VerticalPager6Col3RowLayoutManager;
import com.chery.allapps.t16a.utils.LogUtils;


public class TouchHelperRecycleViewFactory {
    private static final String TAG = "ljd drag test TouchHelperFactory";

    public static ItemTouchHelper createItemTouchHelper(Context context, AppsRecyclerAdapter appsRecyclerAdapter,
                                                        int pageIndex, CrossPageRecycleViewDragManager crossPageDragManager,
                                                        DragController dragController,
                                                        AppsRecycleViewFragment appsRecycleViewFragment) {
        ItemTouchHelper.Callback callback = new ItemTouchHelper.Callback() {
            @Override
            public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN |
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT;
                int swipeFlags = 0;
                int position = viewHolder.getAdapterPosition();
                LogUtils.d(TAG, "getMovementFlags position=  "+position);
                return makeMovementFlags(dragFlags, swipeFlags);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                @NonNull RecyclerView.ViewHolder source,
                                @NonNull RecyclerView.ViewHolder target) {
                VerticalPager6Col3RowLayoutManager layoutManager = (VerticalPager6Col3RowLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) return false;
                LogUtils.d(TAG, "onMove start ");
                appsRecycleViewFragment.hideLongPressOverlay();

                int fromPosition = source.getAdapterPosition();
                int toPosition = target.getAdapterPosition();

                LogUtils.d(TAG, "onMove in page " + pageIndex + " from " + fromPosition + " to " + toPosition);

                if (fromPosition == RecyclerView.NO_POSITION || toPosition == RecyclerView.NO_POSITION) {
                    LogUtils.d(TAG, "Invalid positions in onMove");
                    return false;
                }

                boolean moveResult = appsRecyclerAdapter.moveItem(fromPosition, toPosition);

                if (moveResult) {
                    LogUtils.d(TAG, "Move successful");
                } else {
                    LogUtils.d(TAG, "Move failed");
                }

                return moveResult;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // 不支持滑动删除
            }

            @Override
            public boolean isLongPressDragEnabled() {
                return false;
            }

            @Override
            public boolean isItemViewSwipeEnabled() {
                return false;
            }

            @Override
            public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
                super.onSelectedChanged(viewHolder, actionState);
                LogUtils.d(TAG, "onSelectedChanged ");

                TouchHelperRecycleViewCallbackHandler.handleSelectedChanged(context, viewHolder, actionState, pageIndex,
                                                               crossPageDragManager, appsRecyclerAdapter, dragController,
                                                                appsRecycleViewFragment);
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                int position = viewHolder.getAdapterPosition();
                LogUtils.d(TAG, "clearView  position=   "+position);
                TouchHelperRecycleViewCallbackHandler.handleClearView(viewHolder, pageIndex, appsRecyclerAdapter);
            }

            @Override
            public void onChildDraw(@NonNull android.graphics.Canvas c, @NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY,
                                  int actionState, boolean isCurrentlyActive) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
                int position = viewHolder.getAdapterPosition();
                LogUtils.d(TAG, "onChildDraw position=   "+position);

                TouchHelperRecycleViewCallbackHandler.handleChildDraw(c, recyclerView, viewHolder, dX, dY,
                                                         isCurrentlyActive, crossPageDragManager);
            }
        };

        return new ItemTouchHelper(callback);
    }
}