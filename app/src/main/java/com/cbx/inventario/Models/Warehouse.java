package com.cbx.inventario.Models;

public class Warehouse {
    private int id;
    private String nombre;
    private String descripcion;
    private String deleted_at;
    private String created_at;
    private String updated_at;

    public Warehouse() {
    }

    public Warehouse(int id, String nombre, String descripcion, String deleted_at, String created_at, String updated_at) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public Warehouse(int id, String nombre, String descripcion, String updated_at) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.updated_at = updated_at;
    }

    public Warehouse(int id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Warehouse(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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
