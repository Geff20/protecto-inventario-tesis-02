package com.cbx.inventario.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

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

    @SuppressLint("ViewHolder")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        convertView = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);

        TextView textCodigo = convertView.findViewById(android.R.id.text1);
        TextView textLongitud = convertView.findViewById(android.R.id.text2);

        textCodigo.setText(scanDemo.get(position).getCodigo());
        textLongitud.setText(scanDemo.get(position).getLongitud());

        return convertView;
    }

}
