package com.cbx.inventario.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.cbx.inventario.Models.Warehouse;
import com.cbx.inventario.R;

import java.util.ArrayList;

public class WarehouseAdapter extends BaseAdapter {

    private Context context;
    LayoutInflater layoutInflater;
    private ArrayList<Warehouse> warehouse;

    TextView tvNam;

    public WarehouseAdapter(Context context, ArrayList<Warehouse> warehouse) {
        this.context = context;
        this.warehouse = warehouse;
        this.layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }


    @Override
    public int getCount() {
        return warehouse.size();
    }

    @Override
    public Object getItem(int position) {
        return warehouse.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
        View viewCheck = layoutInflater.inflate(android.R.layout.simple_list_item_1, null);
        tvNam = viewCheck.findViewById(android.R.id.text1);
        tvNam.setText(warehouse.get(position).getNombre());
        return viewCheck;
    }
}
