package com.cbx.inventario;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.cbx.inventario.Config.app;
import com.cbx.inventario.Encryptions.AESEncyption;
import com.cbx.inventario.Helpers.Helpers;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.util.regex.Pattern;

public class LicenseActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSION = 123;
    private static final int PERMISSION_COUNT = 3;
    private static final int REQUEST_CODE = 101;

    private TextView textViewErrror, textViewOtorgado, textViewTipoLicencia, textViewFechaDeCducidad, textViewFechaOtorgado, textViewEstadoLicencia;
    private RelativeLayout rl_error,rl_detalle;
    private MaterialButton buttonActualizar, buttonCerrar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_license);
        textViewOtorgado = findViewById(R.id.textViewOtorgado);
        textViewTipoLicencia = findViewById(R.id.textViewTipoLicencia);
        textViewFechaDeCducidad = findViewById(R.id.textViewFechaDeCducidad);
        textViewFechaOtorgado = findViewById(R.id.textViewFechaOtorgado);
        textViewEstadoLicencia = findViewById(R.id.textViewEstadoLicencia);
        textViewErrror = findViewById(R.id.textViewErrror);
        rl_error= findViewById(R.id.rl_error);
        rl_detalle= findViewById(R.id.rl_detalle);

        buttonActualizar = findViewById(R.id.buttonActualizar);
        buttonCerrar = findViewById(R.id.buttonCerrar);

        validarLicense2();

        buttonActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validarLicense2();
            }
        });

        buttonCerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LicenseActivity.this.finishAndRemoveTask();
                Intent intent = new Intent(LicenseActivity.this, MainActivity.class);
                LicenseActivity.this.startActivity(intent);
            }
        });
    }

    private boolean validarLicense2(){

        String urlFile = Environment.getExternalStorageDirectory() + "/Tecflex SAC/Inventario/";
        String urlFileLicense = urlFile + "License.lic";
        File dir = new File(urlFile);
        File fileLicense = new File(urlFileLicense);
        boolean isDirectoryCreated = dir.exists();
        if (!isDirectoryCreated) {
            dir.mkdirs();
        }

        if (!fileLicense.exists()) {
            Helpers.ToastErrorIcon(LicenseActivity.this, "Archivo de licencia no encontrado.");
            rl_error.setVisibility(View.VISIBLE);
            rl_detalle.setVisibility(View.GONE);
            textViewErrror.setText("Archivo de licencia no encontrado.");
            return false;
        }

        String id = Settings.Secure.getString(getBaseContext().getContentResolver(), Settings.Secure.ANDROID_ID);
        textViewOtorgado.setText("Otorgado a: "+id);

        return false;
    }

    /*@SuppressLint({"SetTextI18n", "HardwareIds", "ResourceAsColor"})
    public boolean validarLicense() {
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
            Helpers.ToastErrorIcon(LicenseActivity.this, "Archivo de licencia no encontrado.");
            rl_error.setVisibility(View.VISIBLE);
            rl_detalle.setVisibility(View.GONE);
            textViewErrror.setText("Archivo de licencia no encontrado.");
            return false;
        }

        try {
            TelephonyManager telephonyManager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
            if (ActivityCompat.checkSelfPermission(LicenseActivity.this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(LicenseActivity.this, new String[]{Manifest.permission.READ_PHONE_STATE}, REQUEST_CODE);
                return false;
            }
            assert telephonyManager != null;
            imeiPhone = telephonyManager.getDeviceId();
            if (imeiPhone.length() <= 0) {
                return false;
            }

            String licenciaContent = Helpers.getStringFromFile(urlFileLicense);
            if (licenciaContent.length() <= 0) {
                rl_error.setVisibility(View.VISIBLE);
                rl_detalle.setVisibility(View.GONE);
                textViewErrror.setText("Licencia no permitido.");
                Helpers.ToastErrorIcon(LicenseActivity.this, "Licencia no permitido.");
                return false;
            }

            try {

                String descifradaString = AESEncyption.decrypt(licenciaContent);
                String separador = Pattern.quote("|");
                String[] parts = descifradaString.split(separador);
                if (parts.length != 8) {
                    rl_error.setVisibility(View.VISIBLE);
                    rl_detalle.setVisibility(View.GONE);
                    textViewErrror.setText("Licencia no valido.");
                    Helpers.ToastErrorIcon(LicenseActivity.this, "Licencia no valido.");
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
                                rl_error.setVisibility(View.GONE);
                                rl_detalle.setVisibility(View.VISIBLE);
                                textViewOtorgado.setText("Otorgado a : "+parts[0]);
                                textViewTipoLicencia.setText("Tipo de licencia : Fecha de caducidad");
                                textViewFechaDeCducidad.setText("Fecha de caducidad : "+parts[5]);
                                textViewFechaOtorgado.setText("Fecha otorgado : "+parts[7]);
                                textViewEstadoLicencia.setText("Estado : Vencido");
                                textViewEstadoLicencia.setTextColor(getResources().getColor(R.color.colorError));
                                Helpers.ToastErrorIcon(LicenseActivity.this, "La licencia esta vencida.");
                                return false;
                            }
                            rl_error.setVisibility(View.GONE);
                            rl_detalle.setVisibility(View.VISIBLE);
                            textViewOtorgado.setText("Otorgado a : "+parts[0]);
                            textViewTipoLicencia.setText("Tipo de licencia : Fecha de caducidad");
                            textViewFechaDeCducidad.setText("Fecha de caducidad : "+parts[5]);
                            textViewFechaOtorgado.setText("Fecha otorgado : "+parts[7]);
                            textViewEstadoLicencia.setText("Estado : Activo");
                            textViewEstadoLicencia.setTextColor(getResources().getColor(R.color.colorSuccessColor));
                            textViewTipoLicencia.setText("Tipo de licencia : Fecha de caducidad");
                            return  true;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return  false;
                    }

                    rl_error.setVisibility(View.GONE);
                    rl_detalle.setVisibility(View.VISIBLE);
                    textViewOtorgado.setText("Otorgado a : "+parts[0]);
                    textViewTipoLicencia.setText("Tipo de licencia : Permanente");
                    textViewFechaDeCducidad.setVisibility(View.GONE);
                    textViewFechaOtorgado.setText("Fecha otorgado : "+parts[7]);
                    textViewEstadoLicencia.setText("Estado : Activo");
                    textViewEstadoLicencia.setTextColor(getResources().getColor(R.color.colorSuccessColor));

                    return true;
                } else {
                    rl_error.setVisibility(View.VISIBLE);
                    rl_detalle.setVisibility(View.GONE);
                    textViewErrror.setText("Número de licencia no coincide.");
                    Helpers.ToastErrorIcon(LicenseActivity.this, "Número de licencia no coincide.");
                }
            } catch (Exception e) {
                rl_error.setVisibility(View.VISIBLE);
                rl_detalle.setVisibility(View.GONE);
                textViewErrror.setText("Licencia no valido.");
                Helpers.ToastErrorIcon(LicenseActivity.this, "Licencia no valido.");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return false;
    }*/
}
