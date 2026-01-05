// AppUninstallManager.java - 应用卸载管理
package com.chery.allapps.t16a.ui.drag;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.chery.allapps.R;
import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.Iterator;
import java.util.List;

public class AppRecycleViewUninstallManager {
    private static final String TAG = "AppUninstallManager";

    private Context context;
    private AppsRecyclerAdapter adapter;
    private DragController dragController;

    public AppRecycleViewUninstallManager(Context context, AppsRecyclerAdapter adapter, DragController dragController) {
        this.context = context;
        this.adapter = adapter;
        this.dragController = dragController;
    }

    public void removeAppFromList(String packageName, List<AppInfo> allApps) {
        boolean removed = false;
        Iterator<AppInfo> iterator = allApps.iterator();
        while (iterator.hasNext()) {
            AppInfo app = iterator.next();
            if (app.packageName.equals(packageName)) {
                iterator.remove();
                removed = true;
                break;
            }
        }

        if (removed) {
            adapter.notifyDataSetChanged();
            if (dragController != null) {
                dragController.saveAppOrder(allApps);
            }
            LogUtils.d(TAG, "App removed from list: " + packageName);
        }
    }

    public static void uninstallApp(Context context, AppInfo appInfo) {
        performUninstall(context, appInfo);
    }

    private static void showUninstallDialog(Context context, AppInfo appInfo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_uninstall_confirm, null);
        builder.setView(dialogView);

        TextView title = dialogView.findViewById(R.id.title);
        TextView message = dialogView.findViewById(R.id.message);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);
        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm);

        title.setText("确认卸载");
        message.setText("确定要卸载 \"" + appInfo.title + "\" 吗？");

        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            performUninstall(context, appInfo);
        });

        dialog.show();
    }

    private static void performUninstall(Context context, AppInfo appInfo) {
        try {
            Intent intent = new Intent(Intent.ACTION_DELETE);
            intent.setData(Uri.parse("package:" + appInfo.packageName));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            LogUtils.d(TAG,"无法卸载应用");
        }
    }

    public void release() {
        // 清理资源，如果有广播接收器等
    }
}