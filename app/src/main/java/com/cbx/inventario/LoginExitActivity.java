package com.cbx.inventario;

import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Config.app;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Auth;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

public class LoginExitActivity extends AppCompatActivity {

    TextInputLayout txtPassword;
    TextView txtViewVersion;
    Button btnSalir,loginVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_exit);

        txtViewVersion = findViewById(R.id.textVersionApp);
        txtPassword = findViewById(R.id.loginPassword);
        btnSalir = findViewById(R.id.loginSalidaBtn);
        loginVolver = findViewById(R.id.loginVolver);

        txtViewVersion.setText("Versión " + app.VERSION_NAME);

        btnSalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lvclave = txtPassword.getEditText().getText().toString();
                if (lvclave.equals("")) {
                    Toast.makeText(LoginExitActivity.this, "Ingrese su Contraseña de salida", Toast.LENGTH_SHORT).show();
                    txtPassword.requestFocus();
                    return;
                } else {
                    authExitUser(lvclave);
                }
            }
        });

        loginVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(GlobalEstatic.activity==1){
                    Intent intent = new Intent(LoginExitActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }else{
                    Intent intent = new Intent(LoginExitActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }

    public void  authExitUser(String password) {
        if (Auth.userAuthExit(LoginExitActivity.this, password)) {
            LoginExitActivity.this.finishAndRemoveTask();
            finishAffinity();
            finish();
        } else {
            Toast.makeText(LoginExitActivity.this, "Contraseña incorrecto", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        new MaterialAlertDialogBuilder(LoginExitActivity.this, R.style.materialAlertCustom)
                .setTitle("Cerrar aplicación")
                .setMessage("Para cerrar la aplicación ingrese su contraseña")
                .setPositiveButton("Aceptar", null).show();
        txtPassword.requestFocus();
    }
}
