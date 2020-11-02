package com.cbx.inventario;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Adapters.SpinAlmacenAdapter;
import com.cbx.inventario.Adapters.TmInventarioAdapter;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.TmInventario;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class FragmentConsultDetailed extends Fragment {

    MaterialButton btnBuscarInventario;
    Spinner spinnerAlmacen;
    TextView textViewCantidadRegistro;
    EditText editTextUbicacion, editTextProducto;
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
        editTextUbicacion = view.findViewById(R.id.editTextUbicacion);
        editTextProducto = view.findViewById(R.id.editTextProducto);
        btnBuscarInventario = view.findViewById(R.id.btnBuscarInventario);
        textViewCantidadRegistro = view.findViewById(R.id.textViewCantidadRegistro);

        setDataSpinnerAlm();
        setDataListView();

        editTextProducto.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    if (editTextProducto.getText().toString().trim().equals("")) {
                        Helpers.ToastWarningIcon(getContext(), "Campo vacío");
                    } else {
                        hideKeyboardFrom(Objects.requireNonNull(getContext()), v);
                        getDataInventario();
                    }
                }
                editTextProducto.setText("");
                editTextProducto.post(new Runnable() {
                    @Override
                    public void run() {
                        editTextProducto.requestFocus();
                    }
                });
                return false;
            }
        });

        btnBuscarInventario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboardFrom(Objects.requireNonNull(getContext()), v);
                getDataInventario();
            }
        });

        //Julio Cambio el setOnItemLongClickListener por
        listviewProductos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                TextView textView = view.findViewById(R.id.tv_codigo);
                ClipboardManager cm = (ClipboardManager) Objects.requireNonNull(getContext()).getSystemService(Context.CLIPBOARD_SERVICE);
                assert cm != null;
                cm.setText(textView.getText().toString());
                Vibrator v = (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    assert v != null;
                    v.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    assert v != null;
                    v.vibrate(300);
                }
                //Julio inicio
                if(GlobalEstatic.bitDelete==1){
                    new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                            .setTitle("Eliminar Código")
                            .setMessage("¿Seguro que desea eliminar este registro?")
                            .setPositiveButton("Sí", (dialog, which) ->
                                    DeleteRegById(tmInventarioData.get(position).getId()))
                            .setNegativeButton("No",null)
                            .show();
                }
                //Julio fin
            }

            /*@Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                TextView textView = view.findViewById(R.id.tv_codigo);
                ClipboardManager cm = (ClipboardManager) Objects.requireNonNull(getContext()).getSystemService(Context.CLIPBOARD_SERVICE);
                assert cm != null;
                cm.setText(textView.getText().toString());
                Vibrator v = (Vibrator) getContext().getSystemService(Context.VIBRATOR_SERVICE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    assert v != null;
                    v.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    assert v != null;
                    v.vibrate(300);
                }

                //Julio
                new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                        .setTitle("Eliminar Código")
                        .setMessage("¿Seguro que desea eliminar este registro?")
                        .setPositiveButton("Sí", (dialog, which) ->
                                Toast.makeText(getContext(), String.valueOf(tmInventarioData.get(position).getId()), Toast.LENGTH_SHORT).show())
                        .setNegativeButton("No",null)
                        .show();
                //Helpers.Toast(getContext(), "Codigo de producto copiado en portapapeles");
                return false;
            }*/
        });

        return view;
    }
    // Julio
    private void DeleteRegById(int Id){
        TmInventarioDAO dbDeleteInventario = new TmInventarioDAO(getContext()).openSQLite(true);
        dbDeleteInventario.deleteTmInventarioRegister(Id);
        dbDeleteInventario.closeSQLite();
        Helpers.Toast(getContext(),"EL registro se eliminó correctamente.");
        //Actualiza la lista de registro
        btnBuscarInventario.callOnClick();
    }

    @Override
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
    }

    ;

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

    private void setDataListView() {
        textViewCantidadRegistro.setText("");
    }

    @SuppressLint("SetTextI18n")
    private void getDataInventario() {

        tmInventarioData.clear();
        textViewCantidadRegistro.setText("");

        int position = spinnerAlmacen.getSelectedItemPosition();
        String almacen = spinnerData.get(position).getNombre();

        if (position == 0) {
            spinnerAlmacen.requestFocus();
            spinnerAlmacen.performClick();
            Helpers.ToastErrorIcon(getContext(), "Seleccione un almacén.");
        } else {
            tmInventarioData.clear();
            TmInventarioDAO dbInventario = new TmInventarioDAO(getContext()).openSQLite(false);

            boolean ubicacionEnable = false;
            boolean productoEnable = false;

            if (!editTextUbicacion.getText().toString().trim().equals("")) {
                ubicacionEnable = true;
            }
            if (!editTextProducto.getText().toString().trim().equals("")) {
                productoEnable = true;
            }

            if (ubicacionEnable && productoEnable) {
                tmInventarioData = dbInventario.getInventarioPorAlmacenYUbicacionYProducto(almacen.trim(), editTextUbicacion.getText().toString().trim(), editTextProducto.getText().toString().trim());
            } else if (ubicacionEnable) {
                tmInventarioData = dbInventario.getInventarioPorAlmacenYUbicacion(almacen.trim(), editTextUbicacion.getText().toString().trim());
            } else if (productoEnable) {
                tmInventarioData = dbInventario.getInventarioPorAlmacenYProducto(almacen.trim(), editTextProducto.getText().toString().trim());
            } else {
                tmInventarioData = dbInventario.getInventarioPorAlmacen(almacen.trim());
            }

            myListAdapter = new TmInventarioAdapter(Objects.requireNonNull(getContext()), tmInventarioData);
            listviewProductos.setAdapter(myListAdapter);

//            Predicate<TmInventario> codigoProducto = TmInventario -> TmInventario.getNvcCoProdu().equals("000496");
//            Collection groupCodigo = tmInventarioData.stream().filter(codigoProducto).collect(Collectors.toList());
//            System.out.println(groupCodigo.size());

            textViewCantidadRegistro.setText("Se encontraron " + tmInventarioData.size() + " registros");
        }
    }

    private static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        assert imm != null;
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
