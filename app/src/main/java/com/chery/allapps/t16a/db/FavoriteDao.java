package com.chery.allapps.t16a.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
// 在 FavoriteDao.java 中修复 insertOrUpdate 方法
@Dao
public interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY screen, cellY, cellX")
    List<FavoriteItem> getAllFavorites();

    @Query("SELECT * FROM favorites WHERE screen = :screen ORDER BY cellY, cellX")
    List<FavoriteItem> getFavoritesByScreen(int screen);

    @Query("SELECT * FROM favorites WHERE package_name = :packageName LIMIT 1")
    FavoriteItem findByPackageName(String packageName);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(FavoriteItem item);

    @Update
    int update(FavoriteItem item);

    @Delete
    int delete(FavoriteItem item);

    @Query("DELETE FROM favorites WHERE package_name = :packageName")
    int deleteByPackageName(String packageName);

    @Query("DELETE FROM favorites")
    void deleteAll();

    // 修复 insertOrUpdate 方法
    default void insertOrUpdate(FavoriteItem item) {
        FavoriteItem existing = findByPackageName(item.packageName);
        if (existing != null) {
            // 更新现有项
            item.id = existing.id;
            update(item);
        } else {
            // 插入新项
            insert(item);
        }
    }

    // 添加便捷方法
    @Query("SELECT COUNT(*) FROM favorites WHERE screen = :screen")
    int getItemCountByScreen(int screen);

    @Query("SELECT MAX(screen) FROM favorites")
    int getMaxScreen();

    // 1. 删除所有收藏项
    @Query("DELETE FROM favorites")
    void deleteAllFavorites();

    // 2. 按排序顺序获取收藏项
    @Query("SELECT * FROM favorites ORDER BY sortOrder ASC")
    List<FavoriteItem> getAllFavoritesOrdered();

    // 3. 批量插入（可选，性能更好）
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FavoriteItem> favorites);

    // 4. 按包名删除


    // 5. 获取最大的排序序号
    @Query("SELECT MAX(sortOrder) FROM favorites")
    Integer getMaxSortOrder();
}