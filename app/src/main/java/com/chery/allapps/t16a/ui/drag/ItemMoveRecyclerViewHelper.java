// ItemMoveHelper.java
package com.chery.allapps.t16a.ui.drag;

import com.chery.allapps.t16a.bean.AppInfo;
import com.chery.allapps.t16a.ui.view.AppsRecyclerAdapter;
import com.chery.allapps.t16a.utils.LogUtils;

import java.util.List;

public class ItemMoveRecyclerViewHelper {
    private static final String TAG = "drag debug ItemMoveHelper";

    public static boolean moveItem(AppsRecyclerAdapter adapter, List<AppInfo> apps, int pageIndex,
                                   int fromPosition, int toPosition) {
        LogUtils.d(TAG, "Moving item in page " + pageIndex + " from " + fromPosition + " to " + toPosition);

        if (fromPosition < 0 || fromPosition >= apps.size() ||
                toPosition < 0 || toPosition >= apps.size()) {
            LogUtils.d(TAG, "Invalid positions: from=" + fromPosition + ", to=" + toPosition + ", size=" + apps.size());
            return false;
        }

        if (fromPosition == toPosition) {
            LogUtils.d(TAG, "Same position, no move needed");
            return true;
        }

        try {
            LogUtils.d(TAG, "Before move - From: " + apps.get(fromPosition).title + ", To: " + apps.get(toPosition).title);
            
            AppInfo movedApp = apps.remove(fromPosition);
            apps.add(toPosition, movedApp);

            LogUtils.d(TAG, "After move - New positions: " + apps.get(toPosition).title + " at " + toPosition);

            adapter.notifyItemMoved(fromPosition, toPosition);

            LogUtils.d(TAG, "Move completed successfully from " + fromPosition + " to " + toPosition);
            return true;
        } catch (Exception e) {
            LogUtils.d(TAG, "Error during move: " + e.getMessage()+"   "+e);
            return false;
        }
    }
}