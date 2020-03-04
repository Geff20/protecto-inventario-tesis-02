package com.cbx.inventario;

import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.TmproduDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.cbx.inventario.Models.Setting;
import com.cbx.inventario.Models.TmInventario;
import com.cbx.inventario.Models.Tmprodu;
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
    MaterialButton btnAgregarNuevoAlmacen, btnCheckProducto, buttonAgregarInventario, buttonRemplazarInventario;
    TextView textViewCampoAuxiliar, textViewDescripcionProducto ;
    EditText editTextUbicacion,editTextCampoAuxiliar, editTextProduct;
    CheckBox checkBoxUbic, checkBoxCampoAuxiliar;
    LinearLayout ly_campoAuxiliarContainer;

    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;

    private boolean enableTextDescripcion=false;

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
        //Helpers.Toast(getContext(),"Cantidad "+inventarioData.size());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fragment_inventory, container, false);
        ((DashboardActivity) Objects.requireNonNull(getActivity())).changeFloatinButtom(true);

        textViewCampoAuxiliar = view.findViewById(R.id.textViewCampoAuxiliar);
        textViewDescripcionProducto = view.findViewById(R.id.textViewDescripcionProducto);
        ly_campoAuxiliarContainer = view.findViewById(R.id.ly_estadoContainer);
        btnAgregarNuevoAlmacen = view.findViewById(R.id.btnAgregarNuevoAlmacen);
        spinnerAlmacen = view.findViewById(R.id.almacenSpinner);
        editTextUbicacion = view.findViewById(R.id.editTextUbicacion);
        editTextCampoAuxiliar = view.findViewById(R.id.editTextCampoAuxiliar);
        checkBoxUbic = view.findViewById(R.id.checkBoxUbic);
        checkBoxCampoAuxiliar = view.findViewById(R.id.checkBoxCampoAuxiliar);
        editTextProduct = view.findViewById(R.id.editTextProduct);
        btnCheckProducto = view.findViewById(R.id.btnCheckProducto);
        buttonAgregarInventario = view.findViewById(R.id.buttonAgregarInventario);
        buttonRemplazarInventario = view.findViewById(R.id.buttonRemplazarInventario);

        setDataSpinnerAlm();
        getListaInventario();
        setConfigInventarioControls();


        btnAgregarNuevoAlmacen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((DashboardActivity) Objects.requireNonNull(getActivity())).changeFragmentAlmacen();
            }
        });

        checkBoxUbic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxUbic.isChecked()){
                    editTextUbicacion.setEnabled(true);
                    editTextUbicacion.requestFocus();
                }else {
                    editTextUbicacion.setEnabled(false);
                }
            }
        });

        checkBoxCampoAuxiliar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxCampoAuxiliar.isChecked()){
                    editTextCampoAuxiliar.setEnabled(true);
                    editTextCampoAuxiliar.requestFocus();
                }else {
                    editTextCampoAuxiliar.setEnabled(false);
                }
            }
        });

        btnCheckProducto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                int positionAlmacen = spinnerAlmacen.getSelectedItemPosition();

                if (positionAlmacen<=0){
                    new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                            .setTitle("Inventario")
                            .setMessage("Seleccione un almacén")
                            .setNegativeButton("Ok", null)
                            .setCancelable(false)
                            .show();
                }else {

                    int codAlmacen = spinnerData.get(positionAlmacen).getId();
                    String nombreAlmacen = spinnerData.get(positionAlmacen).getNombre();
                    String codProducto = editTextProduct.getText().toString().trim();

                    if (enableTextDescripcion){
                        TmproduDAO tmproduDAOSerh = new TmproduDAO(getContext()).openSQLite(false);
                        ArrayList<Tmprodu> TmproduSerh = tmproduDAOSerh.getTmproduByCodPro(codProducto);
                        if (TmproduSerh.size()>0){
                            textViewDescripcionProducto.setText(TmproduSerh.get(0).getStrDeProdu());
                        }
                    }

                    Helpers.ToastSuccessIcon(getContext(),"Almacén "+nombreAlmacen);
                }
            }
        });

        buttonAgregarInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String numTerminal = "0";
                if (SettingHelper.getCountSetting()){
                    List<Setting> settingList = GlobalEstatic.settingList;
                    numTerminal = settingList.get(0).getStrValor();
                }
                int positionAlmacen = spinnerAlmacen.getSelectedItemPosition();
                int codAlmacen = spinnerData.get(positionAlmacen).getId();
                String nombreAlmacen = spinnerData.get(positionAlmacen).getNombre();
                String codProducto = editTextProduct.getText().toString().trim();
                String ubiProducto = editTextUbicacion.getText().toString().trim();
                String camAuxiProducto = editTextCampoAuxiliar.getText().toString().trim();

                TmInventarioDAO dataDAO = new TmInventarioDAO(getContext()).openSQLite(true);
                dataDAO.createInventario(new TmInventario(
                        nombreAlmacen,
                        ubiProducto,
                        camAuxiProducto,
                        codProducto,
                        "1",
                        numTerminal,
                        4
                ));
                dataDAO.closeSQLite();
                Helpers.ToastSuccessIcon(getContext(),"Registrado con éxito.");
            }
        });

        buttonRemplazarInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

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

    private void setConfigInventarioControls(){
        List<Setting> settingList;
        if (SettingHelper.getCountSetting()){

            settingList = GlobalEstatic.settingList;
            if (settingList.get(3).getFlgEstado()==1){
                textViewCampoAuxiliar.setVisibility(View.VISIBLE);
                ly_campoAuxiliarContainer.setVisibility(View.VISIBLE);
                textViewCampoAuxiliar.setText(settingList.get(3).getStrValor());
            }

            if (settingList.get(4).getFlgEstado()==1){
                enableTextDescripcion = true;
                textViewDescripcionProducto.setVisibility(View.VISIBLE);
            }


        }

        if (checkBoxUbic.isChecked()){
            editTextUbicacion.setEnabled(true);
            editTextUbicacion.requestFocus();
        }else {
            editTextUbicacion.setEnabled(false);
        }

        if (checkBoxCampoAuxiliar.isChecked()){
            editTextCampoAuxiliar.setEnabled(true);
            editTextCampoAuxiliar.requestFocus();
        }else {
            editTextCampoAuxiliar.setEnabled(false);
        }
    }
}
