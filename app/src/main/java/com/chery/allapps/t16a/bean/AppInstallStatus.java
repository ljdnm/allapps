// AppInstallStatus.java
package com.chery.allapps.t16a.bean;

public class AppInstallStatus {

    public static final int IDLE = -2;            // 空闲/未安装
    public static final int DOWNLOADING = 0;     // 下载中
    public static final int INSTALLING = 2;      // 安装中
    public static final int SUCCESS = 1;         // 成功
    public static final int FAILED = -1;          // 失败
    public static final int UNINSTALLED = 5;     // 已卸载

    public static String getStatusText(int status, int progress) {
        switch (status) {
            case DOWNLOADING:
                return "下载中 " + progress + "%";
            case INSTALLING:
                return "安装中 " + progress + "%";
            case SUCCESS:
                return "安装成功";
            case FAILED:
                return "安装失败";
            default:
                return "";
        }
    }
}