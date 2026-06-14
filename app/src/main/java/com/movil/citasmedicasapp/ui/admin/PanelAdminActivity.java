package com.movil.citasmedicasapp.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.auth0.android.Auth0;
import com.auth0.android.authentication.AuthenticationException;
import com.auth0.android.callback.Callback;
import com.auth0.android.provider.WebAuthProvider;
import com.google.android.material.card.MaterialCardView;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.ui.auth.LoginActivity;

public class PanelAdminActivity extends AppCompatActivity {

    private MaterialCardView cardProfesionales, cardPacientes, cardCitas, cardReportes;
    private Auth0 auth0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panel_admin);

        auth0 = new Auth0(this);

        TextView tvNombreAdmin = findViewById(R.id.tv_nombre_admin);
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        String nombreReal = prefs.getString("nombre_usuario", "Administrador");
        tvNombreAdmin.setText(nombreReal);

        // Inicializar vistas
        cardProfesionales = findViewById(R.id.card_admin_profesionales);
        cardPacientes = findViewById(R.id.card_admin_pacientes);
        cardCitas = findViewById(R.id.card_admin_citas);
        cardReportes = findViewById(R.id.card_admin_reportes);

        findViewById(R.id.btn_cerrar_sesion_admin).setOnClickListener(v -> cerrarSesionAdmin());

        cardProfesionales.setOnClickListener(v -> {
            Intent intent = new Intent(PanelAdminActivity.this, ListaProfesionalesActivity.class);
            startActivity(intent);
        });

        cardPacientes.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(PanelAdminActivity.this, ListaPacientesActivity.class);
            startActivity(intent);
        });
        cardCitas.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(PanelAdminActivity.this, CitasActivasActivity.class);
            startActivity(intent);
        });
        cardReportes.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(PanelAdminActivity.this, ReportesActivity.class);
            startActivity(intent);
        });
    }

    private void cerrarSesionAdmin() {
        getSharedPreferences("MiSesion", MODE_PRIVATE).edit().clear().apply();

        WebAuthProvider.logout(auth0)
                .withScheme("demo")
                .start(this, new Callback<Void, AuthenticationException>() {
                    @Override
                    public void onSuccess(Void unused) {
                        runOnUiThread(() -> {
                            Intent intent = new Intent(PanelAdminActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
                    }

                    @Override
                    public void onFailure(AuthenticationException exception) {
                        runOnUiThread(() -> Toast.makeText(PanelAdminActivity.this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show());
                    }
                });
    }
}