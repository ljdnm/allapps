// InstallStateDao.java
package com.chery.allapps.t16a.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface InstallStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(InstallState state);

    @Query("SELECT * FROM install_states WHERE packageName = :packageName")
    InstallState getByPackageName(String packageName);

    @Query("SELECT * FROM install_states")
    List<InstallState> getAll();

    @Query("SELECT * FROM install_states WHERE installStatus = :status")
    List<InstallState> getByStatus(int status);

    @Delete
    void delete(InstallState state);

    @Query("DELETE FROM install_states WHERE packageName = :packageName")
    void deleteByPackageName(String packageName);

    @Query("DELETE FROM install_states WHERE installStatus = :status")
    void deleteByStatus(int status);

    @Query("UPDATE install_states SET progress = :progress, lastUpdateTime = :updateTime WHERE packageName = :packageName")
    void updateProgress(String packageName, int progress, long updateTime);

    @Query("UPDATE install_states SET installStatus = :status, progress = :progress, lastUpdateTime = :updateTime WHERE packageName = :packageName")
    void updateStatusAndProgress(String packageName, int status, int progress, long updateTime);
}