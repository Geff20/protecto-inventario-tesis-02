package com.cbx.inventario;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuCompat;
import androidx.fragment.app.FragmentTransaction;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.cbx.inventario.Helpers.Helpers;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DashboardActivity extends AppCompatActivity implements
        FragmentUtilities.OnFragmentInteractionListener,
        FragmentConsultDetailed.OnFragmentInteractionListener,
        FragmentInventory.OnFragmentInteractionListener {

    FloatingActionButton floatingActionButton;
    BottomAppBar bottomAppBar;

    FragmentInventory fragmentInventory;
    FragmentWarehouse fragmentWarehouse;
    FragmentConsultDetailed fragmentConsultDetailed;
    FragmentConsultSummary fragmentConsultSummary;
    FragmentUtilities fragmentUtilities;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        fragmentConsultDetailed = new FragmentConsultDetailed();
        fragmentWarehouse = new FragmentWarehouse();
        fragmentConsultSummary = new FragmentConsultSummary();
        fragmentInventory = new FragmentInventory();
        fragmentUtilities = new FragmentUtilities();

        Toolbar toolbarTop = (Toolbar) findViewById(R.id.toolbar);

        floatingActionButton = findViewById(R.id.fab);
        bottomAppBar = findViewById(R.id.bottomAppBar);

        setSupportActionBar(toolbarTop);

        if (getSupportActionBar() != null) {
            Helpers.setTitleToolbarTop(this, toolbarTop, "Inventario");
        }

        getSupportFragmentManager().beginTransaction().add(R.id.fragmentMainContainer, fragmentInventory).commit();

        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentMainContainer, fragmentInventory).commit();
                Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Inventario");
            }
        });

        bottomAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentMainContainer, fragmentUtilities).commit();
                Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Utilitarios");
            }
        });

        bottomAppBar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {

                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                Intent intent = new Intent();

                switch (item.getItemId()) {
                    case R.id.menuInventory:
                        transaction.replace(R.id.fragmentMainContainer, fragmentInventory);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Inventario");
                        break;
                    case R.id.menuAlmacenToolbar:
                        transaction.replace(R.id.fragmentMainContainer, fragmentWarehouse);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Registro de almacén");
                        //intent = new Intent(getApplicationContext(), WarehouseActivity.class);
                        break;
                    case R.id.menuAlmacenBottomBar:
                        transaction.replace(R.id.fragmentMainContainer, fragmentWarehouse);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Registro de almacén");
                        break;
                    case R.id.menuUtilitario:
                        transaction.replace(R.id.fragmentMainContainer, fragmentUtilities);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Utilitarios");
                        break;
                    case R.id.menuCerrarSesion:
                        new MaterialAlertDialogBuilder(DashboardActivity.this, R.style.materialAlertCustom).setTitle("Cerrar Sesión").setMessage("Esta seguro de cerrar el sesión.").setPositiveButton("OK", null).show();
                        break;

                    default:
                        return true;
                }

                transaction.commit();
                //startActivity(intent);
                return true;
            }
        });
    }


    @Override
    public void onFragmentInteraction(Uri uri) {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_terminal, menu);
        bottomAppBar.inflateMenu(R.menu.menu_main);
        MenuCompat.setGroupDividerEnabled(bottomAppBar.getMenu(), true);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (item.getItemId() == android.R.id.home) {
            finish();
        }

        return super.onOptionsItemSelected(item);

    }
}
