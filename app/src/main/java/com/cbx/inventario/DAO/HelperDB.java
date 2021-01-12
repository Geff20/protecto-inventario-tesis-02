package com.cbx.inventario.DAO;

import android.content.Context;
import android.database.sqlite.*;

public class HelperDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DBInventario";
    private static final int DATABASE_VERSION = 6;

    private static final String TABLE_USERS = "users";
    private static final String TABLE_ALMACEN = "tmalmacen";
    private static final String TABLE_TMINVEN = "tminventario";
    private static final String TABLE_TMCONFIG = "tmconfig";
    private static final String TABLE_TMPRODU = "tmprodu";
    private static final String TABLE_TMTIPOARCHIVO = "tmtipoarchivo";
    private static final String TABLE_TB_APP_GENERAR = "tb_app_generar";
    private static final String TABLE_TMP_BARRIDO = "tmpbarrido";

    private static final String timestamp = "deleted_at VARCHAR(50) DEFAULT NULL, created_at varchar(50) DEFAULT NULL, updated_at VARCHAR(50) DEFAULT NULL";

    private static final String table_users =
            "CREATE TABLE " + TABLE_USERS + "(id INTEGER  PRIMARY KEY AUTOINCREMENT NOT NULL," +
                    "name varchar(191) DEFAULT NULL, lastname VARCHAR(191) DEFAULT NULL, id_terminal INTEGER NOT NULL DEFAULT 0," +
                    "isadmin INTEGER NOT NULL DEFAULT 0, password_input VARCHAR(191) NOT NULL, password_exit VARCHAR(191) NOT NULL," +
                    timestamp +
                    ");";

    private static final String table_almacen = "CREATE TABLE " + TABLE_ALMACEN + "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "nombre VARCHAR(190) UNIQUE NOT NULL, descripcion NUMERIC(30) DEFAULT NULL," +
            timestamp +
            ");";

    private static final String table_tminven = "CREATE TABLE " + TABLE_TMINVEN + "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "nvcNoAlmac VARCHAR(191) DEFAULT NULL," +
            "nvcNoUbica VARCHAR(191) DEFAULT NULL, nvcCoCampoAux VARCHAR(191) DEFAULT NULL, nvcCoProdu VARCHAR(191) DEFAULT NULL," +
            "intNuRegis INTEGER NOT NULL DEFAULT 0, intNuTermi VARCHAR(191) DEFAULT NULL, dttFeRegis VARCHAR (191) DEFAULT NULL, intFlNuevo INTEGER DEFAULT NULL, intFlRepetido INTEGER DEFAULT NULL," +
            timestamp +
            ");";

    private static final String table_config = "CREATE TABLE " + TABLE_TMCONFIG + "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "strDescripcion VARCHAR(200) DEFAULT NULL, flgEstado INTEGER NOT NULL DEFAULT  0, strValor VARCHAR(200) DEFAULT NULL," +
            "strSeparador VARCHAR(200) DEFAULT NULL, intCabecera NUMERIC(200) DEFAULT NULL," +
            timestamp +
            ");";

    private static final String table_tmprodu = "CREATE TABLE " + TABLE_TMPRODU + "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "strCoProdu VARCHAR(25) DEFAULT NULL, strDeProdu VARCHAR(100) DEFAULT NULL," +
            timestamp +
            ");";

    private static final String table_tmtipoarchivo = "CREATE TABLE " + TABLE_TMTIPOARCHIVO + "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "intTipoArchivo NUMERIC(200) DEFAULT NULL, strTipoArchivo VARCHAR(230) DEFAULT NULL," +
            timestamp +
            ");";

    private static final String table_tb_app_generar = "CREATE TABLE " + TABLE_TB_APP_GENERAR + "(id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL," +
            "flgInstalado VARCHAR(50) DEFAULT NULL," +
            timestamp +
            ");";

    private static final String table_tmp_barrido = "CREATE TABLE " + TABLE_TMP_BARRIDO + "(codProduc VARCHAR(190), cantidad integer," +
            timestamp +
            ");";

    SQLiteDatabase db;

    public HelperDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(table_users);
        db.execSQL(table_almacen);
        db.execSQL(table_tminven);
        db.execSQL(table_config);
        db.execSQL(table_tmprodu);
        db.execSQL(table_tmtipoarchivo);
        db.execSQL(table_tb_app_generar);
        db.execSQL(table_tmp_barrido);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ALMACEN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TMINVEN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TMCONFIG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TMPRODU);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TMTIPOARCHIVO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TB_APP_GENERAR);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TMP_BARRIDO);

        onCreate(db);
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
