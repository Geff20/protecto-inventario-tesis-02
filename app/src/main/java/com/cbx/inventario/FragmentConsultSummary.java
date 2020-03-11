package com.cbx.inventario;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.TmInventario;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class FragmentConsultSummary extends Fragment {

    Spinner spinnerAlmacen;
    MaterialButton btnFiltrarBusqueda;
    EditText editTextUbicacionProducto ,editTextTotalProductos, editTextCantidadProductoInventariado;

    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;
    List<TmInventario> dataResultado = new ArrayList<>();

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentConsultSummary() {
        // Required empty public constructor
    }


    public static FragmentConsultSummary newInstance(String param1, String param2) {
        FragmentConsultSummary fragment = new FragmentConsultSummary();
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
        View view = inflater.inflate(R.layout.fragment_fragment_consult_summary, container, false);

        spinnerAlmacen = view.findViewById(R.id.almacenSpinner);
        btnFiltrarBusqueda = view.findViewById(R.id.btnFiltrarBusqueda);
        editTextUbicacionProducto = view.findViewById(R.id.editTextUbicacionProducto);
        editTextTotalProductos = view.findViewById(R.id.editTextTotalProductos);
        editTextCantidadProductoInventariado = view.findViewById(R.id.editTextCantidadProductoInventariado);
        editTextTotalProductos.setEnabled(false);
        editTextCantidadProductoInventariado.setEnabled(false);
        setDataSpinnerAlm();

        btnFiltrarBusqueda.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onClick(View v) {
                dataResultado.clear();
                int positionSpinner = spinnerAlmacen.getSelectedItemPosition();
                String almacen = spinnerData.get(positionSpinner).getNombre();
                String ubicacion = editTextUbicacionProducto.getText().toString().trim();
                boolean ubicacionBoolean = editTextUbicacionProducto.getText().toString().trim().equals("");

                if (positionSpinner==0){
                    spinnerAlmacen.requestFocus();
                    spinnerAlmacen.performClick();
                    Helpers.ToastErrorIcon(getContext(), "Seleccione un almacén.");
                    return;
                }

                TmInventarioDAO tmInventariodao = new TmInventarioDAO(getContext()).openSQLite(false);
                dataResultado = tmInventariodao.getConsultaResumida(almacen,ubicacion);

                if (dataResultado.size()>0){
                    editTextTotalProductos.setText(""+dataResultado.get(0).getConsultTotalProductos());
                    editTextCantidadProductoInventariado.setText(""+dataResultado.get(0).getConsultProductoInventariado());
                    return;
                }

                editTextTotalProductos.setText("0");
                editTextCantidadProductoInventariado.setText("0");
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
