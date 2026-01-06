// LongPressHandler.java - 长按操作处理
package com.chery.allapps.t16a.ui.drag;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.R;
import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.ui.AppsContainerView;
import com.chery.allapps.t16a.ui.AppsRecycleViewFragment;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.ui.view.PageRecyclerView;
import com.chery.allapps.t16a.utils.LogUtils;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class LongPressRecyclerViewHandler {
    private static final String TAG = "ljd down LongPressHandler";

    private Context context;
    private ImageView blurOverlay;
    private ImageView clearIcon;
    private TextView uninstallButton;
    private LinearLayout ll_uninstall;
    private TabLayout tabLayout;
    private RecyclerView recyclerView;
    private AppsContainerView appsRecycleViewFragment;

    public LongPressRecyclerViewHandler(Context context, ImageView blurOverlay, ImageView clearIcon,
                                        TextView uninstallButton, LinearLayout ll_uninstall,
                                        TabLayout tabLayout, RecyclerView recyclerView, AppsContainerView appsRecycleViewFragment) {
        this.context = context;
        this.blurOverlay = blurOverlay;
        this.clearIcon = clearIcon;
        this.uninstallButton = uninstallButton;
        this.ll_uninstall = ll_uninstall;
        this.tabLayout = tabLayout;
        this.recyclerView = recyclerView;
        this.appsRecycleViewFragment = appsRecycleViewFragment;
    }

    public void showLongPressOverlay(AppInfo appInfo, View itemView, View rootView) {
        itemView.setVisibility(View.INVISIBLE);
        captureAndBlurScreen(rootView);
//        tabLayout.setVisibility(View.INVISIBLE);
//        recyclerView.setVisibility(View.INVISIBLE);
        itemView.setVisibility(View.VISIBLE);
        showClearIcon(itemView, appInfo);
        ll_uninstall.setVisibility(View.VISIBLE);
        blurOverlay.setVisibility(View.VISIBLE);
    }

    private void captureAndBlurScreen(View parentView) {
        Bitmap bitmap = Bitmap.createBitmap(
                parentView.getWidth(),
                parentView.getHeight(),
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);
        parentView.layout(parentView.getLeft(), parentView.getTop(),
                parentView.getRight(), parentView.getBottom());
        parentView.draw(canvas);

        RenderScript rs = null;
        ScriptIntrinsicBlur blurScript = null;
        Allocation input = null;
        Allocation output = null;
        
        try {
            rs = RenderScript.create(context);
            blurScript = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs));

            input = Allocation.createFromBitmap(rs, bitmap);
            output = Allocation.createFromBitmap(rs, bitmap);

            blurScript.setRadius(25f);
            blurScript.setInput(input);
            blurScript.forEach(output);
            output.copyTo(bitmap);

            blurOverlay.setImageBitmap(bitmap);
        } catch (Exception e) {
            LogUtils.d(TAG, "Error in captureAndBlurScreen: " + e.getMessage()+"   "+e);
        } finally {
            // 按正确顺序销毁资源：先销毁 Allocation，然后 ScriptIntrinsicBlur，最后 RenderScript
            if (input != null) {
                try {
                    input.destroy();
                } catch (Exception e) {
                    LogUtils.d(TAG, "Error destroying input Allocation: " + e.getMessage());
                }
            }
            if (output != null) {
                try {
                    output.destroy();
                } catch (Exception e) {
                    LogUtils.d(TAG, "Error destroying output Allocation: " + e.getMessage());
                }
            }
            if (blurScript != null) {
                try {
                    blurScript.destroy();
                } catch (Exception e) {
                    LogUtils.d(TAG, "Error destroying blurScript: " + e.getMessage());
                }
            }
            if (rs != null) {
                try {
                    rs.destroy();
                } catch (Exception e) {
                    LogUtils.d(TAG, "Error destroying RenderScript: " + e.getMessage());
                }
            }
        }
    }

    private void showClearIcon(View itemView, AppInfo appInfo) {
        if (appInfo.icon != null) {
            clearIcon.setImageDrawable(appInfo.icon);
        } else {
            clearIcon.setImageResource(R.drawable.ic_carlink_tip);
        }
        // 确保 clearIcon 可以接收触摸事件
        itemView.post(() -> {
            int[] itemLocation = new int[2];
            itemView.getLocationInWindow(itemLocation);

            int[] recyclerLocation = new int[2];
            recyclerView.getLocationInWindow(recyclerLocation);

            ll_uninstall.setX(itemLocation[0]+70);
            ll_uninstall.setY(itemLocation[1] - getStatusBarHeight());

            clearIcon.setScaleX(1.0f);
            clearIcon.setScaleY(1.0f);

//            tabLayout.setVisibility(View.INVISIBLE);
//            recyclerView.setVisibility(View.INVISIBLE);
        });
    }

    private int getStatusBarHeight() {
        int statusBarHeight = 0;
        try {
            int resourceId = context.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (resourceId > 0) {
                statusBarHeight = context.getResources().getDimensionPixelSize(resourceId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return statusBarHeight;
    }

    public void hideLongPressOverlay(View longPressedView) {
        LogUtils.d(TAG, "Hiding long press overlay");
        new Handler(Looper.getMainLooper()).post(() -> {



            // 重置 clearIcon 状态
            clearIcon.setOnTouchListener(null);

            blurOverlay.setImageBitmap(null);
            blurOverlay.setVisibility(View.GONE);
//            recyclerView.setVisibility(View.VISIBLE);
//            tabLayout.setVisibility(View.VISIBLE);
            ll_uninstall.setVisibility(View.GONE);

            if (longPressedView != null) {
                longPressedView.setVisibility(View.VISIBLE);
                RecyclerView.ViewHolder viewHolder = recyclerView.getChildViewHolder(longPressedView);
                if (viewHolder instanceof AppsRecyclerAdapter.AppViewHolder) {
                    ((AppsRecyclerAdapter.AppViewHolder) viewHolder).resetDragState();
                }
            }

            // 1. 先清理 clearIcon 的监听器
            clearIcon.setOnLongClickListener(null);
            clearIcon.setOnTouchListener(null);

            // 2. 隐藏覆盖层（关键：先隐藏覆盖层，再显示其他视图）
            blurOverlay.setVisibility(View.GONE);
            ll_uninstall.setVisibility(View.GONE);
            blurOverlay.setImageBitmap(null);

            // 3. 确保 RecyclerView 可以接收触摸事件
            recyclerView.setClickable(true);
            recyclerView.setEnabled(true);

            // 4. 恢复原 itemView 的状态
            if (longPressedView != null) {
                longPressedView.setVisibility(View.VISIBLE);
                longPressedView.setAlpha(1.0f);
            }
            LogUtils.d(TAG, "Long press overlay hidden successfully");
        });
    }

    public static boolean handleItemLongPress(AppsRecyclerAdapter.AppViewHolder appViewHolder, Context context, List<AppInfo> apps, int position,
                                              boolean isDragging, ItemTouchHelper itemTouchHelper,
                                              AppsContainerView appsRecycleViewFragment, View itemView,
                                              View.OnTouchListener currentTouchListener) {
        if (position != RecyclerView.NO_POSITION && !isDragging) {
            AppInfo app = apps.get(position);

            if (isSystemApp(context, app.packageName)) {
                LogUtils.d(TAG, "System app long pressed, starting drag appsRecycleViewFragment.getPageAdapter().new AppViewHolder(itemView)position = "+ position);
                if (itemTouchHelper != null) {
                    itemTouchHelper.startDrag(appViewHolder);
                    appsRecycleViewFragment.getRecyclerView().setMoveDragListener(new PageRecyclerView.MoveDragListener() {
                        @Override
                        public void onMoveDragStart() {
                            LogUtils.d(TAG, "Move detected, starting drag setupMoveDetection   onMoveDragStart");
                        }

                        @Override
                        public void onMoveDragEnd() {
                            appsRecycleViewFragment.onMoveDragEnd();
                        }
                    });
                }
                return true;
            } else {
                LogUtils.d(TAG, "Non-system app long pressed, showing uninstall overlay");
                appsRecycleViewFragment.showLongPressOverlay(app, itemView);
                setupMoveDetection(appViewHolder,context, itemView, itemTouchHelper, appsRecycleViewFragment, currentTouchListener);
                return true;
            }
        }
        return false;
    }

    private static void setupMoveDetection(AppsRecyclerAdapter.AppViewHolder appViewHolder, Context context, View itemView, ItemTouchHelper itemTouchHelper,
                                           AppsContainerView appsRecycleViewFragment, View.OnTouchListener currentTouchListener) {
        appsRecycleViewFragment.getRecyclerView().setMoveDragListener(new PageRecyclerView.MoveDragListener() {
            @Override
            public void onMoveDragStart() {
                LogUtils.d(TAG, "Move detected, starting drag setupMoveDetection   onMoveDragStart");

                appsRecycleViewFragment.hideLongPressOverlay();
                if (itemTouchHelper != null) {
                    itemTouchHelper.startDrag(appViewHolder);
                }
            }

            @Override
            public void onMoveDragEnd() {
                appsRecycleViewFragment.onMoveDragEnd();
            }
        });
    }

    public static boolean isSystemApp(Context context, String packageName) {
        try {
            ApplicationInfo applicationInfo = context.getPackageManager().getPackageInfo(packageName, 0).applicationInfo;
            if (applicationInfo == null) return false;
            boolean isSystemApp = (applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            LogUtils.d(TAG, "App " + packageName + " is system app: " + isSystemApp);
            return isSystemApp;
        } catch (Exception e) {
            LogUtils.d(TAG, "Error checking if app is system app: " + packageName+"   " + e);
            return false;
        }
    }
}