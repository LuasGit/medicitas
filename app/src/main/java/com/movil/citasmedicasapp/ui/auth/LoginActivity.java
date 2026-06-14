package com.movil.citasmedicasapp.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.auth0.android.Auth0;
import com.auth0.android.authentication.AuthenticationAPIClient;
import com.auth0.android.authentication.AuthenticationException;
import com.auth0.android.callback.Callback;
import com.auth0.android.provider.WebAuthProvider;
import com.auth0.android.result.Credentials;
import com.auth0.android.result.UserProfile;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.UserProfileSynchronizer;
import com.movil.citasmedicasapp.ui.paciente.PanelPacienteActivity;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private Auth0 auth0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth0 = new Auth0(this);

        Button btnLogin = findViewById(R.id.btn_login);
        btnLogin.setOnClickListener(v -> loginWithAuth0());
    }

    private void loginWithAuth0() {
        WebAuthProvider.login(auth0)
                .withScheme("demo")
                .withScope("openid profile email")
                .start(this, new Callback<Credentials, AuthenticationException>() {

                    @Override
                    public void onSuccess(Credentials credentials) {
                        // Código temporal para probar la pantalla del admin
//                        Intent intent = new Intent(LoginActivity.this, com.movil.citasmedicasapp.ui.admin.PanelAdminActivity.class);
//                        startActivity(intent);
                        Log.d(TAG, "Login Exitoso! Token obtenido.");

                        // Una vez que tenemos las credenciales, pedimos el perfil del usuario
                        fetchProfile(credentials.getAccessToken());
                    }

                    @Override
                    public void onFailure(@NonNull AuthenticationException exception) {
                        Log.e(TAG, "Error en Login: " + exception.getMessage());
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Error al iniciar sesión", Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private void fetchProfile(String accessToken) {
        AuthenticationAPIClient authenticationClient = new AuthenticationAPIClient(auth0);
        authenticationClient.userInfo(accessToken)
                .start(new Callback<UserProfile, AuthenticationException>() {
                    @Override
                    public void onSuccess(UserProfile userProfile) {
                        // Sincronizamos el perfil con nuestra base de datos SQLite
                        UserProfileSynchronizer synchronizer = new UserProfileSynchronizer(LoginActivity.this);
                        String status = synchronizer.syncUser(userProfile);

                        runOnUiThread(() -> {
                            // CONDICIÓN ESPECIAL: Tu cuenta de Administrador
                            if (userProfile.getEmail() != null && userProfile.getEmail().equalsIgnoreCase("adminclinica@clinics.com")) {
                                Toast.makeText(LoginActivity.this, "Bienvenido Administrador", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, com.movil.citasmedicasapp.ui.admin.PanelAdminActivity.class);
                                startActivity(intent);
                                finish();
                                return; // Detenemos la ejecución aquí
                            }

                            // FLUJO NORMAL
                            if (status.equals("NEW_PACIENTE")) {
                                Toast.makeText(LoginActivity.this, "¡Bienvenido! Completa tu perfil.", Toast.LENGTH_LONG).show();
                                Intent intent = new Intent(LoginActivity.this, RegistroPacienteActivity.class);
                                intent.putExtra("AUTH0_SUB", userProfile.getId());
                                startActivity(intent);
                                finish();

                            } else if (status.equals("EXISTING_PACIENTE") || status.equals("FIRST_LOGIN_PACIENTE")) {
                                Toast.makeText(LoginActivity.this, "Sesión iniciada correctamente.", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, com.movil.citasmedicasapp.ui.paciente.PanelPacienteActivity.class);
                                startActivity(intent);
                                finish();

                            } else if (status.equals("EXISTING_PROFESIONAL") || status.equals("FIRST_LOGIN_PROFESIONAL")) {
                                Toast.makeText(LoginActivity.this, "Bienvenido, Profesional Médico.", Toast.LENGTH_SHORT).show();

                                // ¡Ruta habilitada!
                                Intent intent = new Intent(LoginActivity.this, com.movil.citasmedicasapp.ui.profesional.PanelProfesionalActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(LoginActivity.this, "Error al procesar el usuario.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onFailure(@NonNull AuthenticationException exception) {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Error al obtener datos del usuario", Toast.LENGTH_SHORT).show());
                    }
                });
    }
}