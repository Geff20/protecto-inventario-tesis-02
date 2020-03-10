package com.cbx.inventario.Models;

public class Setting {

    private int id;
    private String strDescripcion;
    private int flgEstado;
    private String  strValor ,strSeparador;
    private int intCabecera;
    private String deleted_at;
    private String created_at;
    private String updated_at;

    public Setting() {
    }

    public Setting(int id, String strDescripcion, int flgEstado, String strValor, String strSeparador, int intCabecera, String deleted_at, String created_at, String updated_at) {
        this.id = id;
        this.strDescripcion = strDescripcion;
        this.flgEstado = flgEstado;
        this.strValor = strValor;
        this.strSeparador = strSeparador;
        this.intCabecera = intCabecera;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public Setting(String strDescripcion, int flgEstado, String strValor, String strSeparador, int intCabecera, String deleted_at, String created_at, String updated_at) {
        this.strDescripcion = strDescripcion;
        this.flgEstado = flgEstado;
        this.strValor = strValor;
        this.strSeparador = strSeparador;
        this.intCabecera = intCabecera;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public Setting(int id, String strDescripcion, int flgEstado, String strValor, String strSeparador, int intCabecera) {
        this.id = id;
        this.strDescripcion = strDescripcion;
        this.flgEstado = flgEstado;
        this.strValor = strValor;
        this.strSeparador = strSeparador;
        this.intCabecera = intCabecera;
    }

    public Setting(int id, int flgEstado, String updated_at) {
        this.id = id;
        this.flgEstado = flgEstado;
        this.updated_at = updated_at;
    }

    public Setting(int id, int flgEstado, String strValor, String updated_at) {
        this.id = id;
        this.flgEstado = flgEstado;
        this.strValor = strValor;
        this.updated_at = updated_at;
    }

    public Setting(int id, String strSeparador, int intCabecera) {
        this.id = id;
        this.strSeparador = strSeparador;
        this.intCabecera = intCabecera;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStrDescripcion() {
        return strDescripcion;
    }

    public void setStrDescripcion(String strDescripcion) {
        this.strDescripcion = strDescripcion;
    }

    public int getFlgEstado() {
        return flgEstado;
    }

    public void setFlgEstado(int flgEstado) {
        this.flgEstado = flgEstado;
    }

    public String getStrValor() {
        return strValor;
    }

    public void setStrValor(String strValor) {
        this.strValor = strValor;
    }

    public String getStrSeparador() {
        return strSeparador;
    }

    public void setStrSeparador(String strSeparador) {
        this.strSeparador = strSeparador;
    }

    public int getIntCabecera() {
        return intCabecera;
    }

    public void setIntCabecera(int intCabecera) {
        this.intCabecera = intCabecera;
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
