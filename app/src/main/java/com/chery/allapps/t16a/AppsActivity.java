package com.chery.allapps.t16a;



import android.content.res.Configuration;
import android.os.Bundle;
import android.os.PersistableBundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.chery.allapps.t16a.utils.LogUtils;
import com.chery.allapps.R;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.ui.AppsContainerView;

public class AppsActivity extends AppCompatActivity {
    private static final String TAG = "AppsActivity";

    private AppsContainerView appsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(getResources().getColor(R.color.t16a_all_apps_bg_color));
        setContentView(R.layout.activity_apps);

        initViews();
        // 初始化AppDataService
        AppDataService appDataService = AppDataService.getInstance(this);
        appsContainer.initialize(appDataService);
        LogUtils.d(TAG, "AppsActivity onCreate ");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LogUtils.d(TAG, "AppsActivity onDestroy ");
    }

    @Override
    protected void onResume() {
        super.onResume();
        LogUtils.d(TAG, "AppsActivity onResume ");
    }

    @Override
    protected void onPause() {
        super.onPause();
        LogUtils.d(TAG, "AppsActivity onPause ");
    }

    @Override
    protected void onStop() {
        super.onStop();
        LogUtils.d(TAG, "AppsActivity onStop ");
    }

    private void initViews() {
        appsContainer = findViewById(R.id.apps_container);
    }

    @Override
    public void onRestoreInstanceState(@Nullable Bundle savedInstanceState, @Nullable PersistableBundle persistentState) {
        super.onRestoreInstanceState(savedInstanceState, persistentState);
        LogUtils.d(TAG, "AppsActivity onRestoreInstanceState ");
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LogUtils.i(TAG, "onConfigurationChanged->" + (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK) + ";" + getClass().getSimpleName());
        // 将配置变更委托给AppsContainerView处理
        if (appsContainer != null) {
            appsContainer.onConfigurationChanged(newConfig);
        }
        getWindow().setStatusBarColor(getResources().getColor(R.color.t16a_all_apps_bg_color));
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
//            updateLayoutForLandscape();
        } else {
//            updateLayoutForPortrait();
        }
    }

    public AppsContainerView getAppsContainer() {
        return appsContainer;
    }

}
