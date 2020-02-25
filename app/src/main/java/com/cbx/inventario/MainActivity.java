package com.cbx.inventario;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Config.app;
import com.cbx.inventario.DAO.HelperDB;
import com.cbx.inventario.DAO.UserDAO;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.User;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class MainActivity extends AppCompatActivity {

    TextInputLayout txtPassword;
    TextView txtViewVersion;
    Button btnIngresar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtViewVersion = (TextView) findViewById(R.id.textVersionApp);
        txtPassword = (TextInputLayout) findViewById(R.id.loginPassword);
        btnIngresar = (Button) findViewById(R.id.loginBtn);

        txtViewVersion.setText("Versión " + app.VERSION_NAME);

        Helpers.checkFolder(this,MainActivity.this);

        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lvclave = txtPassword.getEditText().getText().toString();
                if (lvclave.equals("")) {
                    Toast.makeText(MainActivity.this, "Ingrese su clave", Toast.LENGTH_SHORT).show();
                    txtPassword.requestFocus();
                    return;
                } else {
                    authUser(lvclave);
                }
            }
        });
    }

    public void authUser(String password) {
        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        new MaterialAlertDialogBuilder(MainActivity.this, R.style.materialAlertCustom)
                .setTitle("Cerrar aplicación")
                .setMessage("¿Desea salir de la aplicación?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cerrar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        MainActivity.this.finishAndRemoveTask();
                    }
                }).show();
    }

    public void createUser(){
        User objUser = new User(
                0,
                "Leonardo",
                "Manuel Alvarez",
                1,
                0,
                "123demo",
                null,
                Helpers.getCurrentDate(),
                Helpers.getCurrentDate()
        );

        UserDAO objData = new UserDAO(MainActivity.this);
        objData.openSQLite(true);
        objData.createUser(objUser);
        objData.closeSQLite();
        objData=null;

        Toast.makeText(MainActivity.this, "Registrado usuario", Toast.LENGTH_SHORT).show();
    }

}
