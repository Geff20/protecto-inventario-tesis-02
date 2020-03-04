package com.cbx.inventario.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.cbx.inventario.Models.Tmprodu;
import com.cbx.inventario.Models.User;

import java.util.ArrayList;

public class TmproduDAO {
    final String tableName = "tmprodu";
    Context context;
    HelperDB helper;
    SQLiteDatabase midb;

    public TmproduDAO(Context contexto) {
        this.context = contexto;
    }

    public TmproduDAO openSQLite(boolean accion) {
        helper = new HelperDB(context);
        midb = helper.openBD(accion);
        return this;
    }

    public void deleteProductAll() {
        midb.execSQL("delete from tmprodu");
        midb.execSQL("delete from sqlite_sequence where name='tmprodu'");
    }

    public long createProduct(Tmprodu objE) {
        ContentValues content = new ContentValues();
        content.put("strCoProdu", objE.getStrCoProdu());
        content.put("strDeProdu", objE.getStrDeProdu());
        content.put("deleted_at", objE.getDeleted_at());
        content.put("created_at", objE.getCreated_at());
        content.put("updated_at", objE.getUpdated_at());

        return midb.insert("tmprodu", null, content);
    }

    public long countTmProduct() {
        SQLiteStatement s = midb.compileStatement("select count(*) from tmprodu;");
        return s.simpleQueryForLong();
    }

    public void closeSQLite() {
        helper.close();
    }

    public ArrayList<Tmprodu> getTmproduByCodPro(String codPord) {
        Cursor c = midb.rawQuery("select * from " + tableName + " where strCoProdu='" + codPord + "'", null);
        ArrayList<Tmprodu> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new Tmprodu(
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
