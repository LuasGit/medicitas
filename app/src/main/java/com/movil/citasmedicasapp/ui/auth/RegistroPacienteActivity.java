package com.movil.citasmedicasapp.ui.auth;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;
import com.movil.citasmedicasapp.ui.paciente.PanelPacienteActivity;

public class RegistroPacienteActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etTelefono, etDireccion, etDatosExtra;
    private DatabaseHelper dbHelper;
    private String auth0Sub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_paciente);

        dbHelper = new DatabaseHelper(this);

        // Recibimos el ID seguro que nos mandó el LoginActivity
        auth0Sub = getIntent().getStringExtra("AUTH0_SUB");

        etNombre = findViewById(R.id.et_registro_nombre);
        etTelefono = findViewById(R.id.et_registro_telefono);
        etDireccion = findViewById(R.id.et_registro_direccion);
        etDatosExtra = findViewById(R.id.et_registro_datos_extra);

        MaterialButton btnGuardar = findViewById(R.id.btn_guardar_perfil_paciente);
        btnGuardar.setOnClickListener(v -> guardarPerfilPaciente());
    }

    private void guardarPerfilPaciente() {
        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String datosExtra = etDatosExtra.getText().toString().trim();

        if (nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            Toast.makeText(this, "Nombre, teléfono y dirección son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 1. Buscamos el ID interno de este usuario usando su auth0_sub
        long idUsuarioLocal = -1;
        Cursor cursor = db.rawQuery("SELECT " + DatabaseHelper.COL_USUARIO_ID + " FROM " + DatabaseHelper.TABLE_USUARIOS + " WHERE " + DatabaseHelper.COL_USUARIO_AUTH0_SUB + " = ?", new String[]{auth0Sub});

        if (cursor != null && cursor.moveToFirst()) {
            idUsuarioLocal = cursor.getLong(0);
            cursor.close();
        }

        if (idUsuarioLocal != -1) {
            // 2. Actualizamos la tabla USUARIOS con su nombre real y teléfono
            ContentValues userValues = new ContentValues();
            userValues.put(DatabaseHelper.COL_USUARIO_NOMBRE, nombre);
            userValues.put(DatabaseHelper.COL_USUARIO_TELEFONO, telefono);
            db.update(DatabaseHelper.TABLE_USUARIOS, userValues, DatabaseHelper.COL_USUARIO_ID + " = ?", new String[]{String.valueOf(idUsuarioLocal)});

            // 3. Insertamos los detalles de domicilio en la tabla PACIENTES
            ContentValues pacienteValues = new ContentValues();
            pacienteValues.put(DatabaseHelper.COL_USUARIO_ID, idUsuarioLocal);
            pacienteValues.put(DatabaseHelper.COL_PACIENTE_DIRECCION, direccion);
            pacienteValues.put(DatabaseHelper.COL_PACIENTE_DATOS_EXTRA, datosExtra);

            db.insert(DatabaseHelper.TABLE_PACIENTES, null, pacienteValues);

            Toast.makeText(this, "¡Perfil completado con éxito!", Toast.LENGTH_LONG).show();

            // 4. Viajamos al panel principal
            Intent intent = new Intent(this, PanelPacienteActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error al sincronizar tu cuenta.", Toast.LENGTH_SHORT).show();
        }
        db.close();
    }
}