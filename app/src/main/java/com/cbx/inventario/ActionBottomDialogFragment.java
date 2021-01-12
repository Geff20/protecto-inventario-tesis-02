package com.cbx.inventario;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cbx.inventario.DAO.HelperDB;
import com.cbx.inventario.DAO.SettingDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.Setting;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ActionBottomDialogFragment extends BottomSheetDialogFragment implements View.OnClickListener {

    public static final String TAG = "ActionBottomDialog";

    private ItemClickListener mListener;

    private MaterialButton btnGrabar;
    private RadioGroup radioGrupoCabe;
    private RadioGroup radioGrupoSeparador;
    private RadioButton radioConCabecera, radioSinCabecera, radioPorComa, radioPorPuntoYComa, radioPorOtro;
    private EditText editTextSeparador;
    List<Setting> settingList = new ArrayList<>();

    public static ActionBottomDialogFragment newInstance() {
        return new ActionBottomDialogFragment();
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        btnGrabar = view.findViewById(R.id.btnGrabarAvanzado);
        radioGrupoCabe = view.findViewById(R.id.opcionesCabezeraGroup);
        radioGrupoSeparador = view.findViewById(R.id.opcionesSepradorGroup);
        radioConCabecera = view.findViewById(R.id.radioConCabecera);
        radioSinCabecera = view.findViewById(R.id.radioSinCabecera);
        radioPorComa = view.findViewById(R.id.radioPorComa);
        radioPorPuntoYComa = view.findViewById(R.id.radioPorPuntoYComa);
        radioPorOtro = view.findViewById(R.id.radioPorOtro);
        editTextSeparador = view.findViewById(R.id.editTextSeparador);

        updateGlobalSetting();
        setButtomData();
        btnGrabar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SettingDAO settingDAO = new SettingDAO(getContext()).openSQLite(true);
                int cabecera = 0;
                String separator = ",";
                if (radioGrupoCabe.getCheckedRadioButtonId() == R.id.radioConCabecera) {
                    cabecera = 1;
                }
                // tipo de separador
                if (radioGrupoSeparador.getCheckedRadioButtonId() == R.id.radioPorComa){
                    separator = ",";
                }

                if (radioGrupoSeparador.getCheckedRadioButtonId() == R.id.radioPorPuntoYComa){
                    separator = ";";
                }

                if (radioGrupoSeparador.getCheckedRadioButtonId() == R.id.radioPorOtro){
                    String textSeparador = editTextSeparador.getText().toString().trim();
                    if (textSeparador.equals("")){
                        Helpers.ToastWarningIcon(getActivity(), "Ingrese un separador valido.");
                        editTextSeparador.requestFocus();
                        return;
                    }
                    separator = textSeparador;
                }

                settingDAO.updateCabecera(new Setting(1,separator,cabecera));
                settingDAO.closeSQLite();
                updateGlobalSetting();
                Helpers.Toast(getActivity(), "Se actualizó la configuración con éxito.");
                vibratorTime();
            }
        });

        radioPorComa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (radioGrupoSeparador.getCheckedRadioButtonId() == R.id.radioPorComa) {
                    editTextSeparador.setVisibility(View.GONE);
                }
            }
        });

        radioPorPuntoYComa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (radioGrupoSeparador.getCheckedRadioButtonId() == R.id.radioPorPuntoYComa) {
                    editTextSeparador.setVisibility(View.GONE);
                }
            }
        });
        radioPorOtro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (radioGrupoSeparador.getCheckedRadioButtonId() == R.id.radioPorOtro) {
                    editTextSeparador.setVisibility(View.VISIBLE);
                    return;
                }
                editTextSeparador.setVisibility(View.GONE);
            }
        });

    }


    private void updateGlobalSetting(){
        SettingDAO dbTwo = new SettingDAO(getContext()).openSQLite(false);
        settingList = dbTwo.getSettingList();
        if (settingList.size() == 9) {//antes: 7 julio 11 12 2020
            GlobalEstatic.settingList = dbTwo.getSettingList();
        }
    }

    @SuppressLint("SetTextI18n")
    private void setButtomData()
    {
        if (settingList.size() == 9) {//antes: 7 julio 11 12 2020
            if (settingList.get(0).getIntCabecera()==1){
                radioConCabecera.setChecked(true);
                radioSinCabecera.setChecked(false);
            }else {
                radioSinCabecera.setChecked(true);
                radioConCabecera.setChecked(false);
            }
            // separdor
            if (settingList.get(0).getStrSeparador().equals(",")) {
                radioPorComa.setChecked(true);
                editTextSeparador.setVisibility(View.GONE);
            }
            if (settingList.get(0).getStrSeparador().equals(";")) {
                radioPorPuntoYComa.setChecked(true);
                editTextSeparador.setVisibility(View.GONE);
            }

            if (!settingList.get(0).getStrSeparador().equals(",") && !settingList.get(0).getStrSeparador().equals(";")) {
                radioPorOtro.setChecked(true);
                editTextSeparador.setVisibility(View.VISIBLE);
                editTextSeparador.setText(""+settingList.get(0).getStrSeparador());
            }

        }
    }
    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Override
    public void onClick(View view) {
        TextView tvSelected = (TextView) view;
        // mListener.onItemClick(tvSelected.getText().toString());
        dismiss();
    }

    public interface ItemClickListener {
        void onItemClick(String item);
    }


    public void vibratorTime() {
        Vibrator v = (Vibrator) Objects.requireNonNull(getContext()).getSystemService(Context.VIBRATOR_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assert v != null;
            v.vibrate(VibrationEffect.createOneShot(400, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            assert v != null;
            v.vibrate(400);
        }
    }


}
