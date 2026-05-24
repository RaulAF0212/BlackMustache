package com.raulalfageme_markstalker.BlackMustache;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.raulalfageme_markstalker.BlackMustache.pantallas.*;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends Game {

    public Music musica;
    private SpriteBatch batch;
    private Texture image;

    @Override
    public void create() {
        musica = Gdx.audio.newMusic(Gdx.files.internal("musica/musicaCasino.mp3"));
        musica.setLooping(true);
        musica.setVolume(0.5f);
        musica.play();

        setScreen(new PantallaMenu(this));
    }

    @Override
    public void render() {
        super.render();
    }
    @Override
    public void pause() {
        if (musica != null) musica.pause();
    }

    @Override
    public void resume() {
        if (musica != null) musica.play();
    }
    @Override
    public void dispose() {
        musica.stop();
        musica.dispose();
        super.dispose();
    }

}
