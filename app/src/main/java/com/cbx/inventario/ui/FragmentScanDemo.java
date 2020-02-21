package com.cbx.inventario.ui;


import android.content.Context;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;


import com.cbx.inventario.Models.ScanDemo;
import com.cbx.inventario.R;

import java.util.ArrayList;

public class FragmentScanDemo extends Fragment {

    EditText edittext;
    ListView listviewScanDemo;
    private  ArrayAdapter myListAdapter;
    private ArrayList<ScanDemo> codigos;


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

        codigos = new ArrayList<ScanDemo>();

        myListAdapter = new ArrayAdapter(getActivity().getApplicationContext(), android.R.layout.simple_list_item_2, android.R.id.text1, codigos) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text1 = (TextView) view.findViewById(android.R.id.text1);
                TextView text2 = (TextView) view.findViewById(android.R.id.text2);
                text1.setText(scanDemo.getCodigo());
                text2.setText(scanDemo.getLongitud());
                return view;
            }
        };

        listviewScanDemo = view.findViewById(R.id.lisviewScanDemo);
        listviewScanDemo.setAdapter(myListAdapter);
        edittext = view.findViewById(R.id.editTextScanDemo);
        edittext.requestFocus();

        return view;
    }

    @Override
    public void onActivityCreated(Bundle state) {
        super.onActivityCreated(state);
        edittext.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    scanDemo = new ScanDemo();
                    scanDemo.setCodigo(edittext.getText().toString());
                    scanDemo.setLongitud("Longitud "+ edittext.getText().toString().length());
                    codigos.add(0,scanDemo);
                    myListAdapter.notifyDataSetChanged();
                    edittext.setText("");
                    edittext.post(new Runnable() {
                        @Override
                        public void run(){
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
}
