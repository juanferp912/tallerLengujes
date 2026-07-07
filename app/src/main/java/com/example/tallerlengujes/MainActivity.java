package com.example.tallerlengujes;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private LinearLayout contenedorPreguntas;
    private Button btnGuardar;
    private DatabaseHelper dbHelper;

    // Mapa para asociar el ID de la pregunta con su campo de texto
    private HashMap<Integer, EditText> mapaRespuestas = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar componentes
        contenedorPreguntas = findViewById(R.id.contenedor_preguntas);
        btnGuardar = findViewById(R.id.btn_guardar);
        dbHelper = new DatabaseHelper(this);

        // Cargar preguntas desde la base de datos
        cargarPreguntasDinamicas();

        // Configurar evento click del botón Guardar
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarEncuesta();
            }
        });

        // Configurar evento click del botón Ver Historial
        Button btnVerHistorial = findViewById(R.id.btn_ver_historial);
        btnVerHistorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navegar hacia la pantalla de HistorialActivity
                android.content.Intent intent = new android.content.Intent(MainActivity.this, HistorialActivity.class);
                startActivity(intent);
            }
        });
    }

    private void cargarPreguntasDinamicas() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] columnas = {
                SurveyContract.PreguntasEntry.COLUMN_ID_PREG,
                SurveyContract.PreguntasEntry.COLUMN_TEXTO
        };

        Cursor cursor = db.query(
                SurveyContract.PreguntasEntry.TABLE_NAME,
                columnas,
                null, null, null, null, null
        );

        while (cursor.moveToNext()) {
            // AQUÍ SE CORRIGIÓ: Se quitó el "SurveyContract." que estaba repetido
            int idPregunta = cursor.getInt(cursor.getColumnIndexOrThrow(SurveyContract.PreguntasEntry.COLUMN_ID_PREG));
            String textoPregunta = cursor.getString(cursor.getColumnIndexOrThrow(SurveyContract.PreguntasEntry.COLUMN_TEXTO));

            // Crear el TextView de la pregunta de manera dinámica
            TextView tvPregunta = new TextView(this);
            tvPregunta.setText(idPregunta + ". " + textoPregunta);
            tvPregunta.setTextSize(16);
            tvPregunta.setPadding(0, 24, 0, 8);

            // Crear el EditText de la respuesta de manera dinámica
            EditText etRespuesta = new EditText(this);
            etRespuesta.setHint("Escriba su respuesta aquí...");

            // Agregarlos al diseño visual
            contenedorPreguntas.addView(tvPregunta);
            contenedorPreguntas.addView(etRespuesta);

            // Guardar en el mapa para recuperarlo al guardar
            mapaRespuestas.put(idPregunta, etRespuesta);
        }

        cursor.close();
        db.close();
    }
    private void guardarEncuesta() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        boolean insertExitoso = true;

        for (Map.Entry<Integer, EditText> elemento : mapaRespuestas.entrySet()) {
            int idPregunta = elemento.getKey();
            EditText etRespuesta = elemento.getValue();
            String textoRespuesta = etRespuesta.getText().toString().trim();

            if (textoRespuesta.isEmpty()) {
                Toast.makeText(this, "Por favor, responde todas las preguntas.", Toast.LENGTH_SHORT).show();
                db.close();
                return;
            }

            ContentValues values = new ContentValues();
            values.put(SurveyContract.RespuestasEntry.COLUMN_ID_PREG_FK, idPregunta);
            values.put(SurveyContract.RespuestasEntry.COLUMN_RESPUESTA, textoRespuesta);

            long resultado = db.insert(SurveyContract.RespuestasEntry.TABLE_NAME, null, values);

            if (resultado == -1) {
                insertExitoso = false;
            }
        }

        db.close();

        if (insertExitoso) {
            Toast.makeText(this, "¡Encuesta guardada con éxito en offline!", Toast.LENGTH_LONG).show();
            limpiarFormulario();
        } else {
            Toast.makeText(this, "Error al guardar la encuesta.", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarFormulario() {
        for (EditText et : mapaRespuestas.values()) {
            et.setText("");
        }
    }
}