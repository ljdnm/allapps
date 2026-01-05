// AppCenterService.java
package com.chery.allapps.t16a.appcenter;

import android.content.Context;

import com.chery.allapps.t16a.utils.LogUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 模拟应用中心的接口
public class AppCenterService {
    private static final String TAG = "AppCenterService";
    private static AppCenterService instance;
    
    private Context context;
    private boolean isConnected = false;
    private Map<String, AppCenterCallback> callbacks = new HashMap<>();
    private Map<String, AppCenterAppInfo> downloadingApps = new HashMap<>();
    
    public static AppCenterService getInstance() {
        if (instance == null) {
            synchronized (AppCenterService.class) {
                if (instance == null) {
                    instance = new AppCenterService();
                }
            }
        }
        return instance;
    }
    
    public void init(Context context, ConnectionCallback connectionCallback) {
        this.context = context.getApplicationContext();
        
        // 模拟连接过程
        new android.os.Handler().postDelayed(() -> {
            isConnected = true;
            LogUtils.d(TAG, "AppCenterService connected");
            if (connectionCallback != null) {
                connectionCallback.onConnected(true);
            }
        }, 1000);
    }
    
    // 获取应用信息（单个应用状态）
    public void getAppInfo(String packageName, AppCenterCallback callback) {
        if (!isConnected) {
            LogUtils.d(TAG, "AppCenterService not connected");
            return;
        }
        
        callbacks.put(packageName, callback);
        LogUtils.d(TAG, "Getting app info for: " + packageName);
        
        // 模拟从应用中心获取信息
        simulateAppInfoCallback(packageName);
    }
    
    // 获取应用列表
    public void getAppList(AppListCallback callback) {
        if (!isConnected) {
            LogUtils.d(TAG, "AppCenterService not connected");
            return;
        }
        
        LogUtils.d(TAG, "Getting app list");
        
        // 模拟从应用中心获取应用列表
        simulateAppListCallback(callback);
    }
    
    // 开始下载/更新应用
    public void downloadApp(String packageName, String appName, boolean isUpdate) {
        if (!isConnected) {
            LogUtils.d(TAG, "AppCenterService not connected");
            return;
        }
        
        LogUtils.d(TAG, "Starting download: " + packageName + ", isUpdate: " + isUpdate);
        
        // 创建下载中的应用信息
        AppCenterAppInfo appInfo = new AppCenterAppInfo();
        appInfo.setPackageName(packageName);
        appInfo.setSoftwareName(appName);
        appInfo.setStatus(AppCenterAppInfo.STATUS_DOWNLOADING);
        appInfo.setProgress(0);
        
        downloadingApps.put(packageName, appInfo);
        
        // 模拟下载进度
        simulateDownloadProgress(packageName);
    }
    
    // 取消下载
    public void cancelDownload(String packageName) {
        AppCenterAppInfo appInfo = downloadingApps.get(packageName);
        if (appInfo != null) {
            appInfo.setStatus(AppCenterAppInfo.STATUS_CANCELED);
            appInfo.setProgress(0);
            notifyAppInfoUpdate(appInfo);
            downloadingApps.remove(packageName);
        }
    }
    
    private void simulateAppInfoCallback(String packageName) {
        new android.os.Handler().postDelayed(() -> {
            AppCenterAppInfo appInfo = new AppCenterAppInfo();
            appInfo.setPackageName(packageName);
            appInfo.setSoftwareName("Test App");
            appInfo.setSoftwareIcon("http://example.com/icon.png");
            
            // 检查是否在下载中
            AppCenterAppInfo downloading = downloadingApps.get(packageName);
            if (downloading != null) {
                appInfo.setStatus(downloading.getStatus());
                appInfo.setProgress(downloading.getProgress());
            } else {
                appInfo.setStatus(AppCenterAppInfo.STATUS_SUCCESS);
                appInfo.setProgress(100);
            }
            
            notifyAppInfoUpdate(appInfo);
        }, 500);
    }
    
    private void simulateAppListCallback(AppListCallback callback) {
        new android.os.Handler().postDelayed(() -> {
            List<AppCenterAppInfo> appList = new ArrayList<>();
            
            // 模拟一些应用
            for (int i = 1; i <= 5; i++) {
                AppCenterAppInfo appInfo = new AppCenterAppInfo();
                appInfo.setSoftwareId("app_" + i);
                appInfo.setSoftwareName("应用 " + i);
                appInfo.setPackageName("com.example.app" + i);
                appInfo.setSoftwareIcon("http://example.com/icon" + i + ".png");
                appInfo.setStatus(AppCenterAppInfo.STATUS_SUCCESS);
                appInfo.setProgress(100);
                appList.add(appInfo);
            }
            
            // 添加下载中的应用
            for (AppCenterAppInfo downloading : downloadingApps.values()) {
                appList.add(downloading);
            }
            
            if (callback != null) {
                callback.onAppListReceived(appList);
            }
        }, 1000);
    }
    
    private void simulateDownloadProgress(String packageName) {
        new Thread(() -> {
            try {
                for (int progress = 0; progress <= 100; progress += 10) {
                    Thread.sleep(500);
                    
                    AppCenterAppInfo appInfo = downloadingApps.get(packageName);
                    if (appInfo == null) break;
                    
                    appInfo.setProgress(progress);
                    
                    if (progress == 100) {
                        appInfo.setStatus(AppCenterAppInfo.STATUS_SUCCESS);
                        notifyAppInfoUpdate(appInfo);
                        downloadingApps.remove(packageName);
                        break;
                    } else {
                        notifyAppInfoUpdate(appInfo);
                    }
                }
            } catch (InterruptedException e) {
                AppCenterAppInfo appInfo = downloadingApps.get(packageName);
                if (appInfo != null) {
                    appInfo.setStatus(AppCenterAppInfo.STATUS_FAILED);
                    appInfo.setProgress(0);
                    notifyAppInfoUpdate(appInfo);
                    downloadingApps.remove(packageName);
                }
            }
        }).start();
    }
    
    private void notifyAppInfoUpdate(AppCenterAppInfo appInfo) {
        AppCenterCallback callback = callbacks.get(appInfo.getPackageName());
        if (callback != null) {
            callback.onAppInfoReceived(appInfo);
        }
    }
    
    public interface ConnectionCallback {
        void onConnected(boolean isConnected);
    }
    
    public interface AppCenterCallback {
        void onAppInfoReceived(AppCenterAppInfo appInfo);
    }
    
    public interface AppListCallback {
        void onAppListReceived(List<AppCenterAppInfo> appList);
    }
}