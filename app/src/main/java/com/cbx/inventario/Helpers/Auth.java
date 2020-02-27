package com.cbx.inventario.Helpers;

import android.content.Context;

import com.cbx.inventario.DAO.UserDAO;
import com.cbx.inventario.MainActivity;
import com.cbx.inventario.Models.User;
import com.cbx.inventario.Estatic.global;

import java.util.List;

public class Auth {
    public static boolean userAuth(Context context, String password) {
        boolean authStatus = false;
        UserDAO db = new UserDAO(context).openSQLite(false);
        List<User> user = db.getUserAuth(1);
        if (user.size() > 0) {
            if (user.get(0).getPassword_input().equals(password)) {
                global.idUser = user.get(0).getId();
                global.userList = user;
                authStatus = true;
            }
        } else {
            boolean registerUser = createUser(context);
            if (registerUser) {
                UserDAO dbTwo = new UserDAO(context).openSQLite(false);
                List<User> userReg = dbTwo.getUserAuth(1);
                if (userReg.get(0).getPassword_input().equals(password)) {
                    global.idUser = userReg.get(0).getId();
                    global.userList = userReg;
                    authStatus = true;
                }
            }
        }
        return authStatus;
    }

    public static boolean userAuthExit(Context context, String password) {
        boolean authStatus = false;
        UserDAO db = new UserDAO(context).openSQLite(false);
        List<User> user = db.getUserAuth(1);
        if (user.size() > 0) {
            if (user.get(0).getPassword_exit().equals(password)) {
                authStatus = true;
            }
        }
        return authStatus;
    }

    public static boolean createUser(Context context) {
        User objUser = new User(
                0,
                "Admin",
                "Administrador",
                1,
                0,
                "cbx",
                "cbxsalir",
                null,
                Helpers.getCurrentDate(),
                Helpers.getCurrentDate()
        );

        UserDAO objData = new UserDAO(context);
        objData.openSQLite(true);
        objData.createUser(objUser);
        objData.closeSQLite();
        return true;
    }
}
