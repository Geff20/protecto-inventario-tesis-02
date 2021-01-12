package com.cbx.inventario.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.TmInventario;

import java.util.ArrayList;
import java.util.List;

public class TmInventarioDAO {
    private final String tableName = "tminventario";
    private String dateTime = Helpers.getCurrentDate();
    private Context context;
    private HelperDB helper;
    private SQLiteDatabase midb;

    public TmInventarioDAO(Context contexto) {
        this.context = contexto;
    }

    public TmInventarioDAO openSQLite(boolean accion) {
        helper = new HelperDB(context);
        midb = helper.openBD(accion);
        return this;
    }

    public void closeSQLite() {
        helper.close();
    }

    public void deleteTmInventarioAll() {
        midb.execSQL("delete from " + tableName);
        midb.execSQL("delete from sqlite_sequence where name='" + tableName + "'");
    }

    public long createInventario(TmInventario objE) {
        ContentValues content = new ContentValues();
        content.put("nvcNoAlmac", objE.getNvcNoAlmac());
        content.put("nvcNoUbica", objE.getNvcNoUbica());
        content.put("nvcCoCampoAux", objE.getNvcCoCampoAux());
        content.put("nvcCoProdu", objE.getNvcCoProdu());
        content.put("intNuRegis", objE.getIntNuRegis());
        content.put("intNuTermi", objE.getIntNuTermi());
        content.put("dttFeRegis", dateTime);
        content.put("intFlNuevo", objE.getIntFlNuevo());
        content.put("intFlRepetido", objE.getEstadoRepetido());
        content.put("created_at", dateTime);
        content.put("updated_at", dateTime);
        return midb.insert(tableName, null, content);

    }

    public boolean updateCantidadPorCodigoProducto(String nombreAlmacen, String ubicacionProducto, String campoAuxiliar, String codigoProducto, int cantidadProducto) {
        midb.execSQL("UPDATE " + tableName + " SET  intNuRegis=intNuRegis + " + cantidadProducto + ", updated_at='" + dateTime + "' WHERE nvcNoAlmac='" + nombreAlmacen + "' AND  nvcNoUbica='" + ubicacionProducto + "' AND nvcCoCampoAux='" + campoAuxiliar + "' AND intFlRepetido='" + 0 +"' AND nvcCoProdu='" + codigoProducto + "';");
        midb.close();
        return true;
    }

    public boolean remplazarCantidadPorCodigoProducto(String nombreAlmacen, String ubicacionProducto, String campoAuxiliar, String codigoProducto, int cantidadProducto) {
        midb.execSQL("UPDATE " + tableName + " SET  intNuRegis='" + cantidadProducto + "', updated_at='" + dateTime + "'  WHERE nvcNoAlmac='" + nombreAlmacen + "' AND  nvcNoUbica='" + ubicacionProducto + "' AND nvcCoCampoAux='" + campoAuxiliar + "' AND nvcCoProdu='" + codigoProducto + "';");
        midb.close();
        return true;
    }

    public boolean deleteInventarioRelacion(String nomAlmacen) {
        String clausula_where = "nvcNoAlmac=?";
        String[] argumentos_where = {nomAlmacen + ""};
        int i = midb.delete(tableName, clausula_where, argumentos_where);
        return i > 0;
    }

    //julio jara inicio
    public int bitEliminado(){
        int bitValor=0;
        String campo="'Permitir eliminar códigos'";
        Cursor c = midb.rawQuery("select flgEstado from tmconfig WHERE strDescripcion="+ campo, null);
        if(c.moveToFirst()){
            bitValor=c.getInt(0);
        }
        return bitValor;
    }

    public void deleteTmInventarioRegister(int id) {
        midb.execSQL("delete from tminventario where id=" + id);

        int cantReg = midb.rawQuery("SELECT * FROM tminventario",null).getCount();

        if(cantReg<1){
            midb.execSQL("delete from sqlite_sequence where name='" + tableName + "'");
        }
    }

    // julio jara fin
    public ArrayList<TmInventario> getInventarioList() {
        Cursor c = midb.rawQuery("select * from " + tableName + " ORDER BY id DESC", null);
        ArrayList<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public ArrayList<TmInventario> getInventarioPorAlmacen(String almacen) {
        Cursor c = midb.rawQuery("select * from " + tableName + " WHERE nvcNoAlmac='" + almacen + "' ORDER BY id DESC", null);
        ArrayList<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public ArrayList<TmInventario> getInventarioPorAlmacenYProducto(String almacen, String producto) {
        Cursor c = midb.rawQuery("select * from " + tableName + " WHERE nvcNoAlmac='" + almacen + "' AND nvcCoProdu='" + producto + "' ORDER BY id DESC", null);
        ArrayList<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public ArrayList<TmInventario> getInventarioPorAlmacenYUbicacion(String almacen, String ubicacion) {
        Cursor c = midb.rawQuery("select * from " + tableName + " WHERE nvcNoAlmac='" + almacen + "' AND nvcNoUbica='" + ubicacion + "' ORDER BY id DESC", null);
        ArrayList<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public ArrayList<TmInventario> getInventarioPorAlmacenYUbicacionYProducto(String almacen, String ubicacion, String producto) {
        Cursor c = midb.rawQuery("select * from " + tableName + " WHERE nvcNoAlmac='" + almacen + "' AND nvcNoUbica='" + ubicacion + "' AND nvcCoProdu='" + producto + "' ORDER BY id DESC", null);
        ArrayList<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public List<TmInventario> getUltimoRegistro(String alamcen, String ubicacion, String campoAuxiliar, String codigoProducto) {
        List<TmInventario> lista = new ArrayList<>();
        if(GlobalEstatic.settingList.get(7).getFlgEstado() == 1){
            Cursor c = midb.rawQuery("select * from " + tableName + " WHERE  nvcNoAlmac='" + alamcen.trim() + "' AND nvcNoUbica='" + ubicacion.trim() + "' AND nvcCoCampoAux='" + campoAuxiliar.trim() + "' AND nvcCoProdu ='" + codigoProducto.trim() + "' ORDER BY id DESC LIMIT 1", null);
            while (c.moveToNext()) {
                lista.add(new TmInventario(
                        c.getInt(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getInt(5),
                        c.getString(6),
                        c.getString(7),
                        c.getInt(8),
                        c.getString(9),
                        c.getString(10),
                        c.getString(11)
                ));
            }
            c.close();
        }else {
            Cursor c = midb.rawQuery("select * from " + tableName + " WHERE  nvcNoAlmac='" + alamcen.trim() + "' AND nvcNoUbica='" + ubicacion.trim() + "' AND nvcCoCampoAux='" + campoAuxiliar.trim() + "' AND intFlRepetido ='" + 0 +"' AND nvcCoProdu ='" + codigoProducto.trim() + "' ORDER BY id DESC LIMIT 1", null);
            while (c.moveToNext()) {
                lista.add(new TmInventario(
                        c.getInt(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getInt(5),
                        c.getString(6),
                        c.getString(7),
                        c.getInt(8),
                        c.getString(9),
                        c.getString(10),
                        c.getString(11)
                ));
            }
            c.close();

        }
        /*Cursor c = midb.rawQuery("select * from " + tableName + " WHERE  nvcNoAlmac='" + alamcen.trim() + "' AND nvcNoUbica='" + ubicacion.trim() + "' AND nvcCoCampoAux='" + campoAuxiliar.trim() + "' AND nvcCoProdu ='" + codigoProducto.trim() + "' ORDER BY id DESC LIMIT 1", null);
        List<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();*/
        return lista;
    }

    public List<TmInventario> getTotalRegistro(String alamcen, String ubicacion, String campoAuxiliar) {
        Cursor c = midb.rawQuery("SELECT nvcNoAlmac, nvcNoUbica, SUM(intNuRegis) AS intNuRegis FROM " + tableName + " WHERE nvcNoAlmac='" + alamcen.trim() + "' AND nvcNoUbica='" + ubicacion.trim() + "' AND nvcCoCampoAux='" + campoAuxiliar.trim() + "' GROUP BY nvcNoAlmac, nvcNoUbica", null);
        List<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getString(0),
                    c.getString(1),
                    c.getInt(2)
            ));
        }
        c.close();
        return lista;
    }

    // Filtro para consulta resumida

    public List<TmInventario> getConsultaResumida(String alamcen, String ubicacion) {
        Cursor c = midb.rawQuery("SELECT nvcNoAlmac, nvcNoUbica, COUNT(nvcNoAlmac) as cantidadAlmac, SUM(intNuRegis) as totalRegistro FROM " + tableName + " WHERE nvcNoAlmac='" + alamcen.trim() + "' AND nvcNoUbica='" + ubicacion.trim() + "' GROUP BY nvcNoAlmac, nvcNoUbica", null);
        List<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getString(0),
                    c.getString(1),
                    c.getInt(2),
                    c.getInt(3)
            ));
        }
        c.close();
        return lista;
    }


    // para validar datos

    public List<TmInventario> getSiExisteUnRegistro(String alamcen, String ubicacion, String campoAuxiliar, String codigoProducto) {
        Cursor c = midb.rawQuery("select * from " + tableName + " WHERE  nvcNoAlmac='" + alamcen.trim() + "' AND nvcNoUbica='" + ubicacion.trim() + "' AND nvcCoCampoAux='" + campoAuxiliar.trim() + "' AND intFlRepetido='"+ 0 +"' AND nvcCoProdu='" + codigoProducto.trim() + "' ", null);
        List<TmInventario> lista = new ArrayList<>();
        while (c.moveToNext()) {
            lista.add(new TmInventario(
                    c.getInt(0),
                    c.getString(1),
                    c.getString(2),
                    c.getString(3),
                    c.getString(4),
                    c.getInt(5),
                    c.getString(6),
                    c.getString(7),
                    c.getInt(8),
                    c.getString(9),
                    c.getString(10),
                    c.getString(11)
            ));
        }
        c.close();
        return lista;
    }

    public long countInventario(String almacen) {
        SQLiteStatement s = midb.compileStatement("select count(*) from " + tableName + " WHERE nvcNoAlmac='" + almacen + "';");
        return s.simpleQueryForLong();
    }
    // inner join tm produ ==>  select iv.*,tm.strDeProdu from tminventario iv inner join tmprodu tm on  iv.nvcCoProdu = tm.strCoProdu
}
