package com.cbx.inventario;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.cbx.inventario.Helpers.Helpers;

public class MainActivity extends AppCompatActivity { //eli

    // usuario de prueba alvarez25leo@gmail.com     clave => alvarez25leo@gmail.com

    EditText txtPassword;
    Button btnIngresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtPassword = (EditText) findViewById(R.id.loginPassword);
        btnIngresar = (Button) findViewById(R.id.loginBtn);

        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lvclave = txtPassword.getText().toString();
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
        //btnIngresar.setEnabled(false);
        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        intent.putExtra("userId", "id");
        intent.putExtra("userName", "User demo");
        intent.putExtra("userEmail", "email@gmail.com");
        startActivity(intent);
        //authRequest(email, password);
    }

}
