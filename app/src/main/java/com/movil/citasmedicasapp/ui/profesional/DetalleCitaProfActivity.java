package com.movil.citasmedicasapp.ui.profesional;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

public class DetalleCitaProfActivity extends AppCompatActivity {

    private long idCita;
    private DatabaseHelper dbHelper;
    private TextView tvNombre, tvTelefono, tvDireccion, tvAlergias, tvEstado;
    private Button btnConfirmar, btnCompletar;

    private String nombrePaciente = "el paciente";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_cita_prof);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        dbHelper = new DatabaseHelper(this);
        idCita = getIntent().getLongExtra("ID_CITA", -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_detalle_cita_prof);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvNombre = findViewById(R.id.tv_det_nombre);
        tvTelefono = findViewById(R.id.tv_det_telefono);
        tvDireccion = findViewById(R.id.tv_det_direccion);
        tvAlergias = findViewById(R.id.tv_det_alergias);
        tvEstado = findViewById(R.id.tv_det_estado);
        btnConfirmar = findViewById(R.id.btn_det_confirmar);
        btnCompletar = findViewById(R.id.btn_det_completar);

        cargarDatosCita();

        btnConfirmar.setOnClickListener(v -> cambiarEstado("CONFIRMADA"));
        btnCompletar.setOnClickListener(v -> mostrarDialogoReceta());
    }

    private void cargarDatosCita() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT u." + DatabaseHelper.COL_USUARIO_NOMBRE + ", u." + DatabaseHelper.COL_USUARIO_TELEFONO +
                ", p." + DatabaseHelper.COL_PACIENTE_DIRECCION + ", p." + DatabaseHelper.COL_PACIENTE_DATOS_EXTRA +
                ", c." + DatabaseHelper.COL_CITA_ESTADO + " " +
                "FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_USUARIOS + " u ON c." + DatabaseHelper.COL_USUARIO_ID + " = u." + DatabaseHelper.COL_USUARIO_ID + " " +
                "INNER JOIN " + DatabaseHelper.TABLE_PACIENTES + " p ON u." + DatabaseHelper.COL_USUARIO_ID + " = p." + DatabaseHelper.COL_USUARIO_ID + " " +
                "WHERE c." + DatabaseHelper.COL_CITA_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(idCita)});
        if (cursor != null && cursor.moveToFirst()) {
            // Guardamos el nombre real para usarlo en la notificación luego
            nombrePaciente = cursor.getString(0);

            tvNombre.setText("Paciente: " + nombrePaciente);
            tvTelefono.setText(cursor.getString(1));

            String telefonoPaciente = cursor.getString(1);
            tvTelefono.setOnClickListener(v -> {
                if (telefonoPaciente != null && !telefonoPaciente.isEmpty()) {
                    String numeroLimpio = telefonoPaciente.replace(" ", "").replace("+591", "");
                    android.content.Intent intentLlamada = new android.content.Intent(android.content.Intent.ACTION_DIAL);
                    intentLlamada.setData(android.net.Uri.parse("tel:+591" + numeroLimpio));
                    startActivity(intentLlamada);
                }
            });
            tvDireccion.setText(cursor.getString(2));

            String extra = cursor.getString(3);
            tvAlergias.setText(extra != null && !extra.isEmpty() ? extra : "Ninguna registrada");

            String estado = cursor.getString(4);
            tvEstado.setText("Estado Actual: " + estado);

            if(estado.equals("CONFIRMADA")) btnConfirmar.setVisibility(View.GONE);
            if(estado.equals("COMPLETADA") || estado.equals("CANCELADA")) {
                btnConfirmar.setVisibility(View.GONE);
                btnCompletar.setVisibility(View.GONE);
            }
            cursor.close();
        }
        db.close();
    }

    private void cambiarEstado(String nuevoEstado) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CITA_ESTADO, nuevoEstado);
        db.update(DatabaseHelper.TABLE_CITAS_MEDICAS, values, DatabaseHelper.COL_CITA_ID + "=?", new String[]{String.valueOf(idCita)});
        db.close();

        Toast.makeText(this, "Cita " + nuevoEstado, Toast.LENGTH_SHORT).show();
        cargarDatosCita();
    }

    private void mostrarDialogoReceta() {
        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_receta, null);

        com.google.android.material.textfield.TextInputEditText etMedicamento = view.findViewById(R.id.et_receta_medicamento);
        com.google.android.material.textfield.TextInputEditText etDosis = view.findViewById(R.id.et_receta_dosis);
        com.google.android.material.textfield.TextInputEditText etFrecuencia = view.findViewById(R.id.et_receta_frecuencia);
        com.google.android.material.textfield.TextInputEditText etDuracion = view.findViewById(R.id.et_receta_duracion);
        com.google.android.material.textfield.TextInputEditText etObservaciones = view.findViewById(R.id.et_receta_observaciones);

        android.widget.Button btnCancelar = view.findViewById(R.id.btn_receta_cancelar);
        android.widget.Button btnGuardar = view.findViewById(R.id.btn_receta_guardar);

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create();

        btnCancelar.setOnClickListener(v -> {
            dialog.dismiss();
            cambiarEstado("COMPLETADA");
        });

        btnGuardar.setOnClickListener(v -> {
            String med = etMedicamento.getText().toString().trim();
            String dos = etDosis.getText().toString().trim();
            String frec = etFrecuencia.getText().toString().trim();
            String dur = etDuracion.getText().toString().trim();
            String obs = etObservaciones.getText().toString().trim();

            if (med.isEmpty()) {
                android.widget.Toast.makeText(this, "Debe ingresar al menos el nombre del medicamento", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            android.content.ContentValues values = new android.content.ContentValues();

            values.put("id_cita", idCita);
            values.put(DatabaseHelper.COL_PRESCRIPCION_MEDICAMENTO, med);
            values.put(DatabaseHelper.COL_PRESCRIPCION_DOSIS, dos);
            values.put(DatabaseHelper.COL_PRESCRIPCION_FRECUENCIA, frec);
            values.put(DatabaseHelper.COL_PRESCRIPCION_DURACION, dur);
            values.put(DatabaseHelper.COL_PRESCRIPCION_OBSERVACIONES, obs);

            db.insert(DatabaseHelper.TABLE_PRESCRIPCIONES, null, values);
            db.close();

            dialog.dismiss();
            android.widget.Toast.makeText(this, "Receta médica emitida exitosamente", android.widget.Toast.LENGTH_SHORT).show();
            cambiarEstado("COMPLETADA");

            enviarNotificacionMedico(nombrePaciente);
        });

        dialog.show();
    }

    private void enviarNotificacionMedico(String paciente) {
        String canalId = "canal_medico";
        String canalNombre = "Avisos Clínicos";
        android.app.NotificationManager notificationManager = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel canal = new android.app.NotificationChannel(
                    canalId, canalNombre, android.app.NotificationManager.IMPORTANCE_HIGH);
            canal.setDescription("Notificaciones de recetas e historial");
            notificationManager.createNotificationChannel(canal);
        }

        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(this, canalId)
                .setSmallIcon(android.R.drawable.ic_menu_save)
                .setContentTitle("Cita Finalizada ✅")
                .setContentText("Receta emitida para: " + paciente)
                .setStyle(new androidx.core.app.NotificationCompat.BigTextStyle()
                        .bigText("Se ha completado la cita y se ha guardado exitosamente la receta médica para " + paciente + " en el historial del sistema."))
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        notificationManager.notify(2, builder.build());
    }
}