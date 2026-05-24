package com.raulalfageme_markstalker.BlackMustache.modelo;

public class Carta {

    public final int rank;

    public Carta(int rank) {
        this.rank = rank;
    }

    public boolean esAs() {
        return rank == 1;
    }

    public int valorBase() {
        if (rank == 1) return 11;
        if (rank >= 10) return 10;
        return rank;
    }

    @Override
    public String toString() {
        switch (rank) {
            case 1:
                return "A";
            case 11:
                return "J";
            case 12:
                return "Q";
            case 13:
                return "K";
            default:
                return String.valueOf(rank);
        }
    }
}
