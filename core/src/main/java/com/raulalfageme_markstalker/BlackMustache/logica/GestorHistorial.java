package com.raulalfageme_markstalker.BlackMustache.logica;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GestorHistorial {

    public static void guardarPartida(String resultado, int puntos) {
        Preferences prefs = Gdx.app.getPreferences("historial_partidas");
        int contador = prefs.getInteger("contador", 0);

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String registro = resultado + "|" + puntos + "|" + fecha;

        System.out.println("Guardando partida: " + registro);

        if (contador < 15) {
            prefs.putString("registro_" + contador, registro);
            prefs.putInteger("contador", contador + 1);
        } else {
            // Eliminar la más antigua y desplazar
            for (int i = 0; i < 14; i++) {
                String registroActual = prefs.getString("registro_" + (i + 1), "");
                prefs.putString("registro_" + i, registroActual);
            }
            prefs.putString("registro_14", registro);
        }
        prefs.flush();

        System.out.println("Contador después de guardar: " + prefs.getInteger("contador"));
    }

    public static String[] cargarHistorial() {
        Preferences prefs = Gdx.app.getPreferences("historial_partidas");
        int contador = prefs.getInteger("contador", 0);

        String[] registros = new String[contador];
        for (int i = 0; i < contador; i++) {
            registros[i] = prefs.getString("registro_" + i, "");
        }

        System.out.println("Cargando historial. Total: " + contador);
        return registros;
    }
}
