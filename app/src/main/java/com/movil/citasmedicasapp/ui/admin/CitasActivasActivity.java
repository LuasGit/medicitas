package com.movil.citasmedicasapp.ui.admin;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class CitasActivasActivity extends AppCompatActivity {

    private RecyclerView rvCitas;
    private CitaAdminAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<CitaGlobal> listaCitas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citas_activas);

        dbHelper = new DatabaseHelper(this);
        listaCitas = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_citas_activas);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvCitas = findViewById(R.id.rv_citas_activas);
        rvCitas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CitaAdminAdapter(listaCitas);
        rvCitas.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTodasLasCitas();
    }

    private void cargarTodasLasCitas() {
        listaCitas.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // DOBLE JOIN: Unimos la tabla de citas con la de usuarios DOS VECES (up = Paciente, um = Médico)
        String query = "SELECT c." + DatabaseHelper.COL_CITA_ID + ", " +
                "up." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "um." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "c." + DatabaseHelper.COL_CITA_FECHA + ", " +
                "c." + DatabaseHelper.COL_CITA_HORA + ", " +
                "c." + DatabaseHelper.COL_CITA_ESTADO + " " +
                "FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " up ON c." + DatabaseHelper.COL_USUARIO_ID + " = up." + DatabaseHelper.COL_USUARIO_ID + " " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " um ON c." + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = um." + DatabaseHelper.COL_USUARIO_ID + " " +
                "ORDER BY c." + DatabaseHelper.COL_CITA_ID + " DESC";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long idCita = cursor.getLong(0);
                    String paciente = cursor.getString(1);
                    String doctor = cursor.getString(2);
                    String fechaHora = cursor.getString(3) + " - " + cursor.getString(4);
                    String estado = cursor.getString(5);

                    listaCitas.add(new CitaGlobal(idCita, paciente, doctor, fechaHora, estado));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }

    private void confirmarCancelacionAdmin(CitaGlobal cita) {
        if (cita.estado.equals("CANCELADA") || cita.estado.equals("COMPLETADA")) {
            Toast.makeText(this, "Esta cita ya está " + cita.estado.toLowerCase(), Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Anular Cita")
                .setMessage("Como administrador, ¿deseas forzar la cancelación de esta cita entre " + cita.paciente + " y el Dr(a). " + cita.doctor + "?")
                .setPositiveButton("Sí, Anular", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.COL_CITA_ESTADO, "CANCELADA");

                    db.update(DatabaseHelper.TABLE_CITAS_MEDICAS, values, DatabaseHelper.COL_CITA_ID + "=?", new String[]{String.valueOf(cita.idCita)});
                    db.close();

                    Toast.makeText(this, "Cita anulada por el administrador", Toast.LENGTH_SHORT).show();
                    cargarTodasLasCitas();
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    // --- MODELO ---
    public static class CitaGlobal {
        long idCita;
        String paciente, doctor, fechaHora, estado;

        public CitaGlobal(long idCita, String paciente, String doctor, String fechaHora, String estado) {
            this.idCita = idCita;
            this.paciente = paciente;
            this.doctor = doctor;
            this.fechaHora = fechaHora;
            this.estado = estado;
        }
    }

    // --- ADAPTADOR ---
    public class CitaAdminAdapter extends RecyclerView.Adapter<CitaAdminAdapter.ViewHolder> {
        private List<CitaGlobal> citas;

        public CitaAdminAdapter(List<CitaGlobal> citas) {
            this.citas = citas;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cita_admin, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CitaGlobal cita = citas.get(position);

            holder.tvPaciente.setText(cita.paciente);
            holder.tvDoctor.setText("Dr./Lic. " + cita.doctor);
            holder.tvFechaHora.setText(cita.fechaHora);

            holder.tvEstado.setText(cita.estado);
            if(cita.estado.equals("CANCELADA")) holder.tvEstado.setTextColor(android.graphics.Color.RED);
            else if(cita.estado.equals("COMPLETADA")) holder.tvEstado.setTextColor(android.graphics.Color.GREEN);
            else holder.tvEstado.setTextColor(android.graphics.Color.parseColor("#21FCD9"));

            holder.itemView.setOnClickListener(v -> confirmarCancelacionAdmin(cita));
        }

        @Override
        public int getItemCount() {
            return citas.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvPaciente, tvDoctor, tvFechaHora, tvEstado;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvPaciente = itemView.findViewById(R.id.tv_admin_cita_paciente);
                tvDoctor = itemView.findViewById(R.id.tv_admin_cita_doctor);
                tvFechaHora = itemView.findViewById(R.id.tv_admin_cita_fecha_hora);
                tvEstado = itemView.findViewById(R.id.tv_admin_cita_estado);
            }
        }
    }
}