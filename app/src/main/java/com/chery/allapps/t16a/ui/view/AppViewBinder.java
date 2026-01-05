// AppViewBinder.java
package com.chery.allapps.t16a.ui.view;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.chery.allapps.R;
import com.chery.allapps.t16a.bean.AppInfo;

public class AppViewBinder {
    private static final String TAG = "ljd down AppViewBinder";

    public static void bindAppView(AppInfo app, TextView appName, ImageView appIcon, 
                                 View itemView, Context context) {
        if (appName != null) {
            appName.setTextColor(context.getColor(R.color.app_item_txt_color));
            appName.setText(app.title != null ? app.title : "Unknown");
        }
        if (appIcon != null) {
            if (app.icon != null) {
                appIcon.setImageDrawable(app.icon);
            } else if(app.softwareIcon!=null&&!app.softwareIcon.isEmpty()){
                try{
//                RequestOptions requestOptions = new RequestOptions()
//                        .placeholder(R.drawable.placeholder)
//                        .error(R.drawable.error)
//                        .diskCacheStrategy(DiskCacheStrategy.ALL);
//
//                Glide.with(context)
//                        .load(app.softwareIcon)
//                        .apply(requestOptions)
//                        .transition(DrawableTransitionOptions.withCrossFade())
//                        .into(appIcon);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }

                appIcon.setImageResource(R.drawable.ic_carlink_tip);
            }else {
                appIcon.setImageResource(R.drawable.ic_carlink_tip);
            }
        }

    }

}