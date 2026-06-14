package com.movil.citasmedicasapp.ui.profesional;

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

public class AgendaProfesionalActivity extends AppCompatActivity {

    private RecyclerView rvAgenda;
    private AgendaAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<CitaPaciente> listaAgenda;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agenda_profesional);

        dbHelper = new DatabaseHelper(this);
        listaAgenda = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_agenda_profesional);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvAgenda = findViewById(R.id.rv_agenda_profesional);
        rvAgenda.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AgendaAdapter(listaAgenda);
        rvAgenda.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarAgenda();
    }

    private void cargarAgenda() {
        listaAgenda.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Leemos el ID del Doctor desde la memoria
        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        long idProfesionalLocal = prefs.getLong("id_usuario_activo", -1);

        if (idProfesionalLocal == -1) {
            db.close();
            return;
        }

        // Y aquí continúa tu query que tenías antes:
        String query = "SELECT c." + DatabaseHelper.COL_CITA_ID + ", u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "c." + DatabaseHelper.COL_CITA_FECHA + ", " +
                "c." + DatabaseHelper.COL_CITA_HORA + ", " +
                "c." + DatabaseHelper.COL_CITA_ESTADO + " " +
                "FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "ON c." + DatabaseHelper.COL_USUARIO_ID + " = u." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE c." + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = ? " +
                "ORDER BY c." + DatabaseHelper.COL_CITA_FECHA + " ASC, c." + DatabaseHelper.COL_CITA_HORA + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idProfesionalLocal)});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long idCita = cursor.getLong(0);
                    String nombrePaciente = "Paciente: " + cursor.getString(1);
                    String fechaHora = cursor.getString(2) + " - " + cursor.getString(3);
                    String estado = "Estado: " + cursor.getString(4);
                    listaAgenda.add(new CitaPaciente(idCita, nombrePaciente, fechaHora, estado));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }

    // --- MODELO ---
    public static class CitaPaciente {
        long idCita;
        String paciente, fechaHora, estado;

        // Orden de variables ajustado para que coincida con tu new CitaPaciente(...)
        public CitaPaciente(long idCita, String paciente, String fechaHora, String estado) {
            this.idCita = idCita;
            this.paciente = paciente;
            this.fechaHora = fechaHora;
            this.estado = estado;
        }
    }

    // --- ADAPTADOR ---
    public static class AgendaAdapter extends RecyclerView.Adapter<AgendaAdapter.ViewHolder> {
        private List<CitaPaciente> citas;

        public AgendaAdapter(List<CitaPaciente> citas) {
            this.citas = citas;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita_profesional, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CitaPaciente cita = citas.get(position);

            // 1. Asignamos los textos a la tarjeta
            holder.tvPaciente.setText(cita.paciente);
            holder.tvFechaHora.setText(cita.fechaHora);
            holder.tvEstado.setText(cita.estado);

            // 2. Evento Click (Usando v.getContext() en lugar de Activity.this)
            holder.itemView.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(v.getContext(), DetalleCitaProfActivity.class);
                intent.putExtra("ID_CITA", cita.idCita);
                v.getContext().startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return citas.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvPaciente, tvFechaHora, tvEstado;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvPaciente = itemView.findViewById(R.id.tv_item_cita_paciente);
                tvFechaHora = itemView.findViewById(R.id.tv_item_cita_prof_fecha_hora);
                tvEstado = itemView.findViewById(R.id.tv_item_cita_prof_estado);
            }
        }
    }
}
