package com.chery.allapps.t16a;

import com.chery.allapps.BuildConfig;

public class Config {
    public static final boolean USE_REAL_APP_CENTER = false; //  true: 生产环境, false: 测试环境
    
    // 或者根据 BuildConfig 自动判断
    public static boolean useRealAppCenter() {
        return BuildConfig.DEBUG ? false : true;

    }
}