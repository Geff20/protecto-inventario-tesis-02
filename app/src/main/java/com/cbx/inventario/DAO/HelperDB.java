package com.cbx.inventario.DAO;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

public class HelperDB extends SQLiteOpenHelper {

    String timestamp = "deleted_at VARCHAR(50) DEFAULT NULL, created_at varchar(50) DEFAULT NULL, updated_at VARCHAR(50) DEFAULT NULL";

    String table_users =
            "CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
                    "name varchar(191) DEFAULT NULL, lastname VARCHAR(191) DEFAULT NULL, id_terminal INTEGER NOT NULL DEFAULT 0," +
                    "isadmin INTEGER NOT NULL DEFAULT 0, password VARCHAR(191) NOT NULL," +
                    timestamp +
                    ");";

    String table_tminven = "CREATE TABLE tminven_i(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "nvcNoAlmac VARCHAR(50), nvcNoUbica VARCHAR(50), nvcCoCampoAux VARCHAR(30), nvcCoProdu VARCHAR(20)," +
            "intNuRegis VARCHAR(20), intNuTermi VARCHAR(20), dttFeRegis VARCHAR (20), intFlNuevo INTEGER," +
            timestamp +
            ");";

    SQLiteDatabase db;

    public HelperDB(Context context) {
        super(context, "DBInventario", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(table_users);
        db.execSQL(table_tminven);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }

    public SQLiteDatabase openBD(boolean opcion) {
        if (opcion == true)
            db = this.getWritableDatabase();
        else
            db = this.getReadableDatabase();
        return db;
    }

    public void closeBD(SQLiteDatabase db) {
        db.close();
    }
}
