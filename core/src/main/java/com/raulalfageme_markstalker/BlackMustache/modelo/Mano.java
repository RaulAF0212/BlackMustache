package com.raulalfageme_markstalker.BlackMustache.modelo;

import java.util.ArrayList;
import java.util.List;

public class Mano {
    private final List<Carta> cartas = new ArrayList<>();

    public void limpiar() {
        cartas.clear();
    }

    public void add(Carta c) {
        cartas.add(c);
    }

    public int puntos() {
        int total = 0;
        int ases = 0;

        for (Carta c : cartas) {
            total += c.valorBase();
            if (c.esAs()) ases++;
        }

        // Ajuste de As (11 -> 1) si nos pasamos
        while (total > 21 && ases > 0) {
            total -= 10;
            ases--;
        }
        return total;
    }

    public String textoCartas() {
        StringBuilder sb = new StringBuilder();
        for (Carta c : cartas) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(c.toString());
        }
        return sb.toString();
    }

    public int size() { return cartas.size(); }
    public Carta get(int i) { return cartas.get(i); }

}
