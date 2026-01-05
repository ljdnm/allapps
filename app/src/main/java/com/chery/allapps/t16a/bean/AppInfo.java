package com.chery.allapps.t16a.bean;

import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;

public class AppInfo {
    // 基本信息
    public String packageName;
    public String className;
    public String title;
    public Drawable icon;
    public String softwareIcon;//从应用商店里下载时的图片从这个网址上来
    public boolean isSystemApp;
    public long installTime;
    public boolean hasNewMessage;

    // 安装/更新状态
    public int installProgress; // 0-100
    public boolean isInstalling;
    public int installStatus=-2; // 状态：下载中、安装中、成功、失败等
    public boolean isUpdate; // 是否是更新操作
    public String versionName;
    public int versionCode;

    // 下载相关（仅在安装/更新时使用）
    public int downloadProgress;
    public long totalSize;
    public long downloadedSize;

    // 桌面布局相关
    public int container = -100;
    public int screen;
    public int cellX;
    public int cellY;
    public int spanX = 1;
    public int spanY = 1;

    public UserHandle userHandle;

    public AppInfo() {
        this.userHandle = android.os.Process.myUserHandle();
    }

    public AppInfo(String packageName, String title, boolean isUpdate) {
        this();
        this.packageName = packageName;
        this.title = title;
        this.isUpdate = isUpdate;
        this.installStatus = isUpdate ? AppInstallStatus.INSTALLING : AppInstallStatus.DOWNLOADING;
        this.installProgress = 0;
        this.downloadProgress = 0;
        this.installTime = System.currentTimeMillis();
    }

    public ComponentName getComponentName() {
        return new ComponentName(packageName, className);
    }

    public Intent getIntent() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setComponent(getComponentName());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        return intent;
    }

    public boolean isOnScreen(int targetScreen) {
        return screen == targetScreen;
    }

    public String getPositionKey() {
        return screen + "_" + cellX + "_" + cellY;
    }

    // 安装状态管理方法
    public boolean isDownloading() {
        return installStatus == AppInstallStatus.DOWNLOADING;
    }

    public boolean isInstalling() {
        return installStatus == AppInstallStatus.INSTALLING;
    }

    public boolean isInstallComplete() {
        return installStatus == AppInstallStatus.SUCCESS;
    }

    public boolean isInstallFailed() {
        return installStatus == AppInstallStatus.FAILED;
    }

    public void setDownloadProgress(int progress) {
        this.downloadProgress = progress;
        this.installStatus = AppInstallStatus.DOWNLOADING;
    }

    public void setInstallProgress(int progress) {
        this.installProgress = progress;
        this.installStatus = AppInstallStatus.INSTALLING;
        if (progress >= 100) {
            this.installStatus = AppInstallStatus.SUCCESS;
        }
    }

    public void setInstallFailed() {
        this.installStatus = AppInstallStatus.FAILED;
        this.installProgress = 0;
        this.downloadProgress = 0;
    }

    public String getInstallStatusText() {
        if (isDownloading()) {
            return "下载中 " + downloadProgress + "%";
        } else if (isInstalling()) {
            return "安装中 " + installProgress + "%";
        } else if (isInstallComplete()) {
            return "安装成功";
        } else if (isInstallFailed()) {
            return "安装失败";
        }
        return "";
    }
}