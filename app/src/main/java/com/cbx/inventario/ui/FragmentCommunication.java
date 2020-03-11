package com.cbx.inventario.ui;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;


import com.cbx.inventario.DAO.HelperDB;
import com.cbx.inventario.DAO.TmproduDAO;
import com.cbx.inventario.DashboardActivity;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.Tmprodu;
import com.cbx.inventario.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.opencsv.CSVReader;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;

import java.nio.charset.StandardCharsets;
import java.util.Objects;


public class FragmentCommunication extends Fragment {

    public static final int requestcodeCSV = 1;

    MaterialButton btnImportar;
    private RadioGroup radioGrupoCCV;

    private TextView textViewImportarFileName, textViewImportarFileSize,
            textViewImportarFileType, textViewImportarCantItems,
            textViewImportarDirectory;

    AsyncTask<?, ?, ?> runningTask;

    private String urlCSV = "/Tecflex SAC/Inventario/TMPRODU.csv";

    HelperDB HelperDB;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentCommunication() {
        // Required empty public constructor
    }

    public static FragmentCommunication newInstance(String param1, String param2) {
        FragmentCommunication fragment = new FragmentCommunication();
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
        View view = inflater.inflate(R.layout.fragment_communication, container, false);

        radioGrupoCCV = view.findViewById(R.id.opcionesTipoArchivoImportar);

        btnImportar = view.findViewById(R.id.btnImportar);
        textViewImportarFileName = view.findViewById(R.id.textViewImportarFileName);
        textViewImportarFileSize = view.findViewById(R.id.textViewImportarFileSize);
        textViewImportarFileType = view.findViewById(R.id.textViewImportarFileType);
        textViewImportarCantItems = view.findViewById(R.id.textViewImportarCantItems);
        textViewImportarDirectory = view.findViewById(R.id.textViewImportarDirectory);
        textViewImportarDirectory.setText(urlCSV);


        btnImportar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String urlFile = Environment.getExternalStorageDirectory() + urlCSV;
                File fileExist = new File(urlFile);

                if (fileExist.exists()) {
                    if (runningTask != null) {
                        runningTask.cancel(true);
                    }
                    runningTask = new RegisterOperation().execute("");
                }else {
                    Helpers.ToastErrorIcon(getContext(),"El archivo TMPRODU.csv no existe.");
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

    @SuppressLint("SetTextI18n")
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (data != null) {

            if (requestCode == requestcodeCSV) {

                Uri returnUri = data.getData();

                assert returnUri != null;
                @SuppressLint("Recycle") Cursor returnCursor = Objects.requireNonNull(getContext()).getContentResolver().query(returnUri, null, null, null, null);
                assert returnCursor != null;
                int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
                returnCursor.moveToFirst();
                String mimeFileName = returnCursor.getString(nameIndex);
                String mimeFileSize = Long.toString(returnCursor.getLong(sizeIndex));
                String mimeType = getContext().getContentResolver().getType(returnUri);
                int cantItemsImport = 0;


                try {
                    CSVReader reader = new CSVReader(new InputStreamReader(Objects.requireNonNull(getContext().getContentResolver().openInputStream(returnUri)), StandardCharsets.UTF_8));
                    String[] nextLine;
                    while ((nextLine = reader.readNext()) != null) {
                        String[] str = nextLine[0].split(",", 2);
                        String codProduct = str[0];
                        String nameProduct = str[1];
                        cantItemsImport++;
                        Log.d("Nombre", nameProduct);
                    }

                    textViewImportarFileName.setText(mimeFileName);
                    textViewImportarFileSize.setText(mimeFileSize);
                    textViewImportarFileType.setText(mimeType);
                    textViewImportarCantItems.setText("" + cantItemsImport);

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(getContext(), "El archivo especificado no fue localizado", Toast.LENGTH_SHORT).show();
                }

            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (runningTask != null)
            runningTask.cancel(true);
    }

    private class RegisterOperation extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            //Helpers.Toast(getContext(), "Empezo a importar la data, por favor manténga abierto la ventana.");
            btnImportar.setEnabled(false);
            ((DashboardActivity) Objects.requireNonNull(getActivity())).showRelativeLayout();
        }

        @SuppressLint({"SetTextI18n", "WrongThread"})
        @Override
        protected String doInBackground(String... params) {

            Handler handler =  new Handler(Objects.requireNonNull(getContext()).getMainLooper());

            handler.post( new Runnable(){
                public void run(){
                    textViewImportarFileName.setText("");
                    textViewImportarFileSize.setText("");
                    textViewImportarFileType.setText("");
                    textViewImportarCantItems.setText("");
                    btnImportar.setText("Importando...");
                }
            });


            String separadorCSV = ";";
            if (radioGrupoCCV.getCheckedRadioButtonId() == R.id.radioTypeFileCSVPorComa) {
                separadorCSV = ",";
            }

            String urlFile = Environment.getExternalStorageDirectory() + urlCSV;
            File fileExist = new File(urlFile);

            if (fileExist.exists()) {

                String mimeFileName = fileExist.getName();
                double mimeFileSize = fileExist.length();

                HelperDB helperDB = new HelperDB(getContext());
                SQLiteDatabase db = helperDB.getWritableDatabase();

                try {
                    String dateTimeF = Helpers.getCurrentDate();
                    String tableName = "tmprodu";
                    db.execSQL("delete from " + tableName);
                    db.execSQL("delete from sqlite_sequence where name='" + tableName + "'");

                    ContentValues contentValues = new ContentValues();
                    db.beginTransaction();

                    int cantItemsImport = 0;
                    BufferedReader buffer = new BufferedReader(new FileReader(urlFile));
                    String line = "";

                    while ((line = buffer.readLine()) != null) {
                        String[] str = line.split(separadorCSV, 2);
                        contentValues.put("strCoProdu", str[0].trim());
                        contentValues.put("strDeProdu", str[1].trim());
                        contentValues.put("created_at", dateTimeF);
                        contentValues.put("updated_at", dateTimeF);
                        db.insert(tableName, null, contentValues);
                        cantItemsImport++;
                    }

                    db.setTransactionSuccessful();
                    db.endTransaction();

                    int finalCantItemsImport = cantItemsImport;
                    handler.post(new Runnable(){
                        public void run(){
                            textViewImportarFileName.setText(""+mimeFileName);
                            textViewImportarFileSize.setText("" + mimeFileSize);
                            textViewImportarFileType.setText("CSV");
                            textViewImportarCantItems.setText("" + finalCantItemsImport);
                            btnImportar.setText("Importar");
                        }
                    });


                    if (cantItemsImport > 1) {
                        handler.post( new Runnable(){
                            public void run(){
                                Vibrator v = (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    assert v != null;
                                    v.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE));
                                } else {
                                    assert v != null;
                                    v.vibrate(300);
                                }
                                Helpers.ToastSuccessIcon(getContext(),"Se importaron con éxito.");
                            }
                        });
                    } else {
                        handler.post( new Runnable(){
                            public void run(){
                                Helpers.ToastWarningIcon(getContext(),"El archivo no tiene contenido");
                            }
                        });
                    }

                } catch (FileNotFoundException e) {
                    if (db.inTransaction())
                        db.endTransaction();

                    e.printStackTrace();
                    handler.post( new Runnable(){
                        public void run(){
                            Helpers.ToastErrorIcon(getContext(),"El archivo TMPRODU.csv no existe.");
                        }
                    });
                    btnImportar.setText("Importar");
                }catch (SQLException e) {
                    if (db.inTransaction())
                        db.endTransaction();
                }catch (IOException e) {
                    if (db.inTransaction())
                        db.endTransaction();
                    e.printStackTrace();
                    btnImportar.setText("Importar");
                }
            } else {
                btnImportar.setText("Importar");
                handler.post( new Runnable(){
                    public void run(){
                        Helpers.ToastErrorIcon(getContext(),"El archivo TMPRODU.csv no existe.");
                    }
                });
            }

            return null;
        }

        @Override
        protected void onPostExecute(String result) {
            btnImportar.setEnabled(true);
            ((DashboardActivity) Objects.requireNonNull(getActivity())).hideRelativeLayout();
        }

        @Override
        protected void onProgressUpdate(Void... values) {

        }
    }

}


