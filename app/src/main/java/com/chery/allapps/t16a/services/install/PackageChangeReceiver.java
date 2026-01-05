package com.chery.allapps.t16a.services.install;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.chery.allapps.t16a.utils.LogUtils;

public class PackageChangeReceiver extends BroadcastReceiver {
    private static final String TAG = "PackageChangeReceiver";
    private InstallCallback mCallback;
    
    public void setInstallCallback(InstallCallback callback) {
        mCallback = callback;
    }
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null) return;
        
        String packageName = intent.getData() != null ? 
            intent.getData().getSchemeSpecificPart() : null;
        if (packageName == null) return;
        
        LogUtils.d(TAG, "Package change: " + action + ", package: " + packageName);
        
        switch (action) {
            case Intent.ACTION_PACKAGE_ADDED:
                if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    // 全新安装完成
                    onPackageAdded(packageName);
                }
                break;
                
            case Intent.ACTION_PACKAGE_REPLACED:
                // 更新完成
                onPackageReplaced(packageName);
                break;
                
            case Intent.ACTION_PACKAGE_REMOVED:
                if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                    // 正在更新（先移除旧版本）
                    onPackageUpdating(packageName);
                }
                break;
        }
    }
    
    private void onPackageAdded(String packageName) {
        LogUtils.d(TAG, "Package installed: " + packageName);
        // 安装完成处理
    }
    
    private void onPackageReplaced(String packageName) {
        LogUtils.d(TAG, "Package updated: " + packageName);
        // 更新完成处理
    }
    
    private void onPackageUpdating(String packageName) {
        LogUtils.d(TAG, "Package updating: " + packageName);
        // 开始更新处理
    }
}