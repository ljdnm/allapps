package com.chery.allapps.t16a.hw;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.chery.allapps.R;

public class HardwareFragment extends Fragment {
    private static final String ARG_HARDWARE_TYPE = "hardware_type";

    private int hardwareType = 0;
    private TextView hardwareTitle;
    private TextView hardwareContent;

    public static HardwareFragment newInstance() {
        return newInstance( 0);
    }

    public static HardwareFragment newInstance( int hardwareType) {
        HardwareFragment fragment = new HardwareFragment();
        fragment.hardwareType = hardwareType;
        return fragment;
    }



    public void updateHardwareType(int hardwareType) {
        this.hardwareType = hardwareType;
        updateHardwareContent();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_hardware, container, false);
        hardwareTitle = view.findViewById(R.id.hardwareTitle);
        hardwareContent = view.findViewById(R.id.hardwareContent);
        updateHardwareContent();
        return view;
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        hardwareTitle.setTextColor(getResources().getColor(R.color.app_item_txt_color));
        hardwareContent.setTextColor(getResources().getColor(R.color.t16a_app_txt_default_color));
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

        if (hardwareType >= 0 && hardwareType < titles.length) {
            hardwareTitle.setText(titles[hardwareType]);
            hardwareContent.setText(contents[hardwareType]);
        }
    }

}