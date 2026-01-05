package com.chery.allapps.t16a.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInstaller;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AppInstallBroadCastReceiver extends BroadcastReceiver {
    private static final String TAG = "ljd install AppInstallManager";
    
    private Map<String, AppInfo> installingApps = new ConcurrentHashMap<>();
    private Map<String, AppInfo> pendingInstalls = new ConcurrentHashMap<>();
    private List<InstallListener> listeners = new ArrayList<>();
    private Context context;
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private PackageInstaller mPackageInstaller;
    private PackageInstaller.SessionCallback mSessionCallback;
    private Map<Integer, PackageInstaller.SessionInfo> mTrackedSessions = new ConcurrentHashMap<>();

    private Runnable mPollTask = new Runnable() {
        @Override
        public void run() {
            checkActiveSessions();
            mainHandler.postDelayed(this, 1000); // 每秒检查一次
        }
    };
    private void checkActiveSessions() {
        List<PackageInstaller.SessionInfo> activeSessions = mPackageInstaller.getMySessions();
        LogUtils.d(TAG, "checkActiveSessions: " + activeSessions);
        for (PackageInstaller.SessionInfo session : activeSessions) {
            if (session.isActive() && session.getAppPackageName() != null) {
                int sessionId = session.getSessionId();
                String packageName = session.getAppPackageName();
                float progress = session.getProgress();

                // 如果是新会话，开始跟踪
                if (!mTrackedSessions.containsKey(sessionId)) {
                    mTrackedSessions.put(sessionId, session);
                    onInstallStart(packageName,false);
                }

                // 更新进度
                updateInstallProgress(packageName, (int) progress);

                // 检查是否完成
                if (!session.isActive() && progress >= 1.0f) {
                    onInstallComplete(packageName);
                    mTrackedSessions.remove(sessionId);
                }
            }
        }

        // 清理已完成的会话
        cleanupCompletedSessions();
    }

    private void cleanupCompletedSessions() {
        Iterator<Map.Entry<Integer, PackageInstaller.SessionInfo>> iterator = mTrackedSessions.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, PackageInstaller.SessionInfo> entry = iterator.next();
            PackageInstaller.SessionInfo session = entry.getValue();
            if (!session.isActive() && session.getProgress() >= 1.0f) {
                iterator.remove();
            }
        }
    }

    public void startPolling() {
        mainHandler.post(mPollTask);
    }

    public void stopPolling() {
        mainHandler.removeCallbacks(mPollTask);
        mTrackedSessions.clear();
    }
    public interface InstallListener {
        void onInstallStart(String packageName, boolean isUpdate);
        void onInstallProgress(String packageName, int progress);
        void onInstallComplete(String packageName);
        void onInstallFailed(String packageName);
//        void onDownloadProgress(String packageName, int progress, long totalSize, long downloadedSize);
//        void onDownloadStart(String packageName, String appName, boolean isUpdate);
        void onUninstallComplete(String packageName);


//        void onDownloadComplete(String packageName);
//        void onDownloadFailed(String packageName);

        // 新增：统一状态更新方法
        void onAppStateChanged(AppInfo appInfo);
    }
    public AppInstallBroadCastReceiver(Context context) {
        this.context = context;
        mPackageInstaller = context.getPackageManager().getPackageInstaller();
        registerInstallReceiver();
//        registerSessionCallback();
    }

    // 添加 runOnUiThread 方法
    private void runOnUiThread(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            mainHandler.post(action);
        }
    }

    private void registerSessionCallback() {
        mSessionCallback = new PackageInstaller.SessionCallback() {
            @Override
            public void onCreated(int sessionId) {
                LogUtils.d(TAG, "Session onCreated: " + sessionId);
                // 新会话创建
                PackageInstaller.SessionInfo sessionInfo = mPackageInstaller.getSessionInfo(sessionId);
                if (sessionInfo != null) {
                    LogUtils.d(TAG, "Session created: " + sessionId);
                    onSessionUpdated(sessionInfo);
                    startPolling();
                }
            }

            @Override
            public void onBadgingChanged(int sessionId) {
                // 会话标识改变
                LogUtils.d(TAG, "onBadgingChanged: sessionId=" + sessionId);
//                PackageInstaller.SessionInfo sessionInfo = mPackageInstaller.getSessionInfo(sessionId);
//                if (sessionInfo != null) {
//                    onSessionUpdated(sessionInfo);
//                }
            }

            @Override
            public void onActiveChanged(int sessionId, boolean active) {
                LogUtils.d(TAG, "onActiveChanged: sessionId=" + sessionId);
                // 活跃状态改变
//                PackageInstaller.SessionInfo sessionInfo = mPackageInstaller.getSessionInfo(sessionId);
//                if (sessionInfo != null) {
//                    onSessionUpdated(sessionInfo);
//                }
            }

            @Override
            public void onProgressChanged(int sessionId, float progress) {
                // 进度改变 - 这是最重要的回调
                LogUtils.d(TAG, "onProgressChanged: sessionId=" + sessionId+"Progress: " + progress );
//                PackageInstaller.SessionInfo sessionInfo = mPackageInstaller.getSessionInfo(sessionId);
//                if (sessionInfo != null) {
//                    String packageName = sessionInfo.getAppPackageName();
//                    LogUtils.d(TAG, "Progress: " + progress + " for " + packageName);
//                    updateInstallProgress(packageName, (int) progress);
//                }
            }

            @Override
            public void onFinished(int sessionId, boolean success) {
                // 会话完成
                LogUtils.d(TAG, "onFinished Session: " + sessionId + " success: " + success);

//                PackageInstaller.SessionInfo sessionInfo = mPackageInstaller.getSessionInfo(sessionId);
//                if (sessionInfo != null) {
//                    String packageName = sessionInfo.getAppPackageName();
//                    LogUtils.d(TAG, "onFinished Session finished: " + sessionId + " success: " + success);
//                    if (success) {
//                        onInstallComplete(packageName);
//                    } else {
//                        onInstallFailed(packageName);
//                    }
//                }
            }
        };

        mPackageInstaller.registerSessionCallback(mSessionCallback);
    }

    private void onSessionUpdated(PackageInstaller.SessionInfo sessionInfo) {
        String packageName = sessionInfo.getAppPackageName();
        float progress = sessionInfo.getProgress();

        LogUtils.d(TAG, "Session updated - Package: " + packageName +
                " Progress: " + progress +
                " Active: " + sessionInfo.isActive());

//        updateInstallProgress(packageName, (int) progress);
    }
    private void registerInstallReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);


        filter.addDataScheme("package");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            filter.addAction(PackageInstaller.ACTION_SESSION_COMMITTED);
            filter.addAction(PackageInstaller.ACTION_SESSION_DETAILS);
        }
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            context.registerReceiver(this, filter, Context.RECEIVER_EXPORTED);
//        } else {
            context.registerReceiver(this, filter);
//        }
    }
//    private void handleInstallEvent(Intent intent) {
//        int sessionId = intent.getIntExtra(PackageInstaller.EXTRA_SESSION_ID, -1);
//        if (sessionId == -1) return;
//
//        PackageInstaller.SessionInfo sessionInfo = mPackageInstaller.getSessionInfo(sessionId);
//        if (sessionInfo == null) return;
//
//        String packageName = sessionInfo.getAppPackageName();
//        float progress = sessionInfo.getProgress();
//        boolean isActive = sessionInfo.isActive();
//        boolean isSealed = sessionInfo.isSealed();
//
//        LogUtils.d("InstallMonitor", "Package: " + packageName +
//                " Progress: " + progress +
//                " Active: " + isActive +
//                " Sealed: " + isSealed);
//
//        // 更新 UI 进度
//        updateInstallProgress(packageName, progress);
//
//        if (sessionInfo.isSealed() && !sessionInfo.isActive()) {
//            // 安装完成
//            onInstallComplete(packageName);
//        }
//    }
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;
        
        String packageName = intent.getData().getSchemeSpecificPart();
        LogUtils.d(TAG, "Package action: " + action + " for: " + packageName);
        
        switch (action) {
            case Intent.ACTION_PACKAGE_ADDED:
                if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    onPackageInstalled(packageName);
                }
                break;
                
            case Intent.ACTION_PACKAGE_REPLACED:
                onPackageUpdated(packageName);
                break;
                
            case Intent.ACTION_PACKAGE_REMOVED:
                if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    onPackageRemoved(packageName);
                }
                break;
        }
    }

    public void simulateInstall(String packageName, String appName, boolean isUpdate) {
        onInstallStart(packageName, appName, isUpdate);

        // 模拟安装进度
        new Thread(() -> {
            try {
                for (int progress = 0; progress <= 100; progress += 10) {
                    Thread.sleep(300);
                    updateInstallProgress(packageName, progress);

                    if (progress == 100) {
                        onInstallComplete(packageName);
                    }
                }
            } catch (InterruptedException e) {
                onInstallFailed(packageName);
            }
        }).start();
    }

    // 模拟安装进度（实际应该从应用商店接口获取）
    public void simulateInstallProgress(String packageName, AppInfo appInfo) {
        installingApps.put(packageName, appInfo);
        pendingInstalls.put(packageName, appInfo);
        
        new Thread(() -> {
            try {
                for (int progress = 0; progress <= 100; progress += 10) {
                    Thread.sleep(200);
                    updateInstallProgress(packageName, progress);
                    
                    if (progress == 100) {
                        onInstallComplete(packageName);
                    }
                }
            } catch (InterruptedException e) {
                updateInstallProgress(packageName, -1);
                onInstallFailed(packageName);
            }
        }).start();
    }
    
//    public void updateInstallProgress(String packageName, int progress) {
//        installingApps.put(packageName, progress);
//
//        for (InstallListener listener : listeners) {
//            listener.onInstallProgress(packageName, progress);
//        }
//
//        if (progress == 100) {
//            onInstallComplete(packageName);
//        } else if (progress < 0) {
//            onInstallFailed(packageName);
//        }
//    }
    
    // 添加缺失的方法

    

    
    private void onPackageInstalled(String packageName) {
        Log.i(TAG, "Package installed: " + packageName);
        stopPolling();;
        onInstallComplete(packageName);
    }
    
    private void onPackageUpdated(String packageName) {
        Log.i(TAG, "Package updated: " + packageName);
        // 处理应用更新完成
        stopPolling();;
        onInstallComplete(packageName);
    }
    
    private void onPackageRemoved(String packageName) {
        Log.i(TAG, "onPackageRemoved   removed: " + packageName);
        runOnUiThread(() -> {
            for (InstallListener listener : listeners) {
                listener.onUninstallComplete(packageName);
            }
        });
        installingApps.remove(packageName);
        pendingInstalls.remove(packageName);
    }
    
    public boolean isInstalling(String packageName) {
        return installingApps.containsKey(packageName);
    }
    
    public int getInstallProgress(String packageName) {
        AppInfo appInfo = installingApps.get(packageName);
        return appInfo != null ? appInfo.installProgress : -1;
    }
    
    public void addInstallListener(InstallListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    public void removeInstallListener(InstallListener listener) {
        listeners.remove(listener);
    }
    
    // 重启处理
    public void handleSystemReboot() {
        // 安装中的应用在重启后不显示
        installingApps.clear();
        // 更新中的应用保持原版本
        for (String packageName : pendingInstalls.keySet()) {
            onInstallFailed(packageName);
        }
        pendingInstalls.clear();
    }
    
    public void cleanup() {
        try {
            context.unregisterReceiver(this);
        } catch (Exception e) {
            LogUtils.d(TAG, "Error unregistering receiver"+ e);
        }
    }
    public AppInfo getInstallingApp(String packageName) {
        return installingApps.get(packageName);
    }

    public void putInstallingApp(String packageName, AppInfo appInfo) {
        installingApps.put(packageName, appInfo);
    }

    public void removeInstallingApp(String packageName) {
        installingApps.remove(packageName);
    }

    public boolean containsInstallingApp(String packageName) {
        return installingApps.containsKey(packageName);
    }
    // 修复 onInstallStart 方法
    public void onInstallStart(String packageName, String appName, boolean isUpdate) {
        AppInfo appInfo = new AppInfo(packageName, appName, isUpdate);
        appInfo.installStatus = AppInstallStatus.INSTALLING;
        appInfo.installProgress = 0;

        installingApps.put(packageName, appInfo);

        runOnUiThread(() -> {
            for (InstallListener listener : listeners) {
                listener.onInstallStart(packageName, isUpdate);
            }
        });

        LogUtils.d(TAG, "Install started: " + packageName + ", isUpdate: " + isUpdate);
    }

    // 或者如果接口不需要 appName，可以这样：
    public void onInstallStart(String packageName, boolean isUpdate) {
        Log.i(TAG, "onInstallStart Package installed: " + packageName);
        // 需要从其他地方获取应用名称，或者使用包名作为临时名称
        String appName = packageName; // 临时使用包名，实际应该从应用商店获取

        AppInfo appInfo = new AppInfo(packageName, appName, isUpdate);
        appInfo.installStatus = AppInstallStatus.INSTALLING;
        appInfo.installProgress = 0;

        installingApps.put(packageName, appInfo);

        runOnUiThread(() -> {
            for (InstallListener listener : listeners) {
                listener.onInstallStart(packageName, isUpdate);
            }
        });

        LogUtils.d(TAG, "Install started: " + packageName + ", isUpdate: " + isUpdate);
    }
    // 下载进度更新（修复版本）
    public void onDownloadProgress(String packageName, int progress, long totalSize, long downloadedSize) {
        Log.i(TAG, "onDownloadProgress Package installed: " + packageName);
        AppInfo appInfo = getInstallingApp(packageName);
        if (appInfo != null) {
            appInfo.setDownloadProgress(progress);
            appInfo.totalSize = totalSize;
            appInfo.downloadedSize = downloadedSize;

            notifyAppStateChanged(appInfo);
        }
    }

    // 安装进度更新（修复版本）
    public void updateInstallProgress(String packageName, int progress) {
        Log.i(TAG, "updateInstallProgress  packageName: " + packageName+ "progress="+progress);
        AppInfo appInfo = getInstallingApp(packageName);
        if (appInfo != null) {
            appInfo.setInstallProgress(progress);
            notifyAppStateChanged(appInfo);
        }
    }

    // 统一的状态通知方法
    private void notifyAppStateChanged(AppInfo appInfo) {
        Log.i(TAG, "notifyAppStateChanged Package installed: " + appInfo.packageName);
        runOnUiThread(() -> {
            for (InstallListener listener : listeners) {
                // 检查是否支持新方法，保持向后兼容
                if (listener instanceof EnhancedInstallListener) {
                    ((EnhancedInstallListener) listener).onAppStateChanged(appInfo);
                }
                // 同时调用旧方法保持兼容
                listener.onInstallProgress(appInfo.packageName, appInfo.installProgress);
            }
        });
    }

    // 增强的监听器接口（可选）
    public interface EnhancedInstallListener extends InstallListener {
        void onAppStateChanged(AppInfo appInfo);
    }


    // 下载开始方法（修复版本）
//    public void onDownloadStart(String packageName, String appName, boolean isUpdate) {
//        AppInfo appInfo = new AppInfo(packageName, appName, isUpdate);
//        appInfo.setDownloadProgress(0); // 初始化为下载状态
//
//        putInstallingApp(packageName, appInfo);
//
//        runOnUiThread(() -> {
//            for (InstallListener listener : listeners) {
//                listener.onDownloadStart(packageName, appName, isUpdate);
//            }
//            // 同时通知状态变化
//            notifyAppStateChanged(appInfo);
//        });
//    }

    // 安装完成方法（修复版本）
    public void onInstallComplete(String packageName) {
        Log.i(TAG, "onInstallComplete Install complete: " + packageName);
        AppInfo appInfo = getInstallingApp(packageName);

        if (appInfo != null) {
            appInfo.installStatus = AppInstallStatus.SUCCESS;
            appInfo.installProgress = 100;
        }

        runOnUiThread(() -> {
            for (InstallListener listener : listeners) {
                listener.onInstallComplete(packageName);
                // 通知最终状态
                if (appInfo != null) {
                    notifyAppStateChanged(appInfo);
                }
            }
        });

        removeInstallingApp(packageName);
        pendingInstalls.remove(packageName);
    }

    // 安装失败方法（修复版本）
    public void onInstallFailed(String packageName) {
        Log.i(TAG, "onInstallFailed Install failed: " + packageName);
        AppInfo appInfo = getInstallingApp(packageName);

        if (appInfo != null) {
            appInfo.setInstallFailed();
        }

        runOnUiThread(() -> {
            for (InstallListener listener : listeners) {
                listener.onInstallFailed(packageName);
                // 通知失败状态
                if (appInfo != null) {
                    notifyAppStateChanged(appInfo);
                }
            }
        });

        removeInstallingApp(packageName);
        pendingInstalls.remove(packageName);
    }
}