package com.cbx.inventario.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteDatabase;
import android.database.Cursor;

import com.cbx.inventario.Models.User;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    Context context;
    HelperDB helper;
    SQLiteDatabase midb;

    public UserDAO(Context contexto) {
        this.context = contexto;
    }

    public UserDAO openSQLite(boolean accion) {
        helper = new HelperDB(context);
        midb = helper.openBD(accion);
        return this;
    }

    public long createUser(User objE) {
        ContentValues content = new ContentValues();
        content.put("name", objE.getName());
        content.put("lastname", objE.getLastname());
        content.put("id_terminal", objE.getId_terminal());
        content.put("isadmin", objE.getIsadmin());
        content.put("password_input", objE.getPassword_input());
        content.put("password_exit", objE.getPassword_exit());
        content.put("deleted_at", objE.getDeleted_at());
        content.put("created_at", objE.getCreated_at());
        content.put("updated_at", objE.getUpdated_at());

        return midb.insert("users", null, content);
    }

    public int updateUser(User objE) {
        ContentValues content = new ContentValues();
        content.put("id", objE.getId());
        content.put("name", objE.getName());
        content.put("lastname", objE.getLastname());
        content.put("id_terminal", objE.getId_terminal());
        content.put("isadmin", objE.getIsadmin());
        content.put("password_input", objE.getPassword_input());
        content.put("password_exit", objE.getPassword_exit());
        content.put("deleted_at", objE.getDeleted_at());
        content.put("created_at", objE.getCreated_at());
        content.put("updated_at", objE.getUpdated_at());

        String clausula_where = "id=?";
        String[] argumentos_where = {objE.getId() + ""};

        return midb.update("users", content, clausula_where, argumentos_where);
    }

    public Cursor getUsers() {
        Cursor c = midb.rawQuery("select * from users", null);
        c.close();
        return c;
    }

    public List<User> getUsersList() {
        Cursor c = midb.rawQuery("select * from users", null);
        List<User> lista = new ArrayList<User>();
        while (c.moveToNext()) {
            lista.add(new User(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getInt(3),
                    c.getInt(4),
                    c.getString(5),
                    c.getString(6),
                    c.getString(7),
                    c.getString(8),
                    c.getString(9)
            ));
        }
        c.close();
        return lista;
    }

    public List<User> getUserAuth(int id) {
        Cursor c = midb.rawQuery("select * from users where id="+id, null);
        List<User> lista = new ArrayList<User>();
        while (c.moveToNext()) {
            lista.add(new User(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getInt(3),
                    c.getInt(4),
                    c.getString(5),
                    c.getString(6),
                    c.getString(7),
                    c.getString(8),
                    c.getString(9)
            ));
        }
        c.close();
        return lista;
    }


    public void closeSQLite()
    {
        helper.close();
    }
}
