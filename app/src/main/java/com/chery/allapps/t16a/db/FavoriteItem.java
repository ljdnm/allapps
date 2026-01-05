package com.chery.allapps.t16a.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorites")
public class FavoriteItem {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "package_name")
    public String packageName;

    @ColumnInfo(name = "class_name")
    public String className;

    public int container;
    public int screen;
    public int cellX;
    public int cellY;
    public int spanX = 1;
    public int spanY = 1;
    public String title;

    @ColumnInfo(name = "install_time")
    public long installTime;

    @ColumnInfo(name = "item_type")
    public int itemType = 0; // 0=应用, 1=快捷方式
    public int sortOrder=-1;

    // 默认构造函数 - Room会使用这个
    public FavoriteItem() {}

    // 便捷构造函数 - 使用@Ignore注解标记，避免Room使用
    @Ignore
    public FavoriteItem(String packageName, String className, String title,
                        int screen, int cellX, int cellY, long installTime) {
        this.packageName = packageName;
        this.className = className;
        this.title = title;
        this.screen = screen;
        this.cellX = cellX;
        this.cellY = cellY;
        this.installTime = installTime;
        this.itemType = 0;
    }

    // 完整构造函数 - 使用@Ignore注解标记
    @Ignore
    public FavoriteItem(long id, String packageName, String className, int container,
                        int screen, int cellX, int cellY, int spanX, int spanY,
                        String title, long installTime, int itemType) {
        this.id = id;
        this.packageName = packageName;
        this.className = className;
        this.container = container;
        this.screen = screen;
        this.cellX = cellX;
        this.cellY = cellY;
        this.spanX = spanX;
        this.spanY = spanY;
        this.title = title;
        this.installTime = installTime;
        this.itemType = itemType;
    }
}