package com.cbx.inventario.Models;

public class User {

    private int id;
    private String name;
    private String lastname;
    private int id_terminal;
    private int isadmin;
    private String password_input;
    private String password_exit;
    private String deleted_at;
    private String created_at;
    private String updated_at;

    public User() {
    }

    public User(int id, String name, String lastname, int id_terminal, int isadmin, String password_input, String password_exit, String deleted_at, String created_at, String updated_at) {
        this.id = id;
        this.name = name;
        this.lastname = lastname;
        this.id_terminal = id_terminal;
        this.isadmin = isadmin;
        this.password_input = password_input;
        this.password_exit = password_exit;
        this.deleted_at = deleted_at;
        this.created_at = created_at;
        this.updated_at = updated_at;
    }

    public User(int id, String password_input, String password_exit, String created_at, String updated_at) {
        this.id = id;
        this.password_input = password_input;
        this.password_exit = password_exit;
        this.created_at = created_at;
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

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public int getId_terminal() {
        return id_terminal;
    }

    public void setId_terminal(int id_terminal) {
        this.id_terminal = id_terminal;
    }

    public int getIsadmin() {
        return isadmin;
    }

    public void setIsadmin(int isadmin) {
        this.isadmin = isadmin;
    }

    public String getPassword_input() {
        return password_input;
    }

    public void setPassword_input(String password_input) {
        this.password_input = password_input;
    }

    public String getPassword_exit() {
        return password_exit;
    }

    public void setPassword_exit(String password_exit) {
        this.password_exit = password_exit;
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
