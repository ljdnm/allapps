package com.chery.allapps.t16a.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "workspace_screens")
public class WorkspaceScreen {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "screen_rank")
    public int screenRank;

    @ColumnInfo(name = "screen_name")
    public String screenName;

    // 默认构造函数 - Room会使用这个
    public WorkspaceScreen() {}

    // 便捷构造函数 - 使用@Ignore注解标记
    @Ignore
    public WorkspaceScreen(int screenRank, String screenName) {
        this.screenRank = screenRank;
        this.screenName = screenName;
    }

    // 完整构造函数 - 使用@Ignore注解标记
    @Ignore
    public WorkspaceScreen(long id, int screenRank, String screenName) {
        this.id = id;
        this.screenRank = screenRank;
        this.screenName = screenName;
    }
}