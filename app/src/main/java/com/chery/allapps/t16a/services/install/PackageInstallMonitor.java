package com.chery.allapps.t16a.services.install;

import android.content.Context;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import com.chery.allapps.t16a.utils.LogUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PackageInstallMonitor {
    private static final String TAG = "PackageInstallMonitor";
    private Context mContext;
    private PackageInstaller mPackageInstaller;
    private Map<Integer, InstallSession> mActiveSessions = new ConcurrentHashMap<>();
    private InstallCallback mCallback;
    private Handler mHandler;

    public static class InstallSession {
        public String packageName;
        public int sessionId;
        public int progress;
        public boolean isUpdate;
        public long createTime;
    }

    public PackageInstallMonitor(Context context) {
        mContext = context.getApplicationContext();
        mPackageInstaller = mContext.getPackageManager().getPackageInstaller();
        mHandler = new Handler(Looper.getMainLooper());
        startMonitoring();
    }

    public void setInstallCallback(InstallCallback callback) {
        mCallback = callback;
    }

    public InstallCallback getInstallCallback() {
        return mCallback;
    }

    private void startMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mPackageInstaller.registerSessionCallback(mSessionCallback);
            checkExistingSessions();
            startProgressPolling();
        }
    }

    private PackageInstaller.SessionCallback mSessionCallback = new PackageInstaller.SessionCallback() {
        @Override
        public void onCreated(int sessionId) {
            LogUtils.d(TAG, "Session created: " + sessionId);
        }

        @Override
        public void onBadgingChanged(int sessionId) {
            LogUtils.d(TAG, "Session badging changed: " + sessionId);
        }

        @Override
        public void onActiveChanged(int sessionId, boolean active) {
            LogUtils.d(TAG, "Session active changed: " + sessionId + ", active: " + active);
            if (active) {
                PackageInstaller.SessionInfo session = getSessionInfo(sessionId);
                if (session != null) {
                    addInstallSession(session);
                }
            }
        }

        @Override
        public void onProgressChanged(int sessionId, float progress) {
            handleProgressChanged(sessionId, progress);
        }

        @Override
        public void onFinished(int sessionId, boolean success) {
            handleSessionFinished(sessionId, success);
        }
    };

    private void checkExistingSessions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            List<PackageInstaller.SessionInfo> sessions = mPackageInstaller.getMySessions();
            for (PackageInstaller.SessionInfo session : sessions) {
                if (session.isActive()) {
                    addInstallSession(session);
                }
            }
        }
    }

    private void startProgressPolling() {
        mHandler.postDelayed(mProgressChecker, 1000);
    }

    private Runnable mProgressChecker = new Runnable() {
        @Override
        public void run() {
            checkSessionsProgress();
            mHandler.postDelayed(this, 1000);
        }
    };

    private void checkSessionsProgress() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            List<PackageInstaller.SessionInfo> sessions = mPackageInstaller.getMySessions();
            for (PackageInstaller.SessionInfo session : sessions) {
                InstallSession installSession = mActiveSessions.get(session.getSessionId());
                if (installSession != null && session.isActive()) {
                    float progress = session.getProgress();
                    if (installSession.progress != (int)(progress * 100)) {
                        handleProgressChanged(session.getSessionId(), progress);
                    }
                }
            }
        }
    }

    private void addInstallSession(PackageInstaller.SessionInfo session) {
        String packageName = session.getAppPackageName();
        if (packageName == null) return;

        boolean isUpdate = isPackageInstalled(packageName);

        InstallSession installSession = new InstallSession();
        installSession.sessionId = session.getSessionId();
        installSession.packageName = packageName;
        installSession.progress = (int) (session.getProgress() * 100);
        installSession.isUpdate = isUpdate;
        installSession.createTime = System.currentTimeMillis();

        mActiveSessions.put(session.getSessionId(), installSession);

        if (mCallback != null) {
            mCallback.onInstallStart(packageName, isUpdate);
            mCallback.onInstallProgress(packageName, installSession.progress);
        }

        LogUtils.d(TAG, "Add install session: " + packageName +
                ", isUpdate: " + isUpdate + ", progress: " + installSession.progress);
    }

    private void handleProgressChanged(int sessionId, float progress) {
        InstallSession installSession = mActiveSessions.get(sessionId);
        if (installSession != null) {
            int newProgress = (int) (progress * 100);
            if (installSession.progress != newProgress) {
                installSession.progress = newProgress;

                if (mCallback != null) {
                    mCallback.onInstallProgress(installSession.packageName, newProgress);
                }

                LogUtils.d(TAG, "Progress changed: " + installSession.packageName +
                        ", progress: " + newProgress);
            }
        }
    }

    private void handleSessionFinished(int sessionId, boolean success) {
        InstallSession installSession = mActiveSessions.remove(sessionId);
        if (installSession != null) {
            if (mCallback != null) {
                if (success) {
                    mCallback.onInstallSuccess(installSession.packageName);
                } else {
                    mCallback.onInstallFailed(installSession.packageName);
                }
            }

            LogUtils.d(TAG, "Install finished: " + installSession.packageName +
                    ", success: " + success);
        }
    }

    private PackageInstaller.SessionInfo getSessionInfo(int sessionId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            List<PackageInstaller.SessionInfo> sessions = mPackageInstaller.getMySessions();
            for (PackageInstaller.SessionInfo session : sessions) {
                if (session.getSessionId() == sessionId) {
                    return session;
                }
            }
        }
        return null;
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            mPackageInstaller.unregisterSessionCallback(mSessionCallback);
        }
        mHandler.removeCallbacks(mProgressChecker);
    }
}