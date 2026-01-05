package com.chery.allapps.t16a.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.chery.allapps.R;
import com.chery.allapps.t16a.appcenter.AppCenterService;
import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;
import com.chery.allapps.t16a.services.AppDataListener;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.ui.drag.AppRecycleViewUninstallManager;
import com.chery.allapps.t16a.ui.drag.CrossPageRecycleViewDragManager;
import com.chery.allapps.t16a.ui.drag.DragController;
import com.chery.allapps.t16a.ui.drag.LongPressRecyclerViewHandler;
import com.chery.allapps.t16a.ui.drag.TouchHelperRecycleViewFactory;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.ui.view.CallBack;
import com.chery.allapps.t16a.ui.view.HorizontalPager6Col3RowLayoutManager;
import com.chery.allapps.t16a.ui.view.PageIndicatorView;
import com.chery.allapps.t16a.ui.view.PageRecyclerView;
import com.chery.allapps.t16a.ui.view.VerticalPager6Col3RowLayoutManager;
import com.chery.allapps.t16a.utils.LogUtils;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppsRecycleViewFragment extends Fragment implements AppDataListener {

    private static final String TAG = "ljd down drag AppsRecycleViewFragment";

    private ItemTouchHelper itemTouchHelper;
    private int pageIndex;
    ViewPager2 rootViewpager;
    // UI elements
    private ImageView blurOverlay;
    private ImageView clearIcon;
    private TextView uninstallButton;
    private AppInfo longPressedApp;
    private View longPressedView;
    private RelativeLayout rl_all_apps_root;
    private LinearLayout ll_uninstall;

    private TabLayout tabLayout;

    private Context context;

    private DragController dragController;
    private CrossPageRecycleViewDragManager crossPageDragManager;
    private LongPressRecyclerViewHandler longPressHandler;


    PageRecyclerView allAppsRecyclerView;
    private AppsRecyclerAdapter allAppsRecycleViewAdapter = null;

    PageIndicatorView indicator;
    public List<AppInfo> allApps = new ArrayList<>();
    private AppDataService appDataService;


    // 存储正在下载/安装的应用
    private Map<String, AppInfo> installingApps = new HashMap<>();

//    @Override
    // newInstance方法保持不变
    public static AppsRecycleViewFragment newInstance(AppDataService appDataService) {
    LogUtils.d(TAG, "AppsRecycleViewFragment  newInstance=");
    AppsRecycleViewFragment fragment = new AppsRecycleViewFragment();
    return fragment;
    }
    
    // onViewCreated方法
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    
    LogUtils.d(TAG, "=== onViewCreated ===");
    LogUtils.d(TAG, "Screen width: " + getScreenWidth());
    
    initViews(view);
    
    dragController = new DragController();
    if (appDataService != null) {
        dragController.setAppDataService(appDataService);
    }
    
    if (appDataService != null) {
        appDataService.addListener(this);
    }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LogUtils.d(TAG, "加载到应用数量: " + allApps.size());
        return inflater.inflate(R.layout.t16a_allapps_recyclerview, container, false);
    }


    private void initViews(View view) {
        try {
            LogUtils.d(TAG, "initViews ");
            allAppsRecyclerView = view.findViewById(R.id.cusom_swipe_view);
            indicator = view.findViewById(R.id.indicator);
            // 设置指示器
            allAppsRecyclerView.setIndicator(indicator);
            // 设置行数和列数
            allAppsRecyclerView.setPageSize(3, 6);
//            if(rootViewpager==null){
//                ?
//            }
            rl_all_apps_root = rootViewpager.getRootView().findViewById(R.id.rl_all_apps_root);
            ll_uninstall = rootViewpager.getRootView().findViewById(R.id.ll_uninstall);
            blurOverlay = rootViewpager.getRootView().findViewById(R.id.blur_overlay);
            clearIcon = rootViewpager.getRootView().findViewById(R.id.clear_icon);
            uninstallButton = rootViewpager.getRootView().findViewById(R.id.uninstall_button);
            tabLayout = rootViewpager.getRootView().findViewById(R.id.tabLayout);
            LogUtils.d(TAG,"AppsRecycleViewFragment initViews after ");
            this.longPressHandler = new LongPressRecyclerViewHandler(context, blurOverlay, clearIcon,
                    uninstallButton, ll_uninstall, tabLayout,
                    allAppsRecyclerView, this);
            LogUtils.d(TAG, " : " );
            setupRecyclerView();
            setupLongPressHandling();
            LogUtils.d(TAG, "initViews 加载到应用数量: " + allApps.size());
        } catch (Exception e) {
            LogUtils.d("初始化界面失败: " + e.getMessage());
        }
    }

    private int getScreenWidth() {
        return getResources().getDisplayMetrics().widthPixels;
    }
    @Override
    public void onAppsLoaded(List<AppInfo> apps) {
        try {
            allApps.clear();
            allApps.addAll(apps);
            LogUtils.d(TAG, "onAppsLoaded1111 加载到应用数量: " + allApps.size());
            if(allAppsRecycleViewAdapter==null){
                allAppsRecycleViewAdapter=new AppsRecyclerAdapter(allApps, new CallBack() {
                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                        View view = LayoutInflater.from(parent.getContext())
                                .inflate(R.layout.t16a_apps_item_app, parent, false);
                        return new AppsRecyclerAdapter.AppViewHolder(view,AppsRecycleViewFragment.this);
                    }

                    @Override
                    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                    }
                },3,6,allAppsRecyclerView,dragController,this);
                allAppsRecyclerView.setAdapter(allAppsRecycleViewAdapter);
                allAppsRecyclerView.setPageSize(3, 6);
            }else{
                allAppsRecyclerView.update();
                allAppsRecycleViewAdapter.updateApps(allApps);
            }

            LogUtils.d(TAG, "onAppsLoaded 加载到应用数量: " + allApps.size());
        } catch (Exception e) {
            LogUtils.d(TAG, "加载应用失败");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        LogUtils.d(TAG,"AppsRecycleViewFragment onDestroyView ");
        if (appDataService != null) {
            appDataService.removeListener(this);
        }
    }



    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        context=getActivity();
        super.onCreate(savedInstanceState);
        LogUtils.d(TAG,"AppsRecycleViewFragment onCreate ");
    }
    private void setupRecyclerView() {
        LogUtils.d(TAG,"AppsRecycleViewFragment setupRecyclerView ");
        allAppsRecycleViewAdapter=new AppsRecyclerAdapter(allApps, new CallBack() {
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.t16a_apps_item_app, parent, false);
                return new AppsRecyclerAdapter.AppViewHolder(view,AppsRecycleViewFragment.this);
            }

            @Override
            public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            }
        },3,6,allAppsRecyclerView,dragController,this);
        allAppsRecyclerView.setAdapter(allAppsRecycleViewAdapter);
        LogUtils.d("ljd AppsFragment ", "setupRecyclerView" );


        allAppsRecyclerView.post(() -> {
            setupItemTouchHelper();
        });
        allAppsRecyclerView.setPageSize(3, 6);
        if (allAppsRecyclerView != null) {
            this.crossPageDragManager = new CrossPageRecycleViewDragManager(allAppsRecyclerView, allAppsRecycleViewAdapter);
            LogUtils.d(TAG, "CrossPageDragManager initialized with ViewPager");
        } else {
            LogUtils.d(TAG, "ViewPager is null! Cross page drag will not work");
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }


    @Override
    public void onAppUninstalled(String packageName) {
        LogUtils.d(TAG, "onAppUninstalled: packageName="+packageName );

        // 处理应用卸载
        removeAppFromList(packageName);
    }

    @Override
    public void onAppProgressChanged(String packageName, int progress) {
        LogUtils.d(TAG, "onAppProgressChanged: packageName="+packageName +"   progress= "+progress);

        // 更新安装进度
        if (allAppsRecycleViewAdapter != null) {
//            allAppsRecycleViewAdapter.updateAppProgress(packageName, progress);
        }
    }

    @Override
    public void onUninstallComplete(String packageName) {
        LogUtils.d(TAG, "onUninstallComplete: packageName="+packageName );

        // 处理应用卸载
        removeAppFromList(packageName);
    }

    @Override
    public void onAppPositionChanged() {
        LogUtils.d(TAG, "onAppPositionChanged  ");

        // 重新加载应用位置
    }

    // 添加newInstance方法
//    public static AppsRecycleViewFragment newInstance(AppDataService appDataService) {
//        LogUtils.d(TAG, "AppsRecycleViewFragment  newInstance=");
//        AppsRecycleViewFragment fragment = new AppsRecycleViewFragment();
//        return fragment;
//    }

    // 或者添加setter方法
    public void setAppDataService(AppDataService appDataService) {
        this.appDataService = appDataService;
        if (dragController != null) {
            dragController.setAppDataService(appDataService);
        }
    }
//    @Override


    @Override
    public void onDownloadComplete(String packageName) {
        LogUtils.d(TAG, "onDownloadComplete下载完成:   packageName="+packageName);
        // 切换到安装状态
//        updateInstallingAppProgress(packageName, 0, AppInstallStatus.INSTALLING);
//
//        showDownloadCompleteToast(packageName);
    }

//    @Override


    @Override
    public void onInstallStart(String packageName, boolean isUpdate) {
        LogUtils.d(TAG, "onInstallStart 安装开始:   packageName="+packageName+ ", 是否更新: " + isUpdate);
//        // 确保应用在安装列表中
//        AppInfo installingApp = installingApps.get(packageName);
//        if (installingApp == null) {
//            // 如果是直接安装（没有经过下载），创建安装信息
//            installingApp = new AppInfo(packageName, packageName, isUpdate);
//            installingApps.put(packageName, installingApp);
//        }
//
//        installingApp.installStatus = AppInstallStatus.INSTALLING;
//        installingApp.installProgress = 0;
//
//        addOrUpdateInstallingApp(installingApp);
    }

    @Override
    public void onInstallProgress(String packageName, int progress) {
        LogUtils.d(TAG, "onInstallProgress 安装进度:   packageName="+packageName+ ", progress= " + progress+ "%");

        // 更新安装进度
        updateInstallingAppProgress(packageName, progress, AppInstallStatus.INSTALLING);
    }

    @Override
    public void onInstallComplete(String packageName) {
        LogUtils.d(TAG, "onInstallComplete 安装完成:   packageName="+packageName);

        AppInfo completedApp = installingApps.get(packageName);
        if (completedApp != null) {
            // 显示安装成功
            showInstallSuccess(completedApp);

            // 移除安装状态，等待应用列表刷新
            removeInstallingApp(packageName);

            // 重新加载应用列表（AppDataService 会触发 onAppsLoaded）
        }else{

        }
    }

    @Override
    public void onInstallFailed(String packageName) {

        LogUtils.d(TAG, "onInstallFailed 安装失败:   packageName="+packageName);
        AppInfo failedApp = installingApps.get(packageName);
        if (failedApp != null) {
            if (failedApp.isUpdate) {
                // 更新安装失败：保留原应用，显示失败状态
                showInstallFailed(failedApp, true);
                showUpdateInstallFailedToast(failedApp.title);
            } else {
                // 新应用安装失败：移除图标
                showInstallFailed(failedApp, false);
                showInstallFailedToast(failedApp.title);
            }
            removeInstallingApp(packageName);
        }
    }

    @Override
    public void onAppStateChanged(AppInfo appInfo) {
        LogUtils.d(TAG, "应用状态变化: " + appInfo.packageName + " - " + appInfo.getInstallStatusText());

        // 统一状态更新
        updateAppItemView(appInfo);
    }

    // ========== 具体实现方法 ==========

    private void addOrUpdateInstallingApp(AppInfo appInfo) {
        runOnUiThread(() -> {
            if (allAppsRecycleViewAdapter != null) {
                // 这里需要根据你的适配器逻辑来添加或更新安装中的应用
                // 可能需要修改 AppsPagerAdapter 来支持临时添加安装中的应用
                updateAppItemView(appInfo);
            }
        });
    }

    private void updateInstallingAppProgress(String packageName, int progress, int status) {
        AppInfo appInfo = installingApps.get(packageName);
        if (appInfo != null) {
            appInfo.installStatus = status;
            if (status == AppInstallStatus.DOWNLOADING) {
                appInfo.downloadProgress = progress;
            } else {
                appInfo.installProgress = progress;
            }
            updateAppItemView(appInfo);
        }
    }

    private void removeInstallingApp(String packageName) {
        installingApps.remove(packageName);
        // 从界面移除安装图标或恢复原状态
        removeAppFromList(packageName);
    }

    private void updateAppItemView(AppInfo appInfo) {
        runOnUiThread(() -> {
            // 更新具体的应用项视图
            if (allAppsRecycleViewAdapter != null) {
                // 这里需要调用适配器的方法来更新特定应用的状态
                // 例如：
                allAppsRecycleViewAdapter.updateAppState(appInfo);
            }
        });
    }

    private void showInstallSuccess(AppInfo appInfo) {
        runOnUiThread(() -> {
            String message = appInfo.isUpdate ? "更新成功: " + appInfo.title : "安装成功: " + appInfo.title;
            LogUtils.d(TAG,message);
        });
    }

    private void showInstallFailed(AppInfo appInfo, boolean isUpdate) {
        runOnUiThread(() -> {
            // 更新界面显示安装失败状态
            if (allAppsRecycleViewAdapter != null) {
                // 调用适配器方法显示失败状态
            }
        });
    }

    // ========== Toast 提示方法 ==========

    private void showDownloadFailedToast(String appName) {
        LogUtils.d(TAG, "下载失败: " );
    }

    private void showUpdateDownloadFailedToast(String appName) {
        LogUtils.d(TAG, "更新下载失败: " );
    }

    private void showInstallFailedToast(String appName) {
        LogUtils.d(TAG, "安装失败: " );
    }

    private void showUpdateInstallFailedToast(String appName) {
        LogUtils.d(TAG, "更新安装失败: " );
    }

    // ========== 工具方法 ==========

    private void runOnUiThread(Runnable action) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(action);
        }
    }

    private void removeAppFromList(String packageName) {
        // 从应用列表中移除（用于新应用安装失败的情况）
        runOnUiThread(() -> {
            if (allAppsRecycleViewAdapter != null) {
                allAppsRecycleViewAdapter.removeApp(packageName);
            }
        });
    }


    @Override
    public void onDownloadStart(String packageName, String appName, boolean isUpdate) {
        LogUtils.d("ljd down AppsFragment", "下载开始: " + packageName + ", 是否更新: " + isUpdate);

        if (isUpdate) {
            // 更新：立即显示进度（因为原应用已存在）
            showUpdateProgress(packageName, appName, 0);
        } else {
            // 新下载：延迟显示，等下载到一定进度再显示图标
            // 或者先显示但在失败时更容易清理
            showNewDownloadProgress(packageName, appName, 0);
        }

        showDownloadStartToast(appName, isUpdate);
    }

    @Override
    public void onDownloadProgress(String packageName, String softwareName,String softwareIcon, int progress,int status, long totalSize, long downloadedSize) {
        // 新下载：只有进度超过10%才显示图标，避免频繁创建销毁
        AppInfo downloadingApp = installingApps.get(packageName);
        LogUtils.d("ljd down AppsFragment", "onDownloadProgress  packageName="+packageName+" progress="+progress+" totalSize="+totalSize+" downloadedSize="+downloadedSize);
        if (downloadingApp != null && !downloadingApp.isUpdate && progress < 10) {
            return; // 新下载初期不更新UI，减少闪烁
        }
        LogUtils.d("ljd down AppsFragment", "onDownloadProgress ");
//        notifyAppInstalled()
        AppInfo appInfo = findAppInList(packageName);
        if(appInfo!=null){
            appInfo.isUpdate=true;
            appInfo.setDownloadProgress(progress);
            appInfo.installStatus = status;//AppInstallStatus.DOWNLOADING;
            appInfo.softwareIcon=softwareName;
            appInfo.title=softwareName;
        }else{
            AppInfo app= new AppInfo(packageName,softwareName,false);
            app.setDownloadProgress(progress);
            app.installStatus = status;//AppInstallStatus.DOWNLOADING;
            app.softwareIcon=softwareName;
            app.title=softwareName;
            allApps.add(app);

        }
        if(allAppsRecycleViewAdapter!=null) {
            allAppsRecycleViewAdapter.updateApps(allApps);
        }



        updateInstallingAppProgress(packageName, progress, AppInstallStatus.DOWNLOADING);
    }

    @Override
    public void onDownloadFailed(String packageName) {
        LogUtils.d("ljd down AppsFragment", "onDownloadFailed  packageName="+packageName);
        AppInfo failedApp = installingApps.get(packageName);
        if (failedApp != null) {
            if (failedApp.isUpdate) {
                // 更新失败：恢复原应用状态
                restoreOriginalAppState(packageName);
                showUpdateDownloadFailedToast(failedApp.title);
            } else {
                // 新下载失败：完全移除
                removeInstallingAppCompletely(packageName);
                showDownloadFailedToast(failedApp.title);
            }
        }
    }

    private void showUpdateProgress(String packageName, String appName, int progress) {
        // 查找已存在的应用并更新状态
//        AppInfo existingApp = findAppInList(packageName);
//        if (existingApp != null) {
//            existingApp.isUpdate = true;
//            existingApp.installStatus = AppInstallStatus.DOWNLOADING;
//            existingApp.downloadProgress = progress;
//            installingApps.put(packageName, existingApp);
//            updateAppItemView(existingApp);
//        }
    }

    private void showNewDownloadProgress(String packageName, String appName, int progress) {
        // 新下载：创建临时应用信息
        AppInfo downloadingApp = installingApps.get(packageName);
        if (downloadingApp == null) {
            downloadingApp = new AppInfo(packageName, appName, false);
            installingApps.put(packageName, downloadingApp);

            // 只有进度大于0才添加到界面（避免下载立即失败时显示又消失）
            if (progress > 0) {
                addInstallingAppToList(downloadingApp);
            }
        }

        downloadingApp.installStatus = AppInstallStatus.DOWNLOADING;
        downloadingApp.downloadProgress = progress;

        if (progress > 0) {
            updateAppItemView(downloadingApp);
        }
    }

    private void restoreOriginalAppState(String packageName) {
        // 恢复应用的原始状态（移除安装状态）
        AppInfo app = findAppInList(packageName);
        if (app != null) {
            app.installStatus = AppInstallStatus.IDLE;
            app.installProgress = 0;
            app.downloadProgress = 0;
            updateAppItemView(app);
        }
        installingApps.remove(packageName);
    }

    private void removeInstallingAppCompletely(String packageName) {
        // 完全移除新下载的应用
        installingApps.remove(packageName);
        removeAppFromList(packageName);
    }

    private AppInfo findAppInList(String packageName) {
        if (allApps != null) {
            for (AppInfo app : allApps) {
                if (app.packageName.equals(packageName)) {
                    return app;
                }
            }
        }
        return null;
    }

    private void addInstallingAppToList(AppInfo appInfo) {
        // 将安装中的应用添加到列表显示
        runOnUiThread(() -> {
            if (allAppsRecycleViewAdapter != null) {
                // 这里需要适配器支持临时添加应用
                // appsPagerAdapter.addInstallingApp(appInfo);
            }
        });
    }
    // 下载应用
    private void downloadApp(String packageName, String appName, boolean isUpdate) {
        if (appDataService != null) {
            appDataService.startAppDownload(packageName, appName, isUpdate);
        }
    }

    // 取消下载
    private void cancelDownload(String packageName) {
        AppCenterService.getInstance().cancelDownload(packageName);
    }

    private void showInstallingToast(String appName) {
        runOnUiThread(() -> {
            String message = appName + " 正在安装中，请稍候...";
            LogUtils.d(TAG,message);
        });
    }



    // 或者使用 AppInfo 中已有的 getIntent() 方法
    private void launchAppUsingAppInfo(AppInfo appInfo) {
        try {
            Intent intent = appInfo.getIntent();
            startActivity(intent);
        } catch (Exception e) {
            LogUtils.d("AppsFragment", "启动应用失败: " + appInfo.packageName +"   " + e);
            runOnUiThread(() -> {
                LogUtils.d(TAG, "启动应用失败");
            });
        }
    }

    // 完整的应用点击处理方法
    public void onAppItemClick(AppInfo appInfo) {
        LogUtils.d(TAG, "应用点击: " + appInfo.packageName + ", 状态: " + appInfo.installStatus);

        if (appInfo.installStatus == AppInstallStatus.DOWNLOADING ||
                appInfo.installStatus == AppInstallStatus.INSTALLING) {
            // 显示正在安装的提示
            showInstallingToast(appInfo.title);
        } else if (isAppFromAppCenter(appInfo)) {
            // 如果是应用中心的应用，开始下载
            downloadApp(appInfo.packageName, appInfo.title, false);
        } else if (isAppInstalling(appInfo.packageName)) {
            // 如果应用正在安装中
            showInstallingToast(appInfo.title);
        } else {
            // 正常启动应用
            launchAppUsingAppInfo(appInfo);
        }
    }

    private boolean isAppFromAppCenter(AppInfo appInfo) {
        // 判断应用是否来自应用中心
        // 这里可以根据包名特征、或者从应用中心列表对比来判断
        // 暂时返回false，你需要根据实际业务逻辑实现
        return false;
    }

    private boolean isAppInstalling(String packageName) {
        // 检查应用是否正在安装中
        // 可以从 installingApps Map 中检查
        if (installingApps != null) {
            AppInfo appInfo = installingApps.get(packageName);
            return appInfo != null &&
                    (appInfo.installStatus == AppInstallStatus.DOWNLOADING ||
                            appInfo.installStatus == AppInstallStatus.INSTALLING);
        }
        return false;
    }



    // 添加其他相关的提示方法
    private void showDownloadStartToast(String appName, boolean isUpdate) {
        runOnUiThread(() -> {
            String message = isUpdate ? "开始更新: " + appName : "开始下载: " + appName;
            LogUtils.d(TAG,message);
        });
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LogUtils.d(TAG,"AppsRecycleViewFragment onConfigurationChanged newConfig: "+newConfig.toString());

        if(allAppsRecycleViewAdapter!=null){
            allAppsRecycleViewAdapter.notifyDataSetChanged();
            allAppsRecycleViewAdapter.onConfigurationChanged(newConfig);
        }

    }

    private void setupLongPressHandling() {
        //todo::没找出原因，longPressedApp为啥为空，以后找原因？？？
        LogUtils.d(TAG, "setupLongPressHandling ");
        uninstallButton.setTag(longPressedApp);
        uninstallButton.setOnClickListener(v -> {
            LogUtils.d(TAG, "setupLongPressHandling longPressedApp != null="+(longPressedApp != null));

            if(longPressedApp == null){
                longPressedApp= (AppInfo) uninstallButton.getTag();
            }
            if (longPressedApp != null) {
                AppRecycleViewUninstallManager.uninstallApp(context, longPressedApp);
            }
            hideLongPressOverlay();
        });

        blurOverlay.setOnClickListener(v -> hideLongPressOverlay());
    }

    public void showLongPressOverlay(AppInfo appInfo, View itemView) {
        LogUtils.d(TAG, "showLongPressOverlay longPressedApp is Null="+(appInfo==null));
        longPressedApp = appInfo;
        longPressedView = itemView;
        longPressHandler.showLongPressOverlay(appInfo, itemView, rl_all_apps_root);
    }

    public void hideLongPressOverlay() {
        longPressHandler.hideLongPressOverlay(longPressedView);
        longPressedView = null;
    }
    public int findAppPosition(AppInfo appInfo) {
        if (allAppsRecycleViewAdapter != null && allAppsRecycleViewAdapter.getApps() != null) {
            List<AppInfo> apps = allAppsRecycleViewAdapter.getApps();
            for (int i = 0; i < apps.size(); i++) {
                if (apps.get(i).packageName.equals(appInfo.packageName)) {
                    return i;
                }
            }
        }
        return RecyclerView.NO_POSITION;
    }

    private void setupItemTouchHelper() {
        itemTouchHelper = TouchHelperRecycleViewFactory.createItemTouchHelper(
                context, allAppsRecycleViewAdapter, pageIndex, crossPageDragManager,
                dragController,  AppsRecycleViewFragment.this
        );
        itemTouchHelper.attachToRecyclerView(allAppsRecyclerView);
        // 4. 将创建好的 itemTouchHelper 设置给 pageAdapter
        allAppsRecycleViewAdapter.setItemTouchHelper(itemTouchHelper);
    }

    void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
        if (allAppsRecycleViewAdapter != null) {
            allAppsRecycleViewAdapter.setPageIndex(pageIndex);
        }
    }

    void bind(List<AppInfo> apps) {
        LogUtils.d("AppsFragment PageViewHolder", "bind : apps.SIZE=" +(apps!=null?apps.size():0));
        if (allAppsRecycleViewAdapter != null) {
            // 合并安装状态
            List<AppInfo> appsWithInstallState = new ArrayList<>(apps);
            allAppsRecycleViewAdapter.setApps(appsWithInstallState);
        }
    }
    public int getPageIndex() {
        return pageIndex;
    }
    public void validateDataConsistency() {
//        DataConsistencyValidator.validate(pageIndex, allApps);
    }
    public void syncPageData(int pageIndex, List<AppInfo> pageApps) {

    }

    public AppsRecyclerAdapter getPageAdapter() {
        return allAppsRecycleViewAdapter;
    }


    public void setRootViewpager(ViewPager2 rootViewpager) {
        this.rootViewpager = rootViewpager;
    }

    public PageRecyclerView getRecyclerView() {
        return allAppsRecyclerView;
    }

    @Override
    public void onResume() {
        super.onResume();
        // 恢复RecyclerView的LayoutManager状态
        if (allAppsRecyclerView != null) {
            VerticalPager6Col3RowLayoutManager layoutManager =
                    (VerticalPager6Col3RowLayoutManager) allAppsRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                // 强制重新计算页面宽度和滚动偏移
                layoutManager.requestLayout();
                // 重置触摸状态（避免状态残留）
                allAppsRecyclerView.dispatchTouchEvent(MotionEvent.obtain(
                        SystemClock.uptimeMillis(),
                        SystemClock.uptimeMillis(),
                        MotionEvent.ACTION_CANCEL,
                        0, 0, 0
                ));
                if(isAdapterAttached(allAppsRecyclerView)){
                    LogUtils.d(TAG,"setAdapter(allAppsRecycleViewAdapter) size=" +(allApps!=null?allApps.size():"null"));
                    allAppsRecyclerView.setAdapter(allAppsRecycleViewAdapter);
                }
                if(allAppsRecycleViewAdapter!=null){
                    allAppsRecycleViewAdapter.notifyDataSetChanged();
                }
            }
        }
        LogUtils.d(TAG,"AppsRecycleViewFragment onResume appsize=" +(allApps!=null?allApps.size():"null"));

    }

    // 2. 更详细的检查方法
    private boolean isAdapterAttached(RecyclerView recyclerView) {
        return recyclerView != null && recyclerView.getAdapter() != null;
    }
    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        LogUtils.d(TAG,"AppsRecycleViewFragment onHiddenChanged appsize=" +(allApps!=null?allApps.size():"null"));
        if (!hidden) {
            // Fragment从隐藏变显示时，恢复滚动状态
            onResume();
        }
    }

    public void onMoveDragEnd() {
        // 检查顺序是否发生变化
//        if (hasOrderChanged(originalOrder, dataList)) {
            saveCurrentOrderToDatabase();
//            LogUtils.d(TAG, "Drag ended, order changed, saving to database");
//        } else {
//            LogUtils.d(TAG, "Drag ended, order not changed, skip saving");
//        }

    }
    // 检查顺序是否发生变化
    private boolean hasOrderChanged(List<AppInfo> original, List<AppInfo> current) {
        if (original == null || current == null || original.size() != current.size()) {
            return true;
        }

        for (int i = 0; i < original.size(); i++) {
            if (!original.get(i).packageName.equals(current.get(i).packageName)) {
                return true;
            }
        }
        return false;
    }

    private void saveCurrentOrderToDatabase() {
        if (appDataService != null) {
            LogUtils.d(TAG,"AppsFragment saveCurrentOrderToDatabase");
            appDataService.saveAppPositions(allApps);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        LogUtils.d(TAG,"onStop");
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        LogUtils.d(TAG,"onViewStateRestored");
    }
}