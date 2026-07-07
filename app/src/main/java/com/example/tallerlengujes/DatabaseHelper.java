package com.example.tallerlengujes;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "encuestas.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creamos las tablas usando los strings del contrato
        db.execSQL(SurveyContract.SQL_CREATE_PREGUNTAS);
        db.execSQL(SurveyContract.SQL_CREATE_RESPUESTAS);

        // --- INSERCIÓN AUTOMÁTICA DE PREGUNTAS ---
        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
                " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
                SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (1, '¿Cómo califica la atención recibida?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
                " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
                SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (2, '¿Recomendaría nuestro servicio a otros?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
                " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
                SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (3, '¿El tiempo de espera fue el adecuado?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
                " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
                SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (4, 'Deje sus comentarios o sugerencias:')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(SurveyContract.SQL_DELETE_RESPUESTAS);
        db.execSQL(SurveyContract.SQL_DELETE_PREGUNTAS);
        onCreate(db);
    }
}