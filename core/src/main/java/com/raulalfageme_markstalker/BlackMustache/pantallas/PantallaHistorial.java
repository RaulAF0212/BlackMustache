package com.raulalfageme_markstalker.BlackMustache.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.raulalfageme_markstalker.BlackMustache.Main;
import com.raulalfageme_markstalker.BlackMustache.logica.GestorHistorial;

public class PantallaHistorial implements Screen {

    private final Main game;
    private SpriteBatch batch;
    private BitmapFont font;
    private GlyphLayout layout;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private Viewport viewport;

    public static final float WORLD_WIDTH = 480;
    public static final float WORLD_HEIGHT = 800;

    private Rectangle btnVolverMenu;
    private String[] registros;

    private Texture texBtnVolverMenu;

    // Fondo pantalla
    private Texture fondoTexture;
    private final Matrix4 screenMatrix = new Matrix4();
    private float bgX, bgY, bgW, bgH;

    private static final float MENU_MARGIN = 10f;

    private static final float OFFSET_TOP_REGISTROS = 290f;

    private static final float REGISTROS_MARGIN_X = 40f;

    public PantallaHistorial(Main game) {
        this.game = game;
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
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        layout = new GlyphLayout();
        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();

        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.update();

        btnVolverMenu = new Rectangle(0, 0, 180, 60);
        colocarBtnVolverMenu();

        texBtnVolverMenu = new Texture(Gdx.files.internal("botonReMenu.png"));

        fondoTexture = new Texture(Gdx.files.internal("historial.png"));
        updateBackgroundBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        registros = GestorHistorial.cargarHistorial();
        if (registros == null) registros = new String[0];
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Fondo de pantalla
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

        float worldW = viewport.getWorldWidth();
        float worldH = viewport.getWorldHeight();

        // Centrar la columna de registros
        float leftX = Math.max(REGISTROS_MARGIN_X, (worldW - WORLD_WIDTH) / 2f + REGISTROS_MARGIN_X);

        // Filas pintadas
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float y = worldH - OFFSET_TOP_REGISTROS;

        for (int i = registros.length - 1; i >= 0 && i >= registros.length - 15; i--) {
            if (i >= 0 && i < registros.length && registros[i] != null && !registros[i].isEmpty()) {
                String[] partes = registros[i].split("\\|");
                if (partes.length == 3) {
                    String resultado = partes[0].toLowerCase();

                    if (resultado.contains("victoria")) {
                        shapeRenderer.setColor(0.2f, 0.65f, 0.25f, 1f);
                    } else if (resultado.contains("derrota")) {
                        shapeRenderer.setColor(0.75f, 0.25f, 0.25f, 1f);
                    } else {
                        shapeRenderer.setColor(0.4f, 0.4f, 0.4f, 1f);
                    }
                    shapeRenderer.rect(0, y - 20, worldW, 30);
                    y -= 40;
                }
            }
        }
        shapeRenderer.end();

        batch.begin();

        // Botón volver menú
        batch.draw(texBtnVolverMenu, btnVolverMenu.x, btnVolverMenu.y, btnVolverMenu.width, btnVolverMenu.height);

        // Texto de registros
        y = worldH - OFFSET_TOP_REGISTROS;
        int contadorMostrados = 0;

        for (int i = registros.length - 1; i >= 0 && contadorMostrados < 15; i--) {
            if (i >= 0 && i < registros.length && registros[i] != null && !registros[i].isEmpty()) {
                String[] partes = registros[i].split("\\|");
                if (partes.length == 3) {
                    String resultado = partes[0].trim();
                    String puntos = partes[1].trim();
                    String fecha = partes[2].trim();

                    float x = leftX;

                    if (resultado.toLowerCase().contains("victoria")) {
                        font.setColor(0.2f, 0.8f, 0.2f, 1f);
                    } else if (resultado.toLowerCase().contains("derrota")) {
                        font.setColor(0.9f, 0.2f, 0.2f, 1f);
                    } else {
                        font.setColor(0.7f, 0.7f, 0.7f, 1f);
                    }

                    font.draw(batch, resultado, x, y);

                    font.setColor(1, 1, 1, 1);
                    font.draw(batch, " | " + puntos + " pts | " + fecha, x + 120, y);

                    y -= 40;
                    contadorMostrados++;
                }
            }
        }

        // Si no hay historial
        if (registros.length == 0) {
            String noHay = "No hay partidas jugadas";
            layout.setText(font, noHay);
            font.setColor(1, 1, 1, 1);
            font.draw(batch, noHay, (worldW - layout.width) / 2f, worldH / 2f);
        }

        batch.end();

        if (Gdx.input.justTouched()) {
            Vector2 touch = new Vector2(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touch);

            if (btnVolverMenu.contains(touch.x, touch.y)) {
                game.setScreen(new PantallaMenu(game));
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        updateBackgroundBounds(width, height);
        colocarBtnVolverMenu();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();

        if (texBtnVolverMenu != null) texBtnVolverMenu.dispose();
        if (fondoTexture != null) fondoTexture.dispose();
    }
}
