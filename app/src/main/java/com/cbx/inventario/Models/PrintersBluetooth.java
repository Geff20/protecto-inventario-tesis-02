package com.cbx.inventario.Models;

public class PrintersBluetooth {
    private int id;
    private String name;
    private String address;
    private String type;
    private String state;
    private String deleted_at;
    private String created_at;
    private String updated_at;

    public PrintersBluetooth() {
    }

    public PrintersBluetooth(int id, String name, String address, String type, String state, String deleted_at, String created_at, String updated_at) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.type = type;
        this.state = state;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public PrintersBluetooth(int id, String name, String address, String type, String state, String updated_at) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.type = type;
        this.state = state;
        this.updated_at = updated_at;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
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
