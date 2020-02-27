package com.cbx.inventario.Models;

public class Tmprodu {
    private int id;
    private String strCoProdu;
    private String strDeProdu;
    private String deleted_at;
    private String created_at;
    private String updated_at;

    public Tmprodu() {

    }

    public Tmprodu(int id, String strCoProdu, String strDeProdu, String deleted_at, String created_at, String updated_at) {
        this.id = id;
        this.strCoProdu = strCoProdu;
        this.strDeProdu = strDeProdu;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public Tmprodu(String strCoProdu, String strDeProdu) {
        this.strCoProdu = strCoProdu;
        this.strDeProdu = strDeProdu;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStrCoProdu() {
        return strCoProdu;
    }

    public void setStrCoProdu(String strCoProdu) {
        this.strCoProdu = strCoProdu;
    }

    public String getStrDeProdu() {
        return strDeProdu;
    }

    public void setStrDeProdu(String strDeProdu) {
        this.strDeProdu = strDeProdu;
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
