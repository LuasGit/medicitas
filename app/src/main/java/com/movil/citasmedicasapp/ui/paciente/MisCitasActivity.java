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

public class MisCitasActivity extends AppCompatActivity {

    private RecyclerView rvMisCitas;
    private CitaAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Cita> listaCitas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_citas);

        dbHelper = new DatabaseHelper(this);
        listaCitas = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_mis_citas);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvMisCitas = findViewById(R.id.rv_mis_citas);
        rvMisCitas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CitaAdapter(listaCitas);
        rvMisCitas.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarCitas();
    }

    private void cargarCitas() {
        listaCitas.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        long idPaciente = prefs.getLong("id_usuario_activo", -1);
        if (idPaciente == -1) { db.close(); return; }

        String query = "SELECT c." + DatabaseHelper.COL_CITA_ID + ", " +
                "u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "c." + DatabaseHelper.COL_CITA_FECHA + ", " +
                "c." + DatabaseHelper.COL_CITA_HORA + ", " +
                "c." + DatabaseHelper.COL_CITA_ESTADO + " " +
                "FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "ON c." + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = u." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE c." + DatabaseHelper.COL_USUARIO_ID + " = ? " +
                "ORDER BY c." + DatabaseHelper.COL_CITA_ID + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idPaciente)});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long idCita = cursor.getLong(0);
                    String nombreDoctor = "Dr./Lic. " + cursor.getString(1);
                    String fechaHora = cursor.getString(2) + " - " + cursor.getString(3);
                    String estado = "Estado: " + cursor.getString(4);
                    listaCitas.add(new Cita(idCita, nombreDoctor, fechaHora, estado));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }

    // --- MÉTODOS PARA MANEJAR EL CLIC Y LA RECETA ---

    private void mostrarDetallesCitaPaciente(Cita cita) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle("Detalles de la Cita");
        builder.setMessage(cita.doctor + "\nFecha: " + cita.fechaHora + "\n" + cita.estado);
        builder.setPositiveButton("Cerrar", null);

        if (cita.estado.contains("PENDIENTE")) {
            // Si está pendiente, puede anularla
            builder.setNegativeButton("Cancelar Cita", (dialog, which) -> {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                android.content.ContentValues values = new android.content.ContentValues();
                values.put(DatabaseHelper.COL_CITA_ESTADO, "CANCELADA");
                db.update(DatabaseHelper.TABLE_CITAS_MEDICAS, values, DatabaseHelper.COL_CITA_ID + "=?", new String[]{String.valueOf(cita.idCita)});
                db.close();
                cargarCitas(); // Recargamos
                android.widget.Toast.makeText(MisCitasActivity.this, "Has cancelado la cita", android.widget.Toast.LENGTH_SHORT).show();
            });
        } else if (cita.estado.contains("COMPLETADA")) {
            // Si ya terminó, le mostramos el botón de la receta
            builder.setNegativeButton("Ver Receta", (dialog, which) -> {
                mostrarReceta(cita.idCita);
            });
        }
        builder.show();
    }

    private void mostrarReceta(long idCitaBuscada) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT " + DatabaseHelper.COL_PRESCRIPCION_MEDICAMENTO + ", " +
                DatabaseHelper.COL_PRESCRIPCION_DOSIS + ", " +
                DatabaseHelper.COL_PRESCRIPCION_FRECUENCIA + ", " +
                DatabaseHelper.COL_PRESCRIPCION_DURACION + ", " +
                DatabaseHelper.COL_PRESCRIPCION_OBSERVACIONES + " " +
                "FROM " + DatabaseHelper.TABLE_PRESCRIPCIONES + " " +
                "WHERE id_cita = ?"; // Se usa el nombre real de tu columna FK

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
                    .setPositiveButton("Entendido", null)
                    .show();
        } else {
            if (cursor != null) cursor.close();
            android.widget.Toast.makeText(this, "El médico no emitió una receta para esta cita.", android.widget.Toast.LENGTH_LONG).show();
        }
        db.close();
    }


    // --- MODELO ---
    public static class Cita {
        long idCita;
        String doctor, fechaHora, estado;
        public Cita(long idCita, String doctor, String fechaHora, String estado) {
            this.idCita = idCita;
            this.doctor = doctor;
            this.fechaHora = fechaHora;
            this.estado = estado;
        }
    }

    // --- ADAPTADOR ---
    public class CitaAdapter extends RecyclerView.Adapter<CitaAdapter.ViewHolder> {
        private List<Cita> citas;
        public CitaAdapter(List<Cita> citas) { this.citas = citas; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Cita cita = citas.get(position);
            holder.tvDoctor.setText(cita.doctor);
            holder.tvFechaHora.setText(cita.fechaHora);

            // Lógica de colores según el estado
            holder.tvEstado.setText(cita.estado);
            if(cita.estado.contains("CANCELADA")) {
                holder.tvEstado.setTextColor(android.graphics.Color.RED);
            } else if(cita.estado.contains("COMPLETADA")) {
                holder.tvEstado.setTextColor(android.graphics.Color.GREEN);
            } else {
                holder.tvEstado.setTextColor(android.graphics.Color.parseColor("#21FCD9"));
            }
            
            holder.itemView.setOnClickListener(v -> mostrarDetallesCitaPaciente(cita));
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