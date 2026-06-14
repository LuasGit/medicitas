package com.movil.citasmedicasapp.ui.paciente;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

public class PerfilPacienteActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etTelefono, etEmail;
    private DatabaseHelper dbHelper;
    private long idPacienteLocal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_paciente);

        dbHelper = new DatabaseHelper(this);

        // Recuperamos el ID del Paciente activo
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        idPacienteLocal = prefs.getLong("id_usuario_activo", -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_perfil_paciente);
        toolbar.setNavigationOnClickListener(v -> finish());

        etNombre = findViewById(R.id.et_pac_perf_nombre);
        etTelefono = findViewById(R.id.et_pac_perf_telefono);
        etEmail = findViewById(R.id.et_pac_perf_email);

        MaterialButton btnGuardar = findViewById(R.id.btn_pac_perf_guardar);
        btnGuardar.setOnClickListener(v -> guardarCambiosPerfil());

        if (idPacienteLocal != -1) {
            cargarDatosPerfil();
        } else {
            Toast.makeText(this, "Error: Sesión no válida", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void cargarDatosPerfil() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT " + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                DatabaseHelper.COL_USUARIO_EMAIL + ", " +
                DatabaseHelper.COL_USUARIO_TELEFONO + " " +
                "FROM " + DatabaseHelper.TABLE_USUARIOS + " " +
                "WHERE " + DatabaseHelper.COL_USUARIO_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idPacienteLocal)});

        if (cursor != null && cursor.moveToFirst()) {
            etNombre.setText(cursor.getString(0));
            etEmail.setText(cursor.getString(1));
            etTelefono.setText(cursor.getString(2) != null ? cursor.getString(2) : "");
            cursor.close();
        }
        db.close();
    }

    private void guardarCambiosPerfil() {
        String nuevoNombre = etNombre.getText().toString().trim();
        String nuevoTelefono = etTelefono.getText().toString().trim();

        if (nuevoNombre.isEmpty()) {
            Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USUARIO_NOMBRE, nuevoNombre);
        values.put(DatabaseHelper.COL_USUARIO_TELEFONO, nuevoTelefono);

        int filasAfectadas = db.update(DatabaseHelper.TABLE_USUARIOS, values,
                DatabaseHelper.COL_USUARIO_ID + " = ?", new String[]{String.valueOf(idPacienteLocal)});
        db.close();

        if (filasAfectadas > 0) {
            // Actualizamos la variable de sesión para que el nombre se refleje si volvemos a entrar
            getSharedPreferences("MiSesion", MODE_PRIVATE).edit().putString("nombre_usuario", nuevoNombre).apply();

            Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar los cambios", Toast.LENGTH_SHORT).show();
        }
    }
}