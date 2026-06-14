package com.movil.citasmedicasapp.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // --- Configuración de la Base de Datos ---
    private static final String DATABASE_NAME = "CitasMedicasApp.db";
    private static final int DATABASE_VERSION = 1;

    // --- Constantes de Tablas y Columnas ---

    // 1. Tabla USUARIOS (Central)
    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COL_USUARIO_ID = "id_usuario_local";
    public static final String COL_USUARIO_AUTH0_SUB = "auth0_sub";
    public static final String COL_USUARIO_NOMBRE = "nombre";
    public static final String COL_USUARIO_EMAIL = "email";
    public static final String COL_USUARIO_TELEFONO = "telefono";
    public static final String COL_USUARIO_ROL = "rol";
    public static final String COL_USUARIO_FECHA_CREACION = "fecha_creacion";
    public static final String COL_USUARIO_ES_ACTIVO = "es_activo";

    // 2. Tabla PACIENTES
    public static final String TABLE_PACIENTES = "pacientes";
    public static final String COL_PACIENTE_ID = "id_paciente";
    // FK -> id_usuario_local
    public static final String COL_PACIENTE_DIRECCION = "direccion_casa";
    public static final String COL_PACIENTE_LAT = "latitud";
    public static final String COL_PACIENTE_LNG = "longitud";
    public static final String COL_PACIENTE_DATOS_EXTRA = "datos_medicos_extra";

    // 3. Tabla PROFESIONALES
    public static final String TABLE_PROFESIONALES = "profesionales";
    public static final String COL_PROFESIONAL_ID = "id_profesional";
    // FK -> id_usuario_local
    public static final String COL_PROFESIONAL_ESPECIALIDAD = "especialidad";
    public static final String COL_PROFESIONAL_TIPO_ATENCION = "tipo_atencion";

    // 4. Tabla HORARIOS_DISPONIBILIDAD (Plantilla del Profesional)
    public static final String TABLE_HORARIOS = "horarios_disponibilidad";
    public static final String COL_HORARIO_ID = "id_horario";
    // FK -> id_profesional
    public static final String COL_HORARIO_DIA = "dia_semana";
    public static final String COL_HORARIO_INICIO = "hora_inicio";
    public static final String COL_HORARIO_FIN = "hora_fin";

    // 5. Tabla CITAS_MEDICAS

    public static final String TABLE_CITAS_MEDICAS = "citas_medicas";
    public static final String COL_CITA_ID = "id_cita";
    public static final String COL_CITA_PROFESIONAL_ID = "id_profesional";
    public static final String COL_CITA_FECHA = "fecha";
    public static final String COL_CITA_HORA = "hora";
    public static final String COL_CITA_ESTADO = "estado";
    // FK -> id_paciente, id_profesional
    public static final String COL_CITA_FECHA_HORA = "fecha_hora_programada";
    public static final String COL_CITA_COSTO = "costo";
    public static final String COL_CITA_DIR_ATENCION = "direccion_atencion";
    public static final String COL_CITA_LAT_ATENCION = "latitud_atencion";
    public static final String COL_CITA_LNG_ATENCION = "longitud_atencion";
    public static final String COL_CITA_FECHA_CREACION = "fecha_creacion";
    public static final String COL_CITA_ELIMINADO = "eliminado";

    // 6. Tabla PRESCRIPCIONES (La Receta)
    public static final String TABLE_PRESCRIPCIONES = "prescripciones";
    public static final String COL_PRESCRIPCION_ID = "id_prescripcion";
    // FK -> id_cita
    public static final String COL_PRESCRIPCION_MEDICAMENTO = "medicamento";
    public static final String COL_PRESCRIPCION_DOSIS = "dosis";
    public static final String COL_PRESCRIPCION_FRECUENCIA = "frecuencia";
    public static final String COL_PRESCRIPCION_DURACION = "duracion";
    public static final String COL_PRESCRIPCION_OBSERVACIONES = "observaciones";



    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE_USUARIOS = "CREATE TABLE " + TABLE_USUARIOS + "("
                + COL_USUARIO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USUARIO_AUTH0_SUB + " TEXT UNIQUE,"
                + COL_USUARIO_NOMBRE + " TEXT,"
                + COL_USUARIO_EMAIL + " TEXT UNIQUE,"
                + COL_USUARIO_TELEFONO + " TEXT,"
                + COL_USUARIO_ROL + " TEXT,"
                + COL_USUARIO_FECHA_CREACION + " TEXT,"
                + COL_USUARIO_ES_ACTIVO + " INTEGER DEFAULT 1"
                + ")";

        String CREATE_TABLE_PACIENTES = "CREATE TABLE " + TABLE_PACIENTES + "("
                + COL_PACIENTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USUARIO_ID + " INTEGER,"
                + COL_PACIENTE_DIRECCION + " TEXT,"
                + COL_PACIENTE_LAT + " REAL,"
                + COL_PACIENTE_LNG + " REAL,"
                + COL_PACIENTE_DATOS_EXTRA + " TEXT,"
                + "FOREIGN KEY(" + COL_USUARIO_ID + ") REFERENCES " + TABLE_USUARIOS + "(" + COL_USUARIO_ID + ") ON DELETE CASCADE"
                + ")";

        String CREATE_TABLE_PROFESIONALES = "CREATE TABLE " + TABLE_PROFESIONALES + "("
                + COL_PROFESIONAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USUARIO_ID + " INTEGER,"
                + COL_PROFESIONAL_ESPECIALIDAD + " TEXT,"
                + COL_PROFESIONAL_TIPO_ATENCION + " TEXT,"
                + "FOREIGN KEY(" + COL_USUARIO_ID + ") REFERENCES " + TABLE_USUARIOS + "(" + COL_USUARIO_ID + ") ON DELETE CASCADE"
                + ")";

        String CREATE_TABLE_HORARIOS = "CREATE TABLE " + TABLE_HORARIOS + "("
                + COL_HORARIO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PROFESIONAL_ID + " INTEGER,"
                + COL_HORARIO_DIA + " TEXT,"
                + COL_HORARIO_INICIO + " TEXT,"
                + COL_HORARIO_FIN + " TEXT,"
                + "FOREIGN KEY(" + COL_PROFESIONAL_ID + ") REFERENCES " + TABLE_PROFESIONALES + "(" + COL_PROFESIONAL_ID + ") ON DELETE CASCADE"
                + ")";

        String CREATE_TABLE_CITAS =
                "CREATE TABLE " + TABLE_CITAS_MEDICAS + " (" +
                        COL_CITA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USUARIO_ID + " INTEGER, " + // ID del Paciente
                        COL_CITA_PROFESIONAL_ID + " INTEGER, " + // ID del Médico
                        COL_CITA_FECHA + " TEXT, " +
                        COL_CITA_HORA + " TEXT, " +
                        COL_CITA_ESTADO + " TEXT, " +
                        "FOREIGN KEY(" + COL_USUARIO_ID + ") REFERENCES " + TABLE_USUARIOS + "(" + COL_USUARIO_ID + "), " +
                        "FOREIGN KEY(" + COL_CITA_PROFESIONAL_ID + ") REFERENCES " + TABLE_USUARIOS + "(" + COL_USUARIO_ID + ")" +
                        ")";

        String CREATE_TABLE_PRESCRIPCIONES = "CREATE TABLE " + TABLE_PRESCRIPCIONES + "("
                + COL_PRESCRIPCION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_CITA_ID + " INTEGER,"
                + COL_PRESCRIPCION_MEDICAMENTO + " TEXT,"
                + COL_PRESCRIPCION_DOSIS + " TEXT,"
                + COL_PRESCRIPCION_FRECUENCIA + " TEXT,"
                + COL_PRESCRIPCION_DURACION + " TEXT,"
                + COL_PRESCRIPCION_OBSERVACIONES + " TEXT,"
                + "FOREIGN KEY(" + COL_CITA_ID + ") REFERENCES " + TABLE_CITAS_MEDICAS + "(" + COL_CITA_ID + ") ON DELETE CASCADE"
                + ")";

        db.execSQL(CREATE_TABLE_USUARIOS);
        db.execSQL(CREATE_TABLE_PACIENTES);
        db.execSQL(CREATE_TABLE_PROFESIONALES);
        db.execSQL(CREATE_TABLE_HORARIOS);
        db.execSQL(CREATE_TABLE_CITAS);
        db.execSQL(CREATE_TABLE_PRESCRIPCIONES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRESCRIPCIONES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CITAS_MEDICAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HORARIOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROFESIONALES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PACIENTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);

        onCreate(db);
    }
}
