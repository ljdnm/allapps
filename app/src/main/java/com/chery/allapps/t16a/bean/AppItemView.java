package com.chery.allapps.t16a.bean;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chery.allapps.R;
import com.chery.allapps.t16a.ui.view.PureVerticalProgressBar;

public class AppItemView extends FrameLayout {
    private ImageView mIconImage;
    private ProgressBar mProgressBar;
    private PureVerticalProgressBar  mDownloadProgressBar;
    private TextView mProgressText;
    private TextView mAppNameText;
    private View mProgressOverlay;
    private View mNewBadge;
    private ImageView mDragIconOverlay;

    private boolean mIsInstalling = false;

    public AppItemView(Context context) {
        super(context);
        initView();
    }

    public AppItemView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    private void initView() {
        LayoutInflater.from(getContext()).inflate(R.layout.t16a_allapps_item_app, this);

        mIconImage = findViewById(R.id.icon_image);
        mProgressBar = findViewById(R.id.install_progress);
        mDownloadProgressBar = findViewById(R.id.download_progress);
        mProgressText = findViewById(R.id.progress_text);
        mAppNameText = findViewById(R.id.app_name);
        mProgressOverlay = findViewById(R.id.progress_overlay);
        mNewBadge = findViewById(R.id.new_badge);
        mDragIconOverlay = findViewById(R.id.drag_icon_overlay);
    }

    // 安装进度相关方法
//    public void setProgress(int progress) {
//        mProgressBar.setProgress(progress);
//        mProgressText.setText(progress + "%");
//
//        if (progress >= 100) {
//            hideProgress();
//        } else {
//            showProgress();
//        }
//    }
//
//    public void setDownloadProgress(int progress) {
//        if (mDownloadProgressBar != null) {
//            mDownloadProgressBar.setProgress(progress);
//            mDownloadProgressBar.setVisibility(VISIBLE);
//        }
//        mProgressText.setText("下载 " + progress + "%");
//
//        if (progress >= 100) {
//            // 下载完成，切换到安装进度
//            mProgressText.setText("安装中...");
//            if (mDownloadProgressBar != null) {
//                mDownloadProgressBar.setVisibility(GONE);
//            }
//        } else {
//            showProgress();
//        }
//    }

    public void setProgressBarVisible(boolean visible) {
        if (visible) {
            showProgress();
        } else {
            hideProgress();
        }
    }

    private void showProgress() {
        mProgressOverlay.setVisibility(VISIBLE);
        mProgressBar.setVisibility(VISIBLE);
        mProgressText.setVisibility(VISIBLE);
    }

    private void hideProgress() {
        mProgressOverlay.setVisibility(GONE);
        mProgressBar.setVisibility(GONE);
        mProgressText.setVisibility(GONE);
        if (mDownloadProgressBar != null) {
            mDownloadProgressBar.setVisibility(GONE);
        }
    }

    // 应用信息相关方法
    public void setAppIcon(Drawable icon) {
        mIconImage.setImageDrawable(icon);
    }

    public void setAppName(String appName) {
        if (mAppNameText != null) {
            mAppNameText.setText(appName);
        }
    }

    public void setNewMessageBadge(boolean hasNewMessage) {
        if (mNewBadge != null) {
            mNewBadge.setVisibility(hasNewMessage ? VISIBLE : GONE);
        }
    }

    // 安装状态管理
    public void setInstallState(boolean installing) {
        mIsInstalling = installing;
        if (installing) {
            mIconImage.setAlpha(0.7f);
        } else {
            mIconImage.setAlpha(1.0f);
        }
    }

    public void highlightIcon() {
        // 高亮显示图标
        mIconImage.setColorFilter(null);
        mIconImage.setAlpha(1.0f);

        // 添加成功动画
        animate().scaleX(1.2f).scaleY(1.2f).setDuration(200)
                .withEndAction(() -> animate().scaleX(1.0f).scaleY(1.0f).setDuration(200));
    }

    public void showInstallSuccess() {
        hideProgress();
        highlightIcon();
        setInstallState(false);
    }

    public void showInstallFailed(boolean isUpdate) {
        if (isUpdate) {
            // 更新失败：保留图标但移除进度
            hideProgress();
            setInstallState(false);
        } else {
            // 安装失败：完全隐藏
            setVisibility(GONE);
        }
    }

    // 拖拽相关
    public void setDragOverlayVisible(boolean visible) {
        if (mDragIconOverlay != null) {
            mDragIconOverlay.setVisibility(visible ? VISIBLE : GONE);
        }
    }

    public void setDragOverlayImage(Drawable drawable) {
        if (mDragIconOverlay != null) {
            mDragIconOverlay.setImageDrawable(drawable);
        }
    }
    // 统一的状态设置方法
    public void setAppInfo(AppInfo appInfo) {
        setAppIcon(appInfo.icon);
        setAppName(appInfo.title);
        setNewMessageBadge(appInfo.hasNewMessage);

        // 根据安装状态更新UI
        updateInstallState(appInfo);
    }

    public void updateInstallState(AppInfo appInfo) {
        if (appInfo == null) return;

        switch (appInfo.installStatus) {
            case AppInstallStatus.DOWNLOADING:
                setDownloadProgress(appInfo.downloadProgress);
                setInstallState(true);
                break;

            case AppInstallStatus.INSTALLING:
                setProgress(appInfo.installProgress);
                setInstallState(true);
                break;

            case AppInstallStatus.SUCCESS:
                showInstallSuccess();
                break;

            case AppInstallStatus.FAILED:
                showInstallFailed(appInfo.isUpdate);
                break;

            default:
                setInstallState(false);
                setProgressBarVisible(false);
                break;
        }
    }

    // 简化的进度设置方法
    public void setDownloadProgress(int progress) {
        if (mDownloadProgressBar != null) {
            mDownloadProgressBar.setProgress(progress);
            mDownloadProgressBar.setVisibility(VISIBLE);
        }
        mProgressBar.setVisibility(GONE);
        mProgressText.setText("下载 " + progress + "%");
        showProgress();

        if (progress >= 100) {
            mProgressText.setText("安装中...");
            if (mDownloadProgressBar != null) {
                mDownloadProgressBar.setVisibility(GONE);
            }
        }
    }

    public void setProgress(int progress) {
        mProgressBar.setProgress(progress);
        mProgressBar.setVisibility(VISIBLE);
        if (mDownloadProgressBar != null) {
            mDownloadProgressBar.setVisibility(GONE);
        }
        mProgressText.setText("安装 " + progress + "%");

        if (progress >= 100) {
            hideProgress();
        } else {
            showProgress();
        }
    }
}