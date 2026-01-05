package com.chery.allapps.t16a.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {FavoriteItem.class, WorkspaceScreen.class,
                InstallState.class},
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;

    public abstract FavoriteDao favoriteDao();
    public abstract WorkspaceDao workspaceDao();

    public abstract InstallStateDao installStateDao();

    // 数据库迁移（如果已有数据库）
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            // 创建 install_states 表
            database.execSQL("CREATE TABLE IF NOT EXISTS `install_states` (" +
                    "`packageName` TEXT NOT NULL, " +
                    "`appName` TEXT, " +
                    "`installStatus` INTEGER NOT NULL, " +
                    "`progress` INTEGER NOT NULL, " +
                    "`isUpdate` INTEGER NOT NULL, " +
                    "`startTime` INTEGER NOT NULL, " +
                    "`lastUpdateTime` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`packageName`))");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "launcher.db"
                            )
                            .fallbackToDestructiveMigration() // 如果版本更新，清空数据库（开发阶段）
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}