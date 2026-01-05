package com.chery.allapps.t16a.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.widget.Toast;

// PowerStateManager.java
public class PowerStateManager extends BroadcastReceiver {
    private Context context;
    private boolean isOnState = false;
    
    public PowerStateManager(Context context) {
        this.context = context;
        registerPowerReceiver();
    }
    
    private void registerPowerReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        context.registerReceiver(this, filter);
    }
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_POWER_CONNECTED.equals(action)) {
            isOnState = true;
        } else if (Intent.ACTION_POWER_DISCONNECTED.equals(action)) {
            isOnState = false;
        }
    }
    
    public boolean canLaunchApp() {
        return isOnState;
    }
    
    public void showPowerStateToast() {
        if (!isOnState) {
            Toast.makeText(context, "请将电源切换至ON档", Toast.LENGTH_SHORT).show();
        }
    }
}