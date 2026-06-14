package com.movil.citasmedicasapp.ui.admin;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AltaProfesionalActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etEmail;
    private AutoCompleteTextView dropdownEspecialidad;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alta_profesional);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_admin);
        toolbar.setNavigationOnClickListener(v -> {
            finish();
        });

        etNombre = findViewById(R.id.et_nombre_profesional);
        etEmail = findViewById(R.id.et_email_profesional);
        dropdownEspecialidad = findViewById(R.id.dropdown_especialidad_admin);
        MaterialButton btnGuardar = findViewById(R.id.btn_guardar_profesional);

        configurarDropdown();

        btnGuardar.setOnClickListener(v -> guardarProfesional());
    }

    private void configurarDropdown() {
        String[] especialidades = {
                "Médico General", "Dermatología", "Neurología",
                "Cardiología", "Pediatría", "Traumatología",
                "Fisioterapia", "Enfermería"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, especialidades);
        dropdownEspecialidad.setAdapter(adapter);
    }

    private void guardarProfesional() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String especialidad = dropdownEspecialidad.getText().toString();

        if (nombre.isEmpty() || email.isEmpty() || especialidad.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 1. Insertamos primero en la tabla USUARIOS central
        ContentValues valoresUsuario = new ContentValues();
        valoresUsuario.put(DatabaseHelper.COL_USUARIO_NOMBRE, nombre);
        valoresUsuario.put(DatabaseHelper.COL_USUARIO_EMAIL, email);
        valoresUsuario.put(DatabaseHelper.COL_USUARIO_ROL, "PROFESIONAL");
        valoresUsuario.put(DatabaseHelper.COL_USUARIO_FECHA_CREACION, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        valoresUsuario.put(DatabaseHelper.COL_USUARIO_ES_ACTIVO, 1);

        // auth0_sub queda temporalmente vacío hasta que el médico inicie sesión por primera vez

        long idUsuarioNuevo = db.insert(DatabaseHelper.TABLE_USUARIOS, null, valoresUsuario);

        if (idUsuarioNuevo != -1) {
            // 2. Si el usuario se guardó, insertamos los detalles en la tabla PROFESIONALES
            ContentValues valoresProfesional = new ContentValues();
            valoresProfesional.put(DatabaseHelper.COL_USUARIO_ID, idUsuarioNuevo);
            valoresProfesional.put(DatabaseHelper.COL_PROFESIONAL_ESPECIALIDAD, especialidad);
            valoresProfesional.put(DatabaseHelper.COL_PROFESIONAL_TIPO_ATENCION, "DOMICILIO");

            db.insert(DatabaseHelper.TABLE_PROFESIONALES, null, valoresProfesional);

            Toast.makeText(this, "Profesional registrado correctamente", Toast.LENGTH_LONG).show();
            finish(); // Cerramos automáticamente tras guardar
        } else {
            Toast.makeText(this, "Error: El correo ya está registrado", Toast.LENGTH_SHORT).show();
        }

        db.close();
    }
}