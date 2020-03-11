package com.cbx.inventario;


import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.Config.app;
import com.cbx.inventario.DAO.HelperDB;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.cbx.inventario.Models.Setting;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.opencsv.CSVWriter;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;


public class FragmentGenerateFile extends Fragment {
    private static final String tableNameSQL = "tminventario";
    private static final int LED_NOTIFICATION_ID = 0;
    Button buttonShowConfig, buttonShowExport;
    Spinner spinnerAlmacen;
    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;

    CheckBox checkBoxSelecionarTodas, checkBoxAlmacen, checkBoxFecha, checkBoxCampoAuxiliar, checkBoxUbicacion, checkBoxIdTerminal, checkBoxDescripcion;
    RadioGroup opcionesTipoArchivo;
    RadioButton radioTextoDelimitadoPorComa, radioCSVDelimitadoPorComa;

    private static final String urlFilePath = Environment.getExternalStorageDirectory() + "/Tecflex SAC/Inventario/Archivos";
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentGenerateFile() {
        // Required empty public constructor
    }


    public static FragmentGenerateFile newInstance(String param1, String param2) {
        FragmentGenerateFile fragment = new FragmentGenerateFile();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_generate_file, container, false);

        buttonShowConfig = view.findViewById(R.id.buttonShowConfig);
        buttonShowExport = view.findViewById(R.id.buttonShowExport);
        spinnerAlmacen = view.findViewById(R.id.almacenSpinner);

        checkBoxSelecionarTodas = view.findViewById(R.id.checkBoxSelecionarTodas);
        checkBoxAlmacen = view.findViewById(R.id.checkBoxAlmacen);
        checkBoxFecha = view.findViewById(R.id.checkBoxFecha);
        checkBoxCampoAuxiliar = view.findViewById(R.id.checkBoxCampoAuxiliar);
        checkBoxUbicacion = view.findViewById(R.id.checkBoxUbicacion);
        checkBoxIdTerminal = view.findViewById(R.id.checkBoxIdTerminal);
        checkBoxDescripcion = view.findViewById(R.id.checkBoxDescripcion);
        opcionesTipoArchivo = view.findViewById(R.id.opcionesTipoArchivo);

        radioTextoDelimitadoPorComa = view.findViewById(R.id.radioTextoDelimitadoPorComa);
        radioCSVDelimitadoPorComa = view.findViewById(R.id.radioCSVDelimitadoPorComa);


        setDataSpinnerAlm();
        setDescripcionChecBok();


        checkBoxSelecionarTodas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxSelecionarTodas.isChecked()) {
                    checkBoxAlmacen.setChecked(true);
                    checkBoxFecha.setChecked(true);
                    checkBoxCampoAuxiliar.setChecked(true);
                    checkBoxUbicacion.setChecked(true);
                    checkBoxIdTerminal.setChecked(true);
                    checkBoxDescripcion.setChecked(true);
                    return;
                }

                checkBoxAlmacen.setChecked(false);
                checkBoxFecha.setChecked(false);
                checkBoxCampoAuxiliar.setChecked(false);
                checkBoxUbicacion.setChecked(false);
                checkBoxIdTerminal.setChecked(false);
                checkBoxDescripcion.setChecked(false);
            }
        });

        buttonShowConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ActionBottomDialogFragment addPhotoBottomDialogFragment = ActionBottomDialogFragment.newInstance();
                addPhotoBottomDialogFragment.show(getChildFragmentManager(), ActionBottomDialogFragment.TAG);
            }
        });

        buttonShowExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                int positionSpinner = spinnerAlmacen.getSelectedItemPosition();
                if (positionSpinner == 0) {
                    spinnerAlmacen.requestFocus();
                    spinnerAlmacen.performClick();
                    Helpers.ToastErrorIcon(getContext(), "Seleccione un almacén.");
                    return;
                }




                String sqliteQuery = "";
                String sqliteQuerySelect = "nvcCoProdu, intNuRegis";
                String[] headerWriter = {"Producto", "Cantidad"};
                String almacenSpin = spinnerData.get(positionSpinner).getNombre();
                boolean almacenCheck = checkBoxAlmacen.isChecked();
                boolean fechaCheck = checkBoxFecha.isChecked();
                boolean campoAuxiliarCheck = checkBoxCampoAuxiliar.isChecked();
                boolean ubicacionCheck = checkBoxUbicacion.isChecked();
                boolean idTerminalCheck = checkBoxIdTerminal.isChecked();
                boolean descripcionCheck = checkBoxDescripcion.isChecked();

                // validar si el almacen tiene registros

                TmInventarioDAO tmInventarioDaoCount = new TmInventarioDAO(getContext()).openSQLite(false);
                int tmprodCount = (int) tmInventarioDaoCount.countInventario(almacenSpin);
                if (tmprodCount<=0){
                    Helpers.ToastWarningIcon(getContext(),"El almacén "+almacenSpin+ " no contiene registros.");
                    return;
                }
                // selecionar campos por defecto  === nvcNoAlmac, nvcCoProdu, intNuRegis



                // si el check de almacen esta activo
                if (almacenCheck){
                    sqliteQuerySelect = "nvcCoProdu, intNuRegis, nvcNoAlmac";
                    headerWriter = new String[]{"Producto", "Cantidad", "Almacen"};
                }

                if (almacenCheck && fechaCheck){
                    sqliteQuerySelect = "nvcCoProdu, intNuRegis, nvcNoAlmac, dttFeRegis";
                    headerWriter = new String[]{"Producto", "Cantidad", "Almacen", "Fecha"};
                }

                if (almacenCheck && fechaCheck && campoAuxiliarCheck){
                    sqliteQuerySelect = "nvcCoProdu, intNuRegis, nvcNoAlmac, nvcCoCampoAux, dttFeRegis";
                    headerWriter = new String[]{"Producto", "Cantidad", "Almacen", "Campo Auxiliar", "Fecha"};
                }

                if (almacenCheck && fechaCheck && campoAuxiliarCheck && ubicacionCheck) {
                    sqliteQuerySelect = "nvcCoProdu, intNuRegis, nvcNoAlmac, nvcNoUbica, nvcCoCampoAux, dttFeRegis";
                    headerWriter = new String[]{"Producto", "Cantidad", "Almacen", "Ubicacion", "Campo Auxiliar", "Fecha"};
                }


                if (almacenCheck && fechaCheck && campoAuxiliarCheck && ubicacionCheck && idTerminalCheck) {
                    sqliteQuerySelect = "nvcCoProdu, intNuRegis, nvcNoAlmac, nvcNoUbica, nvcCoCampoAux, intNuTermi, dttFeRegis";
                    headerWriter = new String[]{"Producto", "Cantidad", "Almacen", "Ubicacion", "Campo Auxiliar", "ID", "Fecha"};
                }


                if (descripcionCheck) {
                    sqliteQuery = "select * from tminventario";
                }

                sqliteQuery = "SELECT " + sqliteQuerySelect + " FROM " + tableNameSQL + " WHERE nvcNoAlmac='" + almacenSpin + "'";

                if (opcionesTipoArchivo.getCheckedRadioButtonId() == R.id.radioTextoDelimitadoPorComa) {
                    // tipo archivo txt delimitado por coma
                    exportDB(sqliteQuery, headerWriter,"txt", true );
                }

                if (opcionesTipoArchivo.getCheckedRadioButtonId() == R.id.radioTextoSoloCodigo) {
                    // tipo archivo txt solo codigo
                    sqliteQuery = "SELECT nvcCoProdu FROM " + tableNameSQL + " WHERE nvcNoAlmac='" + almacenSpin + "'";
                    headerWriter = new String[]{"Producto"};
                    exportDB(sqliteQuery, headerWriter,"txt", false);
                }

                if (opcionesTipoArchivo.getCheckedRadioButtonId() == R.id.radioCSVDelimitadoPorComa) {
                    // tipo archivo csv delimitado por coma
                    exportDB(sqliteQuery, headerWriter,"csv", true);
                }

                if (opcionesTipoArchivo.getCheckedRadioButtonId() == R.id.radioCSVSoloCodigo) {
                    // tipo archivo csv solo codigo
                    sqliteQuery = "SELECT nvcCoProdu FROM " + tableNameSQL + " WHERE nvcNoAlmac='" + almacenSpin + "'";
                    headerWriter = new String[]{"Producto"};
                    exportDB(sqliteQuery, headerWriter,"csv", false);
                }
            }
        });

        return view;
    }


    public void onButtonPressed(Uri uri) {
        if (mListener != null) {
            mListener.onFragmentInteraction(uri);
        }
    }



    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }


    public interface OnFragmentInteractionListener {
        void onFragmentInteraction(Uri uri);
    }

    private void setDataSpinnerAlm() {
        Warehouse objWare = new Warehouse(
                0,
                "Seleccionar almacén",
                null,
                null,
                null,
                null
        );
        WarehouseDAO db = new WarehouseDAO(getContext()).openSQLite(false);
        spinnerData = db.getListSpinner();
        spinnerData.add(0, objWare);
        checkSizeAlm();
        mySpinAdapter = new SpinAlmacenAdapter(Objects.requireNonNull(getContext()), (ArrayList<Warehouse>) spinnerData);
        spinnerAlmacen.setAdapter(mySpinAdapter);
    }

    private void checkSizeAlm() {
        if (spinnerData.size() == 1 || spinnerData.size() == 0) {
            new MaterialAlertDialogBuilder(getContext())
                    .setTitle("Registro de inventario")
                    .setMessage("No existe ningún almacén registrado. ¿Desea registrar algun almacén?")
                    .setPositiveButton("Registrar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ((DashboardActivity) Objects.requireNonNull(getActivity())).changeFragmentAlmacen();
                        }
                    })
                    .setCancelable(false)
                    .show();
        }
    }

    @SuppressLint("SetTextI18n")
    public void setDescripcionChecBok() {
        boolean cabezeraHead = false;
        String separadorStr = null;
        List<Setting> configArrayList;
        if (SettingHelper.getCountSetting()) {
            configArrayList = GlobalEstatic.settingList;
            if (configArrayList.get(0).getIntCabecera() == 1) {
                cabezeraHead = true;
            }
            separadorStr = configArrayList.get(0).getStrSeparador();
            radioTextoDelimitadoPorComa.setText("Texto (Delimitado por '" + separadorStr + "') (*.txt)");
            radioCSVDelimitadoPorComa.setText("CSV (Delimitado por '" + separadorStr + "') (*.csv)");
        }

    }

    private void exportDB(String sqliteQuery, String[] headerWriter,String typeFileExtencion, boolean soloCodigo) {
        boolean cabezeraHead = false;
        char separadorStr = ',';
        List<Setting> configArrayList;
        if (SettingHelper.getCountSetting()) {
            configArrayList = GlobalEstatic.settingList;
            if (configArrayList.get(0).getIntCabecera() == 1) {
                cabezeraHead = true;
            }
            separadorStr = configArrayList.get(0).getStrSeparador().charAt(0);
        }


        CSVWriter csvWrite = null;
        Cursor curCSV = null;
        HelperDB helperDB = new HelperDB(getContext());

        File exportDir = new File(urlFilePath);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        File fileExport = new File(urlFilePath, createFileName() + typeFileExtencion);
        try {
            boolean result = fileExport.createNewFile();
            if (result) {

                csvWrite = new CSVWriter(new FileWriter(fileExport),
                        separadorStr,
                        '\u0000',
                        CSVWriter.DEFAULT_ESCAPE_CHARACTER,
                        CSVWriter.DEFAULT_LINE_END);

                SQLiteDatabase db = helperDB.getReadableDatabase();
                curCSV = db.rawQuery(sqliteQuery, null);
                int colcount = curCSV.getColumnCount();
                if (cabezeraHead && soloCodigo) {
                    csvWrite.writeNext(headerWriter);
                }
                while (curCSV.moveToNext()) {
                    String[] row = new String[colcount];
                    for (int i = 0; i < colcount; i++) {
                        row[i] = curCSV.getString(i);
                    }
                    csvWrite.writeNext(row);
                }
                csvWrite.close();
                curCSV.close();
                vibratorTime();
                Helpers.Toast(getContext(), "El archivo se creó correctamente.");
            } else {
                Helpers.ToastErrorIcon(getContext(), "No se pudo crear el archivo en directorio.");
            }
        } catch (Exception sqlEx) {
            sqlEx.printStackTrace();
            Helpers.ToastErrorIcon(getContext(), "Error: error de sqlite " + sqlEx.getMessage());
        } finally {
            if (csvWrite != null) {
                try {
                    csvWrite.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (curCSV != null) {
                curCSV.close();
            }
        }
    }

    private String createFileName() {
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone(app.DATE_TIME_ZONE));
        int positionSpinner = spinnerAlmacen.getSelectedItemPosition();
        String almacenSpin = spinnerData.get(positionSpinner).getNombre();
        return almacenSpin + "-" + sdf.format(new Date()) + ".";
    }

    public void vibratorTime() {
        Vibrator v = (Vibrator) Objects.requireNonNull(getContext()).getSystemService(Context.VIBRATOR_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assert v != null;
            v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            assert v != null;
            v.vibrate(400);
        }
    }

    private void exportOtr() {
        Cursor curCSV = null;
        HelperDB helperDB = new HelperDB(getContext());
        SQLiteDatabase db = helperDB.getReadableDatabase();
        try {
            curCSV = db.rawQuery("select * from tmalmacen", null);
            int rowcount = 0;
            int colcount = 0;
            File sdCardDir = Environment.getExternalStorageDirectory();
            String filename = "MyBackUp.txt";
            // the name of the file to export with
            File saveFile = new File(sdCardDir, filename);
            FileWriter fw = new FileWriter(saveFile);

            BufferedWriter bw = new BufferedWriter(fw);
            rowcount = curCSV.getCount();
            colcount = curCSV.getColumnCount();
            if (rowcount > 0) {
                curCSV.moveToFirst();
                for (int i = 0; i < colcount; i++) {
                    if (i != colcount - 1) {
                        bw.write(curCSV.getColumnName(i) + ",");
                    } else {
                        bw.write(curCSV.getColumnName(i));
                    }
                }
                bw.newLine();
                for (int i = 0; i < rowcount; i++) {
                    curCSV.moveToPosition(i);
                    for (int j = 0; j < colcount; j++) {
                        if (j != colcount - 1)
                            bw.write(curCSV.getString(j) + ",");
                        else
                            bw.write(curCSV.getString(j));
                    }
                    bw.newLine();
                }
                bw.flush();
            }
        } catch (Exception ex) {
            if (db.isOpen()) {
                db.close();
            }
        }

    }


}
