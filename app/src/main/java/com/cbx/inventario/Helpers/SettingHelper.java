package com.cbx.inventario.Helpers;

import android.content.Context;

import com.cbx.inventario.DAO.SettingDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Models.Setting;

import java.util.List;

public class SettingHelper {

    public static boolean getCountSetting(){
        return GlobalEstatic.settingList.size() == 9;
    }

    public static void setSettingGlobal(Context context){
        List<Setting> settingList;
        SettingDAO dbTwo = new SettingDAO(context).openSQLite(false);
        settingList = dbTwo.getSettingList();
        GlobalEstatic.settingList = settingList;
        if (settingList.size() != 7) {
            SettingDAO objData = new SettingDAO(context);
            objData.openSQLite(true);
            objData.deleteSettingAll();
            objData.closeSQLite();
            insertConfigDb(context);
            settingList = dbTwo.getSettingList();
            GlobalEstatic.settingList = dbTwo.getSettingList();
        }
    }

    public static void insertConfigDb(Context context) {
        String dateTime = Helpers.getCurrentDate();

        Setting objSetting0 = new Setting(
                0,
                "ID del terminal",
                0,
                "0",
                ",",
                0,
                null,
                dateTime,
                dateTime
        );

        Setting objSetting1 = new Setting(
                0,
                "Permitir códigos repetidos",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        Setting objSetting2 = new Setting(
                0,
                "Permitir eliminar códigos",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        Setting objSetting3 = new Setting(
                0,
                "Habilitar campo",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        Setting objSetting4 = new Setting(
                0,
                "Descripción de productos",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        Setting objSetting5 = new Setting(
                0,
                "Mostrar total de registros",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        Setting objSetting6 = new Setting(
                0,
                "Mantener activo ingreso cantidad",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        //Julio 11 12 2020
        Setting objSetting7 = new Setting(
                0,
                "Permitir códigos repetidos en Barridos",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        //Julio 11 12 2020
        Setting objSetting8 = new Setting(
                0,
                "Ocultar Campos de Cantidad",
                0,
                null,
                null,
                0,
                null,
                dateTime,
                dateTime
        );

        SettingDAO objData = new SettingDAO(context);
        objData.openSQLite(true);
        objData.createSetting(objSetting0);
        objData.createSetting(objSetting1);
        objData.createSetting(objSetting2);
        objData.createSetting(objSetting3);
        objData.createSetting(objSetting4);
        objData.createSetting(objSetting5);
        objData.createSetting(objSetting6);
        objData.createSetting(objSetting7);
        objData.createSetting(objSetting8);
        objData.closeSQLite();
    }
}
