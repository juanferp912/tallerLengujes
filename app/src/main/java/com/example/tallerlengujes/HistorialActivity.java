package com.example.tallerlengujes;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class HistorialActivity extends AppCompatActivity {

    private ListView listViewHistorial;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        listViewHistorial = findViewById(R.id.list_view_historial);
        dbHelper = new DatabaseHelper(this);

        mostrarHistorial();
    }

    private void mostrarHistorial() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        ArrayList<String> listaFormateada = new ArrayList<>();

        // Consultamos todas las respuestas ordenadas por la fecha más reciente
        Cursor cursor = db.query(
                SurveyContract.RespuestasEntry.TABLE_NAME,
                null, null, null, null, null,
                SurveyContract.RespuestasEntry.COLUMN_FECHA + " DESC"
        );

        // Agrupamos por fecha/hora para que las respuestas de una misma encuesta salgan juntas
        LinkedHashMap<String, String> encuestasPorFecha = new LinkedHashMap<>();

        while (cursor.moveToNext()) {
            String fecha = cursor.getString(cursor.getColumnIndexOrThrow(SurveyContract.RespuestasEntry.COLUMN_FECHA));
            int idPregunta = cursor.getInt(cursor.getColumnIndexOrThrow(SurveyContract.RespuestasEntry.COLUMN_ID_PREG_FK));
            String respuesta = cursor.getString(cursor.getColumnIndexOrThrow(SurveyContract.RespuestasEntry.COLUMN_RESPUESTA));

            String detallePregunta = "Pregunta " + idPregunta + ": " + respuesta;

            if (encuestasPorFecha.containsKey(fecha)) {
                encuestasPorFecha.put(fecha, encuestasPorFecha.get(fecha) + "\n" + detallePregunta);
            } else {
                encuestasPorFecha.put(fecha, detallePregunta);
            }
        }
        cursor.close();
        db.close();

        // Convertimos el mapa a una lista de texto legible
        for (Map.Entry<String, String> encuesta : encuestasPorFecha.entrySet()) {
            String itemLista = "Fecha: " + encuesta.getKey() + "\n\n" + encuesta.getValue();
            listaFormateada.add(itemLista);
        }

        if (listaFormateada.isEmpty()) {
            listaFormateada.add("No hay encuestas guardadas aún.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaFormateada);
        listViewHistorial.setAdapter(adapter);
    }
}