package com.cbx.inventario;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.cbx.inventario.Config.app;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Auth;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    TextInputLayout txtPassword;
    TextView txtViewVersion;
    Button btnIngresar;

    String urlFile = String.valueOf(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS))+"/Tecflex Sac/Inventario/";

    private static final int REQUEST_PERMISSION = 123;
    private static final int PERMISSION_COUNT = 2;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SettingHelper.setSettingGlobal(MainActivity.this);

        txtViewVersion =  findViewById(R.id.textVersionApp);
        txtPassword =  findViewById(R.id.loginPassword);
        btnIngresar =  findViewById(R.id.loginBtn);

        txtViewVersion.setText("Versión " + app.VERSION_NAME);



        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Helpers.hideKeyboard(MainActivity.this);
                String lvclave = txtPassword.getEditText().getText().toString();
                if (lvclave.equals("")) {
                    Helpers.ToastErrorIcon(MainActivity.this,"Ingrese su contraseña");
                    txtPassword.requestFocus();
                    return;
                } else {
                    authUser(lvclave);
                }
            }
        });
    }

    public void authUser(String password) {
        if (Auth.userAuth(MainActivity.this, password)) {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
        } else {
            Helpers.ToastErrorIcon(MainActivity.this,"Contraseña incorrecto");
        }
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

    private static final String[] PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    private boolean arePermissionDenied() {
        int p = 0;
        while (p < PERMISSION_COUNT) {
            if (checkSelfPermission(PERMISSIONS[p]) != PackageManager.PERMISSION_GRANTED) {
                return true;
            }
            p++;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (arePermissionDenied()) {
                requestPermissions(PERMISSIONS, REQUEST_PERMISSION);
                return;
            }
        }
        String urlFile = Environment.getExternalStorageDirectory()+"/Tecflex SAC/Inventario/";
        String urlFileExport = urlFile+"Archivos/";
        File exportDirt = new File(urlFileExport);
        File dir = new File(urlFile);
        boolean isDirectoryCreatedExport = exportDirt.exists();
        boolean isDirectoryCreated = dir.exists();
        if (!isDirectoryCreatedExport) {
            exportDirt.mkdirs();
        }
        if (!isDirectoryCreated) {
            dir.mkdirs();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION && grantResults.length>0){
            if(arePermissionDenied()){
                ((ActivityManager) Objects.requireNonNull(this.getSystemService(ACTIVITY_SERVICE))).clearApplicationUserData();
                recreate();
            }
        }
    }
}
