// AppCenterAppInfo.java - 对应应用中心返回的数据结构
package com.chery.allapps.t16a.appcenter;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.bean.AppInstallStatus;

public class AppCenterAppInfo {
    private String softwareId;
    private String softwareName;
    private String softwareIcon;
    private String packageName;
    private float progress = -1;
    private int status;
    
    // status 常量
    public static final int STATUS_DOWNLOADING = 0;
    public static final int STATUS_SUCCESS = 1;
    public static final int STATUS_FAILED = -1;
    public static final int STATUS_CANCELED = 2;

    public AppCenterAppInfo(String packageName, String softwareName, float progress, int status) {

        this.packageName = packageName;
        this.softwareName = softwareName;
        this.progress = progress;
        this.status = status;
    }

    public AppCenterAppInfo() {

    }

    // getters and setters
    public String getSoftwareId() { return softwareId; }
    public void setSoftwareId(String softwareId) { this.softwareId = softwareId; }
    
    public String getSoftwareName() { return softwareName; }
    public void setSoftwareName(String softwareName) { this.softwareName = softwareName; }
    
    public String getSoftwareIcon() { return softwareIcon; }
    public void setSoftwareIcon(String softwareIcon) { this.softwareIcon = softwareIcon; }
    
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    
    public float getProgress() { return progress; }
    public void setProgress(float progress) { this.progress = progress; }
    
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    
    // 转换方法
    public AppInfo toAppInfo() {
        AppInfo appInfo = new AppInfo();
        appInfo.packageName = this.packageName;
        appInfo.title = this.softwareName;
        appInfo.isUpdate = isUpdateOperation(); // 需要判断是否是更新
        appInfo.installStatus = convertStatus(this.status);
        appInfo.downloadProgress = (int) this.progress;
        return appInfo;
    }
    
    private int convertStatus(int centerStatus) {
        switch (centerStatus) {
            case STATUS_DOWNLOADING:
                return AppInstallStatus.DOWNLOADING;
            case STATUS_SUCCESS:
                return AppInstallStatus.SUCCESS;
            case STATUS_FAILED:
                return AppInstallStatus.FAILED;
            case STATUS_CANCELED:
                return AppInstallStatus.FAILED; // 取消也视为失败
            default:
                return AppInstallStatus.IDLE;
        }
    }
    
    private boolean isUpdateOperation() {
        // 这里需要判断是更新还是新安装
        // 可以通过检查本地是否已安装该包名来判断
        return false; // 暂时返回false，实际需要实现
    }
}