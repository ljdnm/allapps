package com.chery.allapps.t16a.utils;

import android.util.Log;

/**
 * 从systemUi 复制来的 日志管理打印
 *
 * @author fanshaofeng
 */
public class LogUtils {
    private static final boolean DEBUGABLE = true;
    private static final String LOG_TAG = "Launcher: =  ";

    public static void v(String tag, String msg){
        if(DEBUGABLE){
            Log.v(LOG_TAG + tag, msg);
        }
    }
    public static void d(String msg){
        if(DEBUGABLE){
            Log.d(LOG_TAG, msg);
        }
    }

    public static void d(String tag, String msg){
        if(DEBUGABLE){
            Log.d(LOG_TAG + tag, msg);
        }
    }

    public static void i(String msg){
        if(DEBUGABLE){
            Log.i(LOG_TAG, msg);
        }
    }

    public static void i(String tag, String msg){
        if(DEBUGABLE){
            Log.i(LOG_TAG + tag, msg);
        }
    }

    public static void w(String tag, String msg){
        if(DEBUGABLE){
            Log.w(LOG_TAG + tag, msg);
        }
    }


    public static void e(String msg){
        if(DEBUGABLE){
            Log.e(LOG_TAG, msg);
        }
    }

    public static void e(String tag, String msg){
        if(DEBUGABLE){
            Log.e(LOG_TAG + tag, msg);
        }
    }

    public static void e(String tag, String message, Throwable throwable){
        if(DEBUGABLE){
            Log.e(LOG_TAG + tag,"", throwable);
        }
    }

    public static void e(String tag, Throwable throwable){
        if(DEBUGABLE){
            Log.e(LOG_TAG + tag,"", throwable);
        }
    }
}
