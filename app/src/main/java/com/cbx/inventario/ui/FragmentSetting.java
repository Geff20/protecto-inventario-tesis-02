package com.cbx.inventario.ui;

import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.cbx.inventario.DAO.SettingDAO;
import com.cbx.inventario.DAO.TmproduDAO;
import com.cbx.inventario.DashboardActivity;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.cbx.inventario.Models.Setting;
import com.cbx.inventario.Estatic.global;
import com.cbx.inventario.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Objects;


public class FragmentSetting extends Fragment {

    MaterialButton btnGuadarNumeroTerminal, btnGuardarConfiguracion;
    CheckBox checkBoxCodRepetido,
            checkBoxEliminarCodigo, checkBoxHabilitarCampo,
            checkBoxDescripcionProducto, checkBoxMostrarTotalProductos,
            checkBoxMantenerActivoIngresoCantidad,checkBoxPermitirCodigoBarrido, checkBoxOcultarCampoCantidad;
    EditText editTextNumeroDeTerminal, editTextCampoNuevo;

    List<Setting> settingList;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentSetting() {
        // Required empty public constructor
    }


    public static FragmentSetting newInstance(String param1, String param2) {
        FragmentSetting fragment = new FragmentSetting();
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
        View view = inflater.inflate(R.layout.fragment_utilitie_setting, container, false);
        btnGuadarNumeroTerminal = view.findViewById(R.id.btnGrabarNumeroTerminal);
        btnGuardarConfiguracion = view.findViewById(R.id.btnGuardarConfiguracion);
        editTextNumeroDeTerminal = view.findViewById(R.id.editTextNumeroDeTerminal);
        editTextCampoNuevo = view.findViewById(R.id.editTextCampoNuevo);
        checkBoxCodRepetido = view.findViewById(R.id.checkBoxPermitirCodigoRepetidos);
        checkBoxEliminarCodigo = view.findViewById(R.id.checkBoxPermitirEliminarCodigos);
        checkBoxHabilitarCampo = view.findViewById(R.id.checkBoxHabilitarCampo);
        checkBoxDescripcionProducto = view.findViewById(R.id.checkBoxDescripcionProductos);
        checkBoxMostrarTotalProductos = view.findViewById(R.id.checkBoxMostrarTotalRegistros);
        checkBoxMantenerActivoIngresoCantidad = view.findViewById(R.id.checkBoxMantenerActivoCantidad);
        //Julio 11 12 2020
        checkBoxPermitirCodigoBarrido = view.findViewById(R.id.checkBoxPermitirCodigoBarrido);
        //Julio 14 12 2020
        checkBoxOcultarCampoCantidad = view.findViewById(R.id.checkBoxOcultarCampoCantidad);

        SettingDAO dbTwo = new SettingDAO(getContext()).openSQLite(false);
        settingList = dbTwo.getSettingList();
        int cant = settingList.size();
        if (settingList.size() != 7) {//antes 7 cambiado por julio 11 12 2020
            GlobalEstatic.settingList = dbTwo.getSettingList();
            setCheckBox();
        }
        setCheckBox();

        btnGuardarConfiguracion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateCheckBoxSettings();
                SettingDAO dbTwo = new SettingDAO(getContext()).openSQLite(false);
                settingList = dbTwo.getSettingList();
                GlobalEstatic.settingList = dbTwo.getSettingList();
                ((DashboardActivity) Objects.requireNonNull(getActivity())).setNumTerminalDashboard();
            }
        });

        checkBoxHabilitarCampo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxHabilitarCampo.isChecked()) {
                    editTextCampoNuevo.setVisibility(View.VISIBLE);
                } else {
                    editTextCampoNuevo.setVisibility(View.GONE);
                }
            }
        });

        checkBoxDescripcionProducto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxDescripcionProducto.isChecked() && getCountTmProduct()<=0){
                    Helpers.ToastWarningIcon(getContext(),"No se encontraron productos cargados.");
                    checkBoxDescripcionProducto.setChecked(false);
                }
            }
        });

        checkBoxMantenerActivoIngresoCantidad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (checkBoxMantenerActivoIngresoCantidad.isChecked()){
                    if (!checkBoxCodRepetido.isChecked()){
                        Helpers.ToastErrorIcon(getContext(),"Seleccionar opción permitir códigos repetido.");
                        checkBoxMantenerActivoIngresoCantidad.setChecked(false);
                    }
                }
            }
        });

        //Julio 11 12 2020
        checkBoxPermitirCodigoBarrido.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkBoxPermitirCodigoBarrido.isChecked()){
                    if(checkBoxCodRepetido.isChecked()){
                        Helpers.ToastErrorIcon(getContext(),"Deseleccionar Permitir códigos repetidos");
                        checkBoxPermitirCodigoBarrido.setChecked(false);
                    }
                }
            }
        });

        //Julio 11 12 2020
        checkBoxCodRepetido.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(checkBoxCodRepetido.isChecked()){
                    if(checkBoxPermitirCodigoBarrido.isChecked()){
                        Helpers.ToastErrorIcon(getContext(),"Deseleccionar Permitir códigos repetidos en Barrido");
                        checkBoxCodRepetido.setChecked(false);
                    }
                }
            }
        });


        return view;
    }

    private void setCheckBox() {
        if (settingList.size() == 9) {//antes 7, se cambio por julio el dia 11 12 2020
            GlobalEstatic.settingList = settingList;
            editTextNumeroDeTerminal.setText(settingList.get(0).getStrValor());
            checkBoxCodRepetido.setChecked((settingList.get(1).getFlgEstado() == 1));
            checkBoxEliminarCodigo.setChecked((settingList.get(2).getFlgEstado() == 1));
            checkBoxHabilitarCampo.setChecked((settingList.get(3).getFlgEstado() == 1));
            checkBoxDescripcionProducto.setChecked((settingList.get(4).getFlgEstado() == 1));
            checkBoxMostrarTotalProductos.setChecked((settingList.get(5).getFlgEstado() == 1));
            checkBoxMantenerActivoIngresoCantidad.setChecked((settingList.get(6).getFlgEstado() == 1));
            //julio 11 12 2020
            checkBoxPermitirCodigoBarrido.setChecked((settingList.get(7).getFlgEstado() == 1));
            //julio 14 12 2020
            checkBoxOcultarCampoCantidad.setChecked((settingList.get(8).getFlgEstado() == 1));
            Toast.makeText(getContext(), ""+settingList.get(8).getFlgEstado(), Toast.LENGTH_SHORT).show();
            if (checkBoxHabilitarCampo.isChecked()) {
                editTextCampoNuevo.setVisibility(View.VISIBLE);
                editTextCampoNuevo.setText(settingList.get(3).getStrValor());
            }
        }
    }

    private void updateCheckBoxSettings() {
        if (Integer.parseInt(editTextNumeroDeTerminal.getText().toString()) > 0 && Integer.parseInt(editTextNumeroDeTerminal.getText().toString()) <= 100) {
            String dateTime = Helpers.getCurrentDate();
            String idTerminal = editTextNumeroDeTerminal.getText().toString();


            if (checkBoxHabilitarCampo.isChecked() && editTextCampoNuevo.getText().toString().equals("")) {
                Helpers.ToastErrorIcon(getContext(),"Ingrese un nombre valido al campo.");
                editTextCampoNuevo.requestFocus();
                return;
            }

            if (checkBoxMantenerActivoIngresoCantidad.isChecked() && !checkBoxCodRepetido.isChecked()){
                checkBoxMantenerActivoIngresoCantidad.setChecked(false);
            }

            if (checkBoxDescripcionProducto.isChecked() && getCountTmProduct()<=0){
                Helpers.ToastErrorIcon(getContext(),"No se encontraron productos cargados.");
                checkBoxDescripcionProducto.setChecked(false);
                return;
            }




            int updPerCodRepetidos = (checkBoxCodRepetido.isChecked()) ? 1 : 0;
            int updPerEliminarCodigo = (checkBoxEliminarCodigo.isChecked()) ? 1 : 0;
            int updHabilitarCampo = (checkBoxHabilitarCampo.isChecked()) ? 1 : 0;
            int updDescripcionProducto = (checkBoxDescripcionProducto.isChecked()) ? 1 : 0;
            int updMostrarTotalRegistro = (checkBoxMostrarTotalProductos.isChecked()) ? 1 : 0;
            int updMantenerActivoIngreso = (checkBoxMantenerActivoIngresoCantidad.isChecked()) ? 1 : 0;
            //julio 11 12 2020
            int upCodigoBarrido = (checkBoxPermitirCodigoBarrido.isChecked()) ? 1 : 0;
            //julio 14 12 2020
            int upHabilitarCampoCantidad = (checkBoxOcultarCampoCantidad.isChecked()) ? 1 : 0;

            SettingDAO objData = new SettingDAO(getContext());
            objData.openSQLite(true);
            objData.updateIdTerminal(new Setting(settingList.get(0).getId(), 0, idTerminal, dateTime));
            objData.updateSettingId(new Setting(settingList.get(1).getId(), updPerCodRepetidos, dateTime));
            objData.updateSettingId(new Setting(settingList.get(2).getId(), updPerEliminarCodigo, dateTime));
            objData.updateIdHabilitarCampo(new Setting(settingList.get(3).getId(), updHabilitarCampo, editTextCampoNuevo.getText().toString(), dateTime));
            objData.updateSettingId(new Setting(settingList.get(4).getId(), updDescripcionProducto, dateTime));
            objData.updateSettingId(new Setting(settingList.get(5).getId(), updMostrarTotalRegistro, dateTime));
            objData.updateSettingId(new Setting(settingList.get(6).getId(), updMantenerActivoIngreso, dateTime));
            objData.updateSettingId(new Setting(settingList.get(7).getId(), upCodigoBarrido, dateTime));
            objData.updateSettingId(new Setting(settingList.get(8).getId(), upHabilitarCampoCantidad, dateTime));
            objData.closeSQLite();
            Helpers.Toast(getContext(),"Datos de configuración actualizado.");
        } else {
            Helpers.ToastErrorIcon(getContext(),"El id del terminal es incorrecto.");
        }
        return;

    }



    private int getCountTmProduct(){
        TmproduDAO objData = new TmproduDAO(getContext()).openSQLite(true);
        int tmprodCount = (int) objData.countTmProduct();
        return tmprodCount;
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

    public void openSnackbarLongClose(String mensaje) {
        Snackbar.make(Objects.requireNonNull(getActivity()).findViewById(android.R.id.content), mensaje, Snackbar.LENGTH_LONG)
                .setAction("Cerrar", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                    }
                }).show();
    }

    private void openSnackbarLong(String mensaje) {
        Snackbar snackBar = Snackbar.make(Objects.requireNonNull(getActivity()).findViewById(android.R.id.content), mensaje, Snackbar.LENGTH_LONG);
        snackBar.show();
    }

    public void openSnackbarShort(String mensaje) {
        Snackbar snackBar = Snackbar.make(Objects.requireNonNull(getActivity()).findViewById(android.R.id.content), mensaje, Snackbar.LENGTH_SHORT);
        snackBar.show();
    }

}
