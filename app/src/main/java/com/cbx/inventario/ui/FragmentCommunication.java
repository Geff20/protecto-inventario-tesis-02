package com.cbx.inventario.ui;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.os.FileUtils;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Config.app;
import com.cbx.inventario.R;
import com.google.android.material.button.MaterialButton;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;


public class FragmentCommunication extends Fragment {

    public static final int requestcodeCSV = 1;

    private RadioGroup radioGrupoCCV;
    private TextView textViewImportarFileName, textViewImportarFileSize,
            textViewImportarFileType, textViewImportarCantItems,
            textViewImportarDirectory;

   private String urlCSV = "/Tecflex SAC/Inventario/TMPRODU.csv";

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

        MaterialButton btnImportar = view.findViewById(R.id.btnImportar);
        textViewImportarFileName = view.findViewById(R.id.textViewImportarFileName);
        textViewImportarFileSize = view.findViewById(R.id.textViewImportarFileSize);
        textViewImportarFileType = view.findViewById(R.id.textViewImportarFileType);
        textViewImportarCantItems = view.findViewById(R.id.textViewImportarCantItems);
        textViewImportarDirectory = view.findViewById(R.id.textViewImportarDirectory);

        textViewImportarDirectory.setText(urlCSV);

        btnImportar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                textViewImportarFileName.setText("");
                textViewImportarFileSize.setText("");
                textViewImportarFileType.setText("CSV");
                textViewImportarCantItems.setText("");

                char separadorCSV= ';';
                if (radioGrupoCCV.getCheckedRadioButtonId() == R.id.radioTypeFileCSVPorComa) {
                    separadorCSV= ',';
                }
                String urlFile = Environment.getExternalStorageDirectory() + urlCSV;

                File fileExist = new File(urlFile);

                if (fileExist.exists()) {
                    String mimeFileName= fileExist.getName();
                    double mimeFileSize= fileExist.length();

                    try {
                        btnImportar.setEnabled(false);
                        int cantItemsImport = 0;
                        FileReader file = new FileReader(urlFile);
                        CSVParser parser = new CSVParserBuilder().withSeparator(separadorCSV).build();
                        CSVReader reader = new CSVReaderBuilder(file).withCSVParser(parser).build();
                        String[] nextLine;
                        while ((nextLine = reader.readNext()) != null) {
                            if(nextLine.length <2){
                                break;
                            };
                            cantItemsImport++;
                            Log.d("codigo ==>", nextLine[0]);
                        }

                        textViewImportarFileName.setText(mimeFileName);
                        textViewImportarFileSize.setText(""+mimeFileSize);
                        textViewImportarFileType.setText("CSV");
                        textViewImportarCantItems.setText("" + cantItemsImport);
                        btnImportar.setEnabled(true);
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error: El archivo TMPRODU.csv no existe. ", Toast.LENGTH_SHORT).show();
                        btnImportar.setEnabled(true);
                    } catch (CsvValidationException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Error: No se pudo leer el archivo", Toast.LENGTH_SHORT).show();
                        btnImportar.setEnabled(true);
                    } catch (IOException e) {
                        e.printStackTrace();
                        btnImportar.setEnabled(true);
                    }
                } else {
                    Toast.makeText(getContext(), "Error: El archivo TMPRODU.csv no existe. ", Toast.LENGTH_SHORT).show();
                }


// =================INICIO======ESTO FUNIONA CON EL EXPLORADOR DE ARCHIVOS============================

//                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//                intent.addCategory(Intent.CATEGORY_OPENABLE);
//                intent.setType("text/*");
//                try {
//                    startActivityForResult(intent, requestcodeCSV);
//                } catch (ActivityNotFoundException e) {
//                    Toast.makeText(getContext(),"Ninguna actividad puede manejar la selección de un archivo. Mostrando alternativas.", Toast.LENGTH_SHORT).show();
//                }
// =================FIN======ESTO FUNIONA CON EL EXPLORADOR DE ARCHIVOS============================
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

}
