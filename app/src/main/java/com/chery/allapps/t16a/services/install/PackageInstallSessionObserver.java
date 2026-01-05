package com.chery.allapps.t16a.services.install;

import android.content.Context;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PackageInstallSessionObserver {
    private Context mContext;
    private PackageInstaller mPackageInstaller;
    private Map<Integer, AppInfo> mActiveSessions = new ConcurrentHashMap<>();
    private InstallCallback mCallback;
    
    public PackageInstallSessionObserver(Context context) {
        mContext = context;
        mPackageInstaller = context.getPackageManager().getPackageInstaller();
        startMonitoring();
    }
    
    private void startMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 获取当前活跃的安装会话
            List<PackageInstaller.SessionInfo> sessions = mPackageInstaller.getMySessions();
            for (PackageInstaller.SessionInfo session : sessions) {
                if (session.isActive()) {
                    addInstallSession(session);
                }
            }
            
            // 定期检查会话状态
            startSessionMonitor();
        }
    }
    
    private void addInstallSession(PackageInstaller.SessionInfo session) {
        AppInfo info = new AppInfo();
        info.packageName = session.getAppPackageName();
        info.installProgress = (int) (session.getProgress() * 100);
        info.installStatus = AppInstallStatus.INSTALLING;
        info.installTime = System.currentTimeMillis();
        info.isUpdate = isPackageExist(info.packageName);
        
        mActiveSessions.put(session.getSessionId(), info);
        
        // 通知 Launcher 更新 UI
        notifyAppInstalling(info);
    }
    
    private void startSessionMonitor() {
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable sessionChecker = new Runnable() {
            @Override
            public void run() {
                checkSessionsProgress();
                handler.postDelayed(this, 1000); // 每秒检查一次进度
            }
        };
        handler.post(sessionChecker);
    }
    
    private void checkSessionsProgress() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            List<PackageInstaller.SessionInfo> sessions = mPackageInstaller.getMySessions();
            for (PackageInstaller.SessionInfo session : sessions) {
                AppInfo info = mActiveSessions.get(session.getSessionId());
                if (info != null && session.isActive()) {
                    // 更新进度
                    info.installProgress = (int) (session.getProgress() * 100);
                    notifyAppProgressUpdate(info);
                }
            }
        }
    }
    
    private boolean isPackageExist(String packageName) {
        try {
            mContext.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }


    public void setInstallCallback(InstallCallback callback) {
        mCallback = callback;
    }
    private void notifyAppProgressUpdate(AppInfo info) {
        // 通知UI更新进度
        if (mCallback != null) {
            mCallback.onInstallProgress(info.packageName, info.installProgress);
        }
    }

    private void notifyAppInstalling(AppInfo info) {
        // 通知UI开始安装
        if (mCallback != null) {
            mCallback.onInstallStart(info.packageName, info.isUpdate);
        }
    }
}