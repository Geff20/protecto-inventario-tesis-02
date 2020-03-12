package com.cbx.inventario.Helpers;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.cbx.inventario.LoginExitActivity;
import com.cbx.inventario.MainActivity;
import com.cbx.inventario.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.TimeZone;

import com.cbx.inventario.Config.app;
import com.muddzdev.styleabletoast.StyleableToast;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

public class Helpers {
    private static final int MY_PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE = 7;

    public static String getCurrentDate() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat dateFormat = new SimpleDateFormat(app.DATE_FORMAT_APP);
        dateFormat.setTimeZone(TimeZone.getTimeZone(app.DATE_TIME_ZONE));
        Date today = Calendar.getInstance().getTime();
        return dateFormat.format(today);
    }

    public static void setTitleToolbarTop(Context context, Toolbar toolbar, String title) {
        toolbar.setTitle(title);
        toolbar.setSubtitle("Batería " + getStateBattery(context) + " %");
    }

    public static boolean enableButtonBack(Toolbar toolbar) {
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back_white_24dp);
        return true;
    }

    public static void closeSessionApp(Context context) {
        new MaterialAlertDialogBuilder(context, R.style.materialAlertCustom)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Esta seguro de cerrar el sesión?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cerrar sesión", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //Intent intent = new Intent(context, MainActivity.class);
                        Intent intent = new Intent(context, LoginExitActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        context.startActivity(intent);
                    }
                }).show();
    }


    public static String getConnectivityStatusString(Context context) {
        String status = null;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null) {
            if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) {
                status = "Wi-Fi habilitado";
                return status;
            } else if (activeNetwork.getType() == ConnectivityManager.TYPE_MOBILE) {
                status = "Datos móviles habilitados";
                return status;
            }
        } else {
            status = "No hay internet disponible";
            return status;
        }
        return status;
    }

    public static boolean validateInternetConnection(Context context) {

        boolean connected = false;
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null) {
            connected = true;
        }
        return connected;
    }

    public static int getStateBattery(Context context) {

        int percentage = 0;
        if (Build.VERSION.SDK_INT >= 21) {
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            percentage = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        } else {
            IntentFilter iFilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent batteryStatus = context.registerReceiver(null, iFilter);

            int level = batteryStatus != null ? batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) : -1;
            int scale = batteryStatus != null ? batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1) : -1;

            double batteryPct = level / (double) scale;

            percentage = (int) (batteryPct * 100);
        }

        return percentage;
    }

    public static String getIMEIPhone(Context context) {
        String imiPhone = "";
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                imiPhone = telephonyManager.getImei();
            } else {
                imiPhone = telephonyManager.getDeviceId();
            }
        }
        return imiPhone;
    }

    public static boolean validateEmail(String email) {
        Boolean valid = false;
        String Expn =
                "^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]{1}|[\\w-]{2,}))@"
                        + "((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                        + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                        + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                        + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])){1}|"
                        + "([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})$";
        if (email.matches(Expn) && email.length() > 0) {
            valid = true;
        }
        return valid;
    }

    public static void checkFolder(Context context, Activity activity) {
        String urlFile = Environment.getExternalStorageDirectory() + "/Tecflex SAC/Inventario/";

        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.READ_EXTERNAL_STORAGE)) {

            } else {
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
            }
        } else {
            File dir = new File(urlFile);
            boolean isDirectoryCreated = dir.exists();
            if (!isDirectoryCreated) {
                dir.mkdirs();
            }
        }
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        View view = activity.getCurrentFocus();
        if (view == null) {
            view = new View(activity);
        }
        assert imm != null;
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void Toast(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.defaultToast).show();
    }

    public static void ToastError(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.errorToast).show();
    }

    public static void ToastErrorIcon(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.errorIconToast).show();
    }

    public static void ToastWarning(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.warningToast).show();
    }

    public static void ToastWarningIcon(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.warningIconToast).show();
    }

    public static void ToastSuccess(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.successToast).show();
    }

    public static void ToastSuccessIcon(Context context, String mensaje) {
        StyleableToast.makeText(Objects.requireNonNull(context), mensaje, Toast.LENGTH_SHORT, R.style.successIconToast).show();
    }

    public static String convertStreamToString(InputStream is) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_16LE));
        StringBuilder sb = new StringBuilder();
        String line = null;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    public static String getStringFromFile (String filePath) throws Exception {
        File fl = new File(filePath);
        FileInputStream fin = new FileInputStream(fl);
        String ret = convertStreamToString(fin);
        fin.close();
        return ret;
    }

    public  static  boolean checkLicense(Context context){
        String urlFile = Environment.getExternalStorageDirectory()+"/Tecflex SAC/Inventario/";
        String urlFileLicense = urlFile+"License.lic";
        File dir = new File(urlFile);
        File fileLicense = new File(urlFileLicense);
        boolean isDirectoryCreated = dir.exists();
        if (!isDirectoryCreated) {
            dir.mkdirs();
        }

        if (!fileLicense.exists()){
            ToastErrorIcon(context,"Archivo de licencia no encontrado.");
            return  false;
        }

        try {
            String licenciaConten = "009008002001007004003009002009006005003002009002001004008000006002008006005086101158247248141140236148160190067136103027074048206053026053215039045216171106201172141213038174184115094025157075059063057021024212131117073239212001205221246209223252102027002067047115127030121104121161234129022001231032090100045190003";
            byte[] byteConten = licenciaConten.getBytes(StandardCharsets.UTF_16LE);

            //ToastErrorIcon(context,""+licenciaConten.length());
            ToastErrorIcon(context,""+decrypt("Sysdev",byteConten).toString());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }

    private static String decrypt(String key, byte[] encrypted) throws Exception
    {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digestOfPassword = md.digest(key.getBytes(StandardCharsets.UTF_16LE));
        SecretKeySpec skeySpec = new SecretKeySpec(digestOfPassword, "AES");
        @SuppressLint("GetInstance") Cipher cipher = Cipher.getInstance("AES/ECB/PKCS7Padding");
        cipher.init(Cipher.DECRYPT_MODE, skeySpec);
        byte[] decrypted = cipher.doFinal(encrypted);
        return new String(decrypted, StandardCharsets.UTF_16);
    }





    public static String getSerialNumber() {
        String serialNumber;
        try {
            Class<?> c = Class.forName("android.os.SystemProperties");
            Method get = c.getMethod("get", String.class);

            serialNumber = (String) get.invoke(c, "gsm.sn1");
            if (serialNumber.equals(""))
                serialNumber = (String) get.invoke(c, "ril.serialnumber");
            if (serialNumber.equals(""))
                serialNumber = (String) get.invoke(c, "ro.serialno");
            if (serialNumber.equals(""))
                serialNumber = (String) get.invoke(c, "sys.serialnumber");
            if (serialNumber.equals(""))
                serialNumber = Build.SERIAL;

            // If none of the methods above worked
            if (serialNumber.equals(""))
                serialNumber = null;
        } catch (Exception e) {
            e.printStackTrace();
            serialNumber = null;
        }

        return serialNumber;
    }
}
