package com.raulalfageme_markstalker.BlackMustache.modelo;

import com.badlogic.gdx.math.MathUtils;

public class Baraja {
    public Carta robar() {
        int rank = MathUtils.random(1, 13);
        return new Carta(rank);
    }
}
