package com.cbx.inventario.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.Warehouse;

import java.util.ArrayList;
import java.util.List;

public class WarehouseDAO {
    private final String tableName = "tmalmacen";
    private String dateTime = Helpers.getCurrentDate();
    private Context context;
    private HelperDB helper;
    private SQLiteDatabase midb;

    public WarehouseDAO(Context contexto) {
        this.context = contexto;
    }

    public WarehouseDAO openSQLite(boolean accion) {
        helper = new HelperDB(context);
        midb = helper.openBD(accion);
        return this;
    }

    public void closeSQLite() {
        helper.close();
    }


    public void deleteWarehouseAll() {
        midb.execSQL("delete from " + tableName);
        midb.execSQL("delete from sqlite_sequence where name='" + tableName + "'");
    }

    public long createWarehouse(Warehouse objE) {
        ContentValues content = new ContentValues();
        content.put("nombre", objE.getNombre());
        content.put("descripcion", objE.getDescripcion());
        content.put("created_at", dateTime);
        content.put("updated_at", dateTime);
        return midb.insert(tableName, null, content);
    }

    public int updateWarehouse(Warehouse objE) {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("nombre", objE.getNombre());
        content.put("descripcion", objE.getDescripcion());
        content.put("updated_at", dateTime);
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};

        return midb.update(tableName, content, clausula_where, argumentos_where);
    }

    public boolean updatedetails(Warehouse objE)
    {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("nombre", objE.getNombre());
        content.put("descripcion", objE.getDescripcion());
        content.put("updated_at", dateTime);
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};

        int i =  midb.update(tableName, content, clausula_where, argumentos_where);
        return i > 0;
    }

    public int deleteWarehouse(Warehouse objE) {
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};
        return midb.delete(tableName, clausula_where, argumentos_where);
    }


    public ArrayList<Warehouse> getWarehouseList() {
        Cursor c = midb.rawQuery("select * from " + tableName +" ORDER BY id DESC", null);
        ArrayList<Warehouse> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new Warehouse(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getString(5)
            ));
        }
        c.close();
        return lista;
    }

    public List<Warehouse> getListSpinner() {
        Cursor c = midb.rawQuery("select * from "+tableName+" order by id desc", null);
        List<Warehouse> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new Warehouse(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getString(5)
            ));
        }
        c.close();
        return lista;
    }

}
