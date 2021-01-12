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
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Config.app;
import com.cbx.inventario.Encryptions.AESEncyption;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Auth;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;
import java.util.TimeZone;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    TextInputLayout txtPassword;
    TextView txtViewVersion, texviewLicencia;
    Button btnIngresar, loginSalir;
    Button buttonCheckLicencia;
    String urlFile = String.valueOf(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)) + "/Tecflex Sac/Inventario/";

    String IMEINumber;


    private static final int REQUEST_PERMISSION = 123;
    private static final int PERMISSION_COUNT = 3;
    private static final int REQUEST_CODE = 101;

    @RequiresApi(api = Build.VERSION_CODES.O)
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
        loginSalir = findViewById(R.id.loginSalir);

        txtViewVersion.setText("Versión " + app.VERSION_NAME);


        checkLicense();


        btnIngresar.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                Helpers.hideKeyboard(MainActivity.this);
                String lvclave = txtPassword.getEditText().getText().toString();

                /*if (!validarLicense()){
                    checkLicense();
                    return;
                }*/

                if (lvclave.equals("")) {
                    Helpers.ToastErrorIcon(MainActivity.this, "Ingrese su contraseña");
                    txtPassword.requestFocus();
                    return;
                } else {
                    authUser(lvclave);
                }
            }
        });

        loginSalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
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
        GlobalEstatic.activity=1;
        new MaterialAlertDialogBuilder(MainActivity.this, R.style.materialAlertCustom)
                .setTitle("Cerrar aplicación")
                .setMessage("¿Desea salir de la aplicación?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cerrar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //MainActivity.this.finishAndRemoveTask();
                        Intent intent = new Intent(MainActivity.this, LoginExitActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }).show();
    }

    private static final String[] PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.ACCESS_FINE_LOCATION,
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

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void checkLicense(){
        if (validarLicense()){
            btnIngresar.setEnabled(true);
        }else {
            new MaterialAlertDialogBuilder(MainActivity.this, R.style.materialAlertCustom)
                    .setTitle("Licencia")
                    .setMessage("Licencia esta vencida o el archivo License.lic no se a encontrado.")
                    .setCancelable(false)
                    .setPositiveButton("Ver detalle", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            Intent intent = new Intent(MainActivity.this, LicenseActivity.class);
                            MainActivity.this.startActivity(intent);
                        }
                    })
                    .show();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public boolean validarLicense() {
        boolean respuesta = false;
        String LicenceReaded = "";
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
            respuesta = false;
        }else {
            try {
                BufferedReader fin = new BufferedReader(new InputStreamReader(
                        new FileInputStream(urlFileLicense)
                ));

                LicenceReaded = fin.readLine();

            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }

            String id = encriptarBase64("Tecflex-CAcceso-"+Settings.Secure.getString(getBaseContext().getContentResolver(), Settings.Secure.ANDROID_ID));

            if(id.equals(LicenceReaded)){
                respuesta = true;
            }
        }
        return respuesta;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private String encriptarBase64(String texto){
        String valor = Base64.getEncoder().encodeToString(texto.getBytes());
        return valor;
    }
    /*@RequiresApi(api = Build.VERSION_CODES.O)
    @SuppressLint({"SetTextI18n", "HardwareIds"})
    public boolean validarLicense() {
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

           //Log.i("TAG", "SERIAL: " + imeiPhone);
//            Log.i("TAG", "SERIAL: " + Build.SERIAL);
//            Log.i("TAG","MODEL: " + Build.MODEL);
//            Log.i("TAG","ID: " + Build.ID);
//            Log.i("TAG","PRODUCT: " + Build.PRODUCT);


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
                    if (parts[4].equals("T")){
                        try {
                            @SuppressLint("SimpleDateFormat") SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                            dateFormat.setTimeZone(TimeZone.getTimeZone(app.DATE_TIME_ZONE));
                            Date fechaActual = dateFormat.parse(Helpers.getCurrentDateLicencia());
                            Date fechaCaducidad = dateFormat.parse(parts[5]);
//                            if(fechaActual.before(fechaCaducidad)){
//                                return true;
//                            }
                            if(fechaActual.after(fechaCaducidad)){
                                Helpers.ToastErrorIcon(MainActivity.this, "La licencia esta vencida.");
                                return false;
                            }
                            return  true;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return  false;
                    }
                    return true;
                } else {
                    Helpers.ToastErrorIcon(MainActivity.this, "Número de licencia no coincide.");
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
    }*/

}
