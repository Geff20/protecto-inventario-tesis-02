package com.cbx.inventario.ui;


import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Adapters.ScanDemoAdapter;
import com.cbx.inventario.Models.ScanDemo;
import com.cbx.inventario.R;

import java.util.ArrayList;

public class FragmentScanDemo extends Fragment {

    EditText edittext;
    ListView listviewScanDemo;

    ScanDemoAdapter myListAdapter;
    private ArrayList<ScanDemo> codigos = new ArrayList<>();

    ScanDemo scanDemo;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private OnFragmentInteractionListener mListener;

    public FragmentScanDemo() {
        // Required empty public constructor
    }

    public static FragmentScanDemo newInstance(String param1, String param2) {
        FragmentScanDemo fragment = new FragmentScanDemo();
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
        View view = inflater.inflate(R.layout.fragment_scan_demo, container, false);

        listviewScanDemo = view.findViewById(R.id.lisviewScanDemo);

        myListAdapter = new ScanDemoAdapter(getContext(), codigos);

        listviewScanDemo.setAdapter(myListAdapter);
        edittext = view.findViewById(R.id.editTextScanDemo);
        edittext.requestFocus();


        listviewScanDemo.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Toast.makeText(getContext(), "Código " + codigos.get(position).getCodigo(), Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);

        edittext.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {

                    if (edittext.getText().toString().equals("")) {
                        Toast.makeText(getContext(), "Campo vacío", Toast.LENGTH_SHORT).show();
                    } else {
                        scanDemo = new ScanDemo();
                        scanDemo.setCodigo(edittext.getText().toString());
                        scanDemo.setLongitud("Longitud " + edittext.getText().toString().length());
                        codigos.add(0, scanDemo);
                        myListAdapter.notifyDataSetChanged();
                    }

                    edittext.setText("");
                    edittext.post(new Runnable() {
                        @Override
                        public void run() {
                            edittext.requestFocus();
                        }
                    });
                    return true;
                }
                return false;
            }
        });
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
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (data != null) {
            Toast.makeText(getContext(),"Hola",Toast.LENGTH_SHORT).show();
        }
    }

}
