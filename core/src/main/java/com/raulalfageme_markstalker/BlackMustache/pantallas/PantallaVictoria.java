package com.raulalfageme_markstalker.BlackMustache.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.raulalfageme_markstalker.BlackMustache.Main;

public class PantallaVictoria implements Screen {

    private final Main game;
    private SpriteBatch batch;
    private BitmapFont font;
    private FreeTypeFontGenerator fontGen;
    private GlyphLayout layout;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;
    public static final float WORLD_WIDTH = 480;
    public static final float WORLD_HEIGHT = 800;
    private Rectangle btnVolverMenu;
    private Rectangle btnVolverJugar;
    private Rectangle btnHistorial;
    private Texture texBtnVolverMenu;
    private Texture texBtnVolverJugar;
    private Texture texBtnHistorial;
    private Texture fondoTexture;
    private final Matrix4 screenMatrix = new Matrix4();
    private float bgX, bgY, bgW, bgH;
    private int puntosJugador;
    private static final float MENU_MARGIN = 10f;

    public PantallaVictoria(Main game, int puntosJugador) {
        this.game = game;
        this.puntosJugador = puntosJugador;
    }

    private void colocarBtnVolverMenu() {
        float offsetX = -10f;
        float offsetY = -30f;

        btnVolverMenu.set(
            viewport.getWorldWidth() - btnVolverMenu.width - MENU_MARGIN + offsetX,
            viewport.getWorldHeight() - btnVolverMenu.height - MENU_MARGIN + offsetY,
            btnVolverMenu.width,
            btnVolverMenu.height
        );
    }

    private void colocarBtnHistorial() {
        // Lado contrario del menú
        float offsetX = -10f;
        float offsetY = -30f;

        btnHistorial.set(
            MENU_MARGIN - offsetX,
            viewport.getWorldHeight() - btnHistorial.height - MENU_MARGIN + offsetY,
            btnHistorial.width,
            btnHistorial.height
        );
    }

    @Override
    public void show() {
        batch = new SpriteBatch();

        // Modificamos la tipografia
        fontGen = new FreeTypeFontGenerator(Gdx.files.internal("tipografia/Casino3DMarquee-Italic.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
        param.size = 34;
        param.color = Color.YELLOW;
        param.borderWidth = 2;
        param.borderColor = Color.RED;
        param.shadowOffsetX = 2;
        param.shadowOffsetY = 2;
        font = fontGen.generateFont(param);

        layout = new GlyphLayout();
        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();

        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.update();

        // Rectángulos
        btnVolverMenu = new Rectangle(0, 0, 180, 60);
        btnHistorial = new Rectangle(0, 0, 180, 60);
        btnVolverJugar = new Rectangle(WORLD_WIDTH / 2f - 90, 120, 180, 60);

        // Posiciones
        colocarBtnVolverMenu();
        colocarBtnHistorial();

        // Botones PNG
        texBtnVolverMenu = new Texture(Gdx.files.internal("botonReMenu.png"));
        texBtnVolverJugar = new Texture(Gdx.files.internal("botonReRun.png"));
        texBtnHistorial = new Texture(Gdx.files.internal("botonHistorial.png"));

        // Fondo victoria
        fondoTexture = new Texture(Gdx.files.internal("victoria.png"));
        updateBackgroundBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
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
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Fondo de pantalla completa
        int sw = Gdx.graphics.getWidth();
        int sh = Gdx.graphics.getHeight();
        Gdx.gl.glViewport(0, 0, sw, sh);
        screenMatrix.setToOrtho2D(0, 0, sw, sh);

        batch.setProjectionMatrix(screenMatrix);
        batch.begin();
        if (fondoTexture != null) batch.draw(fondoTexture, bgX, bgY, bgW, bgH);
        batch.end();

        viewport.apply();

        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();

        // Botones PNG
        batch.draw(texBtnVolverMenu, btnVolverMenu.x, btnVolverMenu.y, btnVolverMenu.width, btnVolverMenu.height);
        batch.draw(texBtnVolverJugar, btnVolverJugar.x, btnVolverJugar.y, btnVolverJugar.width, btnVolverJugar.height);
        batch.draw(texBtnHistorial, btnHistorial.x, btnHistorial.y, btnHistorial.width, btnHistorial.height);

        // Texto principal
        layout.setText(font, "¡VICTORIA!");
        font.draw(batch, "¡VICTORIA!", (WORLD_WIDTH - layout.width) / 2f, 500);

        layout.setText(font, "Puntos: " + puntosJugador);
        font.draw(batch, "Puntos: " + puntosJugador, (WORLD_WIDTH - layout.width) / 2f, 450);

        batch.end();

        if (Gdx.input.justTouched()) {
            Vector2 touch = new Vector2(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touch);

            if (btnVolverJugar.contains(touch.x, touch.y)) game.setScreen(new PantallaJuego(game));
            else if (btnVolverMenu.contains(touch.x, touch.y)) game.setScreen(new PantallaMenu(game));
            else if (btnHistorial.contains(touch.x, touch.y)) game.setScreen(new PantallaHistorial(game));
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        updateBackgroundBounds(width, height);

        colocarBtnVolverMenu();
        colocarBtnHistorial();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        if (fontGen != null) fontGen.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();

        if (texBtnVolverMenu != null) texBtnVolverMenu.dispose();
        if (texBtnVolverJugar != null) texBtnVolverJugar.dispose();
        if (texBtnHistorial != null) texBtnHistorial.dispose();

        if (fondoTexture != null) fondoTexture.dispose();
    }
}
