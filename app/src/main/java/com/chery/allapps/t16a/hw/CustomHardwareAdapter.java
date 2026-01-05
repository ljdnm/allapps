package com.chery.allapps.t16a.hw;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.chery.allapps.R;

/**
 * 自定义 ArrayAdapter，匹配 t16a_list_item 布局
 */
public class CustomHardwareAdapter extends ArrayAdapter<String> {

    // 布局资源ID（你的item布局）
    private int resourceId;

    /**
     * 构造方法
     * @param context 上下文
     * @param resource item布局资源ID
     * @param objects 数据集合
     */
    public CustomHardwareAdapter(Context context, int resource, String[] objects) {
        super(context, resource, objects);
        this.resourceId = resource;
    }

    /**
     * 重写getView方法，实现自定义item显示
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        String hardwareType = getItem(position);

        ViewHolder viewHolder;
        if (convertView == null) {

            convertView = LayoutInflater.from(getContext()).inflate(resourceId, parent, false);

            viewHolder = new ViewHolder();
            viewHolder.textView = convertView.findViewById(android.R.id.text1);


            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.textView.setText(hardwareType);
        viewHolder.textView.setTextColor(getContext().getColor(R.color.app_item_txt_color));
//        if(DarkModeUtils.isDarkMode(getContext())){
//            LogUtils.d("CustomHardwareAdapter ", " CustomHardwareAdapter DarkModeUtils is night");
//            viewHolder.textView.setTextColor(getContext().getColor(R.color.t16a_lv_item_txt_night_color));
//        }else{
//            LogUtils.d("CustomHardwareAdapter ", " CustomHardwareAdapter DarkModeUtils is day");
//            viewHolder.textView.setTextColor(getContext().getColor(R.color.t16a_lv_item_txt_day_color));
//        }
        return convertView;
    }

    static class ViewHolder {
        TextView textView;
    }
}