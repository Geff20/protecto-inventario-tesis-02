package com.cbx.inventario.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import android.widget.TwoLineListItem;
import com.cbx.inventario.Models.ScanDemo;
import java.util.ArrayList;

public class ScanDemoAdapter extends BaseAdapter {
    private Context context;
    private ArrayList<ScanDemo> scanDemo;

    public ScanDemoAdapter(Context context, ArrayList<ScanDemo> scandemo) {
        this.context = context;
        this.scanDemo = scandemo;
    }

    @Override
    public int getCount() {
        return scanDemo.size();
    }

    @Override
    public Object getItem(int position) {
        return scanDemo.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        TwoLineListItem twoLineListItem;
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            twoLineListItem = (TwoLineListItem) inflater.inflate(android.R.layout.simple_list_item_2, null);
        } else {
            twoLineListItem = (TwoLineListItem) convertView;
        }

        TextView text1 = twoLineListItem.getText1();
        TextView text2 = twoLineListItem.getText2();

        text1.setText(scanDemo.get(position).getCodigo());
        text2.setText(scanDemo.get(position).getLongitud());

        return twoLineListItem;
    }
}
