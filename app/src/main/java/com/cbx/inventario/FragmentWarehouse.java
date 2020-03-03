package com.cbx.inventario;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.baoyz.swipemenulistview.SwipeMenu;
import com.baoyz.swipemenulistview.SwipeMenuCreator;
import com.baoyz.swipemenulistview.SwipeMenuItem;
import com.baoyz.swipemenulistview.SwipeMenuListView;
import com.cbx.inventario.Adapters.WarehouseAdapter;
import com.cbx.inventario.DAO.TmInventarioDAO;
import com.cbx.inventario.DAO.WarehouseDAO;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.Warehouse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Objects;


public class FragmentWarehouse extends Fragment {
private TextView  textViewCantidadResultado;
    private EditText editTextNombreAlmacen;
    private MaterialButton btnGuadarAlmacen;
    private SwipeMenuListView listviewAlmacenSwipeMenu;
    private CheckBox checkBoxEliminarDataTmProduc;

    WarehouseAdapter myListAdapter;
    ArrayList<Warehouse> almacen = new ArrayList<>();
    Warehouse Warehouse;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentWarehouse() {

    }

    public static FragmentWarehouse newInstance(String param1, String param2) {
        FragmentWarehouse fragment = new FragmentWarehouse();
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

    @SuppressLint("SetTextI18n")
    public void listaAlmacen(){
        WarehouseDAO db = new  WarehouseDAO(getContext()).openSQLite(false);
        almacen = db.getWarehouseList();
        myListAdapter = new WarehouseAdapter(Objects.requireNonNull(getContext()), almacen);
        listviewAlmacenSwipeMenu.setAdapter(myListAdapter);
        textViewCantidadResultado.setText("Se encontraron " + (almacen.size()) + " registros");
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fragment_warehouse, container, false);

        btnGuadarAlmacen = view.findViewById(R.id.btnGuadarAlmacen);
        editTextNombreAlmacen = view.findViewById(R.id.editTextNombreAlmacen);
        textViewCantidadResultado = view.findViewById(R.id.textCantidadResultado);
        listviewAlmacenSwipeMenu = view.findViewById(R.id.listViewSwipAlmacen);
        checkBoxEliminarDataTmProduc = view.findViewById(R.id.checkBoxEliminarDataTmProduc);
        listaAlmacen();

        SwipeMenuCreator creator = menu -> {

            SwipeMenuItem editItem = new SwipeMenuItem(getContext());
            editItem.setBackground(R.color.colorWhite);
            editItem.setTitle("Editar");
            editItem.setWidth(180);
            editItem.setIcon(R.drawable.ic_edit_24px);
            menu.addMenuItem(editItem);

            SwipeMenuItem deleteItem = new SwipeMenuItem(getContext());
            deleteItem.setBackground(R.color.colorWhite);
            deleteItem.setWidth(180);
            editItem.setTitle("Eliminar");
            deleteItem.setIcon(R.drawable.ic_delete_24px);
            menu.addMenuItem(deleteItem);

        };

        listviewAlmacenSwipeMenu.setMenuCreator(creator);

        listviewAlmacenSwipeMenu.setOnMenuItemClickListener(new SwipeMenuListView.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(int position, SwipeMenu menu, int index) {
                switch (index) {
                    case 0:

                        final View customLayout = getLayoutInflater().inflate(R.layout.component_edit_text_editar, null);
                        EditText editText = customLayout.findViewById(R.id.editTextEditarAlmacen);
                        editText.setText(almacen.get(position).getNombre());

                        new MaterialAlertDialogBuilder(getContext())
                                .setTitle("Editar almacén")
                                .setView(customLayout)
                                .setNegativeButton("Cancelar", null)
                                .setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        try{
                                            WarehouseDAO dbDelete = new  WarehouseDAO(getContext()).openSQLite(true);
                                            dbDelete.updatedetails(new Warehouse(almacen.get(position).getId(),editText.getText().toString(),null));
                                            dbDelete.closeSQLite();
                                            Helpers.Toast(getContext(),"Almacén editado");
                                            listaAlmacen();
                                        }catch (Exception e) {
                                            Helpers.ToastWarningIcon(getContext(),"El registro ya existe.");
                                            e.printStackTrace();
                                        }
                                    }
                                })
                                .setCancelable(false)
                                .show();
                        break;
                    case 1:
                        new MaterialAlertDialogBuilder(getContext())
                                .setTitle("Almacén")
                                .setMessage("¿Seguro que desea eliminar el registro?")
                                .setNegativeButton("Cancelar", null)
                                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        String nombreAlmacen = almacen.get(position).getNombre();
                                        try{
                                            boolean checkDelete = checkBoxEliminarDataTmProduc.isChecked();
                                            if(checkDelete){
                                                WarehouseDAO dbDelete = new  WarehouseDAO(getContext()).openSQLite(true);
                                                dbDelete.deleteWarehouse(new Warehouse(almacen.get(position).getId()));
                                                dbDelete.closeSQLite();

                                                TmInventarioDAO dbDeleteInventario = new TmInventarioDAO(getContext()).openSQLite(true);
                                                dbDeleteInventario.deleteInventarioRelacion(nombreAlmacen);
                                                dbDeleteInventario.closeSQLite();
                                                Helpers.Toast(getContext(),"Se eliminó correctamente el almacén.");
                                            }else{
                                                WarehouseDAO dbDelete = new  WarehouseDAO(getContext()).openSQLite(true);
                                                dbDelete.deleteWarehouse(new Warehouse(almacen.get(position).getId()));
                                                dbDelete.closeSQLite();
                                                Helpers.Toast(getContext(),"Almacén eliminado");
                                            }
                                            listaAlmacen();
                                        }catch (Exception e) {
                                            Helpers.ToastErrorIcon(getContext(),"No se pudo eliminar.");
                                            e.printStackTrace();
                                        }
                                    }
                                }).show();
                        break;
                }
                return false;
            }
        });

        listviewAlmacenSwipeMenu.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Helpers.Toast(getContext(),"Almacén "+ almacen.get(position).getNombre());
            }
        });

        listviewAlmacenSwipeMenu.setSwipeDirection(SwipeMenuListView.DIRECTION_LEFT);


        btnGuadarAlmacen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboardFrom(Objects.requireNonNull(getContext()),v);
                if (editTextNombreAlmacen.getText().toString().equals("") ) {
                    Helpers.ToastErrorIcon(getContext(),"Ingrese un nombre valido.");
                } else {
                    new MaterialAlertDialogBuilder(getContext(), R.style.materialAlertCustom)
                            .setTitle("Registro almacén")
                            .setMessage("¿Desea agregar este almacén?")
                            .setNegativeButton("Cancelar", null)
                            .setPositiveButton("Registrar", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {

                                    String nombreAlmacen = editTextNombreAlmacen.getText().toString().trim();
                                    WarehouseDAO objData = new WarehouseDAO(getContext());
                                    objData.openSQLite(true);
                                    int resultCode = (int) objData.createWarehouse(new Warehouse(0, nombreAlmacen, ""));
                                    objData.closeSQLite();
                                    if (resultCode >= 1) {
                                        listaAlmacen();
                                        Helpers.Toast(getContext(),"Se agregó correctamente el almacén.");
                                        editTextNombreAlmacen.setText("");

                                    } else {
                                        Helpers.ToastWarningIcon(getContext(),"El registro ya existe.");
                                    }
                                }
                            }).show();
                }
            }
        });



        return view;
    }

    @Override
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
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


    public void openSnackbarShortError(String mensaje) {
        Snackbar snackBar = Snackbar.make(Objects.requireNonNull(getActivity()).findViewById(android.R.id.content), mensaje, Snackbar.LENGTH_SHORT);
        snackBar.show();
    }

    public static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        assert imm != null;
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }
}
