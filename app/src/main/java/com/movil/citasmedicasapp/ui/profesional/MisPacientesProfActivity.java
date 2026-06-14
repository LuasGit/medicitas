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

public class MisPacientesProfActivity extends AppCompatActivity {

    private RecyclerView rvMisPacientes;
    private PacienteProfAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<PacienteProf> listaPacientes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_pacientes_prof);

        dbHelper = new DatabaseHelper(this);
        listaPacientes = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_mis_pacientes_prof);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvMisPacientes = findViewById(R.id.rv_mis_pacientes_prof);
        rvMisPacientes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PacienteProfAdapter(listaPacientes);
        rvMisPacientes.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarCarteraPacientes();
    }

    private void cargarCarteraPacientes() {
        listaPacientes.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        long idProfesionalLocal = prefs.getLong("id_usuario_activo", -1);

        if (idProfesionalLocal == -1) {
            db.close();
            return;
        }

        // SELECT DISTINCT para asegurar que cada paciente salga solo una vez, incluso si tuvo 5 citas
        String query = "SELECT DISTINCT u." + DatabaseHelper.COL_USUARIO_ID + ", " +
                "u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "u." + DatabaseHelper.COL_USUARIO_EMAIL + ", " +
                "u." + DatabaseHelper.COL_USUARIO_TELEFONO + " " +
                "FROM " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "INNER JOIN " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "ON u." + DatabaseHelper.COL_USUARIO_ID + " = c." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE c." + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = ? " +
                "ORDER BY u." + DatabaseHelper.COL_USUARIO_NOMBRE + " ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idProfesionalLocal)});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(0);
                    String nombre = cursor.getString(1);
                    String email = cursor.getString(2);
                    String telefono = cursor.getString(3);
                    listaPacientes.add(new PacienteProf(id, nombre, email, telefono));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }

    // --- MODELO ---
    public static class PacienteProf {
        long idUsuario;
        String nombre, email, telefono;

        public PacienteProf(long idUsuario, String nombre, String email, String telefono) {
            this.idUsuario = idUsuario;
            this.nombre = nombre;
            this.email = email;
            this.telefono = telefono;
        }
    }

    // --- ADAPTADOR ---
    public static class PacienteProfAdapter extends RecyclerView.Adapter<PacienteProfAdapter.ViewHolder> {
        private List<PacienteProf> pacientes;

        public PacienteProfAdapter(List<PacienteProf> pacientes) {
            this.pacientes = pacientes;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_paciente_prof, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PacienteProf pac = pacientes.get(position);
            holder.tvNombre.setText(pac.nombre);
            holder.tvEmail.setText(pac.email);

            String tel = pac.telefono != null ? pac.telefono : "Sin número";
            holder.tvTelefono.setText(tel);

            holder.tvTelefono.setOnClickListener(v -> {
                if (!tel.equals("Sin número")) {
                    String numeroLimpio = tel.replace(" ", "").replace("+591", "");
                    android.content.Intent intentLlamada = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                    intentLlamada.setData(android.net.Uri.parse("tel:+591" + numeroLimpio));
                    v.getContext().startActivity(intentLlamada);
                }
            });
        }

        @Override
        public int getItemCount() {
            return pacientes.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvEmail, tvTelefono;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombre = itemView.findViewById(R.id.tv_item_mispac_nombre);
                tvEmail = itemView.findViewById(R.id.tv_item_mispac_email);
                tvTelefono = itemView.findViewById(R.id.tv_item_mispac_telefono);
            }
        }
    }
}