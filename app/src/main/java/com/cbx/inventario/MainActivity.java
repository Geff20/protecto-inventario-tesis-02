package com.cbx.inventario;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.cbx.inventario.Config.app;
import com.cbx.inventario.Encryptions.AESEncyption;
import com.cbx.inventario.Helpers.Auth;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.util.Objects;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    TextInputLayout txtPassword;
    TextView txtViewVersion, texviewLicencia;
    Button btnIngresar;
    Button buttonCheckLicencia;
    String urlFile = String.valueOf(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)) + "/Tecflex Sac/Inventario/";

    String IMEINumber;


    private static final int REQUEST_PERMISSION = 123;
    private static final int PERMISSION_COUNT = 3;
    private static final int REQUEST_CODE = 101;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SettingHelper.setSettingGlobal(MainActivity.this);

        txtViewVersion = findViewById(R.id.textVersionApp);
        texviewLicencia = findViewById(R.id.texviewLicencia);
        txtPassword = findViewById(R.id.loginPassword);
        btnIngresar = findViewById(R.id.loginBtn);
        buttonCheckLicencia = findViewById(R.id.buttonCheckLicencia);

        txtViewVersion.setText("Versión " + app.VERSION_NAME);

        //Toast.makeText(this,"se "+ Helpers.getSerialNumber(), Toast.LENGTH_LONG).show();


        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Helpers.hideKeyboard(MainActivity.this);
                String lvclave = txtPassword.getEditText().getText().toString();
                if (lvclave.equals("")) {
                    Helpers.ToastErrorIcon(MainActivity.this, "Ingrese su contraseña");
                    txtPassword.requestFocus();
                    return;
                } else {
                    authUser(lvclave);
                }
            }
        });

        buttonCheckLicencia.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                checkLicense();


            }
        });

    }

    public void authUser(String password) {
        if (Auth.userAuth(MainActivity.this, password)) {
            Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
            startActivity(intent);
        } else {
            Helpers.ToastErrorIcon(MainActivity.this, "Contraseña incorrecto");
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
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_STATE
    };

    @RequiresApi(api = Build.VERSION_CODES.M)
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
        String urlFile = Environment.getExternalStorageDirectory() + "/Tecflex SAC/Inventario/";
        String urlFileExport = urlFile + "Archivos/";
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

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION && grantResults.length > 0) {
            if (arePermissionDenied()) {
                ((ActivityManager) Objects.requireNonNull(this.getSystemService(ACTIVITY_SERVICE))).clearApplicationUserData();
                recreate();
            }
        }
    }


    @SuppressLint({"SetTextI18n", "HardwareIds"})
    public boolean checkLicense() {
        texviewLicencia.setText("");
        String imeiPhone = "";
        String urlFile = Environment.getExternalStorageDirectory() + "/Tecflex SAC/Inventario/";
        String urlFileLicense = urlFile + "License.lic";
        File dir = new File(urlFile);
        File fileLicense = new File(urlFileLicense);
        boolean isDirectoryCreated = dir.exists();
        if (!isDirectoryCreated) {
            dir.mkdirs();
        }

        if (!fileLicense.exists()) {
            Helpers.ToastErrorIcon(MainActivity.this, "Archivo de licencia no encontrado.");
            return false;
        }

        try {
            TelephonyManager telephonyManager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
            if (ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_CODE);
                return false;
            }
            assert telephonyManager != null;
            imeiPhone = telephonyManager.getDeviceId();
            if (imeiPhone.length() <= 0) {
                return false;
            }

            String licenciaContent = Helpers.getStringFromFile(urlFileLicense);
            if (licenciaContent.length() <= 0) {
                Helpers.ToastErrorIcon(MainActivity.this, "Licencia no permitido.");
                return false;
            }

            try {

                String descifradaString = AESEncyption.decrypt(licenciaContent);
                String separador = Pattern.quote("|");
                String[] parts = descifradaString.split(separador);
                if (parts.length != 8) {
                    Helpers.ToastErrorIcon(MainActivity.this, "Licencia no valido.");
                    return false;
                }

                if (parts[2].length() >= 5 && imeiPhone.equals(parts[2])) {
                    //validar si el IMEI y la licencia son validos es valido
                    Helpers.ToastSuccessIcon(MainActivity.this, "Licencia valido");
                    texviewLicencia.setText( descifradaString + " IMEI:" + parts[2]);
                    return true;
                } else {
                    Helpers.ToastErrorIcon(MainActivity.this, "Número de licencia no coincide.");
                    texviewLicencia.setText("");
                }
            } catch (Exception e) {
                Helpers.ToastErrorIcon(MainActivity.this, "Licencia no valido.");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return false;
    }

}
