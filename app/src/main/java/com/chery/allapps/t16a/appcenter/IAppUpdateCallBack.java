package com.chery.allapps.t16a.appcenter;

import android.os.RemoteException;

public interface IAppUpdateCallBack {
    void onAppInfoReceived(AppCenterAppInfo info) throws RemoteException;
    void onAppListReceived(java.util.List<AppCenterAppInfo> infos) throws RemoteException;
}