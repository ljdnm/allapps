package com.chery.allapps.t16a;



import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;
import android.os.PersistableBundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.chery.allapps.t16a.utils.LogUtils;
import com.chery.allapps.R;
import com.chery.allapps.t16a.hw.CustomHardwareAdapter;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.utils.DisplayUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AppsActivity extends AppCompatActivity {
    private static final String TAG = "AppsActivity";
    
    private ViewPager2 viewPager;
    MainPagerAdapter pagerAdapter;
    private TabLayout tabLayout;
    private RelativeLayout rlAllAppsRoot;
    private AppDataService appDataService;
    private boolean serviceBound = false;
    LinearLayout llPopHWBg=null;
    ListView lvPopHW=null;
    private PopupWindow dropdownPopup;
//    private List<String> mTabs = new ArrayList<>();
    // 下拉选项数据
    private final String[] hardwareTypes = {
            "HUAWEI HiCar",
            "CarPlay",
            "Android Auto",
            "Baidu CarLife",
            "Mi Car"
    };
    private int currentHardwareType = 0;

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            LogUtils.d(TAG, "AppDataService connected");
            AppDataService.AppDataBinder binder = (AppDataService.AppDataBinder) service;
            appDataService = binder.getService();
            serviceBound = true;
            
            setupViewPager();
        }
        
        @Override
        public void onServiceDisconnected(ComponentName name) {
            LogUtils.d(TAG, "AppDataService disconnected");
            serviceBound = false;
            appDataService = null;
        }
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(getResources().getColor(R.color.t16a_all_apps_bg_color));
        setContentView(R.layout.activity_apps);

        initViews();
        bindAppDataService();
        LogUtils.d(TAG,"AppsActivity onCreate ");
    }



    @Override
    protected void onResume() {
        super.onResume();
//        android.provider.Settings.Global.putInt(getContentResolver(), topChangeType , LauncherState.LAUNCHER_AT_TOP_WITH_APPLIST.getStateValue());
      LogUtils.d(TAG,"AppsActivity onResume ");
    }

    @Override
    protected void onPause() {
        super.onPause();
        LogUtils.d(TAG,"AppsActivity onPause ");
//        android.provider.Settings.Global.putInt(getContentResolver(), topChangeType , LauncherState.LAUNCHER_NOT_TOP.getStateValue());
    }

    @Override
    protected void onStop() {

        super.onStop();
       LogUtils.d(TAG,"AppsActivity onStop ");
    }

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        rlAllAppsRoot = findViewById(R.id.rl_all_apps_root);
//        setupTransparentTabLayout();
    }

//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//       LogUtils.d(TAG,"AppsActivity onBackPressed ");
//    }

    private void bindAppDataService() {
        Intent intent = new Intent(this, AppDataService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private void setupViewPager() {
        try {
            LogUtils.d(TAG,"setupViewPager");
            pagerAdapter = new MainPagerAdapter(this, appDataService,viewPager);
            viewPager.setAdapter(pagerAdapter);
            viewPager.setUserInputEnabled(false);
//
//            viewPager.setCurrentItem(0, false);
            new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                LogUtils.d(TAG,"TabLayoutMediator position="+position);
                if (position==0) {
                    View view = LayoutInflater.from(this).inflate(R.layout.t16a_layout_tab_item, null);
                    TextView textView = view.findViewById(R.id.t16a_tv_tab_item);
                    textView.setText("APPS");
                    textView.setSingleLine();
                    textView.setTextAppearance(R.style.T16A_AppsCenterTabLayout);
                    ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) textView.getLayoutParams();
                    layoutParams.setMargins(DisplayUtils.dp2px(this, getResources().getInteger(R.integer.integer_all_apps_tab_span)), DisplayUtils.dp2px(this, 8), DisplayUtils.dp2px(this, getResources().getInteger(R.integer.integer_all_apps_tab_span)), DisplayUtils.dp2px(this, 4));
                    textView.setLayoutParams(layoutParams);
                    tab.setCustomView(view);
                } else if(position==1){
                    setupDropdownTab(tab);
                    LogUtils.d(TAG, "onConfigureTab: position = " + position + "，title is not added or position out of bounds");
                }
            }).attach();
            LogUtils.d(TAG,"setupViewPager after");

            // 添加这行代码来确保指示器只匹配文本宽度
            tabLayout.setTabIndicatorFullWidth(false);
        } catch (Exception e) {
            LogUtils.d(TAG,"设置ViewPager失败");
        }
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (serviceBound) {
            unbindService(serviceConnection);
        }
        LogUtils.d(TAG,"AppsActivity onDestroy ");
    }

    @Override
    public void onRestoreInstanceState(@Nullable Bundle savedInstanceState, @Nullable PersistableBundle persistentState) {
        super.onRestoreInstanceState(savedInstanceState, persistentState);
        LogUtils.d(TAG,"AppsActivity onRestoreInstanceState ");
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LogUtils.i(TAG, "mNightModeChangeListener-》onNightModeChange=" + (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK) + ";" + getClass().getSimpleName() );
        // 只需要处理UI更新，不需要重新初始化组件
        if(rlAllAppsRoot!=null){
            rlAllAppsRoot.setBackgroundColor(getResources().getColor(R.color.t16a_all_apps_bg_color));
        }
        if(llPopHWBg!=null){
            llPopHWBg.setBackground(getResources().getDrawable(R.drawable.hw_selector_shape));
        }
        if(pagerAdapter!=null){
            pagerAdapter.notifyDataSetChanged();
            pagerAdapter.onConfigurationChanged(newConfig);
        }
        getWindow().setStatusBarColor(getResources().getColor(R.color.t16a_all_apps_bg_color));
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
//            updateLayoutForLandscape();
        } else {
//            updateLayoutForPortrait();
        }
    }
    private void setupDropdownTab(TabLayout.Tab tab) {

        View customView = LayoutInflater.from(this).inflate(R.layout.t16a_layout_tab_hw_item, null);
        TextView tabText = customView.findViewById(R.id.t16a_tabText);
        tabText.setText(hardwareTypes[currentHardwareType]);
        tabText.setSingleLine();
        tabText.setTextAppearance(R.style.T16A_AppsCenterTabLayout);
        ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) tabText.getLayoutParams();
        layoutParams.setMargins(DisplayUtils.dp2px(this, getResources().getInteger(R.integer.integer_all_apps_tab_span)), DisplayUtils.dp2px(this, 8), DisplayUtils.dp2px(this, getResources().getInteger(R.integer.integer_all_apps_tab_span)), DisplayUtils.dp2px(this, 4));
        tabText.setLayoutParams(layoutParams);

        // 设置最小宽度确保文字显示完整
        int minWidth = DisplayUtils.dp2px(this, 120); // 根据实际情况调整
        tabText.setMinWidth(minWidth);
        tab.setCustomView(customView);

        // 设置文本不换行
        tabText.setEllipsize(null); // 不显示省略号
        // 设置合适的内边距而不是外边距
        int horizontalPadding = DisplayUtils.dp2px(this, 16);
        int verticalPadding = DisplayUtils.dp2px(this, 8);
        tabText.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        // 强制设置布局参数，允许扩展
        customView.setLayoutParams(new LinearLayout.LayoutParams(
                TabLayout.LayoutParams.WRAP_CONTENT,
                TabLayout.LayoutParams.WRAP_CONTENT
        ));

        // 自定义视图的点击也触发Tab的reselected事件
        customView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 手动触发Tab的reselected事件
                TabLayout.Tab currentTab = tabLayout.getTabAt(1);
                if (currentTab != null) {
                    if (viewPager.getCurrentItem() == 1) {
                        // 如果已经在硬件Tab，直接显示下拉
                        showDropdownPopup(v);
                    } else {
                        // 如果不在硬件Tab，先切换到硬件Tab
                        viewPager.setCurrentItem(1, true);
                    }
                }
            }
        });

        tab.setCustomView(customView);
    }

    // 其他方法保持不变...
    private void setupDropdownPopup() {
        View popupView = LayoutInflater.from(this).inflate(R.layout.dropdown_list, null);
        lvPopHW = popupView.findViewById(R.id.dropdownListView);
        llPopHWBg = popupView.findViewById(R.id.ll_popHW_bg);

        CustomHardwareAdapter adapter = new CustomHardwareAdapter (
                this, R.layout.t16a_list_item, hardwareTypes);
        lvPopHW.setAdapter(adapter);


        lvPopHW.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position != currentHardwareType) {
                    currentHardwareType = position;
                    updateTabText();
                    updateHardwareFragment();
                }
                dropdownPopup.dismiss();
            }
        });

        dropdownPopup = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        dropdownPopup.setBackgroundDrawable(getResources().getDrawable(R.drawable.hw_selector_shape,getTheme()));
        dropdownPopup.setElevation(8f);
        dropdownPopup.setOutsideTouchable(true);
    }

    private void showDropdownPopup(View anchorView) {
        if(dropdownPopup==null){
            setupDropdownPopup();
        }
        if (dropdownPopup != null && !dropdownPopup.isShowing()) {
            dropdownPopup.showAsDropDown(anchorView, -100, 0);
        }
    }

    private void updateTabText() {
        TabLayout.Tab tab = tabLayout.getTabAt(1);
        if (tab != null && tab.getCustomView() != null) {
            TextView tabText = tab.getCustomView().findViewById(R.id.t16a_tabText);
            tabText.setText(hardwareTypes[currentHardwareType]);
        }
    }

    private void updateHardwareFragment() {
        pagerAdapter.setCurrentHardwareType(currentHardwareType);
        pagerAdapter.notifyItemChanged(1);
    }


}