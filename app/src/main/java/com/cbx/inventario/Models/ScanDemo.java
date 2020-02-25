package com.cbx.inventario.Models;

public class ScanDemo {

    private String codigo;
    private String longitud;

    public ScanDemo() {

    }

    public ScanDemo(String codigo) {
        this.codigo = codigo;
    }

    public ScanDemo(String codigo, String longitud) {
        this.codigo = codigo;
        this.longitud = longitud;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getLongitud() {
        return longitud;
    }

    public void setLongitud(String longitud) {
        this.longitud = longitud;
    }
}
