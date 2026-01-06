package com.chery.allapps.t16a.ui.view;

import android.app.ActivityOptions;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.R;
import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;
import com.chery.allapps.t16a.ui.AppsContainerView;
import com.chery.allapps.t16a.ui.AppsRecycleViewFragment;
import com.chery.allapps.t16a.ui.drag.AppRecycleViewUninstallManager;
import com.chery.allapps.t16a.ui.drag.DragController;
import com.chery.allapps.t16a.ui.drag.DragStateRecyclerViewHelper;
import com.chery.allapps.t16a.ui.drag.ItemMoveRecyclerViewHelper;
import com.chery.allapps.t16a.ui.drag.LongPressRecyclerViewHandler;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// 修改PageAdapter的onCreateViewHolder和onBindViewHolder，删除pageMargin相关处理
public class AppsRecyclerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static List<AppInfo> dataList = null;
    private CallBack mCallBack = null;
    private int itemWidth = 0;
    private int itemCount = 0;
    private int spanRow = 1; // 行数
    private int spanColumn = 3; // 每页列数
    private int totalPage = 0; // 总页数
    private int currentPage = 1; // 当前页
    PageRecyclerView pageRecyclerView;

    private AppRecycleViewUninstallManager uninstallManager;
    private DragController dragController;
    AppsContainerView appsRecycleViewFragment;
    private Map<String, AppInfo> installingApps = new ConcurrentHashMap<>();

    // 编辑模式状态
    private boolean isEditMode = false;
    private AppInfo draggedApp = null;

    // 用于延迟 UI 更新的 Handler
    private final Handler uiHandler = new Handler(Looper.getMainLooper());


    public AppsRecyclerAdapter(List<AppInfo> data, CallBack callBack, int row, int col, PageRecyclerView  pageRecyclerView, DragController dragController, AppsContainerView appsRecycleViewFragment) {
            this.dataList = data;
            this.mCallBack = callBack;
            spanColumn=col;
            spanRow=row;
            itemCount = dataList.size();
            this.pageRecyclerView=pageRecyclerView;
           this.dragController = dragController;
           this.uninstallManager = new AppRecycleViewUninstallManager(pageRecyclerView.getContext(), this, dragController);
           this.appsRecycleViewFragment=appsRecycleViewFragment;
           LogUtils.d(TAG, "itemCount= " +itemCount );
           LogUtils.d(TAG, "PageAdapter setApps : apps.SIZE= " +(dataList!=null?dataList.size():0) );
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (itemWidth <= 0) {
                // 直接使用父布局宽度（布局管理器已处理边距，无需额外减pageMargin）
                itemWidth = parent.getWidth() / spanColumn;
            }
            LogUtils.d(TAG, "onCreateViewHolder= datasize="+dataList.size()  );
            appViewHolder = (AppViewHolder) mCallBack.onCreateViewHolder(parent, viewType);
            appViewHolder.itemView.measure(0, 0);
            appViewHolder.itemView.getLayoutParams().width = itemWidth;
            appViewHolder.itemView.getLayoutParams().height = appViewHolder.itemView.getMeasuredHeight();
            return appViewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            // 删除原有的spanColumn == 1和pageMargin相关的padding设置
            // 边距由布局管理器统一控制，Adapter无需额外处理
            if (position < dataList.size()) {
                mCallBack.onBindViewHolder(holder, position);
                AppInfo app = dataList.get(position);
                ((AppViewHolder) holder).bind(app);
                // 编辑模式下，更新加号可见性
                if (isEditMode && holder instanceof AppViewHolder) {
                    AppViewHolder appHolder = (AppViewHolder) holder;
                    updateBadgeVisibility(appHolder, app);
                }
            }
            LogUtils.d(TAG,"onBindViewHolder : apps.SIZE= " +(dataList!=null?dataList.size():0) );

        }

        @Override
        public int getItemCount() {
            LogUtils.d(TAG, "getItemCount itemCount= " +itemCount );
            return dataList.size();
        }
       public void remove(int position) {
            if (position < dataList.size()) {
                // 删除数据
                dataList.remove(position);
                itemCount--;
                // 删除Item
                notifyItemRemoved(position);
                // 更新界面上发生改变的Item
                notifyItemRangeChanged(position, currentPage * spanRow * spanColumn);
                // 更新页码指示器
//                pageRecyclerView.update();
            }
        }

    public void onConfigurationChanged(Configuration newConfig) {
        if(appViewHolder !=null){
            appViewHolder.onConfigurationChanged(newConfig);
        }
        notifyDataSetChanged();
    }

   private static final String TAG = "ljd down drag PageAdapter";

    private int pageIndex;
    private AppViewHolder appViewHolder;
    private static ItemTouchHelper itemTouchHelper;

    // 添加设置 ItemTouchHelper 的方法
    public void setItemTouchHelper(ItemTouchHelper itemTouchHelper) {
        this.itemTouchHelper = itemTouchHelper;
    }
    public void setApps(List<AppInfo> apps) {
        this.dataList = apps != null ? new ArrayList<>(apps) : new ArrayList<>();
        LogUtils.d(TAG, "setApps : apps.SIZE= " +(apps!=null?apps.size():0) );
        notifyDataSetChanged();
    }

    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    public AppInfo getAppAt(int position) {
        if (position >= 0 && position < dataList.size()) {
            return (AppInfo) dataList.get(position);
        }
        return null;
    }

    public boolean moveItem(int fromPosition, int toPosition) {
        return ItemMoveRecyclerViewHelper.moveItem(this, (List<AppInfo>) dataList, pageIndex, fromPosition, toPosition);
    }

    public void resetAllDragStates() {
        DragStateRecyclerViewHelper.resetAllDragStates(pageRecyclerView, this);
    }


    public ItemTouchHelper getItemTouchHelper() {
        return itemTouchHelper;
    }

    public List<AppInfo> getApps() {
        return dataList;
    }


    public static class AppViewHolder extends RecyclerView.ViewHolder {
        private ImageView appIcon;
        private TextView appName;
        private ImageView dragIconOverlay;
        private boolean isDragging = false;
        private View.OnTouchListener currentTouchListener;
        // 添加进度显示控件
        private View progressOverlay;
        private TextView progressText;
        private PureVerticalProgressBar  downloadProgress;
        public AppsContainerView appsRecycleViewFragment;
        private ImageView loadingImage;
        LinearLayout llAppitemRoot;
        private TextView addBadge; // 编辑模式加号
        public AppViewHolder(@NonNull View itemView, AppsContainerView appsRecycleViewFragment) {
            super(itemView);
            llAppitemRoot = itemView.findViewById(R.id.ll_appitem_root);
            appIcon = itemView.findViewById(R.id.app_icon);
            appName = itemView.findViewById(R.id.app_name);
            dragIconOverlay = itemView.findViewById(R.id.drag_icon_overlay);
            // 初始化进度控件
            progressOverlay = itemView.findViewById(R.id.progress_overlay);
            progressText = itemView.findViewById(R.id.progress_text);
            downloadProgress = itemView.findViewById(R.id.download_progress);
            loadingImage = itemView.findViewById(R.id.loadingImage);
            addBadge = itemView.findViewById(R.id.add_badge); // 初始化加号
            this.appsRecycleViewFragment=appsRecycleViewFragment;
            setupLongPressListener();

        }

        private void setupLongPressListener() {
            llAppitemRoot.setOnLongClickListener(v -> {
                return LongPressRecyclerViewHandler.handleItemLongPress(this,
                        itemView.getContext(), (List<AppInfo>) dataList, getAdapterPosition(), isDragging,
                        itemTouchHelper, appsRecycleViewFragment, itemView,
                        currentTouchListener
                );
            });
        }
        private static void launchApp(View view, String packageName) {
            try {
                Intent launchIntent = view.getContext().getPackageManager().getLaunchIntentForPackage(packageName);
                if (launchIntent != null) {
//                    context.startActivity(launchIntent);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        // 使用makeScaleUpAnimation创建从图标放大的动画
                        ActivityOptions options = ActivityOptions.makeScaleUpAnimation(
                                view,  // 源View（应用图标）
                                0,         // 动画开始位置的X偏移（相对于图标）
                                0,         // 动画开始位置的Y偏移
                                view.getWidth(),   // 动画结束的宽度
                                view.getHeight()   // 动画结束的高度
                        );

                        // 启动应用
                        view.getContext().startActivity(launchIntent, options.toBundle());
                    } else {
                        // 低版本直接启动
                        view.getContext().startActivity(launchIntent);
                    }


                } else {
                    LogUtils.d(TAG,"无法启动应用");
                }
            } catch (Exception e) {
                e.printStackTrace();
                LogUtils.d(TAG,"启动应用失败");
            }
        }
        void bind(AppInfo app) {
            resetDragState();
            AppViewBinder.bindAppView(app, appName, appIcon, itemView, itemView.getContext());
            llAppitemRoot.setOnClickListener(v -> {
                LogUtils.d(TAG, "App clicked: " + app.title);
                launchApp(itemView, app.packageName);
            });
            // 绑定安装状态
            bindInstallState(app);
        }
        private void bindInstallState(AppInfo app) {
            LogUtils.d(TAG, "bindInstallState: " + app.title+"  installStatus="+app.installStatus);
            if (app.installStatus == AppInstallStatus.DOWNLOADING ||
                    app.installStatus == AppInstallStatus.INSTALLING) {
                // 显示进度
                if (progressOverlay != null) progressOverlay.setVisibility(View.VISIBLE);
                if (progressText != null) {
                    progressText.setVisibility(View.VISIBLE);
                    progressText.setText(app.getInstallStatusText());
                }
                LogUtils.d(TAG, "bindInstallState: downloadProgress=" + app.downloadProgress);
                downloadProgress.setProgress(app.downloadProgress);
                downloadProgress.setVisibility(View.VISIBLE);
                if (app.downloadProgress >= 90) {
                    //显示安装的转圈
                    showLoading();
                    downloadProgress.setVisibility(View.GONE);
                    progressText.setVisibility(View.GONE);
                } else {
                    hideLoading();
                }
                // 半透明显示
                appIcon.setAlpha(0.7f);
            } else {
                //隐藏加载动画
                hideLoading();
                //安装失败或下载失败，或取消下载，在前面数据处理时就要删除这个appinfo，直接跟新界面。
                //安装成功或正常显示 隐藏进度
                if (progressOverlay != null) progressOverlay.setVisibility(View.GONE);
                if (progressText != null) progressText.setVisibility(View.GONE);
                appIcon.setAlpha(1.0f);
            }
        }

        // 显示加载动画
        private void showLoading() {
            loadingImage.setVisibility(View.VISIBLE);
            // 如果需要使用自定义旋转动画
            startCustomRotation();
        }

        // 隐藏加载动画
        private void hideLoading() {
            loadingImage.setVisibility(View.GONE);
            stopCustomRotation();
        }

        private void startCustomRotation() {
            loadingImage.post(new Runnable() {
                @Override
                public void run() {
                    RotateAnimation rotateAnimation = new RotateAnimation(
                            0, 360,
                            Animation.RELATIVE_TO_SELF, 0.5f,
                            Animation.RELATIVE_TO_SELF, 0.5f
                    );
                    rotateAnimation.setDuration(1000);
                    rotateAnimation.setRepeatCount(Animation.INFINITE);
                    rotateAnimation.setInterpolator(new LinearInterpolator());

                    loadingImage.startAnimation(rotateAnimation);
                }
            });

        }

        private void stopCustomRotation() {
            loadingImage.clearAnimation();
        }
        private void showProgress() {
            LogUtils.d(TAG, "showProgress: " );
//            mProgressOverlay.setVisibility(VISIBLE);
//            mProgressBar.setVisibility(VISIBLE);
//            mProgressText.setVisibility(VISIBLE);
        }
        private void hideProgress() {
            LogUtils.d(TAG, "hideProgress: " );

//            mProgressOverlay.setVisibility(GONE);
//            mProgressBar.setVisibility(GONE);
//            mProgressText.setVisibility(GONE);
//            if (mDownloadProgressBar != null) {
//                mDownloadProgressBar.setVisibility(GONE);
//            }
        }
        public void resetDragState() {
            DragStateRecyclerViewHelper.resetViewHolderDragState(this, isDragging, currentTouchListener, itemView);
        }

        public void onConfigurationChanged(Configuration newConfig) {

        }
    }

    public void updateApps(List<AppInfo> newApps) {
        this.dataList = newApps;
        itemCount = dataList.size() ;
        notifyDataSetChanged();
    }

    public void removeApp(String packageName) {
        uninstallManager.removeAppFromList(packageName, (List<AppInfo>) dataList);
    }

    public void updateAppState(AppInfo appInfo) {
        if (appInfo.installStatus == AppInstallStatus.SUCCESS ||
                appInfo.installStatus == AppInstallStatus.FAILED) {
            // 完成状态，从安装列表中移除
            installingApps.remove(appInfo.packageName);
        } else {
            // 进行中状态，添加到安装列表
            installingApps.put(appInfo.packageName, appInfo);
        }

        // 通知所有页面更新
        notifyDataSetChanged();
    }

    // 显示加号（除了被拖拽的应用和系统应用）
    public void showAddBadges(AppInfo draggedApp) {
        LogUtils.d(TAG, "showAddBadges: draggedApp=" + (draggedApp != null ? draggedApp.packageName : "null"));
        LogUtils.d(TAG, "showAddBadges: total apps=" + getItemCount() + ", visible children=" + pageRecyclerView.getChildCount());
        this.isEditMode = true;
        this.draggedApp = draggedApp;

        // 使用 Handler.post 延迟调用，避免在 RecyclerView 拖拽或布局过程中调用 notifyDataSetChanged
//        uiHandler.post(() -> {
//            LogUtils.d(TAG, "showAddBadges: Calling notifyDataSetChanged to refresh all ViewHolders");
//            notifyDataSetChanged();
//        });
        // 【关键修改】不使用 notifyDataSetChanged，而是直接更新可见的 Item
        // 这样避免了在拖拽过程中 RecyclerView 重新布局导致的显示异常
        updateVisibleItemsBadges();
    }

    // 隐藏所有加号
    public void hideAddBadges() {
        LogUtils.d(TAG, "hideAddBadges");
        this.isEditMode = false;
        this.draggedApp = null;

        // 使用 Handler.post 延迟调用，避免在 RecyclerView 拖拽或布局过程中调用 notifyDataSetChanged
//        uiHandler.post(() -> {
//            LogUtils.d(TAG, "hideAddBadges: Calling notifyDataSetChanged to refresh all ViewHolders");
//            notifyDataSetChanged();
//        });
        updateVisibleItemsBadges();
    }
    // 新增：只更新当前屏幕可见 View 的加号状态
    private void updateVisibleItemsBadges() {
        if (pageRecyclerView == null) return;

        int childCount = pageRecyclerView.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View child = pageRecyclerView.getChildAt(i);
            RecyclerView.ViewHolder holder = pageRecyclerView.getChildViewHolder(child);

            if (holder instanceof AppViewHolder) {
                int position = holder.getAdapterPosition();
                // 确保位置有效且在数据范围内
                if (position != RecyclerView.NO_POSITION && position < dataList.size()) {
                    AppInfo appInfo = dataList.get(position);
                    updateBadgeVisibility((AppViewHolder) holder, appInfo);
                }
            }
        }
    }
    // 更新单个ViewHolder的加号状态（在onBindViewHolder时调用）
    private void updateBadgeVisibility(AppViewHolder holder, AppInfo appInfo) {
        if (isEditMode) {
            // 编辑模式下，非系统应用且不是被拖拽的应用才显示加号
//            if (!appInfo.isSystemApp && (draggedApp == null || !appInfo.packageName.equals(draggedApp.packageName))) {
            if ((draggedApp == null || !appInfo.packageName.equals(draggedApp.packageName))) {
                if (holder.addBadge != null) {
                    holder.addBadge.setVisibility(View.VISIBLE);
                    LogUtils.d(TAG, "updateBadgeVisibility: SHOW badge for " + appInfo.title + ", isSystem=" + appInfo.isSystemApp);
                }
            } else {
                if (holder.addBadge != null) {
                    holder.addBadge.setVisibility(View.GONE);
                    LogUtils.d(TAG, "updateBadgeVisibility: HIDE badge for " + appInfo.title + ", isSystem=" + appInfo.isSystemApp);
                }
            }
        } else {
            // 非编辑模式，隐藏所有加号
            if (holder.addBadge != null) {
                holder.addBadge.setVisibility(View.GONE);
            }
        }
    }
    // 【新增方法】处理物理拖拽结束，但保持编辑模式
    public void onPhysicalDragEnded() {
        LogUtils.d(TAG, "onPhysicalDragEnded: Keeping EditMode TRUE, but clearing draggedApp");

        // 1. 保持 isEditMode = true (不需要改动)

        // 2. 清除当前拖拽对象的记录
        // 这样做的目的是：刚才被拖着的 App 已经落地了，它现在也应该显示加号了
        this.draggedApp = null;

        // 3. 刷新可见列表的加号状态
        // 这一步很重要，因为刚才被拖拽的 Item 之前是被隐藏加号的，现在需要刷出来
        updateVisibleItemsBadges(); // 使用上一条回答中建议的优化方法
        // 如果你没有实现 updateVisibleItemsBadges，这里可以使用 notifyDataSetChanged();
        // uiHandler.post(() -> notifyDataSetChanged());
    }
    public boolean isEditMode() {
        return isEditMode;
    }
}