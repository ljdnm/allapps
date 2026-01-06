package com.chery.allapps.t16a;



import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import androidx.annotation.NonNull;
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

        setContentView(R.layout.activity_apps);

        // 必须在setContentView之后设置
        setupWindowInsets();

        initViews();
        // 初始化AppDataService
        AppDataService appDataService = AppDataService.getInstance(this);
        appsContainer.initialize(appDataService);

        // 设置滑出监听器
        appsContainer.setOnDismissListener(new AppsContainerView.OnDismissListener() {
            @Override
            public void onDismiss() {
                finish();
            }
        });

        // 从底部滑入
        appsContainer.postDelayed(new Runnable() {
            @Override
            public void run() {
                appsContainer.slideIn();
            }
        }, 100);

        LogUtils.d(TAG, "AppsActivity onCreate ");
    }

    /**
     * 配置WindowInsets以隐藏状态栏和导航栏（支持Android 15）
     */
    private void setupWindowInsets() {
        Window window = getWindow();

        // Android 11+ (API 30+) 使用新的WindowInsetsController
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);

            // 使用View.post()确保DecorView已经准备好
            window.getDecorView().post(() -> {
                WindowInsetsController controller = window.getInsetsController();
                if (controller != null) {
                    // 隐藏状态栏和导航栏
                    controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());

                    // 设置行为，让系统栏在滑动时显示
                    controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            });
        } else {
            // Android 10及以下使用旧API
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
//                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
        }

        // 设置状态栏颜色
        window.setStatusBarColor(Color.TRANSPARENT);
    }

    @Override
    protected void onResume() {
        super.onResume();
        LogUtils.d(TAG, "AppsActivity onResume ");
        // 确保在onResume时也隐藏系统栏
        hideSystemBars();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LogUtils.d(TAG, "AppsActivity onDestroy ");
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

    /**
     * 隐藏系统栏（状态栏和导航栏）
     */
    private void hideSystemBars() {
        Window window = getWindow();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            View decorView = window.getDecorView();
            int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
            decorView.setSystemUiVisibility(uiOptions);
        }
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
        // 配置变更后重新隐藏系统栏
        hideSystemBars();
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
