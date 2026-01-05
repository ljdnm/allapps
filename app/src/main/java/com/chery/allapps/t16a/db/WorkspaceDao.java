package com.chery.allapps.t16a.db;// Converters.java

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WorkspaceDao {
    
    @Query("SELECT * FROM workspace_screens ORDER BY screen_rank")
    List<WorkspaceScreen> getAllScreens();
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertScreen(WorkspaceScreen screen);
    
    @Query("DELETE FROM workspace_screens")
    void deleteAllScreens();
    
    @Query("SELECT COUNT(*) FROM workspace_screens")
    int getScreenCount();
}