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
import com.raulalfageme_markstalker.BlackMustache.logica.GestorHistorial;
import com.raulalfageme_markstalker.BlackMustache.modelo.Baraja;
import com.raulalfageme_markstalker.BlackMustache.modelo.Carta;
import com.raulalfageme_markstalker.BlackMustache.modelo.Mano;

public class PantallaJuego implements Screen {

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

    private Baraja baraja;
    private Mano mano;
    private Mano manoDealer;
    private boolean terminado = false;
    private boolean plantado = false;
    private boolean turnoDealer = false;
    private String mensaje = "";
    private Rectangle btnPedir;
    private Rectangle btnPlantar;
    private Rectangle btnVolverMenu;
    private Rectangle btnVolverJugar;
    private Texture texBtnPedir;
    private Texture texBtnPlantar;
    private Texture texBtnVolverMenu;
    private Texture texBtnVolverJugar;
    private Texture fondoTexture;
    private final Matrix4 screenMatrix = new Matrix4();
    private float bgX, bgY, bgW, bgH;
    private Texture texBack;
    private Texture[] texRank = new Texture[14];
    private float cardW = 64f;
    private float cardH = 92f;
    private float cardSep = 14f;

    private static final float Y_JUGADOR = 290f;
    private static final float Y_DEALER  = 490f;
    private boolean animFlipActiva = false;
    private float animFlipTiempo = 0f;
    private static final float ANIM_FLIP_DUR = 0.35f;
    private Carta animFlipCarta = null;
    private float animFlipX = 0f;
    private float animFlipY = 0f;
    private boolean chequearDespuesFlip = false;
    private boolean animFlipDealerActiva = false;
    private float animFlipDealerTiempo = 0f;
    private static final float ANIM_FLIP_DEALER_DUR = 0.35f;
    private Carta animFlipDealerCarta = null;
    private float animFlipDealerX = 0f;
    private float animFlipDealerY = 0f;
    private boolean resolverDealerDespuesFlip = false;
    private boolean dealerRobando = false;
    private float dealerTimer = 0f;
    private static final float DEALER_ROBO_INTERVAL = 0.45f;
    private boolean animDealerHitActiva = false;
    private float animDealerHitTiempo = 0f;
    private static final float ANIM_DEALER_HIT_DUR = 0.30f;
    private Carta animDealerHitCarta = null;
    private float animDealerHitX = 0f;
    private float animDealerHitY = 0f;
    private boolean dealerFinPendiente = false;
    private float dealerFinTimer = 0f;
    private static final float DEALER_FIN_DELAY = 1.2f;
    private boolean delayActiva = false;
    private float delayTimer = 0f;
    private static final float DELAY_GLOBAL = 1.0f;
    private Runnable accionPendiente = null;
    private static final float MENU_MARGIN = 10f;

    public PantallaJuego(Main game) {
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

    private void solicitarConDelay(Runnable accion) {
        if (delayActiva) return;
        delayActiva = true;
        delayTimer = 0f;
        accionPendiente = accion;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();

        //Aqui modificamos la fuente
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
        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();

        viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply();
        camera.position.set(WORLD_WIDTH / 2f, WORLD_HEIGHT / 2f, 0);
        camera.update();

        // Botones
        btnPedir = new Rectangle((WORLD_WIDTH - 180)/2f - 100, 150, 180, 60);
        btnPlantar = new Rectangle((WORLD_WIDTH - 180)/2f + 100, 150, 180, 60);
        btnVolverJugar = new Rectangle((WORLD_WIDTH - 180)/2f, 62, 180, 60);

        // Botón menú
        btnVolverMenu = new Rectangle(0, 0, 180, 60);
        colocarBtnVolverMenu();

        // Botones PNG
        texBtnPedir = new Texture(Gdx.files.internal("botonPedir.png"));
        texBtnPlantar = new Texture(Gdx.files.internal("botonPlantarse.png"));
        texBtnVolverJugar = new Texture(Gdx.files.internal("botonReRun.png"));
        texBtnVolverMenu = new Texture(Gdx.files.internal("botonReMenu.png"));

        // Fondo
        fondoTexture = new Texture(Gdx.files.internal("luisCrupier.png"));
        updateBackgroundBounds(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Cartas
        cargarTexturasCartas();

        baraja = new Baraja();
        mano = new Mano();
        manoDealer = new Mano();

        mano.add(baraja.robar());
        mano.add(baraja.robar());

        // Dealer solo empieza con una carta
        manoDealer.add(baraja.robar());

        mensaje = "Toca para PEDIR o PLANTAR";
    }

    private void cargarTexturasCartas() {
        texBack = new Texture(Gdx.files.internal("cartas/BACK.png"));
        texBack.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        texRank[1]  = new Texture(Gdx.files.internal("cartas/A.png"));
        texRank[2]  = new Texture(Gdx.files.internal("cartas/2.png"));
        texRank[3]  = new Texture(Gdx.files.internal("cartas/3.png"));
        texRank[4]  = new Texture(Gdx.files.internal("cartas/4.png"));
        texRank[5]  = new Texture(Gdx.files.internal("cartas/5.png"));
        texRank[6]  = new Texture(Gdx.files.internal("cartas/6.png"));
        texRank[7]  = new Texture(Gdx.files.internal("cartas/7.png"));
        texRank[8]  = new Texture(Gdx.files.internal("cartas/8.png"));
        texRank[9]  = new Texture(Gdx.files.internal("cartas/9.png"));
        texRank[10] = new Texture(Gdx.files.internal("cartas/10.png"));
        texRank[11] = new Texture(Gdx.files.internal("cartas/J.png"));
        texRank[12] = new Texture(Gdx.files.internal("cartas/Q.png"));
        texRank[13] = new Texture(Gdx.files.internal("cartas/K.png"));

        for (int i = 1; i <= 13; i++) {
            if (texRank[i] != null) {
                texRank[i].setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            }
        }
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

    private Texture getTextureCarta(Carta c) {
        if (c == null) return texBack;
        int r = c.rank;
        if (r < 1 || r > 13) return texBack;
        Texture t = texRank[r];
        return (t != null) ? t : texBack;
    }

    private float[] layoutMano(int nVisual) {
        float maxW = WORLD_WIDTH - 80f;
        float sep = cardSep;
        float totalW = nVisual * cardW + (nVisual - 1) * sep;

        if (nVisual > 1 && totalW > maxW) {
            sep = (maxW - nVisual * cardW) / (nVisual - 1);
            if (sep < 2f) sep = 2f;
            totalW = nVisual * cardW + (nVisual - 1) * sep;
        }

        float startX = (WORLD_WIDTH - totalW) / 2f;
        if (startX < 20f) startX = 20f;

        return new float[]{startX, sep};
    }

    private void dibujarMano(Mano m, float y, boolean ocultarSegunda, boolean dibujarBackExtraSiFalta) {
        if (m == null) return;

        int n = m.size();
        int nVisual = n;

        if (dibujarBackExtraSiFalta && n == 1) nVisual = 2;
        if (nVisual <= 0) return;

        float[] lp = layoutMano(nVisual);
        float startX = lp[0];
        float sep = lp[1];

        for (int i = 0; i < nVisual; i++) {
            float x = startX + i * (cardW + sep);

            if (dibujarBackExtraSiFalta && n == 1 && i == 1) {
                if (texBack != null) batch.draw(texBack, x, y, cardW, cardH);
                continue;
            }

            if (m == mano && animFlipActiva && i == mano.size() - 1) continue;
            if (m == manoDealer && animFlipDealerActiva && i == 1) continue;
            if (m == manoDealer && animDealerHitActiva && i == manoDealer.size() - 1) continue;

            if (ocultarSegunda && i == 1) {
                if (texBack != null) batch.draw(texBack, x, y, cardW, cardH);
            } else if (i < n) {
                Texture t = getTextureCarta(m.get(i));
                if (t != null) batch.draw(t, x, y, cardW, cardH);
            }
        }
    }

    private void drawCartaFlip(Texture back, Texture front, float x, float y, float w, float h, float t01) {
        if (back == null || front == null) return;

        if (t01 < 0f) t01 = 0f;
        if (t01 > 1f) t01 = 1f;

        float scaleX = Math.abs(1f - 2f * t01);
        Texture tex = (t01 < 0.5f) ? back : front;

        batch.draw(
            tex,
            x, y,
            w / 2f, h / 2f,
            w, h,
            scaleX, 1f,
            0f,
            0, 0, tex.getWidth(), tex.getHeight(),
            false, false
        );
    }

    private void chequearEstado() {
        int puntos = mano.puntos();

        if (puntos == 21) {
            GestorHistorial.guardarPartida("VICTORIA", puntos);
            solicitarConDelay(() -> game.setScreen(new PantallaVictoria(game, puntos)));
        }
        else if (puntos > 21) {
            GestorHistorial.guardarPartida("DERROTA", puntos);
            solicitarConDelay(() -> game.setScreen(new PantallaDerrota(game, puntos)));
        } else {
            mensaje = "Tus puntos: " + puntos + " - PEDIR o PLANTAR";
        }
    }

    private void iniciarFlipDealer() {
        if (animFlipDealerActiva || turnoDealer) return;

        if (manoDealer.size() == 1) {
            manoDealer.add(baraja.robar());
        }
        animFlipDealerCarta = manoDealer.get(1);

        float[] lp = layoutMano(Math.max(2, manoDealer.size()));
        float startX = lp[0];
        float sep = lp[1];

        animFlipDealerX = startX + 1 * (cardW + sep);
        animFlipDealerY = Y_DEALER;

        animFlipDealerActiva = true;
        animFlipDealerTiempo = 0f;
    }

    private void jugarDealer() {
        int puntosDealer = manoDealer.puntos();
        int puntosJugador = mano.puntos();

        if (puntosDealer > 21 || puntosJugador > puntosDealer) {
            GestorHistorial.guardarPartida("VICTORIA", puntosJugador);
            solicitarConDelay(() -> game.setScreen(new PantallaVictoria(game, puntosJugador)));
        } else if (puntosJugador == puntosDealer) {
            GestorHistorial.guardarPartida("EMPATE", puntosJugador);
            solicitarConDelay(() -> game.setScreen(new PantallaDerrota(game, puntosJugador)));
        } else {
            GestorHistorial.guardarPartida("DERROTA", puntosJugador);
            solicitarConDelay(() -> game.setScreen(new PantallaDerrota(game, puntosJugador)));
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        int sw = Gdx.graphics.getWidth();
        int sh = Gdx.graphics.getHeight();
        Gdx.gl.glViewport(0, 0, sw, sh);
        screenMatrix.setToOrtho2D(0, 0, sw, sh);

        batch.setProjectionMatrix(screenMatrix);
        batch.begin();
        if (fondoTexture != null) batch.draw(fondoTexture, bgX, bgY, bgW, bgH);
        batch.end();

        viewport.apply();

        if (delayActiva) {
            delayTimer += delta;
            if (delayTimer >= DELAY_GLOBAL) {
                delayActiva = false;
                delayTimer = 0f;

                Runnable r = accionPendiente;
                accionPendiente = null;
                if (r != null) r.run();
            }
        }

        if (animFlipActiva) {
            animFlipTiempo += delta;
            if (animFlipTiempo >= ANIM_FLIP_DUR) {
                animFlipActiva = false;
                animFlipTiempo = 0f;
                if (chequearDespuesFlip) {
                    chequearDespuesFlip = false;
                    chequearEstado();
                }
            }
        }

        if (animFlipDealerActiva) {
            animFlipDealerTiempo += delta;
            if (animFlipDealerTiempo >= ANIM_FLIP_DEALER_DUR) {
                animFlipDealerActiva = false;
                animFlipDealerTiempo = 0f;
                resolverDealerDespuesFlip = true;
            }
        }

        if (animDealerHitActiva) {
            animDealerHitTiempo += delta;
            if (animDealerHitTiempo >= ANIM_DEALER_HIT_DUR) {
                animDealerHitActiva = false;
                animDealerHitTiempo = 0f;
                animDealerHitCarta = null;
            }
        }

        // Dealer roba cartas con animación en cada carta
        if (dealerRobando) {

            // Mientras esté animando una carta
            if (!animDealerHitActiva) {
                dealerTimer += delta;

                if (dealerTimer >= DEALER_ROBO_INTERVAL) {
                    dealerTimer = 0f;

                    if (manoDealer.puntos() < 17) {

                        Carta nueva = baraja.robar();
                        manoDealer.add(nueva);

                        animDealerHitCarta = nueva;

                        int nVisual = Math.max(2, manoDealer.size());
                        float[] lp = layoutMano(nVisual);
                        float startX = lp[0];
                        float sep = lp[1];

                        animDealerHitX = startX + (manoDealer.size() - 1) * (cardW + sep);
                        animDealerHitY = Y_DEALER;

                        animDealerHitActiva = true;
                        animDealerHitTiempo = 0f;
                    }

                    if (manoDealer.puntos() >= 17) {
                        dealerRobando = false;
                        dealerFinPendiente = true;
                        dealerFinTimer = 0f;
                    }
                }
            }
        }

        // Delay final antes de cambiar de pantalla
        if (dealerFinPendiente) {
            dealerFinTimer += delta;
            if (dealerFinTimer >= DEALER_FIN_DELAY) {
                dealerFinPendiente = false;
                jugarDealer();
                return;
            }
        }

        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();

        boolean ocultarDealer = !turnoDealer;
        dibujarMano(manoDealer, Y_DEALER, ocultarDealer, true);
        dibujarMano(mano, Y_JUGADOR, false, false);

        if (animFlipActiva && animFlipCarta != null) {
            float t = animFlipTiempo / ANIM_FLIP_DUR;
            Texture front = getTextureCarta(animFlipCarta);
            drawCartaFlip(texBack, front, animFlipX, animFlipY, cardW, cardH, t);
        }

        if (animFlipDealerActiva && animFlipDealerCarta != null) {
            float t = animFlipDealerTiempo / ANIM_FLIP_DEALER_DUR;
            Texture front = getTextureCarta(animFlipDealerCarta);
            drawCartaFlip(texBack, front, animFlipDealerX, animFlipDealerY, cardW, cardH, t);
        }

        if (animDealerHitActiva && animDealerHitCarta != null) {
            float t = animDealerHitTiempo / ANIM_DEALER_HIT_DUR;
            Texture front = getTextureCarta(animDealerHitCarta);
            drawCartaFlip(texBack, front, animDealerHitX, animDealerHitY, cardW, cardH, t);
        }

        if (!terminado) {
            batch.draw(texBtnPedir, btnPedir.x, btnPedir.y, btnPedir.width, btnPedir.height);
            batch.draw(texBtnPlantar, btnPlantar.x, btnPlantar.y, btnPlantar.width, btnPlantar.height);
        }
        batch.draw(texBtnVolverMenu, btnVolverMenu.x, btnVolverMenu.y, btnVolverMenu.width, btnVolverMenu.height);
        batch.draw(texBtnVolverJugar, btnVolverJugar.x, btnVolverJugar.y, btnVolverJugar.width, btnVolverJugar.height);

        // Textos
        font.draw(batch, "Tus puntos: " + mano.puntos(), 40, 275);
        font.draw(batch, "Puntos Dealer: " + (turnoDealer ? manoDealer.puntos() : "?"), 40, 920);
        font.draw(batch, mensaje, 40, 615);

        batch.end();

        if (resolverDealerDespuesFlip) {
            resolverDealerDespuesFlip = false;

            mensaje = "Turno del dealer...";
            turnoDealer = true;

            dealerRobando = true;
            dealerTimer = 0f;

            if (manoDealer.puntos() >= 17) {
                dealerRobando = false;
                dealerFinPendiente = true;
                dealerFinTimer = 0f;
            }
        }

        if (Gdx.input.justTouched()) {
            Vector2 touch = new Vector2(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touch);

            if (!terminado) {
                if (!delayActiva && !animFlipActiva && !animFlipDealerActiva && !dealerRobando && !dealerFinPendiente && !animDealerHitActiva) {

                    if (btnPedir.contains(touch.x, touch.y)) {

                        solicitarConDelay(() -> {
                            Carta nueva = baraja.robar();
                            mano.add(nueva);

                            animFlipCarta = nueva;

                            int nVisual = mano.size();
                            float[] lp = layoutMano(nVisual);
                            float startX = lp[0];
                            float sep = lp[1];

                            animFlipX = startX + (nVisual - 1) * (cardW + sep);
                            animFlipY = Y_JUGADOR;

                            animFlipActiva = true;
                            animFlipTiempo = 0f;
                            chequearDespuesFlip = true;
                        });

                    } else if (btnPlantar.contains(touch.x, touch.y)) {
                        plantado = true;
                        terminado = true;
                        mensaje = "Revelando carta del dealer...";

                        solicitarConDelay(this::iniciarFlipDealer);
                    }
                }
            }

            if (btnVolverMenu.contains(touch.x, touch.y)) {
                game.setScreen(new PantallaMenu(game));
            }
            if (btnVolverJugar.contains(touch.x, touch.y)) {
                game.setScreen(new PantallaJuego(game));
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
        if (fontGen != null) fontGen.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();

        if (texBtnPedir != null) texBtnPedir.dispose();
        if (texBtnPlantar != null) texBtnPlantar.dispose();
        if (texBtnVolverMenu != null) texBtnVolverMenu.dispose();
        if (texBtnVolverJugar != null) texBtnVolverJugar.dispose();

        if (fondoTexture != null) fondoTexture.dispose();

        if (texBack != null) texBack.dispose();
        for (int i = 1; i <= 13; i++) {
            if (texRank[i] != null) texRank[i].dispose();
        }
    }
}
