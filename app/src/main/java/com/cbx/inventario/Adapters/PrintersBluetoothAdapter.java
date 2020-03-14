package com.cbx.inventario.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.cbx.inventario.Models.PrintersBluetooth;
import com.cbx.inventario.R;


import java.util.ArrayList;

public class PrintersBluetoothAdapter extends BaseAdapter {

    private Context context;
    LayoutInflater layoutInflater;
    private ArrayList<PrintersBluetooth> printersBluetooth;

    TextView tvCodigo, tvLongitud;

    public PrintersBluetoothAdapter(Context context, ArrayList<PrintersBluetooth> printersBluetooth) {
        this.context = context;
        this.printersBluetooth = printersBluetooth;
        this.layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return printersBluetooth.size();
    }

    @Override
    public Object getItem(int position) {
        return printersBluetooth.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(int position, View view, ViewGroup viewGroup) {
        ViewGroup viegroup = (ViewGroup) layoutInflater.inflate(R.layout.component_list_item_printer, null);

        tvCodigo = viegroup.findViewById(R.id.tv_name);
        tvCodigo.setText(printersBluetooth.get(position).getName().toUpperCase());

        return viegroup;
    }
}
