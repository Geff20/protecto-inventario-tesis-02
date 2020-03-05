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
import android.widget.ListView;
import android.widget.Spinner;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.Adapters.TmInventarioAdapter;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Models.TmInventario;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class FragmentConsultDetailed extends Fragment {

    Spinner spinnerAlmacen;

    private ListView listviewProductos;

    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;

    ArrayList<TmInventario> tmInventarioData = new ArrayList<>();
    TmInventarioAdapter myListAdapter;
    TmInventario tmInventario;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentConsultDetailed() {
        // Required empty public constructor
    }


    public static FragmentConsultDetailed newInstance(String param1, String param2) {
        FragmentConsultDetailed fragment = new FragmentConsultDetailed();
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
        View view = inflater.inflate(R.layout.fragment_fragment_consult_detailed, container, false);

        spinnerAlmacen = view.findViewById(R.id.almacenSpinner);
        listviewProductos = view.findViewById(R.id.listviewProductoDetallado);

        setDataSpinnerAlm();
        setDataListView();

        return view;
    }


    @Override
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
    };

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


    private void setDataSpinnerAlm(){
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
        spinnerData.add(0,objWare);
        checkSizeAlm();
        mySpinAdapter = new SpinAlmacenAdapter(Objects.requireNonNull(getContext()), (ArrayList<Warehouse>) spinnerData);
        spinnerAlmacen.setAdapter(mySpinAdapter);
    }

    private void checkSizeAlm(){
        if (spinnerData.size() ==1 || spinnerData.size() ==0){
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

    private void  setDataListView(){
        tmInventarioData.clear();
        TmInventarioDAO db = new  TmInventarioDAO(getContext()).openSQLite(false);
        tmInventarioData = db.getInventarioList();
        myListAdapter = new TmInventarioAdapter(Objects.requireNonNull(getContext()), tmInventarioData);
        listviewProductos.setAdapter(myListAdapter);
    }
}
