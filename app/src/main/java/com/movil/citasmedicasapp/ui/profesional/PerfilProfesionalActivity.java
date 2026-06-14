package com.movil.citasmedicasapp.ui.profesional;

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

public class PerfilProfesionalActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etTelefono, etEmail, etEspecialidad;
    private DatabaseHelper dbHelper;
    private long idProfesionalLocal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_profesional);

        dbHelper = new DatabaseHelper(this);

        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        idProfesionalLocal = prefs.getLong("id_usuario_activo", -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_perfil_prof);
        toolbar.setNavigationOnClickListener(v -> finish());

        etNombre = findViewById(R.id.et_prof_perf_nombre);
        etTelefono = findViewById(R.id.et_prof_perf_telefono);
        etEmail = findViewById(R.id.et_prof_perf_email);
        etEspecialidad = findViewById(R.id.et_prof_perf_especialidad);

        MaterialButton btnGuardar = findViewById(R.id.btn_prof_perf_guardar);
        btnGuardar.setOnClickListener(v -> guardarCambiosPerfil());

        if (idProfesionalLocal != -1) {
            cargarDatosPerfil();
        } else {
            Toast.makeText(this, "Error: Sesión no válida", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void cargarDatosPerfil() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Consulta relacional para extraer los datos del perfil actual
        String query = "SELECT u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "u." + DatabaseHelper.COL_USUARIO_EMAIL + ", " +
                "u." + DatabaseHelper.COL_USUARIO_TELEFONO + ", " +
                "p." + DatabaseHelper.COL_PROFESIONAL_ESPECIALIDAD + " " +
                "FROM " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "INNER JOIN " + DatabaseHelper.TABLE_PROFESIONALES + " p " +
                "ON u." + DatabaseHelper.COL_USUARIO_ID + " = p." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE u." + DatabaseHelper.COL_USUARIO_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idProfesionalLocal)});

        if (cursor != null && cursor.moveToFirst()) {
            etNombre.setText(cursor.getString(0));
            etEmail.setText(cursor.getString(1));
            etTelefono.setText(cursor.getString(2) != null ? cursor.getString(2) : "");
            etEspecialidad.setText(cursor.getString(3));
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

        // Actualizamos la tabla usuarios para este ID especifico
        int filasAfectadas = db.update(DatabaseHelper.TABLE_USUARIOS, values,
                DatabaseHelper.COL_USUARIO_ID + " = ?", new String[]{String.valueOf(idProfesionalLocal)});
        db.close();

        if (filasAfectadas > 0) {
            Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show();
            finish(); // Cierra la pantalla y regresa al panel principal del profesional
        } else {
            Toast.makeText(this, "Error al guardar los cambios", Toast.LENGTH_SHORT).show();
        }
    }
}