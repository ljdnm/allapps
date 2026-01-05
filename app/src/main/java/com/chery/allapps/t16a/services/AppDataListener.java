package com.chery.allapps.t16a.services;

import com.chery.allapps.t16a.bean.AppInfo;

import java.util.List;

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
