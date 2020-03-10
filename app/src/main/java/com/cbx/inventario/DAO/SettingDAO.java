package com.cbx.inventario.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.Setting;

import java.util.ArrayList;
import java.util.List;

public class SettingDAO {
    private final String tableName = "tmconfig";
    private String dateTime = Helpers.getCurrentDate();
    Context context;
    HelperDB helper;
    SQLiteDatabase midb;

    public SettingDAO(Context contexto) {
        this.context = contexto;
    }

    public SettingDAO openSQLite(boolean accion) {
        helper = new HelperDB(context);
        midb = helper.openBD(accion);
        return this;
    }

    public void deleteSettingAll() {
        midb.execSQL("delete from tmconfig");
        midb.execSQL("delete from sqlite_sequence where name='tmconfig'");
    }

    public long createSetting(Setting objE) {
        ContentValues content = new ContentValues();
        content.put("strDescripcion", objE.getStrDescripcion());
        content.put("flgEstado", objE.getFlgEstado());
        content.put("strValor", objE.getStrValor());
        content.put("strSeparador", objE.getStrSeparador());
        content.put("intCabecera", objE.getIntCabecera());
        content.put("deleted_at", objE.getDeleted_at());
        content.put("created_at", objE.getCreated_at());
        content.put("updated_at", objE.getUpdated_at());

        return midb.insert("tmconfig", null, content);
    }

    public List<Setting> getSettingList() {
        Cursor c = midb.rawQuery("select * from tmconfig", null);
        List<Setting> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new Setting(
                    c.getInt(0),
                    c.getString(1),
                    c.getInt(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getString(8)
            ));
        }
        c.close();
        return lista;
    }

    public int updateSettingId(Setting objE) {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("flgEstado", objE.getFlgEstado());
        content.put("updated_at", objE.getUpdated_at());
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};

        return midb.update("tmconfig", content, clausula_where, argumentos_where);
    }

    public int updateIdTerminal(Setting objE) {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("strValor", objE.getStrValor());
        content.put("updated_at", objE.getUpdated_at());
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};
        return midb.update("tmconfig", content, clausula_where, argumentos_where);
    }

    public int updateCabecera(Setting objE) {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("strSeparador", objE.getStrSeparador());
        content.put("intCabecera", objE.getIntCabecera());
        content.put("updated_at", dateTime);
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};
        return midb.update("tmconfig", content, clausula_where, argumentos_where);
    }

    public int updateIdHabilitarCampo(Setting objE) {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("flgEstado", objE.getFlgEstado());
        content.put("strValor", objE.getStrValor());
        content.put("updated_at", objE.getUpdated_at());
        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};
        return midb.update("tmconfig", content, clausula_where, argumentos_where);
    }

    public void closeSQLite()
    {
        helper.close();
    }
}
