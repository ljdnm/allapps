package com.chery.allapps.t16a.bean;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;

import com.chery.allapps.t16a.services.install.AppInstallMonitor;
import com.chery.allapps.t16a.services.install.InstallCallback;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LauncherAppWidget extends LinearLayout {
    private static final String TAG = "LauncherAppWidget";
    private AppInstallMonitor mInstallMonitor;
    private Map<String, AppItemView> mAppIcons = new ConcurrentHashMap<>();
    private Handler mMainHandler;

    public LauncherAppWidget(Context context) {
        super(context);
        init();
    }
    
    private void init() {
        mInstallMonitor = new AppInstallMonitor(getContext());
        mMainHandler = new Handler(Looper.getMainLooper());
        setupInstallCallbacks();

    }

    // 需要实现的方法
    private void runOnUiThread(Runnable action) {
        mMainHandler.post(action);
    }
    private void setupInstallCallbacks() {
        mInstallMonitor.setInstallCallback(new InstallCallback() {
            @Override
            public void onInstallStart(String packageName, boolean isUpdate) {
                // 创建或更新安装中图标
                AppInfo info = new AppInfo();
                info.packageName = packageName;
                info.isUpdate = isUpdate;
                info.installProgress = 0;
                addOrUpdateInstallingIcon(info);
            }

            @Override
            public void onInstallProgress(String packageName, int progress) {
                // 更新安装进度
                AppInfo info = new AppInfo();
                info.packageName = packageName;
                info.installProgress = progress;
                updateInstallProgress(info);
            }

            @Override
            public void onInstallSuccess(String packageName) {
                // 安装成功处理
                onInstallComplete(packageName, true);
            }

            @Override
            public void onInstallFailed(String packageName) {
                // 安装失败处理
                onInstallComplete(packageName, false);
            }

//            @Override
//            public void onAppInstalling(AppInstallInfo info) {
//                addOrUpdateInstallingIcon(info);
//            }
//
//            @Override
//            public void onAppProgressUpdate(AppInstallInfo info) {
//                updateInstallProgress(info);
//            }
//
//            @Override
//            public void onAppInstallSuccess(String packageName) {
//                onInstallComplete(packageName, true);
//            }
//
//            @Override
//            public void onAppInstallFailed(String packageName) {
//                onInstallComplete(packageName, false);
//            }
        });
    }
    
    private void addOrUpdateInstallingIcon(AppInfo info) {
        runOnUiThread(() -> {
            AppItemView iconView = mAppIcons.get(info.packageName);
            if (iconView == null) {
                iconView = createInstallingIcon(info);
                mAppIcons.put(info.packageName, iconView);
                addView(iconView);
            } else {
                updateInstallingIcon(iconView, info);
            }
        });
    }
    
    private AppItemView createInstallingIcon(AppInfo info) {
        AppItemView iconView = new AppItemView(getContext());
        
        // 设置应用图标（如果有缓存或默认图标）
        iconView.setAppIcon(getDefaultInstallingIcon());
        
        // 设置进度条
        iconView.setProgressBarVisible(true);
        iconView.setProgress(info.installProgress);
        
        // 设置点击事件
        iconView.setOnClickListener(v -> {
            showInstallingToast(info);
        });
        
        return iconView;
    }
    
    private void updateInstallProgress(AppInfo info) {
        runOnUiThread(() -> {
            AppItemView iconView = mAppIcons.get(info.packageName);
            if (iconView != null) {
                iconView.setProgress(info.installProgress);
            }
        });
    }
    
    private void onInstallComplete(String packageName, boolean success) {
        runOnUiThread(() -> {
            AppItemView iconView = mAppIcons.get(packageName);
            if (iconView != null) {
                if (success) {
                    // 安装成功：高亮显示，移除进度条
                    iconView.setProgressBarVisible(false);
                    iconView.highlightIcon();
                    
                    // 更新点击事件为正常启动
                    updateIconToNormal(packageName, iconView);
                } else {
                    // 安装失败：移除图标
                    removeView(iconView);
                    mAppIcons.remove(packageName);
                }
            }
        });
    }
    
    private void showInstallingToast(AppInfo info) {
        String message = "应用正在安装中，请完成后再试";
        LogUtils.d(TAG, message);
    }

    private void updateInstallingIcon(AppItemView iconView, AppInfo info) {
        iconView.setProgress(info.installProgress);
        iconView.setAppName(info.title);
    }

    private Drawable getDefaultInstallingIcon() {
        // 返回默认的安装中图标
        return getContext().getResources().getDrawable(android.R.drawable.ic_menu_upload);
    }

    private void updateIconToNormal(String packageName, AppItemView iconView) {
        // 更新点击事件为正常启动应用
        iconView.setOnClickListener(v -> {
            try {
                Intent launchIntent = getContext().getPackageManager().getLaunchIntentForPackage(packageName);
                if (launchIntent != null) {
                    getContext().startActivity(launchIntent);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}