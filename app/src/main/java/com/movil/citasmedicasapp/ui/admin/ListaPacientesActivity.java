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

public class ListaPacientesActivity extends AppCompatActivity {

    private RecyclerView rvPacientes;
    private PacienteAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<PacienteAdmin> listaPacientes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_pacientes);

        dbHelper = new DatabaseHelper(this);
        listaPacientes = new ArrayList<>();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_lista_pacientes);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvPacientes = findViewById(R.id.rv_pacientes);
        rvPacientes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PacienteAdapter(listaPacientes);
        rvPacientes.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPacientes();
    }

    private void cargarPacientes() {
        listaPacientes.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT " + DatabaseHelper.COL_USUARIO_ID + ", " +
                DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                DatabaseHelper.COL_USUARIO_EMAIL + ", " +
                DatabaseHelper.COL_USUARIO_TELEFONO + ", " +
                DatabaseHelper.COL_USUARIO_ES_ACTIVO + " " +
                "FROM " + DatabaseHelper.TABLE_USUARIOS + " " +
                "WHERE " + DatabaseHelper.COL_USUARIO_ROL + " = 'PACIENTE'";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(0);
                    String nombre = cursor.getString(1) != null ? cursor.getString(1) : "Sin nombre";
                    String email = cursor.getString(2);
                    String telefono = cursor.getString(3) != null ? cursor.getString(3) : "Sin teléfono";
                    int esActivo = cursor.getInt(4);

                    listaPacientes.add(new PacienteAdmin(id, nombre, email, telefono, esActivo));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        adapter.notifyDataSetChanged();
    }

    private void confirmarCambioEstado(PacienteAdmin pac) {
        int nuevoEstado = (pac.esActivo == 1) ? 0 : 1;
        String accion = (pac.esActivo == 1) ? "Suspender" : "Reactivar";

        new AlertDialog.Builder(this)
                .setTitle("¿" + accion + " Paciente?")
                .setMessage("¿Deseas " + accion.toLowerCase() + " la cuenta de " + pac.nombre + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.COL_USUARIO_ES_ACTIVO, nuevoEstado);

                    db.update(DatabaseHelper.TABLE_USUARIOS, values, DatabaseHelper.COL_USUARIO_ID + "=?", new String[]{String.valueOf(pac.idUsuario)});
                    db.close();

                    Toast.makeText(this, "Paciente " + (nuevoEstado == 1 ? "reactivado" : "suspendido"), Toast.LENGTH_SHORT).show();
                    cargarPacientes();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // --- MODELO ---
    public static class PacienteAdmin {
        long idUsuario;
        String nombre, email, telefono;
        int esActivo;

        public PacienteAdmin(long idUsuario, String nombre, String email, String telefono, int esActivo) {
            this.idUsuario = idUsuario;
            this.nombre = nombre;
            this.email = email;
            this.telefono = telefono;
            this.esActivo = esActivo;
        }
    }

    // --- ADAPTADOR ---
    public class PacienteAdapter extends RecyclerView.Adapter<PacienteAdapter.ViewHolder> {
        private List<PacienteAdmin> pacientes;

        public PacienteAdapter(List<PacienteAdmin> pacientes) {
            this.pacientes = pacientes;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_paciente_admin, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PacienteAdmin pac = pacientes.get(position);

            String nombreMostrar = pac.nombre;
            if (pac.esActivo == 0) {
                nombreMostrar += " (SUSPENDIDO)";
                holder.tvNombre.setTextColor(android.graphics.Color.RED); // Toque visual extra
            } else {
                holder.tvNombre.setTextColor(android.graphics.Color.WHITE);
            }

            holder.tvNombre.setText(nombreMostrar);
            holder.tvEmail.setText(pac.email);
            holder.tvTelefono.setText("Tel: " + pac.telefono);

            holder.itemView.setOnClickListener(v -> confirmarCambioEstado(pac));
        }

        @Override
        public int getItemCount() {
            return pacientes.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvEmail, tvTelefono;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombre = itemView.findViewById(R.id.tv_item_pac_nombre);
                tvEmail = itemView.findViewById(R.id.tv_item_pac_email);
                tvTelefono = itemView.findViewById(R.id.tv_item_pac_telefono);
            }
        }
    }
}