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

import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ListaProfesionalesActivity extends AppCompatActivity {

    private RecyclerView rvProfesionales;
    private ProfesionalAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Profesional> listaProfesionales;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_profesionales);

        dbHelper = new DatabaseHelper(this);

        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar_lista_profesionales);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        com.google.android.material.floatingactionbutton.FloatingActionButton fabAgregar = findViewById(R.id.fab_agregar_profesional);
        if (fabAgregar != null) {
            fabAgregar.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(ListaProfesionalesActivity.this, AltaProfesionalActivity.class);
                startActivity(intent);
            });
        }

        listaProfesionales = new ArrayList<>();

        rvProfesionales = findViewById(R.id.rv_profesionales);
        if (rvProfesionales != null) {
            rvProfesionales.setLayoutManager(new LinearLayoutManager(this));
            adapter = new ProfesionalAdapter(listaProfesionales);
            rvProfesionales.setAdapter(adapter);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarProfesionales();
    }

    private void cargarProfesionales() {
        listaProfesionales.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT u." + DatabaseHelper.COL_USUARIO_ID + ", " +
                "u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", " +
                "u." + DatabaseHelper.COL_USUARIO_EMAIL + ", " +
                "p." + DatabaseHelper.COL_PROFESIONAL_ESPECIALIDAD + ", " +
                "u." + DatabaseHelper.COL_USUARIO_ES_ACTIVO + " " +
                "FROM " + DatabaseHelper.TABLE_USUARIOS + " u " +
                "INNER JOIN " + DatabaseHelper.TABLE_PROFESIONALES + " p " +
                "ON u." + DatabaseHelper.COL_USUARIO_ID + " = p." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE u." + DatabaseHelper.COL_USUARIO_ROL + " = 'PROFESIONAL'";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    long idUsuario = cursor.getLong(0);
                    String nombre = cursor.getString(1);
                    String email = cursor.getString(2);
                    String especialidad = cursor.getString(3);
                    int esActivo = cursor.getInt(4);

                    listaProfesionales.add(new Profesional(idUsuario, nombre, email, especialidad, esActivo));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    // --- ACCIONES CRUD ---

    private void mostrarOpcionesCRUD(Profesional prof) {
        String textoEstado = (prof.esActivo == 1) ? "Suspender / Desactivar" : "Reactivar Profesional";
        CharSequence[] opciones = {"Editar Especialidad", textoEstado};

        new AlertDialog.Builder(this)
                .setTitle("Opciones para " + prof.nombre)
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoEditar(prof);
                    } else if (which == 1) {
                        cambiarEstadoProfesional(prof);
                    }
                })
                .show();
    }

    private void mostrarDialogoEditar(Profesional prof) {
        String[] especialidadesValidas = {
                "Medicina General", "Cardiología", "Dermatología", "Ginecología",
                "Neurología", "Pediatría", "Psicología", "Traumatología"
        };

        int posicionActual = -1;
        for (int i = 0; i < especialidadesValidas.length; i++) {
            if (especialidadesValidas[i].equals(prof.especialidad)) {
                posicionActual = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Seleccionar Especialidad")
                .setSingleChoiceItems(especialidadesValidas, posicionActual, (dialog, which) -> {
                    String nuevaEspecialidad = especialidadesValidas[which];

                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.COL_PROFESIONAL_ESPECIALIDAD, nuevaEspecialidad);

                    db.update(DatabaseHelper.TABLE_PROFESIONALES, values, DatabaseHelper.COL_USUARIO_ID + "=?", new String[]{String.valueOf(prof.idUsuario)});
                    db.close();

                    Toast.makeText(this, "Especialidad actualizada a " + nuevaEspecialidad, Toast.LENGTH_SHORT).show();
                    cargarProfesionales();
                    dialog.dismiss();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cambiarEstadoProfesional(Profesional prof) {
        int nuevoEstado = (prof.esActivo == 1) ? 0 : 1;
        String accion = (prof.esActivo == 1) ? "desactivar" : "reactivar";

        new AlertDialog.Builder(this)
                .setTitle("¿" + accion.substring(0, 1).toUpperCase() + accion.substring(1) + "?")
                .setMessage("¿Estás seguro de " + accion + " al Dr./Lic. " + prof.nombre + " en el sistema?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    ContentValues values = new ContentValues();
                    values.put(DatabaseHelper.COL_USUARIO_ES_ACTIVO, nuevoEstado);

                    db.update(DatabaseHelper.TABLE_USUARIOS, values, DatabaseHelper.COL_USUARIO_ID + "=?", new String[]{String.valueOf(prof.idUsuario)});
                    db.close();

                    Toast.makeText(this, "Profesional " + (nuevoEstado == 1 ? "reactivado" : "desactivado"), Toast.LENGTH_SHORT).show();
                    cargarProfesionales();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // --- MODELO ---
    public static class Profesional {
        long idUsuario;
        String nombre, email, especialidad;
        int esActivo;

        public Profesional(long idUsuario, String nombre, String email, String especialidad, int esActivo) {
            this.idUsuario = idUsuario;
            this.nombre = nombre;
            this.email = email;
            this.especialidad = especialidad;
            this.esActivo = esActivo;
        }
    }

    // --- ADAPTADOR ---
    public class ProfesionalAdapter extends RecyclerView.Adapter<ProfesionalAdapter.ViewHolder> {
        private List<Profesional> profesionales;

        public ProfesionalAdapter(List<Profesional> profesionales) {
            this.profesionales = profesionales;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_profesional, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Profesional prof = profesionales.get(position);

            String nombreMostrar = prof.nombre;
            if (prof.esActivo == 0) {
                nombreMostrar += " (INACTIVO)";
            }

            holder.tvNombre.setText(nombreMostrar);
            holder.tvEmail.setText(prof.email);
            holder.tvEspecialidad.setText(prof.especialidad);

            holder.itemView.setOnClickListener(v -> mostrarOpcionesCRUD(prof));
        }

        @Override
        public int getItemCount() {
            return profesionales.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvEmail, tvEspecialidad;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombre = itemView.findViewById(R.id.tv_item_nombre);
                tvEmail = itemView.findViewById(R.id.tv_item_email);
                tvEspecialidad = itemView.findViewById(R.id.tv_item_especialidad);
            }
        }
    }
}