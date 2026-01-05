package com.chery.allapps.t16a.services;


import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.RemoteException;

import androidx.core.app.NotificationCompat;

import com.chery.allapps.R;
import com.chery.allapps.t16a.Config;
import com.chery.allapps.t16a.appcenter.AppCenterAppInfo;
import com.chery.allapps.t16a.appcenter.AppCenterService;
import com.chery.allapps.t16a.appcenter.AppVersionManagerWrapper;
import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;
import com.chery.allapps.t16a.db.AppDatabase;
import com.chery.allapps.t16a.db.FavoriteItem;
import com.chery.allapps.t16a.db.InstallState;
import com.chery.allapps.t16a.utils.LogUtils;
//import com.lion.appversion.IAppUpdateCallBack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AppDataService extends Service {
    private static final String TAG = "ljd down drag AppDataService";
    private static final int NOTIFICATION_ID = 1001;

    private AppDatabase appDatabase;
    private AppQueryService appQueryService;
    private AppInstallBroadCastReceiver installManager;
    private List<AppDataListener> listeners = new ArrayList<>();
    private List<AppInfo> allApps = new ArrayList<>();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private AppCenterService appCenterService;
    private static final String CHANNEL_ID = "app_data_service_channel";
    private AppVersionManagerWrapper appVersionManager;
    private boolean isConnected = false;

    public interface AppDataListener {
        // 应用列表相关
        void onAppsLoaded(List<AppInfo> apps);
        void onAppPositionChanged();

        // 下载相关回调
        void onDownloadStart(String packageName, String appName, boolean isUpdate);
        void onDownloadProgress(String packageName, String softwareName,String softwareIcon,int progress, int status,long totalSize, long downloadedSize);
        void onDownloadComplete(String packageName);
        void onDownloadFailed(String packageName);

        // 安装相关回调
        void onInstallStart(String packageName, boolean isUpdate);
        void onInstallProgress(String packageName, int progress);
        void onInstallComplete(String packageName);
        void onInstallFailed(String packageName);

        // 应用状态变化（统一回调，可选）
        void onAppStateChanged(AppInfo appInfo);

        // 原有的简化方法（保持兼容）
//        void onAppInstalled(AppInfo appInfo);
        void onAppUninstalled(String packageName);
        void onAppProgressChanged(String packageName, int progress);

        void onUninstallComplete(String packageName);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        LogUtils.d(TAG, "AppDataService created");

        appDatabase = AppDatabase.getInstance(this);
        appQueryService = new AppQueryService(this);
        installManager = new AppInstallBroadCastReceiver(this);
        appCenterService = AppCenterService.getInstance();
        mainHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
////                initializeAppManager();
//                handleAppCenterStatus(new AppCenterAppInfo("com.test.kkk","测试app",0,0));
            }
        },10000);

        // 初始化应用中心服务
//        appCenterService.init(this, new AppCenterService.ConnectionCallback() {
//            @Override
//            public void onConnected(boolean isConnected) {
//                if (isConnected) {
//                    LogUtils.d(TAG, "AppCenterService connected successfully");
//                    // 连接成功后获取应用列表
//                    loadAppCenterApps();
//                } else {
//                    Toast.makeText(TAG, "AppCenterService connection failed");
//                }
//            }
//        });
        // 注册安装监听器
        setupInstallListeners();

        createNotificationChannel();
        startForegroundService();
        loadAllApps();
//        initializeAppManager();
    }
    private void loadAppCenterApps() {
        appCenterService.getAppList(new AppCenterService.AppListCallback() {
            @Override
            public void onAppListReceived(List<AppCenterAppInfo> appList) {
                LogUtils.d(TAG, "Received app list from AppCenter: " + appList.size() + " apps");

                // 处理从应用中心获取的应用列表
                processAppCenterApps(appList);
            }
        });
    }
    private void initializeAppManager() {
        if (Config.USE_REAL_APP_CENTER) {
            initializeRealAppVersionManager();
        } else {
            initializeTestAppCenter();
        }
    }

    private void initializeRealAppVersionManager() {
        // 真实的应用中心代码
                    // 设置应用信息回调
//            IAppUpdateCallBack appInfoCallBack = new IAppUpdateCallBack.Stub () {
//                @Override
//                public void callBackAppinfo(com.lion.appversion.AppInfo info) throws RemoteException {
//                    LogUtils.d(TAG, "AppInfo callback: " + info.getPackageName() +
//                            " progress: " + info.getProgress() + " status: " + info.getStatus());
//                    handleAppCenterStatus(new  AppCenterAppInfo(info.getPackageName(),info.getSoftwareName(),info.getProgress(),info.getStatus()));
//                    // 通知所有注册了该包名的回调
////                    IAppUpdateCallBack callback = appCallbacks.get(info.getPackageName());
////                    if (callback != null) {
////                        callback.callBackAppinfo( info);
////                    }
//                    //通知界面显示这个APP
//                    switch (info.getStatus()){
//                        case 0://下载中：依据下载进度，显示各种状态
//
//                            break;
//                        case 1://安装成功，只显示图标，其他的gone
//
//                            break;
//                        case -1:
//                        case 2:
//                            //取消显示：去除这个显示的app
//                            break;
//                    }
//
//                }
//
//
//            };
//        AppVersionManagerWrapper.getInstance().init(this,appInfoCallBack);
//        AppVersionManager.getInstance().init(this, new AppCenterService.ConnectionCallback() {
//            @Override
//            public void onConnected(boolean isConnected) {
//                if (isConnected) {
//                    LogUtils.d(TAG, "AppVersionManager connected successfully");
//                    IAppUpdateCallBack callBack = new AppUpdateCallBack.Stub() {
//                        @Override
//                        public void onAppInfoReceived(AppInfo info) throws RemoteException {
//                            LogUtils.d(TAG, "Real AppVersionManager callback: " + info.getProgress() + " status: " + info.getStatus());
//                            handleRealAppInfo(info);
//                        }
//
//                        @Override
//                        public void onAppListReceived(List<AppInfo> infos) throws RemoteException {
//                            LogUtils.d(TAG, "Real AppList received: " + infos.size() + " apps");
//                            processRealAppList(infos);
//                        }
//                    };
//                    AppVersionManager.getInstance().getAppInfo(callBack);
//                    AppVersionManager.getInstance().getAppList(callBack);
//                }else {
//                    Toast.makeText(TAG, "AppVersionManager connection failed");
//                }
//            }
//        });
    }

    private void initializeTestAppCenter() {
        // 测试代码
        appCenterService = AppCenterService.getInstance();
        appCenterService.init(this, new AppCenterService.ConnectionCallback() {
            @Override
            public void onConnected(boolean isConnected) {
                LogUtils.d("ljd down AppDataService", "initializeTestAppCenter onConnected" );
                if (isConnected) {
                    LogUtils.d(TAG, "Test AppCenterService connected");
                    loadAppCenterApps();
                }
            }
        });
    }
    private void processAppCenterApps(List<AppCenterAppInfo> centerApps) {
        // 这里可以将应用中心的应用与本地应用合并
        // 或者单独显示应用中心的应用
        LogUtils.d("ljd down AppDataService", "processAppCenterApps " );
        runOnUiThread(() -> {
            for (AppDataListener listener : listeners) {
                // 通知应用中心的应用列表
                // listener.onAppCenterAppsLoaded(centerApps);
                // 需要将 AppCenterAppInfo 转换成 AppInfo
                List<AppInfo> appInfos = new ArrayList<>();
                for (AppCenterAppInfo storeApp : centerApps) {
                    appInfos.add(storeApp.toAppInfo());
                }
//                 listener.onAppStoreAppsLoaded(appInfos);
            }
        });
    }

    // 开始下载应用
    public void startAppDownload(String packageName, String appName, boolean isUpdate) {
        LogUtils.d("ljd down AppDataService", "Starting app download: " + packageName);

        // 通知界面显示下载状态
        runOnUiThread(() -> {
            for (AppDataListener listener : listeners) {
                listener.onDownloadStart(packageName, appName, isUpdate);
            }
        });

        // 调用应用中心开始下载
        appCenterService.downloadApp(packageName, appName, isUpdate);

        // 监听该应用的进度
        monitorAppProgress(packageName);
    }

    private void monitorAppProgress(String packageName) {
        appCenterService.getAppInfo(packageName, new AppCenterService.AppCenterCallback() {
            @Override
            public void onAppInfoReceived(AppCenterAppInfo appInfo) {
                LogUtils.d("ljd down AppDataService", "App progress update: " + appInfo.getPackageName() +
                        " - " + appInfo.getProgress() + "%, status: " + appInfo.getStatus());

                handleAppCenterStatus(appInfo);
            }
        });
    }
    private void simulateDownloadProgress(AppCenterAppInfo centerAppInfo) {
        new Thread(() -> {
            try {
                for (int progress = 0; progress <= 130; progress += 10) {
                    Thread.sleep(500);
                    LogUtils.d(TAG, "simulateDownloadProgress  packageName="+centerAppInfo.getPackageName()+ " progress="+progress+"  status= "+centerAppInfo.getStatus());

                    if ( centerAppInfo == null) break;

                    centerAppInfo.setProgress(progress);

                    if(progress<90){
                        centerAppInfo.setStatus(AppCenterAppInfo.STATUS_DOWNLOADING);
                        notifyAppInfoUpdate(centerAppInfo);
                    }else if (progress >= 90&&progress<=120) {
                        centerAppInfo.setStatus(AppCenterAppInfo.STATUS_DOWNLOADING);
                        notifyAppInfoUpdate(centerAppInfo);
                    }else {
                        centerAppInfo.setStatus(AppCenterAppInfo.STATUS_SUCCESS);
                        notifyAppInfoUpdate(centerAppInfo);
                    }
                }
            } catch (InterruptedException e) {
                LogUtils.d(TAG, "simulateDownloadProgress  InterruptedException="+e.getMessage());

                if (centerAppInfo != null) {
                    centerAppInfo.setStatus(AppCenterAppInfo.STATUS_FAILED);
                    centerAppInfo.setProgress(0);
                    notifyAppInfoUpdate(centerAppInfo);
//                    downloadingApps.remove(centerAppInfo.getPackageName());
                }
            }
        }).start();
    }
    public void notifyAppInfoUpdate(AppCenterAppInfo appInfo) {

        runOnUiThread(() -> {
            for (AppDataListener listener : listeners) {
                LogUtils.d(TAG, "notifyAppInfoUpdate  packageName="+appInfo.getPackageName()+ " progress="+appInfo.getProgress()+"  status= "+appInfo.getStatus());

                listener.onDownloadProgress(appInfo.getPackageName(), appInfo.getSoftwareName(),appInfo.getSoftwareIcon (),(int) appInfo.getProgress(),appInfo.getStatus(),0,0);
            }
        });
    }
    private void handleAppCenterStatus(AppCenterAppInfo centerAppInfo) {

        int status = centerAppInfo.getStatus();
        float progress = centerAppInfo.getProgress();
        String packageName = centerAppInfo.getPackageName();
        String title = centerAppInfo.getSoftwareName();
        LogUtils.d(TAG, "handleAppCenterStatus  packageName="+packageName+ " progress="+progress+"  status= "+status);

        switch (status) {
            case AppCenterAppInfo.STATUS_DOWNLOADING:
                // 下载中
                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onDownloadProgress(packageName,title, centerAppInfo.getSoftwareIcon(), (int) progress, centerAppInfo.getStatus(),0, 0);
                        simulateDownloadProgress(centerAppInfo);
                    }

                });
                break;

            case AppCenterAppInfo.STATUS_SUCCESS:
                // 下载/安装成功
                LogUtils.d(TAG, "handleAppCenterStatus STATUS_SUCCESS packageName="+packageName+ " progress="+progress+"  status= "+status);

                if (progress == 100) {
                    runOnUiThread(() -> {
                        for (AppDataListener listener : listeners) {
                            listener.onDownloadComplete(packageName);
                            listener.onInstallComplete(packageName);
                        }
                    });
                    // 重新加载应用列表
                    loadAllApps();
                }
                break;

            case AppCenterAppInfo.STATUS_FAILED:
                // 下载/安装失败
                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onDownloadFailed(packageName);
                        listener.onInstallFailed(packageName);
                    }
                });
                break;

            case AppCenterAppInfo.STATUS_CANCELED:
                // 下载取消
                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onDownloadFailed(packageName);
                    }
                });
                break;
        }
    }
    private void setupInstallListeners() {
        // 注册安装监听器
        // 完整实现所有监听方法
        installManager.addInstallListener(new AppInstallBroadCastReceiver.InstallListener() {
            @Override
            public void onInstallStart(String packageName, boolean isUpdate) {
                // 安装开始处理
                LogUtils.d(TAG, "Install started: " + packageName + ", isUpdate: " + isUpdate);

                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        // 通知界面显示安装图标
                        // 这里可以创建一个临时的AppInfo来显示安装状态
                        AppInfo installingApp = new AppInfo(packageName, "安装中", isUpdate);
                        installingApp.installStatus = AppInstallStatus.INSTALLING;
                        // 通知界面更新
                    }
                });
            }

            @Override
            public void onInstallProgress(String packageName, int progress) {
                // 安装进度更新
                updateAppInstallProgress(packageName, progress);
            }

            @Override
            public void onInstallComplete(String packageName) {
                // 安装完成
                deleteInstallState(packageName); // 安装完成，删除状态
                notifyAppInstalled(packageName);
            }

            @Override
            public void onInstallFailed(String packageName) {
                // 安装失败
                saveInstallState(packageName, "", AppInstallStatus.FAILED, 0, false);
                // 延迟删除失败状态
                new Handler().postDelayed(() -> deleteInstallState(packageName), 5000);

                updateAppInstallProgress(packageName, -1);

                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onAppUninstalled(packageName); // 或者特定的失败回调
                    }
                });
            }

//            @Override
//            public void onDownloadProgress(String packageName, int progress, long totalSize, long downloadedSize) {
//                // 下载进度更新
//                LogUtils.d(TAG, "Download progress: " + packageName + " - " + progress + "%");
//
//                updateAppInstallProgress(packageName, progress);
//            }
//
//            @Override
//            public void onDownloadStart(String packageName, String appName, boolean isUpdate) {
//                // 下载开始
//                LogUtils.d(TAG, "Download started: " + packageName + ", app: " + appName);
//                saveInstallState(packageName, appName, AppInstallStatus.DOWNLOADING, 0, isUpdate);
//                runOnUiThread(() -> {
//                    for (AppDataListener listener : listeners) {
//                        listener.onDownloadStart(packageName, appName, isUpdate);
//                    }
//                });
//            }

            @Override
            public void onUninstallComplete(String packageName) {
                LogUtils.d(TAG, "onUninstallComplete : " + packageName);
                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onUninstallComplete(packageName);
                    }
                });
            }

//            @Override
//            public void onDownloadComplete(String packageName) {
//                // 下载完成，开始安装
//                LogUtils.d(TAG, "Download completed: " + packageName);
//                saveInstallState(packageName, "", AppInstallStatus.INSTALLING, 0, false);
//                runOnUiThread(() -> {
//                    for (AppDataListener listener : listeners) {
//                        listener.onDownloadComplete(packageName);
//                    }
//                });
//                // 通知安装开始
//                installManager.onInstallStart(packageName, false); // 假设是新安装
//            }

//            @Override
//            public void onDownloadFailed(String packageName) {
//                // 下载失败
//                LogUtils.d(TAG, "Download failed: " + packageName);
//                runOnUiThread(() -> {
//                    for (AppDataListener listener : listeners) {
//                        listener.onDownloadFailed(packageName);
//                    }
//                });
//                updateAppInstallProgress(packageName, -1);
//            }

            @Override
            public void onAppStateChanged(AppInfo appInfo) {
                // 统一处理应用状态变化
                handleAppStateChange(appInfo);
            }
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "App Data Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Service for managing app data");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void startForegroundService() {
        Notification notification = createNotification();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ 需要指定前台服务类型
            startForeground(NOTIFICATION_ID, notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        } else {
            // Android 10 及以下版本
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private Notification createNotification() {
        Intent notificationIntent = new Intent(this, AppDataService.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,
                0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("App Data Service")
                .setContentText("Managing application data...")
                .setSmallIcon(R.drawable.ic_carlink_tip)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }
    private void startForegroundService1() {
        NotificationChannel channel = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = new NotificationChannel(
                    "app_data_channel",
                    "应用数据服务",
                    NotificationManager.IMPORTANCE_LOW
            );
        }

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(channel);
            }
        }

        Notification notification = new NotificationCompat.Builder(this, "app_data_channel")
                .setContentTitle("应用数据服务")
                .setContentText("正在监控应用状态")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        startForeground(NOTIFICATION_ID, notification);
    }
    private  void installedCompletedloadThisApp(String packageName){
        for (int i = 0; i < allApps.size(); i++) {
            if(allApps.get(i).packageName.equals(packageName)){
                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onAppsLoaded(new ArrayList<>(allApps));
                    }
                });
                return;
            }
        }
        AppInfo appInfo = appQueryService.queryAppInfoByPackageName(packageName);
        if (appInfo != null) {

            allApps.add(appInfo);
            runOnUiThread(() -> {
                for (AppDataListener listener : listeners) {
                    listener.onAppsLoaded(new ArrayList<>(allApps));
                }
            });
            LogUtils.d(TAG, "loadThisAppLoaded " + allApps.size() + " apps");
        }else{
            LogUtils.d(TAG, " 系统没有找到 loadThisApp:  " + packageName);
        }
    }

    private void loadAllApps() {
        executorService.execute(() -> {
            try {
                List<AppInfo> systemApps = appQueryService.queryAllApps();
                List<FavoriteItem> favorites = appDatabase.favoriteDao().getAllFavorites();
                List<AppInfo> mergedApps=null;
                if(favorites==null||favorites.isEmpty()){
                    mergedApps = new ArrayList<>(systemApps);
                    //保存到数据库
                    saveAppPositions(mergedApps);
                    LogUtils.e(TAG, "Loaded favorites== "+(favorites==null) + "  appsize="+mergedApps.size() + " apps");
                }else {
                    mergedApps = mergeAppsWithFavorites(systemApps, favorites);
                    LogUtils.e(TAG, "Loaded favorites .size == "+(favorites.size()) + "  appsize="+mergedApps.size() + " apps");

                }
                allApps.clear();
                allApps.addAll(mergedApps);

                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onAppsLoaded(new ArrayList<>(allApps));
                    }
                });

                LogUtils.d(TAG, "Loaded " + mergedApps.size() + " apps");
            } catch (Exception e) {
                LogUtils.d(TAG, "Error loading apps"+ e);
            }
        });
    }
    private List<AppInfo> mergeAppsWithFavorites(List<AppInfo> systemApps, List<FavoriteItem> favorites) {
        // 第一步：构建快速查找的映射表
        Map<String, AppInfo> systemAppMap = new HashMap<>(systemApps.size());
        for (AppInfo app : systemApps) {
            systemAppMap.put(app.packageName, app);
        }

        // 第二步：按favorites中的sortOrder排序
        List<FavoriteItem> sortedFavorites = new ArrayList<>(favorites);
        Collections.sort(sortedFavorites, (f1, f2) -> Integer.compare(f1.sortOrder, f2.sortOrder));

        // 第三步：按排序顺序构建应用列表
        List<AppInfo> mergedApps = new ArrayList<>(systemApps.size());
        Set<String> processedApps = new HashSet<>(favorites.size());

        for (FavoriteItem favorite : sortedFavorites) {
            AppInfo systemApp = systemAppMap.get(favorite.packageName);
            if (systemApp != null) {
                AppInfo mergedApp = systemApp;
                applyFavoritePosition(mergedApp, favorite);
                mergedApps.add(mergedApp);
                processedApps.add(favorite.packageName);
                LogUtils.d(TAG, "Added app from favorites: " + mergedApp.title + " order: " + favorite.sortOrder);
            }
        }

        // 第四步：添加不在favorites中的系统应用（按默认顺序）
        for (AppInfo systemApp : systemApps) {
            if (!processedApps.contains(systemApp.packageName)) {
                AppInfo mergedApp = systemApp;
                assignDefaultPosition(mergedApp);
                mergedApps.add(mergedApp);
                LogUtils.d(TAG, "Added system app not in favorites: " + mergedApp.title);
            }
        }

        return mergedApps;
    }
    private List<AppInfo> mergeAppsWithFavorites112(List<AppInfo> systemApps, List<FavoriteItem> favorites) {
        // 第一步：构建快速查找的映射表
        Map<String, AppInfo> systemAppMap = new HashMap<>(systemApps.size());
        for (AppInfo app : systemApps) {
            systemAppMap.put(app.packageName, app);
        }

        Map<String, FavoriteItem> favoriteMap = new HashMap<>(favorites.size());
        for (FavoriteItem favorite : favorites) {
            favoriteMap.put(favorite.packageName, favorite);
        }

        // 第二步：按favorites顺序处理存在的应用
        List<AppInfo> mergedApps = new ArrayList<>(systemApps.size());
        Set<String> processedApps = new HashSet<>(favorites.size());

        for (FavoriteItem favorite : favorites) {
            AppInfo systemApp = systemAppMap.get(favorite.packageName);
            if (systemApp != null) {
                // 复制AppInfo对象避免修改原数据（如果允许修改原对象可去掉clone）
                AppInfo mergedApp =systemApp;// cloneAppInfo(systemApp);
                applyFavoritePosition(mergedApp, favorite);
                mergedApps.add(mergedApp);
                processedApps.add(favorite.packageName);
                LogUtils.d(TAG, "mergeAppsWithFavorites="+mergedApp.title);
            }
            // 如果systemApps中没有，则忽略这个favorite（相当于删除）
        }

        // 第三步：添加systemApps中剩余的应用（不在favorites中的）
        for (AppInfo systemApp : systemApps) {
            if (!processedApps.contains(systemApp.packageName)) {
                AppInfo mergedApp = systemApp;//cloneAppInfo(systemApp);
                assignDefaultPosition(mergedApp);
                mergedApps.add(mergedApp);
                LogUtils.d(TAG, "mergeAppsWithFavorites 不在favorites中的="+mergedApp.title);
            }
        }

        return mergedApps;
    }
    public void saveAppPositions(List<AppInfo> allApps) {
        executorService.execute(() -> {
            try {
                // 先删除所有现有的收藏项
                appDatabase.favoriteDao().deleteAllFavorites();

                // 按顺序保存所有应用的位置和排序信息
                for (int i = 0; i < allApps.size(); i++) {
                    AppInfo appInfo = allApps.get(i);

                    FavoriteItem favorite = new FavoriteItem();
                    favorite.packageName = appInfo.packageName;
                    favorite.className = appInfo.className;
                    favorite.title = appInfo.title;
                    favorite.screen = appInfo.screen;
                    favorite.cellX = appInfo.cellX;
                    favorite.cellY = appInfo.cellY;
                    favorite.spanX = appInfo.spanX;
                    favorite.spanY = appInfo.spanY;
                    favorite.installTime = appInfo.installTime;
                    favorite.itemType = 0;
                    favorite.sortOrder = i; // 设置排序序号
                    LogUtils.d(TAG, " favorite.packageName " +  favorite.packageName );
                    appDatabase.favoriteDao().insert(favorite);
                }

                LogUtils.d(TAG, "Saved " + allApps.size() + " app positions with sort order");

            } catch (Exception e) {
                LogUtils.d(TAG, "Error saving app positions"+e);
            }
        });
    }
    // 辅助方法：应用收藏项的位置信息
    private void applyFavoritePosition(AppInfo app, FavoriteItem favorite) {
        app.container = favorite.container;
        app.screen = favorite.screen;
        app.cellX = favorite.cellX;
        app.cellY = favorite.cellY;
        app.spanX = favorite.spanX;
        app.spanY = favorite.spanY;
    }

    // 辅助方法：克隆AppInfo对象（如果需要保持原对象不变）
    private AppInfo cloneAppInfo(AppInfo original) {
        // 这里根据你的AppInfo类实际结构实现克隆
        // 如果允许修改原对象，可以直接返回original
        AppInfo clone = new AppInfo();
        clone.packageName = original.packageName;
        // 复制其他必要字段...
        return clone;

        // 如果可以使用拷贝构造函数或Cloneable接口：
        // return original.clone();
    }

    private List<AppInfo> mergeAppsWithFavorites11(List<AppInfo> systemApps, List<FavoriteItem> favorites) {
        Map<String, FavoriteItem> favoriteMap = new HashMap<>();
        for (FavoriteItem favorite : favorites) {
            favoriteMap.put(favorite.packageName, favorite);
        }

        List<AppInfo> mergedApps = new ArrayList<>();
        for (AppInfo app : systemApps) {
            FavoriteItem favorite = favoriteMap.get(app.packageName);
            if (favorite != null) {
                app.container = favorite.container;
                app.screen = favorite.screen;
                app.cellX = favorite.cellX;
                app.cellY = favorite.cellY;
                app.spanX = favorite.spanX;
                app.spanY = favorite.spanY;
            } else {
                assignDefaultPosition(app);
            }
            mergedApps.add(app);
        }
        return mergedApps;
    }

    private void assignDefaultPosition(AppInfo app) {
        // 简化的位置分配逻辑
        app.screen = 0;
        app.cellX = 0;
        app.cellY = 0;
    }

    // 修复的 runOnUiThread 方法
    private void runOnUiThread(Runnable action) {
        mainHandler.post(action);
    }

    public void addListener(AppDataListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            // 立即通知当前应用列表
            if (!allApps.isEmpty()) {
                runOnUiThread(() -> {
                    listener.onAppsLoaded(new ArrayList<>(allApps));
                });
            }
        }
    }

    public void removeListener(AppDataListener listener) {
        listeners.remove(listener);
    }

    public void saveAppPosition(AppInfo appInfo) {
        executorService.execute(() -> {
            try {
                FavoriteItem favorite = new FavoriteItem();
                favorite.packageName = appInfo.packageName;
                favorite.className = appInfo.className;
                favorite.title = appInfo.title;
                favorite.screen = appInfo.screen;
                favorite.cellX = appInfo.cellX;
                favorite.cellY = appInfo.cellY;
                favorite.spanX = appInfo.spanX;
                favorite.spanY = appInfo.spanY;
                favorite.installTime = appInfo.installTime;
                favorite.itemType = 0;

                appDatabase.favoriteDao().insertOrUpdate(favorite);

                runOnUiThread(() -> {
                    for (AppDataListener listener : listeners) {
                        listener.onAppPositionChanged();
                    }
                });
            } catch (Exception e) {
                LogUtils.d(TAG, "Error saving app position");
            }
        });
    }

       public void notifyAppInstalled(String packageName) {
        // 重新加载应用列表
        runOnUiThread(() -> {
               // 重新加载应用列表获取新安装的应用
            LogUtils.d("ljd down AppDataService", "notifyAppInstalled  packageName="+packageName);

//            loadAllApps();
            installedCompletedloadThisApp(packageName);
            for (AppDataListener listener : listeners) {
                   listener.onInstallComplete(packageName);
//                   AppInfo installedApp = findAppByPackageName(packageName);
//                   if (installedApp != null) {
//                       LogUtils.d("ljd down AppDataService", "notifyAppInstalled  listener=");
//                       listener.onAppInstalled(installedApp); // 保持兼容
//                   }
               }
           });
    }

    public void notifyAppUninstalled(String packageName) {
        // 从列表中移除应用
        Iterator<AppInfo> iterator = allApps.iterator();
        while (iterator.hasNext()) {
            AppInfo app = iterator.next();
            if (app.packageName.equals(packageName)) {
                iterator.remove();
                break;
            }
        }

        runOnUiThread(() -> {
            for (AppDataListener listener : listeners) {
                listener.onAppUninstalled(packageName);
            }
        });
    }

    private AppInfo findAppByPackageName(String packageName) {
        for (AppInfo app : allApps) {
            if (app.packageName.equals(packageName)) {
                return app;
            }
        }
        return null;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new AppDataBinder();
    }

    public class AppDataBinder extends Binder {
        public AppDataService getService() {
            return AppDataService.this;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (installManager != null) {
            installManager.cleanup();
        }
        executorService.shutdown();
    }

    // 新增：统一处理应用状态变化
    private void handleAppStateChange(AppInfo appInfo) {
        runOnUiThread(() -> {
            for (AppDataListener listener : listeners) {
                // 通知所有监听器应用状态变化
                listener.onAppProgressChanged(appInfo.packageName, appInfo.installProgress);
                // 可以根据需要添加更多通知
            }
        });
    }
    public void updateAppInstallProgress(String packageName, int progress) {
        runOnUiThread(() -> {
            for (AppDataListener listener : listeners) {
                listener.onInstallProgress(packageName, progress);
                listener.onAppProgressChanged(packageName, progress); // 保持兼容
            }
        });
    }

    // 保存安装状态到数据库
    private void saveInstallState(String packageName, String appName, int status,
                                  int progress, boolean isUpdate) {
        executorService.execute(() -> {
            try {
                InstallState state = new InstallState();
                state.packageName = packageName;
                state.appName = appName;
                state.installStatus = status;
                state.progress = progress;
                state.isUpdate = isUpdate;
                state.lastUpdateTime = System.currentTimeMillis();

                if (status == AppInstallStatus.DOWNLOADING || status == AppInstallStatus.INSTALLING) {
                    state.startTime = System.currentTimeMillis();
                }

                appDatabase.installStateDao().insertOrUpdate(state);
                LogUtils.d(TAG, "Saved install state: " + packageName + " status: " + status);
            } catch (Exception e) {
                LogUtils.d(TAG, "Save install state failed: " + packageName+e);
            }
        });
    }

    // 删除安装状态
    private void deleteInstallState(String packageName) {
        executorService.execute(() -> {
            try {
                appDatabase.installStateDao().deleteByPackageName(packageName);
                LogUtils.d(TAG, "Deleted install state: " + packageName);
            } catch (Exception e) {
                LogUtils.d(TAG, "Delete install state failed: " + packageName+e);
            }
        });
    }

    // 重启后恢复安装状态
    private void restoreInstallStates() {
        executorService.execute(() -> {
            try {
                List<InstallState> states = appDatabase.installStateDao().getAll();
                runOnUiThread(() -> {
                    for (InstallState state : states) {
                        // 只恢复进行中的安装
                        if (state.installStatus == AppInstallStatus.DOWNLOADING ||
                                state.installStatus == AppInstallStatus.INSTALLING) {
                            notifyRestoredInstallState(state);
                        } else {
                            // 删除已完成或失败的状态
                            deleteInstallState(state.packageName);
                        }
                    }
                });
            } catch (Exception e) {
                LogUtils.d(TAG, "Restore install states failed"+e);
            }
        });
    }

    private void notifyRestoredInstallState(InstallState state) {
        for (AppDataListener listener : listeners) {
            if (state.installStatus == AppInstallStatus.DOWNLOADING) {
                listener.onDownloadStart(state.packageName, state.appName, state.isUpdate);
                listener.onDownloadProgress(state.packageName,state.appName,null, state.progress, 1,0, 0);
            } else if (state.installStatus == AppInstallStatus.INSTALLING) {
                listener.onInstallStart(state.packageName, state.isUpdate);
                listener.onInstallProgress(state.packageName, state.progress);
            }
        }
    }
}