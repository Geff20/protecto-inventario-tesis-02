package com.cbx.inventario.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.cbx.inventario.Models.TmInventario;
import com.cbx.inventario.R;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;

public class TmInventarioAdapter extends BaseAdapter {

    private Context context;
    LayoutInflater layoutInflater;
    private ArrayList<TmInventario> tmInventario;

    public TmInventarioAdapter(Context context, ArrayList<TmInventario> tmInventario) {
        this.context = context;
        this.layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.tmInventario = tmInventario;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }


    @Override
    public int getCount() {
        return tmInventario.size();
    }

    @Override
    public Object getItem(int position) {
        return tmInventario.get(position);
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup viewGroup) {
        final ViewHolder mHolder;
        if (convertView == null) {
            convertView = layoutInflater.inflate(R.layout.component_list_item_inventary, null);
            mHolder = new ViewHolder();
            mHolder.mTextCodigo =  convertView.findViewById(R.id.tv_codigo);
            mHolder.mTextAlmacen =  convertView.findViewById(R.id.tv_almacen);
            mHolder.mTextUbicacion =  convertView.findViewById(R.id.tv_ubicacion);
            mHolder.chipCantidad =  convertView.findViewById(R.id.chip_cantidad);

            mHolder.mTextCodigo.setText(tmInventario.get(position).getNvcCoProdu());
            mHolder.mTextAlmacen.setText(tmInventario.get(position).getNvcNoAlmac());
            mHolder.mTextUbicacion.setText(tmInventario.get(position).getNvcNoUbica());
            mHolder.chipCantidad.setText("Cantidad "+tmInventario.get(position).getIntNuRegis());
            convertView.setTag(mHolder);
        } else {
            mHolder = (ViewHolder) convertView.getTag();
            mHolder.mTextCodigo.setText(tmInventario.get(position).getNvcCoProdu());
            mHolder.mTextAlmacen.setText(tmInventario.get(position).getNvcNoAlmac());
            mHolder.mTextUbicacion.setText(tmInventario.get(position).getNvcNoUbica());
            mHolder.chipCantidad.setText("Cantidad "+tmInventario.get(position).getIntNuRegis());
        }
        return convertView;
    }

    private static class ViewHolder {
        private TextView mTextCodigo, mTextAlmacen, mTextUbicacion, mTextCantidad;
        private Chip chipCantidad;
    }
}
