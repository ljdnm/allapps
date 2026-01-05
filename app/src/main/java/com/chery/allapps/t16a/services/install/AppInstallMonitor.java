package com.chery.allapps.t16a.services.install;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;
import com.chery.allapps.t16a.bean.AppItemView;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AppInstallMonitor {
    private static final String TAG = "AppInstallMonitor";
    private Context mContext;
    private PackageManager mPackageManager;
    private Map<String, AppInfo> mInstallingApps = new ConcurrentHashMap<>();

    private PackageInstallMonitor mInstallMonitor;
    private PackageChangeReceiver mPackageReceiver;
    private Map<String, AppItemView> mInstallingIcons = new ConcurrentHashMap<>();
    private Handler mMainHandler;
    private InstallCallback mInstallCallback;

    public AppInstallMonitor(Context context) {
        mContext = context.getApplicationContext();
        mPackageManager = mContext.getPackageManager();
        mMainHandler = new Handler(Looper.getMainLooper());
        mPackageReceiver = new PackageChangeReceiver();

        initInstallMonitor();
        registerReceivers();

        // 检查重启后的状态
        InstallStateManager stateManager = new InstallStateManager();
        stateManager.checkAfterReboot(mContext);
    }

    public void setInstallCallback(InstallCallback callback) {
        mInstallCallback = callback;
    }

    private void initInstallMonitor() {
        mInstallMonitor = new PackageInstallMonitor(mContext);
        mInstallMonitor.setInstallCallback(new InstallCallback() {
            @Override
            public void onInstallStart(String packageName, boolean isUpdate) {
                runOnUiThread(() -> showInstallingIcon(packageName, isUpdate));
            }

            @Override
            public void onInstallProgress(String packageName, int progress) {
                runOnUiThread(() -> updateInstallProgress(packageName, progress));
            }

            @Override
            public void onInstallSuccess(String packageName) {
                runOnUiThread(() -> onInstallComplete(packageName, true));
            }

            @Override
            public void onInstallFailed(String packageName) {
                runOnUiThread(() -> onInstallComplete(packageName, false));
            }
        });
    }

    private void registerReceivers() {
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

        mPackageReceiver.setInstallCallback(new InstallCallback() {
            @Override
            public void onInstallStart(String packageName, boolean isUpdate) {
                // 通过PackageInstallMonitor处理
            }

            @Override
            public void onInstallProgress(String packageName, int progress) {
                // 通过PackageInstallMonitor处理
            }

            @Override
            public void onInstallSuccess(String packageName) {
                runOnUiThread(() -> onPackageInstalled(packageName));
            }

            @Override
            public void onInstallFailed(String packageName) {
                runOnUiThread(() -> onPackageInstallFailed(packageName));
            }
        });

        mContext.registerReceiver(mPackageReceiver, filter);
    }

    // 下载进度回调（由应用中心调用）
    public void onDownloadProgress(String packageName, int progress, long totalSize, long downloadedSize) {
        runOnUiThread(() -> updateDownloadProgress(packageName, progress, totalSize, downloadedSize));
    }

    // 下载开始
    public void onDownloadStart(String packageName, String appName, boolean isUpdate) {
        runOnUiThread(() -> startDownload(packageName, appName, isUpdate));
    }

    // 下载完成，开始安装
    public void onDownloadComplete(String packageName) {
        runOnUiThread(() -> startInstallation(packageName));
    }

    // 下载失败
    public void onDownloadFailed(String packageName) {
        runOnUiThread(() -> onDownloadFail(packageName));
    }

    private void startDownload(String packageName, String appName, boolean isUpdate) {
        AppInfo info = new AppInfo(packageName, appName, isUpdate);
        info.downloadProgress = AppInstallStatus.DOWNLOADING;
        mInstallingApps.put(packageName, info);

        showInstallingIcon(packageName, isUpdate);

        if (mInstallCallback != null) {
            mInstallCallback.onInstallStart(packageName, isUpdate);
        }
    }

    private void updateDownloadProgress(String packageName, int progress, long totalSize, long downloadedSize) {
        AppInfo info = mInstallingApps.get(packageName);
        if (info != null) {
            info.downloadProgress = progress;
            info.totalSize = totalSize;
            info.downloadedSize = downloadedSize;

            AppItemView iconView = mInstallingIcons.get(packageName);
            if (iconView != null) {
                iconView.setDownloadProgress(progress);
            }

            if (mInstallCallback != null) {
                mInstallCallback.onInstallProgress(packageName, progress);
            }
        }
    }

    private void startInstallation(String packageName) {
        AppInfo info = mInstallingApps.get(packageName);
        if (info != null) {
            info.installStatus = AppInstallStatus.INSTALLING;
            info.installProgress= 0;

            AppItemView iconView = mInstallingIcons.get(packageName);
            if (iconView != null) {
                iconView.setProgress(0);
                iconView.setProgressBarVisible(true);
            }
        }
    }

    private void onDownloadFail(String packageName) {
        AppInfo info = mInstallingApps.remove(packageName);
        if (info != null) {
            AppItemView iconView = mInstallingIcons.remove(packageName);
            if (iconView != null) {
                if (info.isUpdate) {
                    // 更新下载失败：保留原图标
                    iconView.showInstallFailed(true);
                } else {
                    // 安装下载失败：移除图标
                    removeIconFromLauncher(iconView);
                }
            }

            if (mInstallCallback != null) {
                mInstallCallback.onInstallFailed(packageName);
            }
        }
    }

    private void showInstallingIcon(String packageName, boolean isUpdate) {
        AppInfo info = mInstallingApps.get(packageName);
        if (info == null) return;

        AppItemView iconView = mInstallingIcons.get(packageName);
        if (iconView == null) {
            iconView = createInstallingIcon(info);
            mInstallingIcons.put(packageName, iconView);
            addIconToLauncher(iconView);
        }

        iconView.setInstallState(true);
        LogUtils.d(TAG, "Show installing icon: " + packageName + ", isUpdate: " + isUpdate);
    }

    private AppItemView createInstallingIcon(AppInfo info) {
        AppItemView iconView = new AppItemView(mContext);
        iconView.setAppName(info.title);
        // 设置默认图标或从缓存获取
        // iconView.setAppIcon(getAppIcon(info.packageName));
        iconView.setProgressBarVisible(true);

        iconView.setOnClickListener(v -> {
            showInstallingToast(info);
        });

        return iconView;
    }

    private void updateInstallProgress(String packageName, int progress) {
        AppInfo info = mInstallingApps.get(packageName);
        if (info != null) {
            info.installProgress = progress;
            info.installStatus = AppInstallStatus.INSTALLING;
        }

        AppItemView iconView = mInstallingIcons.get(packageName);
        if (iconView != null) {
            iconView.setProgress(progress);
        }

        LogUtils.d(TAG, "Update install progress: " + packageName + ", progress: " + progress);
    }

    private void onInstallComplete(String packageName, boolean success) {
        AppInfo info = mInstallingApps.remove(packageName);
        AppItemView iconView = mInstallingIcons.remove(packageName);

        if (iconView != null) {
            if (success) {
                iconView.showInstallSuccess();
                updateIconToNormal(packageName, iconView);
            } else {
                handleInstallFailed(packageName, iconView);
            }
        }

        LogUtils.d(TAG, "Install complete: " + packageName + ", success: " + success);
    }

    private void onPackageInstalled(String packageName) {
        // 包安装完成处理
        LogUtils.d(TAG, "Package installed: " + packageName);
    }

    private void onPackageInstallFailed(String packageName) {
        // 包安装失败处理
        LogUtils.d(TAG, "Package install failed: " + packageName);
    }

    private void handleInstallFailed(String packageName, AppItemView iconView) {
        boolean isUpdate = isPackageInstalled(packageName);
        iconView.showInstallFailed(isUpdate);

        if (!isUpdate) {
            removeIconFromLauncher(iconView);
        }
    }

    private void showInstallingToast(AppInfo info) {
        String message = "应用正在安装中，请完成后再试";
        // Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
        LogUtils.d(TAG, "Toast: " + message);
    }

    // 需要实现的方法
    private void runOnUiThread(Runnable action) {
        mMainHandler.post(action);
    }

    private void addIconToLauncher(AppItemView iconView) {
        // 实现添加到Launcher的逻辑
    }

    private void removeIconFromLauncher(AppItemView iconView) {
        // 实现从Launcher移除图标的逻辑
    }

    private void updateIconToNormal(String packageName, AppItemView iconView) {
        // 更新图标为正常状态，设置点击启动应用
        iconView.setOnClickListener(v -> {
            launchApp(packageName);
        });
    }

    private void launchApp(String packageName) {
        try {
            Intent launchIntent = mContext.getPackageManager().getLaunchIntentForPackage(packageName);
            if (launchIntent != null) {
                mContext.startActivity(launchIntent);
            }
        } catch (Exception e) {
            LogUtils.d(TAG, "Launch app failed: " + packageName+e);
        }
    }

    private boolean isPackageInstalled(String packageName) {
        try {
            mContext.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public void destroy() {
        if (mInstallMonitor != null) {
            mInstallMonitor.destroy();
        }
        try {
            mContext.unregisterReceiver(mPackageReceiver);
        } catch (Exception e) {
            LogUtils.d(TAG, "Unregister receiver failed"+e);
        }
    }
}