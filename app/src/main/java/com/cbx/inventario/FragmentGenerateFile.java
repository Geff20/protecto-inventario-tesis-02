package com.cbx.inventario;


import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.Config.app;
import com.cbx.inventario.DAO.HelperDB;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Helpers.Helpers;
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

    Button buttonShowConfig, buttonShowExport;
    Spinner spinnerAlmacen;
    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;

    CheckBox checkBoxSelecionarTodas, checkBoxAlmacen, checkBoxFecha, checkBoxCampoAuxiliar, checkBoxUbicacion, checkBoxIdTerminal;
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


        setDataSpinnerAlm();



        checkBoxSelecionarTodas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxSelecionarTodas.isChecked()) {
                    checkBoxAlmacen.setChecked(true);
                    checkBoxFecha.setChecked(true);
                    checkBoxCampoAuxiliar.setChecked(true);
                    checkBoxUbicacion.setChecked(true);
                    checkBoxIdTerminal.setChecked(true);
                    return;
                }

                checkBoxAlmacen.setChecked(false);
                checkBoxFecha.setChecked(false);
                checkBoxCampoAuxiliar.setChecked(false);
                checkBoxUbicacion.setChecked(false);
                checkBoxIdTerminal.setChecked(false);
            }
        });

        buttonShowConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //exportOtr();
                ActionBottomDialogFragment addPhotoBottomDialogFragment = ActionBottomDialogFragment.newInstance();
                addPhotoBottomDialogFragment.show(getChildFragmentManager(), ActionBottomDialogFragment.TAG);
            }
        });

        buttonShowExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int positionSpinner = spinnerAlmacen.getSelectedItemPosition();
                if (positionSpinner==0){
                    spinnerAlmacen.requestFocus();
                    spinnerAlmacen.performClick();
                    Helpers.ToastErrorIcon(getContext(), "Seleccione un almacén.");
                    return;
                }
                exportDB();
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

    private void exportDB() {

        CSVWriter csvWrite = null;
        Cursor curCSV = null;
        HelperDB helperDB = new HelperDB(getContext());

        File exportDir = new File(urlFilePath);
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }

        File fileExport = new File(urlFilePath,createFileName());
        try {
            boolean result = fileExport.createNewFile();
            if(result){
                csvWrite = new CSVWriter(new FileWriter(fileExport));
                SQLiteDatabase db = helperDB.getReadableDatabase();
                curCSV = db.rawQuery("select * from tminventario", null);
                while (curCSV.moveToNext()) {
                    String[] arrStr = {curCSV.getString(1), curCSV.getString(4)};
                    csvWrite.writeNext(arrStr);
                }
                csvWrite.close();
                curCSV.close();
                Helpers.Toast(getContext(),"Exportado con éxito.");
            }else {
                Helpers.ToastErrorIcon(getContext(),"No se pudo crear el archivo en directorio.");
            }
        } catch (Exception sqlEx) {
            Helpers.ToastErrorIcon(getContext(),"Error: error de sqlite "+sqlEx.getMessage());
        }finally {
            if(csvWrite != null){
                try {
                    csvWrite.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if( curCSV != null ){
                curCSV.close();
            }
        }
    }

    private static String createFileName(){
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("yyyy_MM_dd_HHmmss");
        sdf.setTimeZone(TimeZone.getTimeZone(app.DATE_TIME_ZONE));
        return "archivo_exportado_" + sdf.format(new Date()) + ".csv";
    }

    private void exportOtr(){
        Cursor curCSV = null;
        HelperDB helperDB = new HelperDB(getContext());
        SQLiteDatabase db = helperDB.getReadableDatabase();
        try {
            curCSV = db.rawQuery("select * from tmalmacen", null);
            int rowcount = 0;
            int colcount = 0;
            File sdCardDir = Environment.getExternalStorageDirectory();
            String filename = "MyBackUp.csv";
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
