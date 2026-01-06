# 应用排列顺序保存功能说明

## 概述

本功能使用 `Settings.Global + JSON` 的方式保存和读取应用排列顺序，适用于 SystemUI 模块。

## 核心组件

### 1. AppOrderManager 类

位置：`app/src/main/java/com/chery/allapps/t16a/utils/AppOrderManager.java`

主要功能：
- 保存应用排列顺序到 Settings.Global
- 从 Settings.Global 读取应用排列顺序
- 根据保存的顺序重新排列应用列表
- 监听 Settings.Global 变化并通知监听器

### 2. AppDataService 集成

在 `AppDataService.java` 中已集成：
- 初始化时创建 `AppOrderManager` 单例
- 加载应用时优先使用 Settings.Global 保存的顺序
- 保存应用顺序时同时更新 Settings.Global 和数据库（备份）
- 卸载应用时从 Settings.Global 中移除

## 使用方法

### 1. 保存应用顺序

```java
// 拖拽结束后调用
AppOrderManager.getInstance(context).saveAppOrder(appList, 3, 6);
```

### 2. 读取应用顺序

```java
// 加载应用时调用
AppOrderManager.AppOrderData orderData = AppOrderManager.getInstance(context).loadAppOrder();
if (orderData != null) {
    // 使用保存的顺序重新排列
    List<AppInfo> reorderedApps = AppOrderManager.getInstance(context).reorderApps(systemApps);
    gridRows = orderData.rows;    // 获取行数
    gridColumns = orderData.columns; // 获取列数
}
```

### 3. 监听顺序变化

```java
AppOrderManager.getInstance(context).addListener(new AppOrderManager.AppOrderChangeListener() {
    @Override
    public void onAppOrderChanged(AppOrderManager.AppOrderData orderData) {
        // 当 Settings.Global 中的应用顺序发生变化时回调
        // 可以在这里重新加载应用列表
        reloadApps();
    }
});
```

## Settings.Global 键名

- `app_grid_order`: 应用排列顺序 JSON 字符串
- `app_grid_config`: 网格配置（预留，暂未使用）

## JSON 数据结构

```json
{
  "packageNames": [
    "com.android.settings",
    "com.android.chrome",
    "com.android.systemui"
  ],
  "rows": 3,
  "columns": 6,
  "lastUpdateTime": 1704067200000
}
```

## 工作流程

### 1. 应用启动时

```
1. AppDataService.initialize()
2. loadAllApps()
3. 读取 Settings.Global 中的应用顺序
4. 如果存在保存的顺序，使用 reorderApps() 重新排列
5. 如果不存在，使用数据库收藏项或默认顺序
6. 通知监听器应用列表已加载
```

### 2. 拖拽保存时

```
1. 用户拖拽应用改变顺序
2. onMoveDragEnd() 被调用
3. saveCurrentOrderToDatabase()
4. AppOrderManager.saveAppOrder() 将顺序序列化为 JSON
5. 通过 Settings.Global.putString() 保存
6. 触发 ContentObserver 通知其他监听器
```

### 3. 应用卸载时

```
1. 应用卸载
2. notifyAppUninstalled(packageName)
3. AppOrderManager.removeAppFromOrder()
4. 从 Settings.Global 中删除该包名
```

## 优势

### Settings.Global 方案优势

1. **跨应用共享**: 其他系统模块（如 Launcher、桌面）可以读取应用顺序
2. **持久化**: 系统重启后数据保留
3. **简单易用**: API 简洁，实现简单
4. **监听支持**: 通过 ContentObserver 监听变化
5. **系统权限**: SystemUI 有写入权限，可以直接使用

### JSON 序列化优势

1. **结构清晰**: 可读性好，易于调试
2. **灵活扩展**: 可以添加更多字段（如网格配置）
3. **类型安全**: Gson 提供类型转换
4. **跨平台**: 其他语言也能解析

## 备份机制

为了数据安全，系统同时保存到两个地方：

1. **Settings.Global**: 主存储，用于跨模块共享
2. **Room Database**: 备份存储，用于恢复

如果 Settings.Global 失败，会自动降级使用数据库。

## 注意事项

### 1. 权限要求

- 必须是系统应用（system app）
- 需要写入 Settings.Global 的权限
- 在 SystemUI 模块中使用时自动拥有权限

### 2. 数据大小限制

Settings.Global 单个值的长度有限制，建议：
- 应用数量不超过 200 个
- JSON 字符串长度控制在 10KB 以内

### 3. 性能考虑

- 保存和读取都在子线程中执行，不阻塞主线程
- JSON 序列化/反序列化很快，对性能影响小

### 4. 多用户支持

Settings.Global 是全局的，不区分用户。
如果需要多用户支持，应该使用 Settings.Secure。

## 常见问题

### Q1: 为什么选择 Settings.Global 而不是 SharedPreferences？

A: Settings.Global 可以跨应用共享，其他系统模块（如 Launcher）也能读取应用顺序。SharedPreferences 只能在应用内使用。

### Q2: 如果 Settings.Global 写入失败怎么办？

A: 系统会自动降级使用 Room Database 作为备份。

### Q3: 如何调试保存的数据？

A: 可以通过以下方式查看：
```bash
adb shell settings get global app_grid_order
```

### Q4: 如何清空保存的顺序？

A: 调用：
```java
AppOrderManager.getInstance(context).clearAppOrder();
```

### Q5: 应用顺序会丢失吗？

A: 不会。Settings.Global 的数据在系统重启后保留，同时数据库也有备份。

## 示例代码

### 查看保存的顺序

```java
AppOrderManager.AppOrderData orderData = AppOrderManager.getInstance(context).loadAppOrder();
if (orderData != null) {
    LogUtils.d(TAG, "Rows: " + orderData.rows);
    LogUtils.d(TAG, "Columns: " + orderData.columns);
    LogUtils.d(TAG, "Total apps: " + orderData.packageNames.size());
    for (String pkg : orderData.packageNames) {
        LogUtils.d(TAG, "  - " + pkg);
    }
}
```

### 手动调整顺序

```java
List<AppInfo> apps = getAllApps();
// 交换前两个应用
Collections.swap(apps, 0, 1);
// 保存新顺序
AppOrderManager.getInstance(context).saveAppOrder(apps, 3, 6);
```

## 版本历史

- v1.0: 初始版本，使用 Settings.Global + JSON
