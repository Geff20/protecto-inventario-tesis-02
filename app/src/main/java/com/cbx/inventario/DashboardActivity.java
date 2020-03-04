package com.cbx.inventario;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.MenuCompat;
import androidx.fragment.app.FragmentTransaction;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.cbx.inventario.Estatic.GlobalEstatic;
import com.cbx.inventario.Helpers.Helpers;
import com.cbx.inventario.Helpers.SettingHelper;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class DashboardActivity extends AppCompatActivity implements
        FragmentUtilities.OnFragmentInteractionListener,
        FragmentConsultDetailed.OnFragmentInteractionListener,
        FragmentInventory.OnFragmentInteractionListener,
        FragmentConsultSummary.OnFragmentInteractionListener,
        FragmentGenerateFile.OnFragmentInteractionListener,
        FragmentHelp.OnFragmentInteractionListener {

    FloatingActionButton floatingActionButton;
    BottomAppBar bottomAppBar;
    Toolbar toolbarTop;

    FragmentInventory fragmentInventory;
    FragmentWarehouse fragmentWarehouse;
    FragmentConsultDetailed fragmentConsultDetailed;
    FragmentConsultSummary fragmentConsultSummary;
    FragmentUtilities fragmentUtilities;
    FragmentGenerateFile fragmentGenerateFile;
    FragmentHelp fragmentHelp;
    LinearLayout relativeLayoutProgress;
    RelativeLayout relativeLayoutMain;

    private String numTerminal = "0";
    ProgressDialog progressDialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);
        if (SettingHelper.getCountSetting()){
            numTerminal = GlobalEstatic.settingList.get(0).getStrValor();
        }

        fragmentInventory = new FragmentInventory();
        fragmentWarehouse = new FragmentWarehouse();
        fragmentConsultDetailed = new FragmentConsultDetailed();
        fragmentConsultSummary = new FragmentConsultSummary();
        fragmentUtilities = new FragmentUtilities();
        fragmentGenerateFile = new FragmentGenerateFile();
        fragmentHelp = new FragmentHelp();

        toolbarTop = findViewById(R.id.toolbar);

        floatingActionButton = findViewById(R.id.fab);
        bottomAppBar = findViewById(R.id.bottomAppBar);

        relativeLayoutProgress = findViewById(R.id.ly_progressBg);
        relativeLayoutMain = findViewById(R.id.relativeLayoutMain);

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
                //Helpers.enableButtonBack(toolbarTop);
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
                    case R.id.menuConsultaDetalladaToolbar:
                        transaction.replace(R.id.fragmentMainContainer, fragmentConsultDetailed);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Consulta detallada");
                        break;
                    case R.id.menuAlmacenToolbar:
                        transaction.replace(R.id.fragmentMainContainer, fragmentWarehouse);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Registro de almacén");
                        break;
                    case R.id.menuAlmacenBottomBar:
                        transaction.replace(R.id.fragmentMainContainer, fragmentWarehouse);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Registro de almacén");
                        break;
                    case R.id.menuUtilitario:
                        transaction.replace(R.id.fragmentMainContainer, fragmentUtilities);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Utilitarios");
                        break;
                    case R.id.menuConsultaDetallada:
                        transaction.replace(R.id.fragmentMainContainer, fragmentConsultDetailed);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Consulta detallada");
                        break;
                    case R.id.menuConsultaResumida:
                        transaction.replace(R.id.fragmentMainContainer, fragmentConsultSummary);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Consulta resumida");
                        break;
                    case R.id.menuGenerarArchivo:
                        transaction.replace(R.id.fragmentMainContainer, fragmentGenerateFile);
                        Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Generar archivo");
                        break;
                    case R.id.menuCerrarSesion:
                        Helpers.closeSessionApp(DashboardActivity.this);
                        break;

                    default:
                        return true;
                }

                transaction.commit();
                return true;
            }
        });
    }

    public void showRelativeLayout() {
        relativeLayoutProgress.setVisibility(View.VISIBLE);
    };

    public void hideRelativeLayout() {
        relativeLayoutProgress.setVisibility(View.GONE);
    };

    public void setNumTerminalDashboard() {
        if (SettingHelper.getCountSetting()){
            numTerminal = GlobalEstatic.settingList.get(0).getStrValor();
        }
    }

    public void changeFragmentAlmacen(){
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentMainContainer, fragmentWarehouse);
        transaction.commit();
    }

    @SuppressLint("ResourceAsColor")
    public void changeFloatinButtom(boolean state){

        if (state){
            floatingActionButton.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#ff4444")));
           //floatingActionButton.setBackgroundColor(R.color.colorError);
            Helpers.ToastError(DashboardActivity.this,"LLego butto");
        }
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

        switch (item.getItemId()) {
            case R.id.menuNumberTerminal:
                new MaterialAlertDialogBuilder(DashboardActivity.this)
                        .setTitle("Numero de terminal")
                        .setMessage("Su numero de terminal es : "+numTerminal)
                        .setPositiveButton("Cerrar", /* listener = */ null).show();
                return true;
            case R.id.menuAyudaTopBar:
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                transaction.replace(R.id.fragmentMainContainer, fragmentHelp).commit();
                Helpers.setTitleToolbarTop(getApplicationContext(), toolbarTop, "Ayuda");
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    @Override
    public void onBackPressed() {
        Helpers.closeSessionApp(DashboardActivity.this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }
}
