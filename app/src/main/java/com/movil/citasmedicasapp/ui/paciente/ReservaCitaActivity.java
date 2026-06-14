package com.movil.citasmedicasapp.ui.paciente;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.movil.citasmedicasapp.R;
import com.movil.citasmedicasapp.data.local.DatabaseHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ReservaCitaActivity extends AppCompatActivity {

    private AutoCompleteTextView dropdownEspecialidad, dropdownProfesional, dropdownHora;
    private Button btnSeleccionarFecha, btnConfirmarReserva;
    private String fechaSeleccionada = "";

    private DatabaseHelper dbHelper;

    private List<String> listaEspecialidades = new ArrayList<>();
    private List<String> listaNombresProfesionales = new ArrayList<>();
    private List<Long> listaIdsProfesionales = new ArrayList<>();
    private long idProfesionalSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva_cita);

        dbHelper = new DatabaseHelper(this);

        dropdownEspecialidad = findViewById(R.id.dropdown_especialidad);
        dropdownProfesional = findViewById(R.id.dropdown_profesional);
        dropdownHora = findViewById(R.id.dropdown_hora);
        btnSeleccionarFecha = findViewById(R.id.btn_seleccionar_fecha);
        btnConfirmarReserva = findViewById(R.id.btn_confirmar_reserva);

        cargarEspecialidades();
        configurarHorarios();

        dropdownEspecialidad.setOnItemClickListener((parent, view, position, id) -> {
            String especialidadSeleccionada = listaEspecialidades.get(position);
            cargarProfesionalesPorEspecialidad(especialidadSeleccionada);
        });

        dropdownProfesional.setOnItemClickListener((parent, view, position, id) -> {
            idProfesionalSeleccionado = listaIdsProfesionales.get(position);
        });

        btnSeleccionarFecha.setOnClickListener(v -> mostrarSelectorDeFecha());
        btnConfirmarReserva.setOnClickListener(v -> confirmarReserva());

        android.widget.ImageView btnVolver = findViewById(R.id.btn_volver_reserva);
        if (btnVolver != null) {
            btnVolver.setOnClickListener(v -> finish());
        }
    }

    private void cargarEspecialidades() {
        listaEspecialidades.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT DISTINCT " + DatabaseHelper.COL_PROFESIONAL_ESPECIALIDAD +
                " FROM " + DatabaseHelper.TABLE_PROFESIONALES;

        Cursor cursor = db.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    listaEspecialidades.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();

        ArrayAdapter<String> adapterEsp = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, listaEspecialidades);
        dropdownEspecialidad.setAdapter(adapterEsp);
    }

    private void cargarProfesionalesPorEspecialidad(String especialidad) {
        listaNombresProfesionales.clear();
        listaIdsProfesionales.clear();
        dropdownProfesional.setText("");
        idProfesionalSeleccionado = -1;

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT u." + DatabaseHelper.COL_USUARIO_ID + ", u." + DatabaseHelper.COL_USUARIO_NOMBRE +
                " FROM " + DatabaseHelper.TABLE_USUARIOS + " u " +
                " INNER JOIN " + DatabaseHelper.TABLE_PROFESIONALES + " p " +
                " ON u." + DatabaseHelper.COL_USUARIO_ID + " = p." + DatabaseHelper.COL_USUARIO_ID +
                " WHERE p." + DatabaseHelper.COL_PROFESIONAL_ESPECIALIDAD + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{especialidad});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    listaIdsProfesionales.add(cursor.getLong(0));
                    listaNombresProfesionales.add("Dr./Lic. " + cursor.getString(1));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();

        ArrayAdapter<String> adapterProf = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, listaNombresProfesionales);
        dropdownProfesional.setAdapter(adapterProf);
    }

    private void configurarHorarios() {
        String[] horas = {"08:00 AM", "09:30 AM", "11:00 AM", "02:00 PM", "04:30 PM"};
        ArrayAdapter<String> adapterHora = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, horas);
        dropdownHora.setAdapter(adapterHora);
    }

    private void mostrarSelectorDeFecha() {
        final Calendar calendario = Calendar.getInstance();
        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    fechaSeleccionada = year + "-" + String.format("%02d", (monthOfYear + 1)) + "-" + String.format("%02d", dayOfMonth);
                    btnSeleccionarFecha.setText("Fecha: " + fechaSeleccionada);
                }, anio, mes, dia);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void confirmarReserva() {
        String hora = dropdownHora.getText().toString();

        if (idProfesionalSeleccionado == -1 || fechaSeleccionada.isEmpty() || hora.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        android.content.SharedPreferences prefs = getSharedPreferences("MiSesion", MODE_PRIVATE);
        long idPaciente = prefs.getLong("id_usuario_activo", -1);

        if (idPaciente == -1) {
            Toast.makeText(this, "Error: La sesión expiró", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String queryValidacion = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_CITAS_MEDICAS +
                " WHERE " + DatabaseHelper.COL_CITA_PROFESIONAL_ID + " = ? AND " +
                DatabaseHelper.COL_CITA_FECHA + " = ? AND " +
                DatabaseHelper.COL_CITA_HORA + " = ?";

        Cursor cursorValidacion = db.rawQuery(queryValidacion, new String[]{String.valueOf(idProfesionalSeleccionado), fechaSeleccionada, hora});

        if (cursorValidacion != null && cursorValidacion.moveToFirst()) {
            if (cursorValidacion.getInt(0) > 0) {
                Toast.makeText(this, "Lo sentimos, el médico ya tiene una cita en ese horario. Por favor elige otro.", Toast.LENGTH_LONG).show();
                cursorValidacion.close();
                db.close();
                return;
            }
            cursorValidacion.close();
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USUARIO_ID, idPaciente);
        values.put(DatabaseHelper.COL_CITA_PROFESIONAL_ID, idProfesionalSeleccionado);
        values.put(DatabaseHelper.COL_CITA_FECHA, fechaSeleccionada);
        values.put(DatabaseHelper.COL_CITA_HORA, hora);
        values.put(DatabaseHelper.COL_CITA_ESTADO, "PENDIENTE");

        long resultado = db.insert(DatabaseHelper.TABLE_CITAS_MEDICAS, null, values);
        db.close();

        if (resultado != -1) {
            Toast.makeText(this, "¡Cita solicitada a domicilio con éxito!", Toast.LENGTH_LONG).show();

            // --- 2. LANZAMOS LA NOTIFICACIÓN DEL SISTEMA ---
            enviarNotificacionLocal(dropdownProfesional.getText().toString(), fechaSeleccionada + " " + hora);

            finish();
        } else {
            Toast.makeText(this, "Error al agendar la cita", Toast.LENGTH_SHORT).show();
        }
    }

    private void enviarNotificacionLocal(String nombreMedico, String fechaHoraStr) {
        String canalId = "canal_citas_medicas";
        String canalNombre = "Notificaciones de Citas";
        android.app.NotificationManager notificationManager = (android.app.NotificationManager) getSystemService(android.content.Context.NOTIFICATION_SERVICE);

        // A partir de Android 8.0 (Oreo) es obligatorio crear un "Canal de Notificación"
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationChannel canal = new android.app.NotificationChannel(
                    canalId, canalNombre, android.app.NotificationManager.IMPORTANCE_HIGH);
            canal.setDescription("Avisos de reservas médicas");
            notificationManager.createNotificationChannel(canal);
        }

        // NOtificaion de la parte de arriba
        androidx.core.app.NotificationCompat.Builder builder = new androidx.core.app.NotificationCompat.Builder(this, canalId)
                .setSmallIcon(android.R.drawable.ic_menu_today) // Icono por defecto de calendario de Android
                .setContentTitle("¡Cita Confirmada! 🩺")
                .setContentText("Tu reserva con " + nombreMedico + " está lista.")
                .setStyle(new androidx.core.app.NotificationCompat.BigTextStyle()
                        .bigText("Tu reserva a domicilio con " + nombreMedico + " para el " + fechaHoraStr + " ha sido registrada en el sistema. ¡Te esperamos!"))
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // Disparamos la notificación
        notificationManager.notify(1, builder.build());
    }
}