package com.movil.citasmedicasapp.ui.paciente;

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

public class PanelPacienteActivity extends AppCompatActivity {

    private MaterialCardView cardReservar, cardMisCitas, cardHistorial, cardPerfil;
    private Auth0 auth0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panel_paciente);

        auth0 = new Auth0(this);
        
        TextView tvNombre = findViewById(R.id.tv_nombre_paciente);
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        String nombreReal = prefs.getString("nombre_usuario", "Paciente");
        tvNombre.setText(nombreReal);

        // Inicializar vistas
        cardReservar = findViewById(R.id.card_reservar);
        cardMisCitas = findViewById(R.id.card_mis_citas);
        cardHistorial = findViewById(R.id.card_historial);
        cardPerfil = findViewById(R.id.card_perfil);

        // El botón de cerrar sesión
        findViewById(R.id.btn_cerrar_sesion).setOnClickListener(v -> cerrarSesion());

        // Eventos de click para las tarjetas
        cardReservar.setOnClickListener(v -> {
            Intent intent = new Intent(PanelPacienteActivity.this, ReservaCitaActivity.class);
            startActivity(intent);
        });

        cardMisCitas.setOnClickListener(v -> {
            Intent intent = new Intent(PanelPacienteActivity.this, MisCitasActivity.class);
            startActivity(intent);
        });
        cardHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(PanelPacienteActivity.this, HistorialPacienteActivity.class);
            startActivity(intent);
        });
        cardPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(PanelPacienteActivity.this, PerfilPacienteActivity.class);
            startActivity(intent);
        });
    }

    private void cerrarSesion() {
        // --- 2. BORRAR LA MEMORIA LOCAL ANTES DE SALIR ---
        getSharedPreferences("MiSesion", MODE_PRIVATE).edit().clear().apply();

        WebAuthProvider.logout(auth0)
                .withScheme("demo")
                .start(this, new Callback<Void, AuthenticationException>() {
                    @Override
                    public void onSuccess(Void unused) {
                        runOnUiThread(() -> {
                            Intent intent = new Intent(PanelPacienteActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
                    }

                    @Override
                    public void onFailure(AuthenticationException exception) {
                        runOnUiThread(() -> Toast.makeText(PanelPacienteActivity.this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show());
                    }
                });
    }
}