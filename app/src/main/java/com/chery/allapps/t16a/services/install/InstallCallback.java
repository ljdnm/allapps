package com.chery.allapps.t16a.services.install;

public interface InstallCallback {
        void onInstallStart(String packageName, boolean isUpdate);
        void onInstallProgress(String packageName, int progress);
        void onInstallSuccess(String packageName);
        void onInstallFailed(String packageName);
    }