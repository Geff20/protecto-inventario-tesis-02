package com.cbx.inventario;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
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
    List<Setting> settingList;

    Spinner spinnerAlmacen;
    MaterialButton btnAgregarNuevoAlmacen, btnCheckProducto, btnCancelarInventario, buttonAgregarInventario, buttonRemplazarInventario;
    TextView textViewCampoAuxiliar, textViewDescripcionProducto, txtTotalGeneralDescripcion;
    EditText editTextUbicacion, editTextCampoAuxiliar, editTextProduct, editTextCantidadProducto;
    CheckBox checkBoxUbic, checkBoxCampoAuxiliar, checkBoxActivoCantidad;
    LinearLayout ly_campoAuxiliarContainer, li_textDescripcion, li_cantidadContainer;
    TextView txtCodProdUltimoRegistro, txtTotalProducto, txtTotalGeneral;
    List<Warehouse> spinnerData;
    SpinAlmacenAdapter mySpinAdapter;

    List<TmInventario> ultimoRegistroData = new ArrayList<>();
    List<TmInventario> registroTotalData = new ArrayList<>();
    List<TmInventario> registroSiExisteData = new ArrayList<>();

    private boolean enableTextDescripcion = false;

    MediaPlayer mp3SoundError, mp3SoundSucces;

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

    private void getListaInventario() {
        TmInventarioDAO db = new TmInventarioDAO(getContext()).openSQLite(false);
        inventarioData = db.getInventarioList();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fragment_inventory, container, false);
        ((DashboardActivity) Objects.requireNonNull(getActivity())).changeFloatinButtom(true);
        mp3SoundSucces = MediaPlayer.create(getContext(), R.raw.msm);
        mp3SoundError = MediaPlayer.create(getContext(), R.raw.error);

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
        checkBoxActivoCantidad = view.findViewById(R.id.checkBoxActivoCantidad);
        editTextCantidadProducto = view.findViewById(R.id.editTextCantidadProducto);
        btnCancelarInventario = view.findViewById(R.id.btnCancelarInventario);
        txtCodProdUltimoRegistro = view.findViewById(R.id.txtCodProdUltimoRegistro);
        txtTotalProducto = view.findViewById(R.id.txtTotalProducto);
        txtTotalGeneral = view.findViewById(R.id.txtTotalGeneral);
        txtTotalGeneralDescripcion = view.findViewById(R.id.txtTotalGeneralDescripcion);
        //julio 14 11 2020
        li_textDescripcion = view.findViewById(R.id.li_textDescripcion);
        li_cantidadContainer = view.findViewById(R.id.li_cantidadContainer);

        if(GlobalEstatic.settingList.get(8).getFlgEstado() == 1){
            li_textDescripcion.setVisibility(View.GONE);
            li_cantidadContainer.setVisibility(View.GONE);
        }else{
            li_textDescripcion.setVisibility(View.VISIBLE);
            li_cantidadContainer.setVisibility(View.VISIBLE);
        }

        txtCodProdUltimoRegistro.setText("");
        txtTotalProducto.setText("");
        txtTotalGeneral.setText("");
        buttonAgregarInventario.setEnabled(false);
        buttonRemplazarInventario.setEnabled(false );
        buttonRemplazarInventario.setStrokeColorResource(R.color.colorSecondary);
        buttonAgregarInventario.setStrokeColorResource(R.color.colorSecondary);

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
                if (checkBoxUbic.isChecked()) {
                    editTextUbicacion.setEnabled(true);
                    editTextUbicacion.requestFocus();
                } else {
                    editTextUbicacion.setEnabled(false);
                    editTextUbicacion.setText("");
                }
            }
        });

        checkBoxCampoAuxiliar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxCampoAuxiliar.isChecked()) {
                    editTextCampoAuxiliar.setEnabled(true);
                    editTextCampoAuxiliar.requestFocus();
                } else {
                    editTextCampoAuxiliar.setEnabled(false);
                    editTextCampoAuxiliar.setText("");
                }
            }
        });

        checkBoxActivoCantidad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxActivoCantidad.isChecked()) {
                    editTextCantidadProducto.setEnabled(true);
                } else {
                    editTextCantidadProducto.setEnabled(false);
                }
            }
        });
        // agregado por leonardo Linea => 187  a 890
        editTextProduct.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {

                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    int positionAlmacen = spinnerAlmacen.getSelectedItemPosition();
                    // validar si un almacen esta selecionado
                    if (positionAlmacen==0){
                        Helpers.ToastErrorIcon(getContext(),"Seleccione un almacén.");
                        editTextProduct.setText("");
                        spinnerAlmacen.requestFocus();
                        spinnerAlmacen.performClick();
                        return false;
                    }

                    // calidar si ingreso un codigo de producto
                    if (editTextProduct.getText().toString().trim().equals("")) {
                        Helpers.ToastWarningIcon(getContext(), "Campo vacío");
                    } else {
                        // validar si la descripcion del producto esta habilitado

                        if (enableTextDescripcion) {
                            TmproduDAO tmproduDAOSerh = new TmproduDAO(getContext()).openSQLite(false);
                            ArrayList<Tmprodu> TmproduSerh = tmproduDAOSerh.getTmproduByCodPro(editTextProduct.getText().toString().trim());

                            // validar si el producto ingresado existe en TMPRODUC.CSV
                            if (TmproduSerh.size() > 0) {
                                textViewDescripcionProducto.setText(TmproduSerh.get(0).getStrDeProdu());
                                if (SettingHelper.getCountSetting()) { // aqui validamos si existen la configuracion general
                                    List<Setting> settingList = GlobalEstatic.settingList;
                                    //validar si el permitir codigos repetido y mantener activo ingreso de cantidad estan activos o checheados
                                    if (settingList.get(1).getFlgEstado()==1 && settingList.get(6).getFlgEstado()==1){
                                        btnCheckProducto.setVisibility(View.GONE);
                                        btnCancelarInventario.setVisibility(View.VISIBLE);
                                        editTextCantidadProducto.setText("");
                                        editTextProduct.setEnabled(false);
                                        buttonAgregarInventario.setEnabled(true);
                                        buttonRemplazarInventario.setEnabled(true);
                                        buttonRemplazarInventario.setStrokeColorResource(R.color.colorPrimary);
                                        buttonAgregarInventario.setStrokeColorResource(R.color.colorPrimary);

                                        String nombreAlmacen = spinnerData.get(positionAlmacen).getNombre();
                                        String ubicacionProducto = editTextUbicacion.getText().toString().trim();
                                        String campoAuxiliar = editTextCampoAuxiliar.getText().toString().trim();
                                        String codigoProducto = editTextProduct.getText().toString().trim();

                                        getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                                        editTextCantidadProducto.requestFocus();
                                        editTextCantidadProducto.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                editTextCantidadProducto.requestFocus();
                                            }
                                        });

                                    }else{
                                        registerInventary(false,false);
                                        editTextProduct.setText("");
                                        editTextProduct.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                editTextProduct.requestFocus();
                                            }
                                        });
                                    }
                                }


                            } else {
                                textViewDescripcionProducto.setText("");
                                editTextProduct.setText("");
                                editTextProduct.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        editTextProduct.requestFocus();
                                    }
                                });
                                Helpers.ToastWarningIcon(getContext(),"Este producto no se encuentra registrado.");
                            }
                        }else{

                            TmproduDAO tmproduDAOSerh = new TmproduDAO(getContext()).openSQLite(false);
                            ArrayList<Tmprodu> TmproduSerh = tmproduDAOSerh.getTmproduByCodPro(editTextProduct.getText().toString().trim());

                            // si existe el producto tmprodu
                            if (TmproduSerh.size() > 0) {

                                if (SettingHelper.getCountSetting()) { // aqui validamos si existen la configuracion general
                                    List<Setting> settingList = GlobalEstatic.settingList;
                                    //validar si el permitir codigos repetido y mantener activo ingreso de cantidad estan activos o checheados
                                    if (settingList.get(1).getFlgEstado()==1 && settingList.get(6).getFlgEstado()==1){
                                        btnCheckProducto.setVisibility(View.GONE);
                                        btnCancelarInventario.setVisibility(View.VISIBLE);
                                        editTextCantidadProducto.setText("");
                                        editTextProduct.setEnabled(false);
                                        buttonAgregarInventario.setEnabled(true);
                                        buttonRemplazarInventario.setEnabled(true);
                                        buttonRemplazarInventario.setStrokeColorResource(R.color.colorPrimary);
                                        buttonAgregarInventario.setStrokeColorResource(R.color.colorPrimary);

                                        String nombreAlmacen = spinnerData.get(positionAlmacen).getNombre();
                                        String ubicacionProducto = editTextUbicacion.getText().toString().trim();
                                        String campoAuxiliar = editTextCampoAuxiliar.getText().toString().trim();
                                        String codigoProducto = editTextProduct.getText().toString().trim();

                                        getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                                        editTextCantidadProducto.requestFocus();
                                        editTextCantidadProducto.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                editTextCantidadProducto.requestFocus();
                                            }
                                        });

                                    }else{
                                        registerInventary(false,false);
                                        editTextProduct.setText("");
                                        editTextProduct.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                editTextProduct.requestFocus();
                                            }
                                        });
                                    }
                                }
                                // =======FIN======= esta parte se mueve en comentario de arriva ==========


                            } else {
                                textViewDescripcionProducto.setText("");
                                editTextProduct.setText("");
                                editTextProduct.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        editTextProduct.requestFocus();
                                    }
                                });
                                Helpers.ToastWarningIcon(getContext(),"Este producto no se encuentra registrado.");
                            }
                        }

                    }

                }
                // para ocultar el reclado
                hideKeyboardFrom(Objects.requireNonNull(getContext()), v);
                return false;
            }
        });

        btnCheckProducto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                int positionAlmacen = spinnerAlmacen.getSelectedItemPosition();

                if (positionAlmacen==0){
                    Helpers.ToastErrorIcon(getContext(),"Seleccione un almacén.");
                    editTextProduct.setText("");
                    spinnerAlmacen.requestFocus();
                    spinnerAlmacen.performClick();
                    return ;
                }

                if(editTextProduct.getText().toString().equals("")){
    Helpers.ToastWarningIcon(getContext(),"Ingrese el código de producto.");
                    editTextProduct.setText("");
                    editTextProduct.requestFocus();
                    return ;
                }

                if (enableTextDescripcion) {
                    TmproduDAO tmproduDAOSerh = new TmproduDAO(getContext()).openSQLite(false);
                    ArrayList<Tmprodu> TmproduSerh = tmproduDAOSerh.getTmproduByCodPro(editTextProduct.getText().toString().trim());
                    if (TmproduSerh.size() > 0) {

                        textViewDescripcionProducto.setText(TmproduSerh.get(0).getStrDeProdu());
                        registerInventary(false,false);
                        editTextProduct.setText("");
                        editTextProduct.post(new Runnable() {
                            @Override
                            public void run() {
                                editTextProduct.requestFocus();
                            }
                        });
                        // si es solo del TMPRODU.csv aqui se hace el proceso del registro y actulizacion del inventario
                    } else {
                        textViewDescripcionProducto.setText("");
                        editTextProduct.setText("");
                        editTextProduct.post(new Runnable() {
                            @Override
                            public void run() {
                                editTextProduct.requestFocus();
                            }
                        });
                        Helpers.ToastWarningIcon(getContext(),"Este producto no se encuentra registrado.");
                    }
                }else{
                    TmproduDAO tmproduDAOSerh = new TmproduDAO(getContext()).openSQLite(false);
                    ArrayList<Tmprodu> TmproduSerh = tmproduDAOSerh.getTmproduByCodPro(editTextProduct.getText().toString().trim());
                    if (TmproduSerh.size() > 0) {
                        registerInventary(false,false);
                        editTextProduct.setText("");
                        editTextProduct.post(new Runnable() {
                            @Override
                            public void run() {
                                editTextProduct.requestFocus();
                            }
                        });
                        // si es solo del TMPRODU.csv aqui se hace el proceso del registro y actulizacion del inventario
                    } else {
                        textViewDescripcionProducto.setText("");
                        editTextProduct.setText("");
                        editTextProduct.post(new Runnable() {
                            @Override
                            public void run() {
                                editTextProduct.requestFocus();
                            }
                        });
                        Helpers.ToastWarningIcon(getContext(),"Este producto no se encuentra registrado.");
                    }
                }


            }
        });

        btnCancelarInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelarInventarioReset();
            }
        });

        buttonAgregarInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerInventary(true,true);
            }
        });

        buttonRemplazarInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerInventary(true,false);
            }
        });

        return view;
    }


    public void onButtonPressed(Uri uri) {
        if (mListener != null) {
            mListener.onFragmentInteraction(uri);
        }
    }


    public interface OnFragmentInteractionListener {
        void onFragmentInteraction(Uri uri);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    private void cancelarInventarioReset(){
        btnCancelarInventario.setVisibility(View.GONE);
        btnCheckProducto.setVisibility(View.VISIBLE);
        checkBoxUbic.setChecked(false);
        checkBoxCampoAuxiliar.setChecked(false);
        editTextUbicacion.setText("");
        editTextCampoAuxiliar.setText("");
        editTextProduct.setEnabled(true);
        editTextProduct.setText("");
        textViewDescripcionProducto.setText("");
        editTextCantidadProducto.setText("");
        buttonAgregarInventario.setEnabled(false);
        buttonRemplazarInventario.setEnabled(false);
        buttonRemplazarInventario.setStrokeColorResource(R.color.colorSecondary);
        buttonAgregarInventario.setStrokeColorResource(R.color.colorSecondary);
        editTextProduct.requestFocus();

        editTextUbicacion.setEnabled(false);
        editTextCampoAuxiliar.setEnabled(false);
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

    private void setConfigInventarioControls() {
        List<Setting> settingList;
        if (SettingHelper.getCountSetting()) {

            settingList = GlobalEstatic.settingList;
            if (settingList.get(3).getFlgEstado() == 1) {
                textViewCampoAuxiliar.setVisibility(View.VISIBLE);
                ly_campoAuxiliarContainer.setVisibility(View.VISIBLE);
                textViewCampoAuxiliar.setText(settingList.get(3).getStrValor());
            }

            // Habilitar el campo de mostrar descripcion del producto
            if (settingList.get(4).getFlgEstado() == 1) {
                enableTextDescripcion = true;
                textViewDescripcionProducto.setVisibility(View.VISIBLE);
            }

            // Mostrar checbox si esta activo PERMITIR CODIGO REPETIDO
            if (settingList.get(1).getFlgEstado() == 1) {
                checkBoxActivoCantidad.setChecked(true);
                checkBoxActivoCantidad.setVisibility(View.VISIBLE);
            }

            // chech checbox cuando esta activo el MANTENER ACTIVO INGRESO DE CANTIDAD
            if (settingList.get(6).getFlgEstado() == 1) {
                checkBoxActivoCantidad.setChecked(true);
            }
            if (settingList.get(5).getFlgEstado()==1){
                txtTotalGeneralDescripcion.setVisibility(View.VISIBLE);
                txtTotalGeneral.setVisibility(View.VISIBLE);
            }else {
                txtTotalGeneralDescripcion.setVisibility(View.GONE);
                txtTotalGeneral.setVisibility(View.GONE);
            }

        }

        if (checkBoxUbic.isChecked()) {
            editTextUbicacion.setEnabled(true);
            editTextUbicacion.requestFocus();
        } else {
            editTextUbicacion.setText("");
            editTextUbicacion.setEnabled(false);
        }

        if (checkBoxCampoAuxiliar.isChecked()) {
            editTextCampoAuxiliar.setEnabled(true);
            editTextCampoAuxiliar.requestFocus();
        } else {
            editTextUbicacion.setText("");
            editTextCampoAuxiliar.setEnabled(false);
        }

        if (checkBoxActivoCantidad.isChecked()) {
            editTextCantidadProducto.setEnabled(true);
        } else {
            editTextUbicacion.setText("");
            editTextCantidadProducto.setEnabled(false);
        }
    }

    private void registerInventary(boolean accionButtoms, boolean registrarORemplazar) {

        TmInventarioDAO dbTmInventario = new TmInventarioDAO(getContext()).openSQLite(false);

        int positionAlmacen = spinnerAlmacen.getSelectedItemPosition();
        if (positionAlmacen <= 0) {
            new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                    .setTitle("Inventario")
                    .setMessage("Seleccione un almacén")
                    .setNegativeButton("Ok", null)
                    .setCancelable(false)
                    .show();
        } else if (checkBoxUbic.isChecked() && editTextUbicacion.getText().toString().trim().equals("")) {
            new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                    .setTitle("Inventario")
                    .setMessage("Ingrese una ubicación")
                    .setNegativeButton("Ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            editTextUbicacion.requestFocus();
                        }
                    })
                    .setCancelable(false)
                    .show();
        } else if (checkBoxCampoAuxiliar.isChecked() && editTextCampoAuxiliar.getText().toString().trim().equals("")) {
            String campoAuxiliarDB = "Auxiliar";
            if (SettingHelper.getCountSetting()) {
                List<Setting> settingList = GlobalEstatic.settingList;
                campoAuxiliarDB = settingList.get(3).getStrValor();
            }
            new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                    .setTitle("Inventario")
                    .setMessage("Ingrese una " + campoAuxiliarDB.toLowerCase())
                    .setNegativeButton("Ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            editTextCampoAuxiliar.requestFocus();
                        }
                    })
                    .setCancelable(false)
                    .show();
        } else if (editTextProduct.getText().toString().trim().equals("")) {
            new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                    .setTitle("Inventario")
                    .setMessage("Ingrese un producto")
                    .setNegativeButton("Ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            editTextProduct.requestFocus();
                        }
                    })
                    .setCancelable(false)
                    .show();
        } else {
            // ESCRIBIR LA LOGICA PARA REGISTRAR EL BD
            String numTerminal = "0";
            int codAlmacen = spinnerData.get(positionAlmacen).getId();
            String nombreAlmacen = spinnerData.get(positionAlmacen).getNombre();
            String ubicacionProducto = editTextUbicacion.getText().toString().trim();
            String campoAuxiliar = editTextCampoAuxiliar.getText().toString().trim();
            String codigoProducto = editTextProduct.getText().toString().trim();
            int cantidadProducto = 1;

            List<Setting> settingList;
            if (SettingHelper.getCountSetting()) {
                settingList = GlobalEstatic.settingList;
                numTerminal = settingList.get(0).getStrValor();

                // AQUI VA TODO EL PROCESO DE LA VALIDACION


                if (settingList.get(1).getFlgEstado()==1 && settingList.get(6).getFlgEstado()==1){
                    if (!editTextCantidadProducto.getText().toString().trim().equals("")) {
                        int editCantidadProducto = Integer.parseInt(editTextCantidadProducto.getText().toString().trim());
                        if (accionButtoms) {
                            registroSiExisteData.clear();
                            registroSiExisteData = dbTmInventario.getSiExisteUnRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                            if (editCantidadProducto <= 0) {
                                Helpers.ToastErrorIcon(getContext(), "Ingrese una cantidad valida.");
                            } else {

                                if (registrarORemplazar) {
                                    // aqui para crear o actualizar la cantidad con incrementacion
                                    if (registroSiExisteData.size()>0){
                                        if (registroSiExisteData.get(0).getNvcCoProdu().equals(codigoProducto)) {
                                            TmInventarioDAO dbTmInventarioUpdate = new TmInventarioDAO(getContext()).openSQLite(true);
                                            dbTmInventarioUpdate.updateCantidadPorCodigoProducto(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, editCantidadProducto);
                                            dbTmInventarioUpdate.closeSQLite();
                                            // SE ACTUALIZA CUANDO YA EXISTE EN BD
                                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                                        }
                                    }else {
                                        boolean registerResponse = createInventario(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, editCantidadProducto, numTerminal);
                                        if (registerResponse) {
                                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                                        } else {
                                            Helpers.ToastErrorIcon(getContext(), "No se pudo registrar");
                                            mp3SoundError.start();
                                        }
                                    }

                                   // Helpers.ToastWarningIcon(getContext(), "Registrar o agregar");
                                } else {
                                    if (registroSiExisteData.size()>0){
                                        if (registroSiExisteData.get(0).getNvcCoProdu().equals(codigoProducto)) {
                                            TmInventarioDAO dbTmInventarioUpdate = new TmInventarioDAO(getContext()).openSQLite(true);
                                            dbTmInventarioUpdate.remplazarCantidadPorCodigoProducto(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, editCantidadProducto);
                                            dbTmInventarioUpdate.closeSQLite();
                                            // SE ACTUALIZA CUANDO YA EXISTE EN BD
                                            Helpers.ToastSuccessIcon(getContext(), "Remplazado");
                                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                                        }
                                    }else {
                                        boolean registerResponse = createInventario(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, editCantidadProducto, numTerminal);
                                        if (registerResponse) {
                                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                                        } else {
                                            Helpers.ToastErrorIcon(getContext(), "No se pudo registrar");
                                            mp3SoundError.start();
                                        }
                                    }
                                   // Helpers.Toast(getContext(), "Remplazar");
                                }
                            }
                            cancelarInventarioReset();
                        }
                    }else{
                        Helpers.ToastErrorIcon(getContext(), "Ingrese una cantidad valida.");
                    }

                }else if (settingList.get(1).getFlgEstado() == 1) { //cuando esta activado el "permitir codigos repetidos"

                    registroSiExisteData.clear();
                    registroSiExisteData = dbTmInventario.getSiExisteUnRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);

                    if (registroSiExisteData.size() > 0) {
                        if (registroSiExisteData.get(0).getNvcCoProdu().equals(codigoProducto)) {
                            TmInventarioDAO dbTmInventarioUpdate = new TmInventarioDAO(getContext()).openSQLite(true);
                            dbTmInventarioUpdate.updateCantidadPorCodigoProducto(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, cantidadProducto);
                            dbTmInventarioUpdate.closeSQLite();
                            // SE ACTUALIZA CUANDO YA EXISTE EN BD
                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                        }
                    } else {
                        //CUANDO NO EXISTE EN BD SE REGISTRA
                        boolean registerResponse = createInventario(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, cantidadProducto, numTerminal);
                        if (registerResponse) {
                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                        } else {
                            Helpers.ToastErrorIcon(getContext(), "No se pudo registrar");
                            mp3SoundError.start();
                        }
                    }


                }else if (settingList.get(7).getFlgEstado() == 1) { //cuando esta activado el "permitir codigos repetidos barrido"

                    registroSiExisteData.clear();
                    registroSiExisteData = dbTmInventario.getSiExisteUnRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);

                    boolean registerResponse = createInventario(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, 1, numTerminal);
                    if (registerResponse) {
                        getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                    } else {
                        Helpers.ToastErrorIcon(getContext(), "No se pudo registrar");
                        mp3SoundError.start();
                    }
                    /*if (registroSiExisteData.size() > 0) {
                        if (registroSiExisteData.get(0).getNvcCoProdu().equals(codigoProducto)) {
                            TmInventarioDAO dbTmInventarioUpdate = new TmInventarioDAO(getContext()).openSQLite(true);
                            dbTmInventarioUpdate.updateCantidadPorCodigoProducto(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, cantidadProducto);
                            dbTmInventarioUpdate.closeSQLite();
                            // SE ACTUALIZA CUANDO YA EXISTE EN BD
                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                        }
                    } else {
                        //CUANDO NO EXISTE EN BD SE REGISTRA
                        boolean registerResponse = createInventario(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, cantidadProducto, numTerminal);
                        if (registerResponse) {
                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                        } else {
                            Helpers.ToastErrorIcon(getContext(), "No se pudo registrar");
                            mp3SoundError.start();
                        }
                    }*/


                } else if (settingList.get(1).getFlgEstado() == 0) {

                    registroSiExisteData.clear();
                    registroSiExisteData = dbTmInventario.getSiExisteUnRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);

                    if (registroSiExisteData.size() > 0) {
                        getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                        Helpers.ToastErrorIcon(getContext(), "El código ingresado ya existe.");
                    } else {
                        boolean registerResponse = createInventario(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto, cantidadProducto, numTerminal);
                        if (registerResponse) {
                            getUltimoRegistro(nombreAlmacen, ubicacionProducto, campoAuxiliar, codigoProducto);
                        } else {
                            Helpers.ToastErrorIcon(getContext(), "No se pudo registrar");
                            mp3SoundError.start();
                        }
                    }

                }

            }
        }
    }

    private boolean createInventario(String almacen, String ubicacionProducto,
                                     String campoAuxiliar, String codigoProducto, int cantidadProducto, String numeroTerminal) {
        TmInventarioDAO dataDAO = new TmInventarioDAO(getContext()).openSQLite(true);

        int estadoBarrido = 0;
        if(GlobalEstatic.settingList.get(7).getFlgEstado() == 1){
            estadoBarrido = 1;
        }
        int resultCode = (int) dataDAO.createInventario(new TmInventario(
                almacen.trim(),
                ubicacionProducto.trim(),
                campoAuxiliar.trim(),
                codigoProducto.trim(),
                cantidadProducto,
                numeroTerminal.trim(),
                0,
                estadoBarrido
        ));
        dataDAO.closeSQLite();
        return resultCode >= 1;
    }


    @SuppressLint("SetTextI18n")
    private void getUltimoRegistro(String almacen, String ubicacion, String campoAuxiliar, String codigoProducto) {
        ultimoRegistroData.clear();
        registroTotalData.clear();
        TmInventarioDAO dbUltimo = new TmInventarioDAO(getContext()).openSQLite(false);
        ultimoRegistroData = dbUltimo.getUltimoRegistro(almacen, ubicacion, campoAuxiliar, codigoProducto);
        registroTotalData = dbUltimo.getTotalRegistro(almacen, ubicacion, campoAuxiliar);
        if (ultimoRegistroData.size() > 0) {
            txtCodProdUltimoRegistro.setText("" + ultimoRegistroData.get(0).getNvcCoProdu());
            txtTotalProducto.setText("" + ultimoRegistroData.get(0).getIntNuRegis());
        }
        if (registroTotalData.size() > 0) {
            txtTotalGeneral.setText("" + registroTotalData.get(0).getIntNuRegis());
        }

    }

    private static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        assert imm != null;
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
