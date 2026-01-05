package com.chery.allapps.t16a.ui.drag;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.List;

public class DragController {
    private static final String TAG = "DragController";
    private Context context;

    private AppDataService appDataService;
    private boolean isDragging = false;
    private AppInfo draggingApp;
    private int sourcePage;
    private int sourcePosition;
    private View draggingView;
    
    public DragController() {}

    // 或者添加带Context的构造函数
    public DragController(Context context) {
        this.context = context;
    }

    public void setContext(Context context) {
        this.context = context;
    }
    public void setAppDataService(AppDataService service) {
        this.appDataService = service;
    }
    
    public void startDrag(View view, AppInfo app, int pageIndex, int position) {
        this.isDragging = true;
        this.draggingApp = app;
        this.sourcePage = pageIndex;
        this.sourcePosition = position;
        this.draggingView = view;
        
        // 创建拖拽数据
        ClipData dragData = createClipData(app);
        
        // 创建拖拽阴影
        View.DragShadowBuilder shadowBuilder = new View.DragShadowBuilder(view);
        
        // Android 11拖拽适配
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            view.startDragAndDrop(dragData, shadowBuilder, app, 0);
        } else {
            view.startDrag(dragData, shadowBuilder, app, 0);
        }
        
        // 拖拽动画效果
        animateDragStart(view);
        
        LogUtils.d(TAG, "Started drag: " + app.title + " from page " + pageIndex + " position " + position);
    }
    
    private ClipData createClipData(AppInfo app) {
        // 创建包含应用信息的ClipData
        ClipData.Item item = new ClipData.Item(app.packageName);
        String[] mimeTypes = {ClipDescription.MIMETYPE_TEXT_PLAIN};
        ClipData dragData = new ClipData("APP_DRAG", mimeTypes, item);
        
        // 添加Intent附加数据
        Intent dragIntent = new Intent();
        dragIntent.putExtra("package_name", app.packageName);
        dragIntent.putExtra("class_name", app.className);
        dragIntent.putExtra("source_page", sourcePage);
        dragIntent.putExtra("source_position", sourcePosition);
        dragData.addItem(new ClipData.Item(dragIntent));
        
        return dragData;
    }
    
    private void animateDragStart(View view) {
        view.animate()
            .scaleX(1.2f)
            .scaleY(1.2f)
            .setDuration(200)
            .setInterpolator(new OvershootInterpolator())
            .start();
    }
    
    public void animateDragEnd(View view) {
        if (view != null) {
            view.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
        }
    }
    
    // 处理拖拽放置
    public void handleDrop(AppInfo droppedApp, int targetPage, int targetPosition) {
        if (!isDragging || draggingApp == null) return;
        
        try {
            // 更新位置信息
            updateAppPosition(droppedApp, targetPage, targetPosition);
            
            LogUtils.d(TAG, "Dropped: " + droppedApp.title + " to page " + targetPage + " position " + targetPosition);
            
        } finally {
            // 重置拖拽状态
            resetDragState();
        }
    }
    
    // 添加缺失的方法
    public void updateAppPosition(AppInfo app, int targetPage, int targetPosition) {
        if (app == null) return;
        
        // 计算新的网格位置
        int columns = 4; // 假设每行4个应用
        int newCellX = targetPosition % columns;
        int newCellY = targetPosition / columns;
        
        // 更新应用位置
        app.screen = targetPage;
        app.cellX = newCellX;
        app.cellY = newCellY;
        
        // 保存到数据库
        if (appDataService != null) {
            appDataService.saveAppPosition(app);
        }
    }
    
    public void resetDragState() {
        // 恢复拖拽视图的动画
        if (draggingView != null) {
            animateDragEnd(draggingView);
        }
        
        // 重置状态
        isDragging = false;
        draggingApp = null;
        sourcePage = -1;
        sourcePosition = -1;
        draggingView = null;
        
        LogUtils.d(TAG, "Drag state reset");
    }
    
    // 处理从ClipData解析应用信息
    public AppInfo parseAppFromClipData(ClipData data) {
        if (data == null || data.getItemCount() == 0) return null;
        
        try {
            // 尝试从Intent中获取数据
            ClipData.Item item = data.getItemAt(0);
            Intent intent = item.getIntent();
            if (intent != null) {
                String packageName = intent.getStringExtra("package_name");
                String className = intent.getStringExtra("class_name");
                
                // 这里应该从应用列表中查找对应的AppInfo
                // 暂时返回拖拽中的应用
                return draggingApp;
            }
            
            // 从文本中获取包名
            String packageName = item.getText().toString();
            return draggingApp; // 简化实现
            
        } catch (Exception e) {
            LogUtils.d(TAG, "Error parsing app from clip data   "+e);
            return draggingApp;
        }
    }
    
    public boolean isDragging() {
        return isDragging;
    }
    
    public AppInfo getDraggingApp() {
        return draggingApp;
    }
    
    public void cancelDrag() {
        resetDragState();
    }
    
    public void handleDragEnd() {
        resetDragState();
    }

    public void saveAppOrder(List<AppInfo> apps) {
        // 保存应用新顺序到数据库或SharedPreferences
        if (appDataService != null) {
//            appDataService.saveAppOrder(apps);
        }
    }
}