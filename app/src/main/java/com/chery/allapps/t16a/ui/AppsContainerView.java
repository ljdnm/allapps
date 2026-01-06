package com.chery.allapps.t16a.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.chery.allapps.R;
import com.chery.allapps.t16a.appcenter.AppCenterService;
import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;
import com.chery.allapps.t16a.hw.CustomHardwareAdapter;
import com.chery.allapps.t16a.services.AppDataListener;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.ui.drag.AppRecycleViewUninstallManager;
import com.chery.allapps.t16a.ui.drag.CrossPageRecycleViewDragManager;
import com.chery.allapps.t16a.ui.drag.DragController;
import com.chery.allapps.t16a.ui.drag.LongPressRecyclerViewHandler;
import com.chery.allapps.t16a.ui.drag.TouchHelperRecycleViewFactory;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.ui.view.CallBack;
import com.chery.allapps.t16a.ui.view.PageIndicatorView;
import com.chery.allapps.t16a.ui.view.PageRecyclerView;
import com.chery.allapps.t16a.utils.DisplayUtils;
import com.chery.allapps.t16a.utils.LogUtils;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AppsContainerView extends RelativeLayout implements AppDataListener {
    private static final String TAG = "AppsContainerView";

    private TabLayout tabLayout;
    private AppDataService appDataService;
    private LinearLayout llPopHWBg;
    private ListView lvPopHW;
    private PopupWindow dropdownPopup;
    private FragmentActivity fragmentActivity;

    private RelativeLayout rl_all_apps_root;
    private ImageView blurOverlay;
    private ImageView clearIcon;
    private TextView uninstallButton;
    private LinearLayout ll_uninstall;

    private final String[] hardwareTypes = {
            "HUAWEI HiCar",
            "CarPlay",
            "Android Auto",
            "Baidu CarLife",
            "Mi Car"
    };
    private int currentHardwareType = 0;

    // 拖拽相关
    private boolean isAnimating = false;
    private float screenHeight;
    private OnDismissListener onDismissListener;
    private HandleTouchListener handleTouchListener;

    // APPS页面相关
    private RelativeLayout rlAppsPage;
    private ScrollView svHardwarePage;
    private PageRecyclerView allAppsRecyclerView;
    private PageIndicatorView indicator;
    private AppsRecyclerAdapter allAppsRecycleViewAdapter;
    private DragController dragController;
    private CrossPageRecycleViewDragManager crossPageDragManager;
    private LongPressRecyclerViewHandler longPressHandler;
    private ItemTouchHelper itemTouchHelper;
    private AppInfo longPressedApp;
    private View longPressedView;
    private int pageIndex = 0;
    private TextView hardwareTitle;
    private TextView hardwareContent;

    // 拖拽编辑模式
    private TextView btnFinish;
    private boolean isEditMode = false;
    private AppInfo draggedApp;

    public List<AppInfo> allApps = new ArrayList<>();
    private Map<String, AppInfo> installingApps = new HashMap<>();

    // 滑动切换相关
    private GestureDetector gestureDetector;
    private int currentPage = 0; // 0 = APPS, 1 = Hardware
    private static final int SWIPE_MIN_DISTANCE = 100;
    private static final int SWIPE_THRESHOLD_VELOCITY = 100;

    public interface OnDismissListener {
        void onDismiss();
    }

    public AppsContainerView(Context context) {
        super(context);
        init(context);
    }

    public AppsContainerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public AppsContainerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.apps_container_view, this, true);
        if (context instanceof FragmentActivity) {
            fragmentActivity = (FragmentActivity) context;
        }
        screenHeight = context.getResources().getDisplayMetrics().heightPixels;

        // 初始化手势检测器
        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                // 只检测水平滑动
                if (Math.abs(velocityX) > Math.abs(velocityY)) {
                    if (velocityX > SWIPE_THRESHOLD_VELOCITY) {
                        // 向右滑动：切换到上一个页面
                        switchToPreviousPage();
                    } else if (velocityX < -SWIPE_THRESHOLD_VELOCITY) {
                        // 向左滑动：切换到下一个页面
                        switchToNextPage();
                    }
                }
                return true;
            }

            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                // 检测滑动距离，防止垂直滚动触发页面切换
                float deltaX = e2.getX() - e1.getX();
                float deltaY = e2.getY() - e1.getY();

                // 只有水平滑动且距离足够才触发
                if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > SWIPE_MIN_DISTANCE) {
                    // 滑动处理在onFling中完成
                }
                return super.onScroll(e1, e2, distanceX, distanceY);
            }
        });
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        tabLayout = findViewById(R.id.tabLayout);
        rl_all_apps_root = findViewById(R.id.rl_all_apps_root);
        blurOverlay = findViewById(R.id.blur_overlay);
        clearIcon = findViewById(R.id.clear_icon);
        uninstallButton = findViewById(R.id.uninstall_button);
        ll_uninstall = findViewById(R.id.ll_uninstall);

        // APPS页面
        rlAppsPage = findViewById(R.id.rl_apps_page);
        svHardwarePage = findViewById(R.id.sv_hardware_page);
        allAppsRecyclerView = findViewById(R.id.cusom_swipe_view);
        indicator = findViewById(R.id.indicator);
        hardwareTitle = findViewById(R.id.hardwareTitle);
        hardwareContent = findViewById(R.id.hardwareContent);
        btnFinish = findViewById(R.id.btn_finish);

        // 设置完成按钮点击事件
        if (btnFinish != null) {
            btnFinish.setOnClickListener(v -> {
                finishEditMode();
            });
        }

        // 设置拖拽指示器的触摸事件（绑定到触摸区域，而不是可见的指示条）
        View drawerTouchArea = findViewById(R.id.drawer_handle_touch_area);
        if (drawerTouchArea != null) {
            handleTouchListener = new HandleTouchListener();
            drawerTouchArea.setOnTouchListener(handleTouchListener);
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        // 如果正在拖动中，拦截所有触摸事件，防止其他视图干扰
        if (handleTouchListener != null && handleTouchListener.isHandleDragging) {
            LogUtils.d(TAG, "onInterceptTouchEvent: blocking, isDragging=" + handleTouchListener.isHandleDragging);
            return true;
        }
        return super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        // 先让手势检测器处理滑动
        gestureDetector.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }

    // 滑动切换页面
    private void switchToNextPage() {
        if (currentPage < 1) {
            currentPage++;
            tabLayout.selectTab(tabLayout.getTabAt(currentPage));
            LogUtils.d(TAG, "Swipe to next page: " + currentPage);
        }
    }

    private void switchToPreviousPage() {
        if (currentPage > 0) {
            currentPage--;
            tabLayout.selectTab(tabLayout.getTabAt(currentPage));
            LogUtils.d(TAG, "Swipe to previous page: " + currentPage);
        }
    }

    /**
     * 拖拽指示器的触摸监听器
     */
    private class HandleTouchListener implements OnTouchListener {
        private float startRawY;
        public boolean isHandleDragging = false;

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            // 拦截父视图的事件处理，防止其他视图干扰
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            }

            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startRawY = event.getRawY();
                    isHandleDragging = true;
                    LogUtils.d(TAG, "Handle ACTION_DOWN: rawY=" + startRawY);
                    return true;

                case MotionEvent.ACTION_MOVE:
                    if (!isHandleDragging) {
                        isHandleDragging = true;
                        startRawY = event.getRawY();
                    }
                    if (isAnimating) {
                        return true;
                    }

                    float currentRawY = event.getRawY();
                    float deltaY = currentRawY - startRawY;
                    // 向下拖动（deltaY > 0）时移动整个容器
                    if (deltaY > 0) {
                        setTranslationY(deltaY);
                    } else {
                        // 向上拖动时，如果不在顶部则可以回弹
                        float currentTranslation = getTranslationY();
                        if (currentTranslation > 0) {
                            float newTranslation = currentTranslation + deltaY;
                            if (newTranslation < 0) newTranslation = 0;
                            setTranslationY(newTranslation);
                        }
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    isHandleDragging = false;
                    // 恢复父视图的事件拦截
                    if (v.getParent() != null) {
                        v.getParent().requestDisallowInterceptTouchEvent(false);
                    }
                    float currentTranslation = getTranslationY();
                    LogUtils.d(TAG, "Handle ACTION_UP: translation=" + currentTranslation + ", threshold=" + (screenHeight / 2));

                    // 拖动超过屏幕一半则滑出，否则回弹
                    if (currentTranslation > screenHeight / 2) {
                        slideOut();
                    } else {
                        springBack();
                    }
                    return true;
            }
            return false;
        }
    }

    public void initialize(AppDataService appDataService) {
        this.appDataService = appDataService;
        appDataService.initialize();
        setupTabs();
        setupAppsPage();
        setupHardwarePage();
        appDataService.addListener(this);
    }

    private void setupTabs() {
        try {
            LogUtils.d(TAG, "setupTabs");
            tabLayout.removeAllTabs();

            // APPS Tab
            TabLayout.Tab appsTab = tabLayout.newTab();
            setupAppsTab(appsTab);
            tabLayout.addTab(appsTab);

            // Hardware Tab
            TabLayout.Tab hardwareTab = tabLayout.newTab();
            setupHardwareTab(hardwareTab);
            tabLayout.addTab(hardwareTab);

            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    int position = tab.getPosition();
                    currentPage = position; // 同步当前页面
                    LogUtils.d(TAG, "onTabSelected: position=" + position + ", isSelected=" + tab.isSelected());
                    if (position == 0) {
                        showAppsPage();
                    } else if (position == 1) {
                        showHardwarePage();
                    }
                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {
                    LogUtils.d(TAG, "onTabUnselected: position=" + tab.getPosition());
                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {
                    LogUtils.d(TAG, "onTabReselected: position=" + tab.getPosition());
                    if (tab.getPosition() == 1) {
                        showDropdownPopup(tab.getCustomView());
                    }
                }
            });

            tabLayout.setTabIndicatorFullWidth(false);
        } catch (Exception e) {
            LogUtils.d(TAG, "设置Tabs失败: " + e.getMessage());
        }
    }

    private void setupAppsTab(TabLayout.Tab tab) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.t16a_layout_tab_item, null);
        TextView textView = view.findViewById(R.id.t16a_tv_tab_item);
        textView.setText("APPS");
        textView.setSingleLine();
        textView.setTextAppearance(R.style.T16A_AppsCenterTabLayout);
        ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) textView.getLayoutParams();
        layoutParams.setMargins(
                DisplayUtils.dp2px(getContext(), getContext().getResources().getInteger(R.integer.integer_all_apps_tab_span)),
                DisplayUtils.dp2px(getContext(), 8),
                DisplayUtils.dp2px(getContext(), getContext().getResources().getInteger(R.integer.integer_all_apps_tab_span)),
                DisplayUtils.dp2px(getContext(), 4)
        );
        textView.setLayoutParams(layoutParams);
        tab.setCustomView(view);
    }

    private void setupHardwareTab(TabLayout.Tab tab) {
        View customView = LayoutInflater.from(getContext()).inflate(R.layout.t16a_layout_tab_hw_item, null);
        TextView tabText = customView.findViewById(R.id.t16a_tabText);
        tabText.setText(hardwareTypes[currentHardwareType]);
        tabText.setSingleLine();
        tabText.setTextAppearance(R.style.T16A_AppsCenterTabLayout);
        ViewGroup.MarginLayoutParams layoutParams = (ViewGroup.MarginLayoutParams) tabText.getLayoutParams();
        layoutParams.setMargins(
                DisplayUtils.dp2px(getContext(), getContext().getResources().getInteger(R.integer.integer_all_apps_tab_span)),
                DisplayUtils.dp2px(getContext(), 8),
                DisplayUtils.dp2px(getContext(), getContext().getResources().getInteger(R.integer.integer_all_apps_tab_span)),
                DisplayUtils.dp2px(getContext(), 4)
        );
        tabText.setLayoutParams(layoutParams);

        int minWidth = DisplayUtils.dp2px(getContext(), 120);
        tabText.setMinWidth(minWidth);

        tabText.setEllipsize(null);
        int horizontalPadding = DisplayUtils.dp2px(getContext(), 16);
        int verticalPadding = DisplayUtils.dp2px(getContext(), 8);
        tabText.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        customView.setLayoutParams(new LinearLayout.LayoutParams(
                TabLayout.LayoutParams.WRAP_CONTENT,
                TabLayout.LayoutParams.WRAP_CONTENT
        ));

        // 移除customView的点击事件，让TabLayout的OnTabSelectedListener和OnTabReselectedListener处理
        tab.setCustomView(customView);
    }

    private void setupDropdownPopup() {
        View popupView = LayoutInflater.from(getContext()).inflate(R.layout.dropdown_list, null);
        lvPopHW = popupView.findViewById(R.id.dropdownListView);
        llPopHWBg = popupView.findViewById(R.id.ll_popHW_bg);

        CustomHardwareAdapter adapter = new CustomHardwareAdapter(
                getContext(), R.layout.t16a_list_item, hardwareTypes);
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
        dropdownPopup.setBackgroundDrawable(getContext().getResources().getDrawable(R.drawable.hw_selector_shape, getContext().getTheme()));
        dropdownPopup.setElevation(8f);
        dropdownPopup.setOutsideTouchable(true);
    }

    private void showDropdownPopup(View anchorView) {
        if (dropdownPopup == null) {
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
        updateHardwareContent();
    }

    private void showAppsPage() {
        LogUtils.d(TAG, "showAppsPage");
        if (rlAppsPage != null) {
            rlAppsPage.setVisibility(View.VISIBLE);
        }
        if (svHardwarePage != null) {
            svHardwarePage.setVisibility(View.GONE);
        }
    }

    private void showHardwarePage() {
        LogUtils.d(TAG, "showHardwarePage");
        if (rlAppsPage != null) {
            rlAppsPage.setVisibility(View.GONE);
        }
        if (svHardwarePage != null) {
            svHardwarePage.setVisibility(View.VISIBLE);
        }
    }

    private void setupAppsPage() {
        try {
            LogUtils.d(TAG, "setupAppsPage");
            allAppsRecyclerView.setPageSize(3, 6);

            dragController = new DragController();
            dragController.setAppDataService(appDataService);

            longPressHandler = new LongPressRecyclerViewHandler(getContext(), blurOverlay, clearIcon,
                    uninstallButton, ll_uninstall, tabLayout, allAppsRecyclerView, this);

            setupRecyclerView();
            setupLongPressHandling();
        } catch (Exception e) {
            LogUtils.d(TAG, "设置APPS页面失败: " + e.getMessage());
        }
    }

    private void setupHardwarePage() {
        updateHardwareContent();
    }

    private void setupRecyclerView() {
        LogUtils.d(TAG, "setupRecyclerView");
        allAppsRecycleViewAdapter = new AppsRecyclerAdapter(allApps, new CallBack() {
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.t16a_apps_item_app, parent, false);
                return new AppsRecyclerAdapter.AppViewHolder(view, AppsContainerView.this);
            }

            @Override
            public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            }
        }, 3, 6, allAppsRecyclerView, dragController, this);
        allAppsRecyclerView.setAdapter(allAppsRecycleViewAdapter);

        allAppsRecyclerView.post(() -> {
            setupItemTouchHelper();
        });
        allAppsRecyclerView.setPageSize(3, 6);

        if (allAppsRecyclerView != null) {
            this.crossPageDragManager = new CrossPageRecycleViewDragManager(allAppsRecyclerView, allAppsRecycleViewAdapter);
        }
    }

    private void setupLongPressHandling() {
        LogUtils.d(TAG, "setupLongPressHandling");
        uninstallButton.setTag(longPressedApp);
        uninstallButton.setOnClickListener(v -> {
            if (longPressedApp == null) {
                longPressedApp = (AppInfo) uninstallButton.getTag();
            }
            if (longPressedApp != null) {
                AppRecycleViewUninstallManager.uninstallApp(getContext(), longPressedApp);
            }
            hideLongPressOverlay();
        });

        blurOverlay.setOnClickListener(v -> hideLongPressOverlay());
    }

    private void setupItemTouchHelper() {
        itemTouchHelper = TouchHelperRecycleViewFactory.createItemTouchHelper(
                getContext(), allAppsRecycleViewAdapter, pageIndex, crossPageDragManager,
                dragController, AppsContainerView.this);
        itemTouchHelper.attachToRecyclerView(allAppsRecyclerView);
        if (allAppsRecycleViewAdapter != null) {
            allAppsRecycleViewAdapter.setItemTouchHelper(itemTouchHelper);
        }
    }

    private void updateHardwareContent() {
        if (hardwareTitle == null || hardwareContent == null) return;

        String[] titles = {
                "HUAWEI HiCar 连接",
                "CarPlay 连接",
                "Android Auto 连接",
                "Baidu CarLife 连接",
                "Mi Car 连接"
        };

        String[] contents = {
                "华为HiCar智慧出行解决方案\n• 手机与车机无缝连接\n• 智能语音助手\n• 丰富的应用生态",
                "Apple CarPlay车载系统\n• iPhone完美兼容\n• Siri语音控制\n• 苹果地图导航",
                "Google Android Auto系统\n• 安卓手机专属\n• Google助手集成\n• 多任务处理",
                "百度CarLife智能互联\n• 跨平台兼容\n• 百度地图导航\n• 小度语音助手",
                "小米Car智能车联\n• 小米生态整合\n• 小爱同学语音\n• 智能家居联动"
        };

        if (currentHardwareType >= 0 && currentHardwareType < titles.length) {
            hardwareTitle.setText(titles[currentHardwareType]);
            hardwareContent.setText(contents[currentHardwareType]);
        }
    }

    public void onConfigurationChanged(Configuration newConfig) {
        if (allAppsRecycleViewAdapter != null) {
            allAppsRecycleViewAdapter.notifyDataSetChanged();
            allAppsRecycleViewAdapter.onConfigurationChanged(newConfig);
        }
        if (hardwareTitle != null) {
            hardwareTitle.setTextColor(getResources().getColor(R.color.app_item_txt_color));
        }
        if (hardwareContent != null) {
            hardwareContent.setTextColor(getResources().getColor(R.color.t16a_app_txt_default_color));
        }
        if (llPopHWBg != null) {
            llPopHWBg.setBackground(getContext().getResources().getDrawable(R.drawable.hw_selector_shape));
        }
        if (rl_all_apps_root != null) {
            rl_all_apps_root.setBackgroundColor(getContext().getResources().getColor(R.color.t16a_all_apps_bg_color));
        }
    }

    // AppDataListener 实现
    @Override
    public void onAppsLoaded(List<AppInfo> apps) {
        try {
            allApps.clear();
            allApps.addAll(apps);
            LogUtils.d(TAG, "onAppsLoaded 加载到应用数量: " + allApps.size());
            if (allAppsRecycleViewAdapter == null) {
                allAppsRecycleViewAdapter = new AppsRecyclerAdapter(allApps, new CallBack() {
                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                        View view = LayoutInflater.from(parent.getContext())
                                .inflate(R.layout.t16a_apps_item_app, parent, false);
                        return new AppsRecyclerAdapter.AppViewHolder(view, AppsContainerView.this);
                    }

                    @Override
                    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
                    }
                }, 3, 6, allAppsRecyclerView, dragController, this);
                allAppsRecyclerView.setAdapter(allAppsRecycleViewAdapter);
                allAppsRecyclerView.setPageSize(3, 6);
            } else {
                allAppsRecycleViewAdapter.updateApps(allApps);
            }
        } catch (Exception e) {
            LogUtils.d(TAG, "加载应用失败");
        }
    }

    @Override
    public void onAppUninstalled(String packageName) {
        LogUtils.d(TAG, "onAppUninstalled: packageName=" + packageName);
        removeAppFromList(packageName);
    }

    @Override
    public void onAppProgressChanged(String packageName, int progress) {
        LogUtils.d(TAG, "onAppProgressChanged: packageName=" + packageName + " progress=" + progress);
    }

    @Override
    public void onUninstallComplete(String packageName) {
        LogUtils.d(TAG, "onUninstallComplete: packageName=" + packageName);
        removeAppFromList(packageName);
    }

    @Override
    public void onAppPositionChanged() {
        LogUtils.d(TAG, "onAppPositionChanged");
    }

    @Override
    public void onDownloadComplete(String packageName) {
        LogUtils.d(TAG, "onDownloadComplete: packageName=" + packageName);
    }

    @Override
    public void onInstallStart(String packageName, boolean isUpdate) {
        LogUtils.d(TAG, "onInstallStart: packageName=" + packageName + ", isUpdate=" + isUpdate);
    }

    @Override
    public void onInstallProgress(String packageName, int progress) {
        LogUtils.d(TAG, "onInstallProgress: packageName=" + packageName + ", progress=" + progress);
        updateInstallingAppProgress(packageName, progress, AppInstallStatus.INSTALLING);
    }

    @Override
    public void onInstallComplete(String packageName) {
        LogUtils.d(TAG, "onInstallComplete: packageName=" + packageName);
        AppInfo completedApp = installingApps.get(packageName);
        if (completedApp != null) {
            removeInstallingApp(packageName);
        }
    }

    @Override
    public void onInstallFailed(String packageName) {
        LogUtils.d(TAG, "onInstallFailed: packageName=" + packageName);
        AppInfo failedApp = installingApps.get(packageName);
        if (failedApp != null) {
            removeInstallingApp(packageName);
        }
    }

    @Override
    public void onAppStateChanged(AppInfo appInfo) {
        LogUtils.d(TAG, "应用状态变化: " + appInfo.packageName);
        updateAppItemView(appInfo);
    }

    @Override
    public void onDownloadStart(String packageName, String appName, boolean isUpdate) {
        LogUtils.d(TAG, "onDownloadStart: " + packageName + ", isUpdate=" + isUpdate);
    }

    @Override
    public void onDownloadProgress(String packageName, String softwareName, String softwareIcon, int progress, int status, long totalSize, long downloadedSize) {
        AppInfo appInfo = findAppInList(packageName);
        if (appInfo != null) {
            appInfo.isUpdate = true;
            appInfo.setDownloadProgress(progress);
            appInfo.installStatus = status;
            appInfo.softwareIcon = softwareName;
            appInfo.title = softwareName;
        } else {
            AppInfo app = new AppInfo(packageName, softwareName, false);
            app.setDownloadProgress(progress);
            app.installStatus = status;
            app.softwareIcon = softwareName;
            app.title = softwareName;
            allApps.add(app);
        }
        if (allAppsRecycleViewAdapter != null) {
            allAppsRecycleViewAdapter.updateApps(allApps);
        }
    }

    @Override
    public void onDownloadFailed(String packageName) {
        LogUtils.d(TAG, "onDownloadFailed: packageName=" + packageName);
        AppInfo failedApp = installingApps.get(packageName);
        if (failedApp != null) {
            removeInstallingAppCompletely(packageName);
        }
    }

    // AppDataListener 辅助方法
    private void updateInstallingAppProgress(String packageName, int progress, int status) {
        AppInfo appInfo = installingApps.get(packageName);
        if (appInfo != null) {
            appInfo.installStatus = status;
            if (status == AppInstallStatus.DOWNLOADING) {
                appInfo.downloadProgress = progress;
            } else {
                appInfo.installProgress = progress;
            }
            updateAppItemView(appInfo);
        }
    }

    private void removeInstallingApp(String packageName) {
        installingApps.remove(packageName);
        removeAppFromList(packageName);
    }

    private void updateAppItemView(AppInfo appInfo) {
        post(() -> {
            if (allAppsRecycleViewAdapter != null) {
                allAppsRecycleViewAdapter.updateAppState(appInfo);
            }
        });
    }

    private void removeAppFromList(String packageName) {
        post(() -> {
            if (allAppsRecycleViewAdapter != null) {
                allAppsRecycleViewAdapter.removeApp(packageName);
            }
        });
    }

    private void removeInstallingAppCompletely(String packageName) {
        installingApps.remove(packageName);
        removeAppFromList(packageName);
    }

    private AppInfo findAppInList(String packageName) {
        if (allApps != null) {
            for (AppInfo app : allApps) {
                if (app.packageName.equals(packageName)) {
                    return app;
                }
            }
        }
        return null;
    }

    // 公开方法供其他类调用
    public void showLongPressOverlay(AppInfo appInfo, View itemView) {
        longPressedApp = appInfo;
        longPressedView = itemView;
        longPressHandler.showLongPressOverlay(appInfo, itemView, rl_all_apps_root);
    }

    public void hideLongPressOverlay() {
        longPressHandler.hideLongPressOverlay(longPressedView);
        longPressedView = null;
    }

    public void onAppItemClick(AppInfo appInfo) {
        LogUtils.d(TAG, "应用点击: " + appInfo.packageName + ", 状态: " + appInfo.installStatus);

        if (appInfo.installStatus == AppInstallStatus.DOWNLOADING ||
                appInfo.installStatus == AppInstallStatus.INSTALLING) {
            LogUtils.d(TAG, appInfo.title + " 正在安装中");
        } else {
            try {
                Intent intent = appInfo.getIntent();
                getContext().startActivity(intent);
            } catch (Exception e) {
                LogUtils.d(TAG, "启动应用失败: " + appInfo.packageName);
            }
        }
    }

    public int findAppPosition(AppInfo appInfo) {
        if (allAppsRecycleViewAdapter != null && allAppsRecycleViewAdapter.getApps() != null) {
            List<AppInfo> apps = allAppsRecycleViewAdapter.getApps();
            for (int i = 0; i < apps.size(); i++) {
                if (apps.get(i).packageName.equals(appInfo.packageName)) {
                    return i;
                }
            }
        }
        return RecyclerView.NO_POSITION;
    }

    // 拖拽编辑模式相关方法
    public void onDragStart(AppInfo appInfo) {
        LogUtils.d(TAG, "onDragStart: " + appInfo.packageName);
        draggedApp = appInfo;
        if (!isEditMode) {
            isEditMode = true;
            showEditMode();
        }
    }

    public void onDragEnd() {
        LogUtils.d(TAG, "onDragEnd");
        // 保持编辑模式，等待用户点击完成
    }

    private void showEditMode() {
        LogUtils.d(TAG, "showEditMode");
        if (btnFinish != null) {
            btnFinish.setVisibility(View.VISIBLE);
        }
        // 显示所有应用的加号（除了被拖拽的应用）
        showAddBadges();
    }

    private void finishEditMode() {
        LogUtils.d(TAG, "finishEditMode");
        isEditMode = false;
        draggedApp = null;
        if (btnFinish != null) {
            btnFinish.setVisibility(View.GONE);
        }
        // 隐藏所有加号
        hideAddBadges();
    }

    private void showAddBadges() {
        if (allAppsRecycleViewAdapter == null) return;
        LogUtils.d(TAG, "showAddBadges: calling adapter.showAddBadges, draggedApp=" + (draggedApp != null ? draggedApp.packageName : "null"));
        allAppsRecycleViewAdapter.showAddBadges(draggedApp);
    }

    private void hideAddBadges() {
        if (allAppsRecycleViewAdapter == null) return;
        allAppsRecycleViewAdapter.hideAddBadges();
    }

    public void onMoveDragEnd() {
        saveCurrentOrderToDatabase();
    }

    private void saveCurrentOrderToDatabase() {
        if (appDataService != null) {
            appDataService.saveAppPositions(allApps);
        }
    }

    public AppDataService getAppDataService() {
        return appDataService;
    }

    public RelativeLayout getRlAllAppsRoot() {
        return rl_all_apps_root;
    }

    public ImageView getBlurOverlay() {
        return blurOverlay;
    }

    public ImageView getClearIcon() {
        return clearIcon;
    }

    public TextView getUninstallButton() {
        return uninstallButton;
    }

    public LinearLayout getLlUninstall() {
        return ll_uninstall;
    }

    public TabLayout getTabLayout() {
        return tabLayout;
    }

    public PageRecyclerView getRecyclerView() {
        return allAppsRecyclerView;
    }

    /**
     * 回弹到顶部
     */
    private void springBack() {
        if (isAnimating) return;
        isAnimating = true;

        animate()
                .translationY(0)
                .setDuration(300)
                .setInterpolator(new DecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        isAnimating = false;
                    }
                })
                .start();
    }

    /**
     * 向下滑出界面
     */
    private void slideOut() {
        if (isAnimating) return;
        isAnimating = true;

        animate()
                .translationY(screenHeight)
                .setDuration(300)
                .setInterpolator(new AccelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        isAnimating = false;
                        if (onDismissListener != null) {
                            onDismissListener.onDismiss();
                        }
                    }
                })
                .start();
    }

    /**
     * 从底部弹出显示
     */
    public void slideIn() {
        if (isAnimating) return;
        isAnimating = true;

        setTranslationY(screenHeight);
        animate()
                .translationY(0)
                .setDuration(350)
                .setInterpolator(new DecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        isAnimating = false;
                    }
                })
                .start();
    }

    public void setOnDismissListener(OnDismissListener listener) {
        this.onDismissListener = listener;
    }
}
