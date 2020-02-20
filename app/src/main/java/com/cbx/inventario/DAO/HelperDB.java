package com.cbx.inventario.DAO;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HelperDB extends SQLiteOpenHelper {

    String table_users =
            "create table users(id integer primary key autoincrement NOT NULL," +
                    "name varchar(191) DEFAULT NULL, lastname varchar(191) DEFAULT NULL, id_terminal integer NOT NULL DEFAULT 0," +
                    "isadmin integer NOT NULL DEFAULT 1, password varchar(191) NOT NULL, deleted_at varchar(191) DEFAULT NULL," +
                    " created_at varchar(191) DEFAULT NULL, updated_at varchar(191) DEFAULT NULL );";


    SQLiteDatabase db;

    public HelperDB(Context context) {
        super(context, "INVENTARIODB", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(table_users);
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
