package com.movil.citasmedicasapp.ui.profesional;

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

public class PanelProfesionalActivity extends AppCompatActivity {

    private Auth0 auth0;
    private MaterialCardView cardCitasHoy, cardCalendario, cardPacientes, cardPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panel_profesional);

        auth0 = new Auth0(this);

        TextView tvNombreProf = findViewById(R.id.tv_nombre_profesional);
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        String nombreReal = prefs.getString("nombre_usuario", "Profesional");
        tvNombreProf.setText("Bienvenido, " + nombreReal);

        // Inicializar vistas
        cardCitasHoy = findViewById(R.id.card_prof_citas_hoy);
        cardCalendario = findViewById(R.id.card_prof_calendario);
        cardPacientes = findViewById(R.id.card_prof_pacientes);
        cardPerfil = findViewById(R.id.card_prof_perfil);

        findViewById(R.id.btn_cerrar_sesion_prof).setOnClickListener(v -> cerrarSesionProfesional());

        // Eventos de click
        cardCitasHoy.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(PanelProfesionalActivity.this, CitasHoyActivity.class);
            startActivity(intent);
        });
        cardCalendario.setOnClickListener(v -> {
            Intent intent = new Intent(PanelProfesionalActivity.this, AgendaProfesionalActivity.class);
            startActivity(intent);
        });
        cardPacientes.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(PanelProfesionalActivity.this, MisPacientesProfActivity.class);
            startActivity(intent);
        });
        cardPerfil.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(PanelProfesionalActivity.this, PerfilProfesionalActivity.class);
            startActivity(intent);
        });
    }

    private void cerrarSesionProfesional() {
        getSharedPreferences("MiSesion", MODE_PRIVATE).edit().clear().apply();

        WebAuthProvider.logout(auth0)
                .withScheme("demo")
                .start(this, new Callback<Void, AuthenticationException>() {
                    @Override
                    public void onSuccess(Void unused) {
                        runOnUiThread(() -> {
                            Intent intent = new Intent(PanelProfesionalActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
                    }

                    @Override
                    public void onFailure(AuthenticationException exception) {
                        runOnUiThread(() -> Toast.makeText(PanelProfesionalActivity.this, "Error al cerrar sesión", Toast.LENGTH_SHORT).show());
                    }
                });
    }
}