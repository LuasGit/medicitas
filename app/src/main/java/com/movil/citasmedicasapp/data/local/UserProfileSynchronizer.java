package com.movil.citasmedicasapp.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.auth0.android.result.UserProfile;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UserProfileSynchronizer {

    private DatabaseHelper dbHelper;
    private Context context;

    public UserProfileSynchronizer(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    // Método para guardar el ID en la memoria del teléfono
    private void guardarSesionActiva(long idUsuario) {
        SharedPreferences prefs = context.getSharedPreferences("MiSesion", Context.MODE_PRIVATE);
        prefs.edit().putLong("id_usuario_activo", idUsuario).apply();
    }

    public String syncUser(UserProfile profile) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String auth0Sub = profile.getId();
        String email = profile.getEmail();
        String nombre = profile.getName();

        // 1. Verificamos si ya existe por AUTH0_SUB
        Cursor cursorSub = db.query(DatabaseHelper.TABLE_USUARIOS,
                new String[]{DatabaseHelper.COL_USUARIO_ID, DatabaseHelper.COL_USUARIO_ROL},
                DatabaseHelper.COL_USUARIO_AUTH0_SUB + "=?",
                new String[]{auth0Sub}, null, null, null);

        if (cursorSub != null && cursorSub.moveToFirst()) {
            int colId = cursorSub.getColumnIndex(DatabaseHelper.COL_USUARIO_ID);
            int colRol = cursorSub.getColumnIndex(DatabaseHelper.COL_USUARIO_ROL);

            long idGuardado = (colId != -1) ? cursorSub.getLong(colId) : -1;
            String rol = (colRol != -1) ? cursorSub.getString(colRol) : "PACIENTE";

            guardarSesionActiva(idGuardado); // <-- Guardamos su sesión

            cursorSub.close();
            db.close();
            return "EXISTING_" + rol;
        }
        if (cursorSub != null) cursorSub.close();

        // 2. Si es la primera vez que inicia sesión, buscamos por EMAIL
        Cursor cursorEmail = db.query(DatabaseHelper.TABLE_USUARIOS,
                new String[]{DatabaseHelper.COL_USUARIO_ID, DatabaseHelper.COL_USUARIO_ROL},
                DatabaseHelper.COL_USUARIO_EMAIL + "=?",
                new String[]{email}, null, null, null);

        if (cursorEmail != null && cursorEmail.moveToFirst()) {
            int colId = cursorEmail.getColumnIndex(DatabaseHelper.COL_USUARIO_ID);
            int colRol = cursorEmail.getColumnIndex(DatabaseHelper.COL_USUARIO_ROL);

            long idUsuario = (colId != -1) ? cursorEmail.getLong(colId) : -1;
            String rol = (colRol != -1) ? cursorEmail.getString(colRol) : "PROFESIONAL";

            cursorEmail.close();

            ContentValues updateValues = new ContentValues();
            updateValues.put(DatabaseHelper.COL_USUARIO_AUTH0_SUB, auth0Sub);
            db.update(DatabaseHelper.TABLE_USUARIOS, updateValues, DatabaseHelper.COL_USUARIO_ID + "=?", new String[]{String.valueOf(idUsuario)});

            guardarSesionActiva(idUsuario); // <-- Guardamos su sesión

            db.close();
            return "FIRST_LOGIN_" + rol;
        }
        if (cursorEmail != null) cursorEmail.close();

        // 3. Usuario totalmente nuevo
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USUARIO_AUTH0_SUB, auth0Sub);
        values.put(DatabaseHelper.COL_USUARIO_EMAIL, email);
        values.put(DatabaseHelper.COL_USUARIO_NOMBRE, nombre);
        values.put(DatabaseHelper.COL_USUARIO_ROL, "PACIENTE");
        values.put(DatabaseHelper.COL_USUARIO_FECHA_CREACION, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        values.put(DatabaseHelper.COL_USUARIO_ES_ACTIVO, 1);

        long idNuevoUsuario = db.insert(DatabaseHelper.TABLE_USUARIOS, null, values);
        guardarSesionActiva(idNuevoUsuario); // <-- Guardamos su sesión

        db.close();
        return (idNuevoUsuario != -1) ? "NEW_PACIENTE" : "ERROR";
    }
}