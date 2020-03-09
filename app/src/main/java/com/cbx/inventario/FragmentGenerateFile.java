package com.cbx.inventario;

import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.Toast;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class FragmentGenerateFile extends Fragment {

    Button buttonShowConfig;
    Spinner spinnerAlmacen;
    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;

    CheckBox checkBoxSelecionarTodas, checkBoxAlmacen, checkBoxFecha, checkBoxCampoAuxiliar, checkBoxUbicacion, checkBoxIdTerminal;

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
                if (checkBoxSelecionarTodas.isChecked()){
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
                ActionBottomDialogFragment addPhotoBottomDialogFragment = ActionBottomDialogFragment.newInstance();
                addPhotoBottomDialogFragment.show(getChildFragmentManager(), ActionBottomDialogFragment.TAG);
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
}
