package com.cbx.inventario.Adapters;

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


    @Override
    public View getView(int position, View convertView, ViewGroup viewGroup) {
        final ViewHolder mHolder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.component_list_item_1, null);
            mHolder = new ViewHolder();
            mHolder.mText =  convertView.findViewById(android.R.id.text1);
            mHolder.mText.setText(warehouse.get(position).getNombre());
            convertView.setTag(mHolder);
        } else {
            mHolder = (ViewHolder) convertView.getTag();
            mHolder.mText.setText(warehouse.get(position).getNombre());
        }
        return convertView;
    }

    private static class ViewHolder {
        private TextView mText;
    }
}
