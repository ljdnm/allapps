package com.chery.allapps.t16a.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.chery.allapps.R;
import com.chery.allapps.t16a.MainPagerAdapter;
import com.chery.allapps.t16a.hw.CustomHardwareAdapter;
import com.chery.allapps.t16a.services.AppDataService;
import com.chery.allapps.t16a.utils.DisplayUtils;
import com.chery.allapps.t16a.utils.LogUtils;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AppsContainerView extends RelativeLayout {
    private static final String TAG = "AppsContainerView";

    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private MainPagerAdapter pagerAdapter;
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
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        rl_all_apps_root = findViewById(R.id.rl_all_apps_root);
        blurOverlay = findViewById(R.id.blur_overlay);
        clearIcon = findViewById(R.id.clear_icon);
        uninstallButton = findViewById(R.id.uninstall_button);
        ll_uninstall = findViewById(R.id.ll_uninstall);
    }

    public void initialize(AppDataService appDataService) {
        this.appDataService = appDataService;
        appDataService.initialize();
        setupViewPager();
    }

    private void setupViewPager() {
        try {
            LogUtils.d(TAG, "setupViewPager");
            pagerAdapter = new MainPagerAdapter(fragmentActivity, appDataService, viewPager);
            viewPager.setAdapter(pagerAdapter);
            viewPager.setUserInputEnabled(false);

            new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                LogUtils.d(TAG, "TabLayoutMediator position=" + position);
                if (position == 0) {
                    setupAppsTab(tab);
                } else if (position == 1) {
                    setupHardwareTab(tab);
                    LogUtils.d(TAG, "onConfigureTab: position = " + position);
                }
            }).attach();
            LogUtils.d(TAG, "setupViewPager after");

            tabLayout.setTabIndicatorFullWidth(false);
        } catch (Exception e) {
            LogUtils.d(TAG, "设置ViewPager失败");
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
        tab.setCustomView(customView);

        tabText.setEllipsize(null);
        int horizontalPadding = DisplayUtils.dp2px(getContext(), 16);
        int verticalPadding = DisplayUtils.dp2px(getContext(), 8);
        tabText.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        customView.setLayoutParams(new LinearLayout.LayoutParams(
                TabLayout.LayoutParams.WRAP_CONTENT,
                TabLayout.LayoutParams.WRAP_CONTENT
        ));

        customView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TabLayout.Tab currentTab = tabLayout.getTabAt(1);
                if (currentTab != null) {
                    if (viewPager.getCurrentItem() == 1) {
                        showDropdownPopup(v);
                    } else {
                        viewPager.setCurrentItem(1, true);
                    }
                }
            }
        });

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
        pagerAdapter.setCurrentHardwareType(currentHardwareType);
        pagerAdapter.notifyItemChanged(1);
    }

    public void onConfigurationChanged(Configuration newConfig) {
        if (pagerAdapter != null) {
            pagerAdapter.notifyDataSetChanged();
            pagerAdapter.onConfigurationChanged(newConfig);
        }
        if (llPopHWBg != null) {
            llPopHWBg.setBackground(getContext().getResources().getDrawable(R.drawable.hw_selector_shape));
        }
        if (rl_all_apps_root != null) {
            rl_all_apps_root.setBackgroundColor(getContext().getResources().getColor(R.color.t16a_all_apps_bg_color));
        }
    }

    public AppDataService getAppDataService() {
        return appDataService;
    }

    public MainPagerAdapter getPagerAdapter() {
        return pagerAdapter;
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

    public ViewPager2 getViewPager() {
        return viewPager;
    }
}
