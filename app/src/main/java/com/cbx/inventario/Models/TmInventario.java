package com.cbx.inventario.Models;

public class TmInventario {
    private int id;
    private String nvcNoAlmac;
    private String nvcNoUbica;
    private String nvcCoCampoAux;
    private String nvcCoProdu;
    private int intNuRegis;
    private String intNuTermi;
    private String dttFeRegis;
    private int intFlNuevo;
    private String deleted_at;
    private String created_at;
    private String updated_at;

    public TmInventario() {
    }

    public TmInventario(int id, String nvcNoAlmac, String nvcNoUbica, String nvcCoCampoAux, String nvcCoProdu, int intNuRegis, String intNuTermi, String dttFeRegis, int intFlNuevo, String deleted_at, String created_at, String updated_at) {
        this.id = id;
        this.nvcNoAlmac = nvcNoAlmac;
        this.nvcNoUbica = nvcNoUbica;
        this.nvcCoCampoAux = nvcCoCampoAux;
        this.nvcCoProdu = nvcCoProdu;
        this.intNuRegis = intNuRegis;
        this.intNuTermi = intNuTermi;
        this.dttFeRegis = dttFeRegis;
        this.intFlNuevo = intFlNuevo;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public TmInventario(int id, String nvcNoAlmac, String nvcNoUbica, String nvcCoCampoAux, String nvcCoProdu, int intNuRegis, String intNuTermi, int intFlNuevo) {
        this.id = id;
        this.nvcNoAlmac = nvcNoAlmac;
        this.nvcNoUbica = nvcNoUbica;
        this.nvcCoCampoAux = nvcCoCampoAux;
        this.nvcCoProdu = nvcCoProdu;
        this.intNuRegis = intNuRegis;
        this.intNuTermi = intNuTermi;
        this.intFlNuevo = intFlNuevo;
    }

    public TmInventario(String nvcNoAlmac, String nvcNoUbica, String nvcCoCampoAux, String nvcCoProdu, int intNuRegis, String intNuTermi, int intFlNuevo) {
        this.nvcNoAlmac = nvcNoAlmac;
        this.nvcNoUbica = nvcNoUbica;
        this.nvcCoCampoAux = nvcCoCampoAux;
        this.nvcCoProdu = nvcCoProdu;
        this.intNuRegis = intNuRegis;
        this.intNuTermi = intNuTermi;
        this.intFlNuevo = intFlNuevo;
    }

    public TmInventario(String nvcNoAlmac, String nvcNoUbica, int intNuRegis) {
        this.nvcNoAlmac = nvcNoAlmac;
        this.nvcNoUbica = nvcNoUbica;
        this.intNuRegis = intNuRegis;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNvcNoAlmac() {
        return nvcNoAlmac;
    }

    public void setNvcNoAlmac(String nvcNoAlmac) {
        this.nvcNoAlmac = nvcNoAlmac;
    }

    public String getNvcNoUbica() {
        return nvcNoUbica;
    }

    public void setNvcNoUbica(String nvcNoUbica) {
        this.nvcNoUbica = nvcNoUbica;
    }

    public String getNvcCoCampoAux() {
        return nvcCoCampoAux;
    }

    public void setNvcCoCampoAux(String nvcCoCampoAux) {
        this.nvcCoCampoAux = nvcCoCampoAux;
    }

    public String getNvcCoProdu() {
        return nvcCoProdu;
    }

    public void setNvcCoProdu(String nvcCoProdu) {
        this.nvcCoProdu = nvcCoProdu;
    }

    public int getIntNuRegis() {
        return intNuRegis;
    }

    public void setIntNuRegis(int intNuRegis) {
        this.intNuRegis = intNuRegis;
    }

    public String getIntNuTermi() {
        return intNuTermi;
    }

    public void setIntNuTermi(String intNuTermi) {
        this.intNuTermi = intNuTermi;
    }

    public String getDttFeRegis() {
        return dttFeRegis;
    }

    public void setDttFeRegis(String dttFeRegis) {
        this.dttFeRegis = dttFeRegis;
    }

    public int getIntFlNuevo() {
        return intFlNuevo;
    }

    public void setIntFlNuevo(int intFlNuevo) {
        this.intFlNuevo = intFlNuevo;
    }

    public String getDeleted_at() {
        return deleted_at;
    }

    public void setDeleted_at(String deleted_at) {
        this.deleted_at = deleted_at;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }
}
