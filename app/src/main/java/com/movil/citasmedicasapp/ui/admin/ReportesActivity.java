package com.movil.citasmedicasapp.ui.admin;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

public class ReportesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvPacientes, tvProfesionales, tvCompletadas, tvPendientes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportes);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_reportes);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvPacientes = findViewById(R.id.tv_rep_pacientes);
        tvProfesionales = findViewById(R.id.tv_rep_profesionales);
        tvCompletadas = findViewById(R.id.tv_rep_completadas);
        tvPendientes = findViewById(R.id.tv_rep_pendientes);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEstadisticas();
    }

    private void cargarEstadisticas() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 1. Contar Pacientes
        tvPacientes.setText(String.valueOf(obtenerConteo(db,
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USUARIOS + " WHERE " + DatabaseHelper.COL_USUARIO_ROL + " = 'PACIENTE'")));

        // 2. Contar Profesionales
        tvProfesionales.setText(String.valueOf(obtenerConteo(db,
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_USUARIOS + " WHERE " + DatabaseHelper.COL_USUARIO_ROL + " = 'PROFESIONAL'")));

        // 3. Contar Citas Completadas
        tvCompletadas.setText(String.valueOf(obtenerConteo(db,
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " WHERE " + DatabaseHelper.COL_CITA_ESTADO + " = 'COMPLETADA'")));

        // 4. Contar Citas Pendientes
        tvPendientes.setText(String.valueOf(obtenerConteo(db,
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " WHERE " + DatabaseHelper.COL_CITA_ESTADO + " = 'PENDIENTE'")));

        db.close();
    }
    
    private int obtenerConteo(SQLiteDatabase db, String query) {
        int count = 0;
        Cursor cursor = db.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }
}