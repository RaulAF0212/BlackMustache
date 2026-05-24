package com.raulalfageme_markstalker.BlackMustache.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.raulalfageme_markstalker.BlackMustache.Main;
import com.raulalfageme_markstalker.BlackMustache.logica.GestorHistorial;

import com.badlogic.gdx.math.Matrix4;

import java.time.LocalTime;

public class PantallaMenu implements Screen {

    private final Main game;

    private SpriteBatch batch;
    private BitmapFont font;
    private FreeTypeFontGenerator fontGen;
    private GlyphLayout layout;
    private OrthographicCamera camera;
    private Viewport viewport;

    private Rectangle btnJugar;
    private Rectangle btnHistorial;
    private Rectangle btnSalir;

    private Sprite logoSprite;
    private Sprite btnJugarSprite;
    private Sprite btnHistorialSprite;
    private Sprite btnSalirSprite;

    public static final float WORLD_WIDTH = 480;
    public static final float WORLD_HEIGHT = 800;
    private Texture fondoTexture;
    private final Matrix4 screenMatrix = new Matrix4();
    private float bgX, bgY, bgW, bgH;

    public PantallaMenu(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();

        // Tipografía
        fontGen = new FreeTypeFontGenerator(Gdx.files.internal("tipografia/Casino3DMarquee-Italic.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = 28;
        param.color = Color.YELLOW;
        param.borderWidth = 2;
        param.borderColor = Color.RED;
        param.shadowOffsetX = 2;
        param.shadowOffsetY = 2;
        font = fontGen.generateFont(param);

        layout = new GlyphLayout();

        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.update();

        // Fondo
        fondoTexture = new Texture(Gdx.files.internal("Fondo_menu.png"));
        updateBackgroundBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Botones
        btnJugar = new Rectangle((WORLD_WIDTH - 200)/2f, WORLD_HEIGHT/2f + 40, 200, 60);
        btnHistorial = new Rectangle((WORLD_WIDTH - 200)/2f, WORLD_HEIGHT/2f - 40, 200, 60);
        btnSalir = new Rectangle((WORLD_WIDTH - 200)/2f, 40, 200, 60);

        // Logo
        Texture logoTexture = new Texture(Gdx.files.internal("logoApp.png"));
        logoSprite = new Sprite(logoTexture);
        logoSprite.setSize(180, 170);
        logoSprite.setPosition((WORLD_WIDTH - 180)/2f, WORLD_HEIGHT - 170 - 20);

        // Botones sprites
        btnJugarSprite = new Sprite(new Texture(Gdx.files.internal("botonJugar.png")));
        btnJugarSprite.setSize(btnJugar.width, btnJugar.height);
        btnJugarSprite.setPosition(btnJugar.x, btnJugar.y);

        btnHistorialSprite = new Sprite(new Texture(Gdx.files.internal("botonHistorial.png")));
        btnHistorialSprite.setSize(btnHistorial.width, btnHistorial.height);
        btnHistorialSprite.setPosition(btnHistorial.x, btnHistorial.y);

        btnSalirSprite = new Sprite(new Texture(Gdx.files.internal("botonSalir.png")));
        btnSalirSprite.setSize(btnSalir.width, btnSalir.height);
        btnSalirSprite.setPosition(btnSalir.x, btnSalir.y);
    }

    private void updateBackgroundBounds(int screenW, int screenH) {
        if (fondoTexture == null) return;

        float texW = fondoTexture.getWidth();
        float texH = fondoTexture.getHeight();

        float scale = Math.max(screenW / texW, screenH / texH);
        bgW = texW * scale;
        bgH = texH * scale;

        bgX = (screenW - bgW) / 2f;
        bgY = (screenH - bgH) / 2f;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Dibujar fondo en coordenadas de pantalla
        int sw = Gdx.graphics.getWidth();
        int sh = Gdx.graphics.getHeight();
        Gdx.gl.glViewport(0, 0, sw, sh);
        screenMatrix.setToOrtho2D(0, 0, sw, sh);

        batch.setProjectionMatrix(screenMatrix);
        batch.begin();
        if (fondoTexture != null) {
            batch.draw(fondoTexture, bgX, bgY, bgW, bgH);
        }
        batch.end();

        viewport.apply();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        // Logo
        if (logoSprite != null) logoSprite.draw(batch);

        // Botones
        if (btnJugarSprite != null) btnJugarSprite.draw(batch);
        if (btnHistorialSprite != null) btnHistorialSprite.draw(batch);
        if (btnSalirSprite != null) btnSalirSprite.draw(batch);

        // Saludo
        String saludo;
        int hora = LocalTime.now().getHour();
        // 07:00–11:59 -> Buenos días
        if (hora >= 7 && hora < 12) {
            saludo = "¡Buenos dias!";
        }
        // 15:00–17:59 -> Buenas tardes
        else if (hora >= 15 && hora < 18) {
            saludo = "¡Buenas tardes!";
        }
        // 18:00 en adelante -> Buenas noches
        else if (hora >= 18) {
            saludo = "¡Buenas noches!";
        }
        // Resto (12:00–14:59 y 00:00–06:59)
        else {
            saludo = "¡Buenas noches!";
        }

        font.setColor(Color.YELLOW);

        layout.setText(font, saludo);
        font.draw(batch, saludo, (WORLD_WIDTH - layout.width)/2f, WORLD_HEIGHT - 200);

        batch.end();

        // Input
        if (Gdx.input.justTouched()) {
            Vector2 touch = new Vector2(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touch);

            if (btnHistorial.contains(touch.x, touch.y)) {
                game.setScreen(new PantallaHistorial(game));
            } else if (btnJugar.contains(touch.x, touch.y)) {
                game.setScreen(new PantallaJuego(game));
            } else if (btnSalir.contains(touch.x, touch.y)) {
                Gdx.app.exit();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);

        updateBackgroundBounds(width, height);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        if (fontGen != null) fontGen.dispose();

        if (logoSprite != null) logoSprite.getTexture().dispose();
        if (btnJugarSprite != null) btnJugarSprite.getTexture().dispose();
        if (btnHistorialSprite != null) btnHistorialSprite.getTexture().dispose();
        if (btnSalirSprite != null) btnSalirSprite.getTexture().dispose();

        if (fondoTexture != null) fondoTexture.dispose();
    }
}
