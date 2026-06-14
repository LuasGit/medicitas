package com.movil.citasmedicasapp.ui.paciente;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class HistorialPacienteActivity extends AppCompatActivity {

    private RecyclerView rvHistorial;
    private HistorialAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<MisCitasActivity.Cita> listaHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_paciente);

        dbHelper = new DatabaseHelper(this);
        listaHistorial = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_historial_paciente);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvHistorial = findViewById(R.id.rv_historial_paciente);
        rvHistorial.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistorialAdapter(listaHistorial);
        rvHistorial.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorial();
    }

    private void cargarHistorial() {
        listaHistorial.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        long idPaciente = prefs.getLong("id_usuario_activo", -1);

        if (idPaciente == -1) { db.close(); return; }

        // Filtramos SOLO las citas COMPLETADAS
        String query = "SELECT c." + DatabaseHelper.COL_CITA_ID + ", " +
                "u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "c." + DatabaseHelper.COL_CITA_FECHA + ", " +
                "c." + DatabaseHelper.COL_CITA_HORA + ", " +
                "c." + DatabaseHelper.COL_CITA_ESTADO + " " +
                "FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "ON c." + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = u." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE c." + DatabaseHelper.COL_USUARIO_ID + " = ? AND c." + DatabaseHelper.COL_CITA_ESTADO + " = 'COMPLETADA' " +
                "ORDER BY c." + DatabaseHelper.COL_CITA_FECHA + " DESC, c." + DatabaseHelper.COL_CITA_HORA + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idPaciente)});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long idCita = cursor.getLong(0);
                    String nombreDoctor = "Dr./Lic. " + cursor.getString(1);
                    String fechaHora = cursor.getString(2) + " - " + cursor.getString(3);
                    String estado = "Atención Finalizada"; // Un texto más amigable para el historial
                    listaHistorial.add(new MisCitasActivity.Cita(idCita, nombreDoctor, fechaHora, estado));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }

    private void mostrarReceta(long idCitaBuscada) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT " + DatabaseHelper.COL_PRESCRIPCION_MEDICAMENTO + ", " +
                DatabaseHelper.COL_PRESCRIPCION_DOSIS + ", " +
                DatabaseHelper.COL_PRESCRIPCION_FRECUENCIA + ", " +
                DatabaseHelper.COL_PRESCRIPCION_DURACION + ", " +
                DatabaseHelper.COL_PRESCRIPCION_OBSERVACIONES + " " +
                "FROM " + DatabaseHelper.TABLE_PRESCRIPCIONES + " " +
                "WHERE id_cita = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idCitaBuscada)});

        if (cursor != null && cursor.moveToFirst()) {
            String med = cursor.getString(0) != null ? cursor.getString(0) : "N/A";
            String dos = cursor.getString(1) != null ? cursor.getString(1) : "N/A";
            String frec = cursor.getString(2) != null ? cursor.getString(2) : "N/A";
            String dur = cursor.getString(3) != null ? cursor.getString(3) : "N/A";
            String obs = cursor.getString(4) != null ? cursor.getString(4) : "Ninguna";
            cursor.close();

            String mensajeReceta = "💊 Medicamento: " + med + "\n\n" +
                    "⚖️ Dosis: " + dos + "\n" +
                    "⏱️ Frecuencia: " + frec + "\n" +
                    "📅 Duración: " + dur + "\n\n" +
                    "📝 Obs: " + obs;

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Receta Médica")
                    .setMessage(mensajeReceta)
                    .setPositiveButton("Cerrar", null)
                    .show();
        } else {
            if (cursor != null) cursor.close();
            android.widget.Toast.makeText(this, "No hay receta registrada para esta cita.", android.widget.Toast.LENGTH_LONG).show();
        }
        db.close();
    }

    // --- ADAPTADOR 
    public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.ViewHolder> {
        private List<MisCitasActivity.Cita> citas;

        public HistorialAdapter(List<MisCitasActivity.Cita> citas) { this.citas = citas; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            MisCitasActivity.Cita cita = citas.get(position);
            holder.tvDoctor.setText(cita.doctor);
            holder.tvFechaHora.setText(cita.fechaHora);

            holder.tvEstado.setText(cita.estado);
            holder.tvEstado.setTextColor(android.graphics.Color.GREEN);

            // Al tocar un elemento del historial, mostramos la receta directamente
            holder.itemView.setOnClickListener(v -> mostrarReceta(cita.idCita));
        }

        @Override
        public int getItemCount() { return citas.size(); }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvDoctor, tvFechaHora, tvEstado;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvDoctor = itemView.findViewById(R.id.tv_item_cita_doctor);
                tvFechaHora = itemView.findViewById(R.id.tv_item_cita_fecha_hora);
                tvEstado = itemView.findViewById(R.id.tv_item_cita_estado);
            }
        }
    }
}