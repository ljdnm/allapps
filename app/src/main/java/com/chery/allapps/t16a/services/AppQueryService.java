package com.chery.allapps.t16a.services;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppQueryService {
    private static final String TAG = "AppQueryService";
    private Context context;
    private PackageManager packageManager;
    // 需要过滤的包名（如Launcher自身）
    private static final Set<String> FILTERED_PACKAGES = new HashSet<>();
    static {
        FILTERED_PACKAGES.add("com.chery.launcher");
        FILTERED_PACKAGES.add("com.android.calendar");
        FILTERED_PACKAGES.add("com.android.car.radio");
        FILTERED_PACKAGES.add("com.hanvon.inputmethod.callaime");
    }
    public AppQueryService(Context context) {
        this.context = context;
        this.packageManager = context.getPackageManager();
    }
    /**
     * 高性能查询单个应用的ResolveInfo
     */
    public ResolveInfo queryAppByPackageName(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return null;
        }

        try {
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            mainIntent.setPackage(packageName); // 关键：设置包名过滤

            List<ResolveInfo> resolveInfos;

//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                resolveInfos = packageManager.queryIntentActivities(
//                        mainIntent,
//                        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL)
//                );
//            } else {
                resolveInfos = packageManager.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL);
//            }

            if (resolveInfos != null && !resolveInfos.isEmpty()) {
                return resolveInfos.get(0); // 通常一个包名对应一个启动Activity
            }
        } catch (Exception e) {
            LogUtils.d(TAG, "Error querying app by packageName: " + packageName+"   "+e);
        }

        return null;
    }

    /**
     * 根据包名查询AppInfo
     */
    public AppInfo queryAppInfoByPackageName(String packageName) {
        ResolveInfo resolveInfo = queryAppByPackageName(packageName);
        if (resolveInfo != null) {
            try {
                return createAppInfoFromResolveInfo(resolveInfo);
            } catch (Exception e) {
                LogUtils.d(TAG, "Failed to create AppInfo for package: " + packageName+e);
            }
        }
        return null;
    }
    public List<AppInfo> queryAllApps() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                return queryAppsAndroid11Plus();
            } else {
                return queryAppsLegacy();
            }
        } catch (Exception e) {
            LogUtils.d(TAG, "Error querying apps  ="+ e);
            return new ArrayList<>();
        }
    }

//    @SuppressWarnings("deprecation")
//    private List<AppInfo> queryAppsLegacy() {
//        List<AppInfo> apps = new ArrayList<>();
//
//        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
//        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
//
//        List<ResolveInfo> resolveInfos = packageManager.queryIntentActivities(mainIntent, 0);
//
//        for (ResolveInfo resolveInfo : resolveInfos) {
//            try {
//                AppInfo appInfo = createAppInfoFromResolveInfo(resolveInfo);
//                apps.add(appInfo);
//            } catch (Exception e) {
//                LogUtils.d(TAG, "Failed to create AppInfo", e);
//            }
//        }
//
//        return apps;
//    }
//
//    @SuppressWarnings("deprecation")
//    private List<AppInfo> queryAppsAndroid11Plus() {
//        List<AppInfo> apps = new ArrayList<>();
//
//        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
//        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
//
//        List<ResolveInfo> resolveInfos;
////        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
////            resolveInfos = packageManager.queryIntentActivities(
////                mainIntent,
////                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL)
////            );
////        } else {
//            resolveInfos = packageManager.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL);
////        }
//
//        for (ResolveInfo resolveInfo : resolveInfos) {
//            try {
//                AppInfo appInfo = createAppInfoFromResolveInfo(resolveInfo);
//                apps.add(appInfo);
//            } catch (Exception e) {
//                LogUtils.d(TAG, "Failed to create AppInfo", e);
//            }
//        }
//
//        return apps;
//    }
//
//    private AppInfo createAppInfoFromResolveInfo(ResolveInfo resolveInfo) {
//        AppInfo appInfo = new AppInfo();
//        android.content.pm.ActivityInfo activityInfo = resolveInfo.activityInfo;
//        android.content.pm.ApplicationInfo applicationInfo = activityInfo.applicationInfo;
//
//        appInfo.packageName = activityInfo.packageName;
//        appInfo.className = activityInfo.name;
//        appInfo.title = resolveInfo.loadLabel(packageManager).toString();
//        appInfo.icon = resolveInfo.loadIcon(packageManager);
//        appInfo.isSystemApp = (applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
//        appInfo.installTime = getInstallTime(activityInfo.packageName);
//
//        return appInfo;
//    }
//
//    private long getInstallTime(String packageName) {
//        try {
//            android.content.pm.PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                return packageInfo.getLongVersionCode();
//            } else {
//                return packageInfo.firstInstallTime;
//            }
//        } catch (PackageManager.NameNotFoundException e) {
//            return System.currentTimeMillis();
//        }
//    }

    @SuppressWarnings("deprecation")
    private List<AppInfo> queryAppsLegacy() {
        List<AppInfo> apps = new ArrayList<>();

        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolveInfos = packageManager.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo resolveInfo : resolveInfos) {
            try {
                if (shouldFilterApp(resolveInfo)) {
                    continue; // 过滤掉Launcher自身
                }

                AppInfo appInfo = createAppInfoFromResolveInfo(resolveInfo);
                apps.add(appInfo);
            } catch (Exception e) {
                LogUtils.d(TAG, "Failed to create AppInfo"+e);
            }
        }

        return apps;
    }

    @SuppressWarnings("deprecation")
    private List<AppInfo> queryAppsAndroid11Plus() {
        List<AppInfo> apps = new ArrayList<>();

        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolveInfos;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            resolveInfos = packageManager.queryIntentActivities(
//                    mainIntent,
//                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL)
//            );
//        } else {
            resolveInfos = packageManager.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL);
//        }

        for (ResolveInfo resolveInfo : resolveInfos) {
            try {
                if (shouldFilterApp(resolveInfo)) {
                    continue; // 过滤掉Launcher自身
                }

                AppInfo appInfo = createAppInfoFromResolveInfo(resolveInfo);
                apps.add(appInfo);
            } catch (Exception e) {
                LogUtils.d(TAG, "Failed to create AppInfo"+ e);
            }
        }

        return apps;
    }

    /**
     * 判断是否应该过滤该应用
     */
    private boolean shouldFilterApp(ResolveInfo resolveInfo) {
        if (resolveInfo == null || resolveInfo.activityInfo == null) {
            return true;
        }

        String packageName = resolveInfo.activityInfo.packageName;
        return FILTERED_PACKAGES.contains(packageName);
    }

    private AppInfo createAppInfoFromResolveInfo(ResolveInfo resolveInfo) {
        AppInfo appInfo = new AppInfo();
        android.content.pm.ActivityInfo activityInfo = resolveInfo.activityInfo;
        android.content.pm.ApplicationInfo applicationInfo = activityInfo.applicationInfo;

        appInfo.packageName = activityInfo.packageName;
        appInfo.className = activityInfo.name;
        appInfo.title = resolveInfo.loadLabel(packageManager).toString();
        appInfo.icon = resolveInfo.loadIcon(packageManager);
        appInfo.isSystemApp = (applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
        appInfo.installTime = getInstallTime(activityInfo.packageName);

        return appInfo;
    }

    private long getInstallTime(String packageName) {
        try {
            android.content.pm.PackageInfo packageInfo = packageManager.getPackageInfo(packageName, 0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                return packageInfo.getLongVersionCode();
            } else {
                return packageInfo.firstInstallTime;
            }
        } catch (PackageManager.NameNotFoundException e) {
            return System.currentTimeMillis();
        }
    }

    /**
     * 添加需要过滤的包名（动态添加）
     */
    public void addFilteredPackage(String packageName) {
        if (packageName != null) {
            FILTERED_PACKAGES.add(packageName);
        }
    }

    /**
     * 移除过滤的包名
     */
    public void removeFilteredPackage(String packageName) {
        if (packageName != null) {
            FILTERED_PACKAGES.remove(packageName);
        }
    }
}