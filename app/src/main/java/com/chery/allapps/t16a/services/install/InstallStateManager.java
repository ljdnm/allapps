package com.chery.allapps.t16a.services.install;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.chery.allapps.t16a.utils.LogUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class InstallStateManager {
    private static final String TAG = "InstallStateManager";
    private static final String PREF_INSTALL_STATE = "install_state_prefs";
    private static final String KEY_ACTIVE_SESSIONS = "active_sessions";

    public void checkAfterReboot(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_INSTALL_STATE, Context.MODE_PRIVATE);
        String sessionsJson = prefs.getString(KEY_ACTIVE_SESSIONS, "{}");

        Map<String, InstallSessionInfo> savedSessions = parseSessionsJson(sessionsJson);

        for (InstallSessionInfo sessionInfo : savedSessions.values()) {
            if (sessionInfo.isUpdate) {
                restoreUpdateIcon(context, sessionInfo.packageName);
            } else {
                removeInstallIcon(context, sessionInfo.packageName);
            }
        }

        clearAllSessions(context);
    }

    public void saveActiveSessions(Context context, Map<Integer, PackageInstallMonitor.InstallSession> activeSessions) {
        Map<String, InstallSessionInfo> sessionInfos = new HashMap<>();
        for (PackageInstallMonitor.InstallSession session : activeSessions.values()) {
            InstallSessionInfo info = new InstallSessionInfo();
            info.packageName = session.packageName;
            info.isUpdate = session.isUpdate;
            info.createTime = session.createTime;
            sessionInfos.put(session.packageName, info);
        }

        String json = new Gson().toJson(sessionInfos);
        SharedPreferences prefs = context.getSharedPreferences(PREF_INSTALL_STATE, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_ACTIVE_SESSIONS, json).apply();
    }

    private Map<String, InstallSessionInfo> parseSessionsJson(String json) {
        try {
            Type type = new TypeToken<Map<String, InstallSessionInfo>>(){}.getType();
            return new Gson().fromJson(json, type);
        } catch (Exception e) {
            Log.e(TAG, "Parse sessions json failed", e);
            return new HashMap<>();
        }
    }

    private void clearAllSessions(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_INSTALL_STATE, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_ACTIVE_SESSIONS).apply();
    }

    private void restoreUpdateIcon(Context context, String packageName) {
        LogUtils.d(TAG, "Restore update icon: " + packageName);
        // 实现恢复更新图标的逻辑
    }

    private void removeInstallIcon(Context context, String packageName) {
        LogUtils.d(TAG, "Remove install icon: " + packageName);
        // 实现移除安装图标的逻辑
    }

    private static class InstallSessionInfo {
        String packageName;
        boolean isUpdate;
        long createTime;
    }
}