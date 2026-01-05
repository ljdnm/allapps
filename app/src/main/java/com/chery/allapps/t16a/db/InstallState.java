// InstallState.java
package com.chery.allapps.t16a.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "install_states")
public class InstallState {
    @PrimaryKey
    @NonNull
    public String packageName = "";

    public String appName;
    public int installStatus; // 下载中、安装中、成功、失败
    public int progress;      // 进度 0-100
    public boolean isUpdate;  // 是否是更新
    public long startTime;    // 开始时间
    public long lastUpdateTime; // 最后更新时间

    // 无参构造函数 - Room 使用这个
    public InstallState() {}

    // 带参构造函数 - 使用 @Ignore 注解
    @Ignore
    public InstallState(@NonNull String packageName, String appName, int installStatus,
                        int progress, boolean isUpdate) {
        this.packageName = packageName;
        this.appName = appName;
        this.installStatus = installStatus;
        this.progress = progress;
        this.isUpdate = isUpdate;
        this.startTime = System.currentTimeMillis();
        this.lastUpdateTime = System.currentTimeMillis();
    }
}