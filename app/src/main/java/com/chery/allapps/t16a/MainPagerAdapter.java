package com.chery.allapps.t16a;

import android.content.res.Configuration;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.chery.allapps.t16a.hw.HardwareFragment;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.ui.AppsRecycleViewFragment;
import com.chery.allapps.t16a.utils.LogUtils;

public class MainPagerAdapter extends FragmentStateAdapter {
    private static final String TAG = "MainPagerAdapter";
    private AppDataService appDataService;
    private Fragment currentFragment;
    private final FragmentActivity fragmentActivity;
    private int currentHardwareType = 0; // 添加硬件类型状态
    ViewPager2 rootViewpager;

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity, AppDataService appDataService, ViewPager2 viewPager) {
        super(fragmentActivity);
        LogUtils.d(TAG, "MainPagerAdapter:构造 " );
        this.fragmentActivity=fragmentActivity;
        this.appDataService = appDataService;
        this.rootViewpager=viewPager;
//        AppsRecycleViewFragment frag= getInstance(fragmentActivity.getSupportFragmentManager());
//        if(frag!=null){
//            frag.setAppDataService(appDataService); // 确保设置service
//            frag.setRootViewpager(rootViewpager); // 确保设置service
//            currentFragment=frag;
//        }
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        LogUtils.d(TAG, "MainPagerAdapter:createFragment  position=" +position);
        if (position == 0) {
            AppsRecycleViewFragment fragment = AppsRecycleViewFragment.newInstance(appDataService);
            fragment.setAppDataService(appDataService); // 确保设置service
            fragment.setRootViewpager(rootViewpager); // 确保设置service
            currentFragment=fragment;
            return fragment;
        } else {
            HardwareFragment fragment = HardwareFragment.newInstance(currentHardwareType);
            currentFragment=fragment;
            return fragment;
        }
    }
    // 在Fragment中获取自身实例
    public static AppsRecycleViewFragment getInstance(FragmentManager fragmentManager) {
        // 通过tag查找已存在的Fragment实例
        return (AppsRecycleViewFragment) fragmentManager.findFragmentByTag("AppsRecycleViewFragment");
    }

    @Override
    public int getItemCount() {
        return 2;
    }

    public Fragment getCurrentFragment() {
        return currentFragment;
    }

    // 添加硬件类型设置方法
    public void setCurrentHardwareType(int hardwareType) {
        this.currentHardwareType = hardwareType;
    }

    @Override
    public long getItemId(int position) {
        if (position == 1) {
            // 为第二页生成基于硬件类型的唯一ID，确保Fragment正确重建
            return 1L + currentHardwareType;
        }
        return super.getItemId(position);
    }

    @Override
    public boolean containsItem(long itemId) {
        // 确保Fragment正确识别
        return super.containsItem(itemId);
    }

    public void onConfigurationChanged(Configuration newConfig) {

    }
}