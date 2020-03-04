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
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.cbx.inventario.Models.Setting;
import com.cbx.inventario.Models.TmInventario;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class FragmentInventory extends Fragment {

    ArrayList<TmInventario> inventarioData = new ArrayList<>();
    TmInventario tmInventario;

    Spinner spinnerAlmacen;
    MaterialButton btnAgregarNuevoAlmacen;
    TextView textViewCampoAuxiliar;
    LinearLayout ly_campoAuxiliarContainer;

    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";


    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentInventory() {

    }


    public static FragmentInventory newInstance(String param1, String param2) {
        FragmentInventory fragment = new FragmentInventory();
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

    private void getListaInventario(){
        TmInventarioDAO db = new TmInventarioDAO(getContext()).openSQLite(false);
        inventarioData = db.getInventarioList();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fragment_inventory, container, false);

        textViewCampoAuxiliar = view.findViewById(R.id.textViewCampoAuxiliar);
        ly_campoAuxiliarContainer = view.findViewById(R.id.ly_estadoContainer);
        btnAgregarNuevoAlmacen = view.findViewById(R.id.btnAgregarNuevoAlmacen);
        spinnerAlmacen = view.findViewById(R.id.almacenSpinner);

        setDataSpinnerAlm();
        getListaInventario();
        setConfigInventarioControls();

        btnAgregarNuevoAlmacen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((DashboardActivity) Objects.requireNonNull(getActivity())).changeFragmentAlmacen();
            }
        });

        return view;
    }

    public void createDataFaik(){
        TmInventarioDAO dataDAO = new TmInventarioDAO(getContext()).openSQLite(true);

        dataDAO.createInventario(new TmInventario(
                "A1",
                "Ubicacion",
                null,
                "091",
                "1",
                "8",
                4
        ));
        dataDAO.createInventario(new TmInventario(
                "A1",
                "Ubicacion A1",
                null,
                "092",
                "1",
                "8",
                4
        ));

        dataDAO.createInventario(new TmInventario(
                "A3",
                "Ubicacion A3",
                "Zapatillas nuevas",
                "093",
                "1",
                "8",
                5
        ));

        dataDAO.createInventario(new TmInventario(
                "A3",
                "Ubicacion A5",
                "Zapatillas nuevas",
                "094",
                "1",
                "8",
                5
        ));

        dataDAO.closeSQLite();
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

    public void setDataSpinnerAlm(){
        WarehouseDAO db = new WarehouseDAO(getContext()).openSQLite(false);
        spinnerData = db.getListSpinner();
        checkSizeAlm();
        mySpinAdapter = new SpinAlmacenAdapter(Objects.requireNonNull(getContext()), (ArrayList<Warehouse>) spinnerData);
        spinnerAlmacen.setAdapter(mySpinAdapter);
    }

    public void checkSizeAlm(){
        if (spinnerData.size() ==0){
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

    public void setConfigInventarioControls(){
        List<Setting> settingList;
        if (SettingHelper.getCountSetting()){
            settingList = GlobalEstatic.settingList;
            if (settingList.get(3).getFlgEstado()==1){
                textViewCampoAuxiliar.setVisibility(View.VISIBLE);
                ly_campoAuxiliarContainer.setVisibility(View.VISIBLE);
                textViewCampoAuxiliar.setText(settingList.get(3).getStrValor());
            }

        }
    }
}
