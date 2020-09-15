package com.cbx.inventario;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.util.Printer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.cbx.inventario.Adapters.PrintersBluetoothAdapter;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Models.PrintersBluetooth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;


public class PrinterFragment extends Fragment {
    boolean estadoConexion = false;
    BluetoothAdapter bluetoothAdapter;
    BluetoothSocket bluetoothSocket;
    BluetoothDevice bluetoothDevice;
    Set<BluetoothDevice> pairedDevice;

    ListView listViewImpresoras;
    PrintersBluetoothAdapter myListAdapter;
    private ArrayList<PrintersBluetooth> impresoras = new ArrayList<>();
    PrintersBluetooth printersBluetooth;
    volatile boolean stopWorker;

    private ArrayList<PrintersBluetooth> impresoraActivo = new ArrayList<>();

    private TextView tvNombreDispositivo;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    public PrinterFragment() {
        // Required empty public constructor
    }


    public static PrinterFragment newInstance(String param1, String param2) {
        PrinterFragment fragment = new PrinterFragment();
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
        View view = inflater.inflate(R.layout.fragment_printer, container, false);
        listViewImpresoras = view.findViewById(R.id.listViewImpresoras);
        tvNombreDispositivo = view.findViewById(R.id.tvNombreDispositivo);
        impresoras.clear();
        FindBluetoothDevice();
        myListAdapter = new PrintersBluetoothAdapter(Objects.requireNonNull(getContext()), impresoras);
        listViewImpresoras.setAdapter(myListAdapter);

        listViewImpresoras.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String itemName = impresoras.get(position).getName();
                try {
                    if (estadoConexion){
                        disconnectBT();
                    }

                    bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
                    if (pairedDevice.size() > 0) {
                        for (BluetoothDevice pairedDev : pairedDevice) {
                            if (pairedDev.getName().equals(itemName)) {
                                bluetoothDevice = pairedDev;
                                break;
                            }
                        }
                        openBluetoothPrinter();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                if (estadoConexion){
                    impresoraActivo.clear();
                    impresoraActivo.add(impresoras.get(position));
                    setItemActiveBT();
                    Helpers.ToastSuccessIcon(getContext(), "Impresora Bluetooth conectada: " + itemName);
                }else {
                    impresoraActivo.clear();
                    setItemActiveBT();
                }

            }
        });

        return view;
    }

    private void setItemActiveBT(){
        if (impresoraActivo.size()>0){
            tvNombreDispositivo.setText(impresoraActivo.get(0).getName().toUpperCase());
        }
    }

    private void FindBluetoothDevice() {

        try {

            bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (bluetoothAdapter == null) {
                Helpers.ToastErrorIcon(getContext(), "No se encontró adaptador Bluetooth");
                return;
            }

            if (bluetoothAdapter.isEnabled()) {
                Intent enableBT = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableBT, 0);
            } else {
                Helpers.ToastErrorIcon(getContext(), "El Bluetooth esta desactivado.");
            }

            pairedDevice = bluetoothAdapter.getBondedDevices();

            if (pairedDevice.size() > 0) {
                for (BluetoothDevice pairedDev : pairedDevice) {
                    printersBluetooth = new PrintersBluetooth();
                    printersBluetooth.setName(pairedDev.getName());
                    printersBluetooth.setAddress(pairedDev.getAddress());
                    printersBluetooth.setType(String.valueOf(pairedDev.getType()));
                    impresoras.add(0, printersBluetooth);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }


    private void openBluetoothPrinter() throws IOException {

        try {
            //Crea el socket sino esta conectado
            if (!estadoConexion) {
                UUID uuidSting = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
                bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(uuidSting);
                bluetoothSocket.connect();
                estadoConexion = bluetoothSocket.isConnected();
            }

        } catch (IOException e) {
           Helpers.Toast(getContext(), "La creacción del Socket fallo");
        }

        // Establece la conexión con el socket Bluetooth.
        try {
            //Realiza la conexion si no se a hecho
            if (!estadoConexion) {
                bluetoothSocket.connect();
                estadoConexion = true;
            }
        } catch (IOException e) {
            try {
                bluetoothSocket.close();
            } catch (IOException ignored) {
            }
        }

    }


    void disconnectBT() throws IOException {
        try {
            stopWorker = true;
            
            bluetoothSocket.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
