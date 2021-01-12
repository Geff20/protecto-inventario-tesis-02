package com.cbx.inventario.Adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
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
            mHolder.mTextId = convertView.findViewById(R.id.tv_id);
            mHolder.mTextCodigo =  convertView.findViewById(R.id.tv_codigo);
            mHolder.mTextAlmacen =  convertView.findViewById(R.id.tv_almacen);
            mHolder.mTextUbicacion =  convertView.findViewById(R.id.tv_ubicacion);
            mHolder.mTextCantidad =  convertView.findViewById(R.id.textViewCantidadRegistro);
            mHolder.mTextDelete = convertView.findViewById(R.id.textViewDeleteRegistro);

            mHolder.mTextId.setText(String.valueOf(tmInventario.get(position).getId()));
            mHolder.mTextCodigo.setText(tmInventario.get(position).getNvcCoProdu());
            mHolder.mTextAlmacen.setText(tmInventario.get(position).getNvcNoAlmac());
            mHolder.mTextUbicacion.setText(tmInventario.get(position).getNvcNoUbica());
            mHolder.mTextCantidad.setText("Cantidad "+tmInventario.get(position).getIntNuRegis());

            TmInventarioDAO tmInventarioDAO = new TmInventarioDAO(context).openSQLite(false);
            int btEliminado = tmInventarioDAO.bitEliminado();

            if(btEliminado == 1){
                GlobalEstatic.bitDelete=1;
                mHolder.mTextDelete.setVisibility(View.VISIBLE);
            }else{
                GlobalEstatic.bitDelete=0;
                mHolder.mTextDelete.setVisibility(View.GONE);
            }

            convertView.setTag(mHolder);
        } else {
            TmInventarioDAO tmInventarioDAO = new TmInventarioDAO(context).openSQLite(false);
            int btEliminado = tmInventarioDAO.bitEliminado();

            mHolder = (ViewHolder) convertView.getTag();
            mHolder.mTextId.setText(tmInventario.get(position).getId()+"");
            mHolder.mTextCodigo.setText(tmInventario.get(position).getNvcCoProdu());
            mHolder.mTextAlmacen.setText(tmInventario.get(position).getNvcNoAlmac());
            mHolder.mTextUbicacion.setText(tmInventario.get(position).getNvcNoUbica());
            mHolder.mTextCantidad.setText("Cantidad "+tmInventario.get(position).getIntNuRegis());

            if(btEliminado == 1){
                mHolder.mTextDelete.setVisibility(View.VISIBLE);
            }else{
                mHolder.mTextDelete.setVisibility(View.GONE);
            }
        }
        return convertView;
    }

    private static class ViewHolder {
        private TextView mTextId,mTextCodigo, mTextAlmacen, mTextUbicacion, mTextCantidad, mTextDelete;
    }
}
