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
    LayoutInflater layoutInflater;
    private ArrayList<ScanDemo> scanDemo;

    TextView tvCodigo, tvLongitud;

    public ScanDemoAdapter(Context context, ArrayList<ScanDemo> scandemo) {
        this.context = context;
        this.scanDemo = scandemo;
        this.layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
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
    public View getView(int position, View view, ViewGroup viewGroup) {
        ViewGroup viegroup = (ViewGroup) layoutInflater.inflate(android.R.layout.simple_list_item_2, null);

        tvCodigo = viegroup.findViewById(android.R.id.text1);
        tvLongitud = viegroup.findViewById(android.R.id.text2);

        tvCodigo.setText(scanDemo.get(position).getCodigo());
        tvLongitud.setText(scanDemo.get(position).getLongitud());

        return viegroup;
    }

}
