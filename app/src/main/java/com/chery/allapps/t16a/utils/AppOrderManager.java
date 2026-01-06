package com.chery.allapps.t16a.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.utils.LogUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 应用排列顺序管理类
 * 使用 Settings.Global + JSON 保存和读取应用排列顺序
 */
public class AppOrderManager {
    private static final String TAG = "AppOrderManager";
    
    // Settings.Global 的键名
    private static final String KEY_APP_ORDER = "app_grid_order";
    private static final String KEY_APP_GRID_CONFIG = "app_grid_config";
    
    private static volatile AppOrderManager INSTANCE;
    private Context context;
    private ContentResolver contentResolver;
    private Gson gson;
    private Handler mainHandler;
    private List<AppOrderChangeListener> listeners;
    private ContentObserver contentObserver;
    
    /**
     * 应用顺序数据结构
     */
    public static class AppOrderData {
        public List<String> packageNames; // 包名列表（保持顺序）
        public int rows = 3;             // 行数
        public int columns = 6;          // 列数
        public long lastUpdateTime;        // 最后更新时间
        
        public AppOrderData() {
            this.packageNames = new ArrayList<>();
            this.lastUpdateTime = System.currentTimeMillis();
        }
    }
    
    /**
     * 应用顺序变化监听器
     */
    public interface AppOrderChangeListener {
        void onAppOrderChanged(AppOrderData orderData);
    }
    
    // 私有构造方法
    private AppOrderManager(Context context) {
        this.context = context.getApplicationContext();
        this.contentResolver = context.getContentResolver();
        this.gson = new Gson();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.listeners = new ArrayList<>();
        
        // 注册 Settings.Global 变化监听
        registerContentObserver();
    }
    
    /**
     * 获取单例实例
     */
    public static AppOrderManager getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppOrderManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AppOrderManager(context);
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * 注册内容观察器，监听 Settings.Global 变化
     */
    private void registerContentObserver() {
        Uri uri = Settings.Global.getUriFor(KEY_APP_ORDER);
        contentObserver = new ContentObserver(mainHandler) {
            @Override
            public void onChange(boolean selfChange) {
                super.onChange(selfChange);
                LogUtils.d(TAG, "App order changed in Settings.Global");
                notifyOrderChanged();
            }
        };
        contentResolver.registerContentObserver(uri, true, contentObserver);
        LogUtils.d(TAG, "Registered ContentObserver for app order changes");
    }
    
    /**
     * 保存应用排列顺序
     * @param apps 应用列表
     * @param rows 行数
     * @param columns 列数
     */
    public void saveAppOrder(List<AppInfo> apps, int rows, int columns) {
        new Thread(() -> {
            try {
                AppOrderData orderData = new AppOrderData();
                orderData.rows = rows;
                orderData.columns = columns;
                
                // 提取包名列表，保持顺序
                for (AppInfo app : apps) {
                    if (app.packageName != null && !app.packageName.isEmpty()) {
                        orderData.packageNames.add(app.packageName);
                    }
                }
                orderData.lastUpdateTime = System.currentTimeMillis();
                
                // 转换为 JSON
                String json = gson.toJson(orderData);
                
                // 保存到 Settings.Global
                boolean success = Settings.Global.putString(
                    contentResolver, 
                    KEY_APP_ORDER, 
                    json
                );
                
                LogUtils.d(TAG, "Saved app order: " + orderData.packageNames.size() + 
                              " apps, rows=" + rows + ", columns=" + columns + 
                              ", success=" + success);
            } catch (Exception e) {
                LogUtils.e(TAG, "Failed to save app order: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();
    }
    
    /**
     * 读取应用排列顺序
     * @return AppOrderData 应用顺序数据，如果不存在返回 null
     */
    public AppOrderData loadAppOrder() {
        try {
            String json = Settings.Global.getString(
                contentResolver, 
                KEY_APP_ORDER
            );
            
            if (json == null || json.isEmpty()) {
                LogUtils.d(TAG, "No saved app order found");
                return null;
            }
            
            // 解析 JSON
            AppOrderData orderData = gson.fromJson(json, AppOrderData.class);
            
            LogUtils.d(TAG, "Loaded app order: " + 
                          (orderData != null ? orderData.packageNames.size() : 0) + 
                          " apps, rows=" + (orderData != null ? orderData.rows : 0) + 
                          ", columns=" + (orderData != null ? orderData.columns : 0));
            
            return orderData;
        } catch (Exception e) {
            LogUtils.e(TAG, "Failed to load app order: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 根据保存的顺序重新排列应用列表
     * @param apps 原始应用列表
     * @return 排序后的应用列表
     */
    public List<AppInfo> reorderApps(List<AppInfo> apps) {
        AppOrderData orderData = loadAppOrder();
        
        if (orderData == null || orderData.packageNames == null || orderData.packageNames.isEmpty()) {
            LogUtils.d(TAG, "No saved order, returning original list");
            return new ArrayList<>(apps);
        }
        
        // 创建包名到 AppInfo 的映射（用于快速查找）
        Map<String, AppInfo> appMap = new LinkedHashMap<>();
        for (AppInfo app : apps) {
            if (app.packageName != null) {
                appMap.put(app.packageName, app);
            }
        }
        
        // 按保存的顺序重新排列
        List<AppInfo> reorderedApps = new ArrayList<>(apps.size());
        List<String> processedPackages = new ArrayList<>();
        
        // 1. 先添加保存的顺序中的应用
        for (String packageName : orderData.packageNames) {
            AppInfo app = appMap.get(packageName);
            if (app != null) {
                reorderedApps.add(app);
                processedPackages.add(packageName);
            }
        }
        
        // 2. 添加新安装的应用（不在保存列表中的）
        for (AppInfo app : apps) {
            if (app.packageName != null && !processedPackages.contains(app.packageName)) {
                reorderedApps.add(app);
            }
        }
        
        LogUtils.d(TAG, "Reordered apps: " + reorderedApps.size() + 
                      " (saved: " + processedPackages.size() + 
                      ", new: " + (reorderedApps.size() - processedPackages.size()) + ")");
        
        return reorderedApps;
    }
    
    /**
     * 删除已卸载的应用包名
     * @param packageName 要删除的包名
     */
    public void removeAppFromOrder(String packageName) {
        new Thread(() -> {
            try {
                AppOrderData orderData = loadAppOrder();
                if (orderData != null && orderData.packageNames != null) {
                    boolean removed = orderData.packageNames.remove(packageName);
                    if (removed) {
                        String json = gson.toJson(orderData);
                        Settings.Global.putString(contentResolver, KEY_APP_ORDER, json);
                        LogUtils.d(TAG, "Removed app from order: " + packageName);
                    }
                }
            } catch (Exception e) {
                LogUtils.e(TAG, "Failed to remove app from order: " + e.getMessage());
            }
        }).start();
    }
    
    /**
     * 清空应用顺序
     */
    public void clearAppOrder() {
        new Thread(() -> {
            try {
                boolean success = Settings.Global.putString(
                    contentResolver, 
                    KEY_APP_ORDER, 
                    ""
                );
                LogUtils.d(TAG, "Cleared app order, success=" + success);
            } catch (Exception e) {
                LogUtils.e(TAG, "Failed to clear app order: " + e.getMessage());
            }
        }).start();
    }
    
    /**
     * 添加监听器
     */
    public void addListener(AppOrderChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    /**
     * 移除监听器
     */
    public void removeListener(AppOrderChangeListener listener) {
        listeners.remove(listener);
    }
    
    /**
     * 通知所有监听器顺序已变化
     */
    private void notifyOrderChanged() {
        AppOrderData orderData = loadAppOrder();
        for (AppOrderChangeListener listener : listeners) {
            listener.onAppOrderChanged(orderData);
        }
    }
    
    /**
     * 释放资源
     */
    public void release() {
        if (contentObserver != null) {
            contentResolver.unregisterContentObserver(contentObserver);
            contentObserver = null;
        }
        if (listeners != null) {
            listeners.clear();
        }
        LogUtils.d(TAG, "Released AppOrderManager");
    }
}
