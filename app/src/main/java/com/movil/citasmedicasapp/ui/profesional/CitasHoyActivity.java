package com.movil.citasmedicasapp.ui.profesional;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CitasHoyActivity extends AppCompatActivity {

    private RecyclerView rvCitasHoy;
    private AgendaProfesionalActivity.AgendaAdapter adapter; // Reutilizamos tu adaptador anterior
    private DatabaseHelper dbHelper;
    private List<AgendaProfesionalActivity.CitaPaciente> listaHoy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citas_hoy);

        dbHelper = new DatabaseHelper(this);
        listaHoy = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_citas_hoy);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvCitasHoy = findViewById(R.id.rv_citas_hoy);
        rvCitasHoy.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AgendaProfesionalActivity.AgendaAdapter(listaHoy); // Reutilizamos adaptador
        rvCitasHoy.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarCitasDelDia();
    }

    private void cargarCitasDelDia() {
        listaHoy.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        long idProfesionalLocal = prefs.getLong("id_usuario_activo", -1);

        if (idProfesionalLocal == -1) {
            db.close();
            return;
        }

        // Obtener la fecha de hoy en formato yyyy-MM-dd
        String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        String query = "SELECT c." + DatabaseHelper.COL_CITA_ID + ", u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "c." + DatabaseHelper.COL_CITA_FECHA + ", " +
                "c." + DatabaseHelper.COL_CITA_HORA + ", " +
                "c." + DatabaseHelper.COL_CITA_ESTADO + " " +
                "FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "ON c." + DatabaseHelper.COL_USUARIO_ID + " = u." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE c." + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = ? AND c." + DatabaseHelper.COL_CITA_FECHA + " = ? " +
                "ORDER BY c." + DatabaseHelper.COL_CITA_HORA + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idProfesionalLocal), fechaHoy});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long idCita = cursor.getLong(0);
                    String nombrePaciente = "Paciente: " + cursor.getString(1);
                    String fechaHora = cursor.getString(2) + " - " + cursor.getString(3);
                    String estado = "Estado: " + cursor.getString(4);
                    listaHoy.add(new AgendaProfesionalActivity.CitaPaciente(idCita, nombrePaciente, fechaHora, estado));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }
}