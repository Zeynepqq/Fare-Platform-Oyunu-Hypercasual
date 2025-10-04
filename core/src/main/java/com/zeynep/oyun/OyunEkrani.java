package com.zeynep.oyun;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.audio.Sound;

public class OyunEkrani implements Screen {
    private final Texture gameBackground;
    private final SpriteBatch batch;
    private final Array<Platform> platformlar;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private  Mouse mouse;
    private final Buton butonlar;
    private Platform altPlatform;
    private final Array<Cheese> peynirler;
    private int aktifPeynirIndex;
    private float peynirSayaci;
    private int toplam;
    private final float[] peynirGorunmeSureleri;
    private final Oyun oyun;
    private boolean oyunBitti = false;
    private Texture tekrarDeneTexture;
    private Rectangle tekrarDeneButtonBounds;
    private boolean yeniLevelAktif = false;
    private Texture yeniLevelTexture;
    private Rectangle yeniLevelButtonBounds;
    private boolean yeniLevelBaslatildi = false;
    private Sound peynirYemeSesi;


    public OyunEkrani(Oyun oyun) {
        this.oyun = oyun;
        batch = new SpriteBatch();
        gameBackground = new Texture("arkpln.png");
        platformlar = new Array<>();

        camera = new OrthographicCamera();
        viewport = new StretchViewport(1280, 720, camera);
        camera.position.set(1280 / 2f, 720 / 2f, 0);
        camera.update();

        this.mouse = new Mouse(30, 190, "fare_sag.png", "fare_sol.png");

        butonlar = new Buton();
        toplam = 0;

        peynirler = new Array<>();
        peynirler.add(new Cheese(1110, 620));
        peynirler.add(new Cheese(70, 470));
        peynirler.add(new Cheese(1110, 190));
        peynirler.add(new Cheese(900, 550));
        peynirler.add(new Cheese(313, 345));
        peynirler.add(new Cheese(340, 579));
        peynirGorunmeSureleri = new float[]{4.9f, 3.7f , 4.1f , 3.1f , 3.1f , 2.2f};

        for (Cheese p : peynirler) {
            p.hide();
        }

        aktifPeynirIndex = 0;
        peynirSayaci = 0;

        tekrarDeneTexture = new Texture("tekrar_dene.png");
        tekrarDeneButtonBounds = new Rectangle(1280 / 2f - 250, 720 / 2f - 50, 430, 150);

        yeniLevelTexture = new Texture("yenii_level.png");
        yeniLevelButtonBounds = new Rectangle(1280 / 2f - 250, 720 / 2f - 50, 470, 150);
        peynirYemeSesi = Gdx.audio.newSound(Gdx.files.internal("yemee.mp3"));
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0, 0, 0, 1);
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        if (!oyunBitti && !yeniLevelAktif) {
            if (aktifPeynirIndex < peynirler.size) {
                Cheese aktifPeynir = peynirler.get(aktifPeynirIndex);
                if (!aktifPeynir.isVisible()) {
                    peynirSayaci += delta;
                    if (peynirSayaci >= 1f) {
                        aktifPeynir.show();
                        peynirSayaci = 0;
                    }
                }
                if (aktifPeynir.isVisible()) {
                    peynirSayaci += delta;
                    if (peynirSayaci >= peynirGorunmeSureleri[aktifPeynirIndex]) {
                        aktifPeynir.hide();
                        aktifPeynirIndex++;
                        peynirSayaci = 0;
                    }
                    if (mouse.getRectangle().overlaps(aktifPeynir.getRectangle())) {
                        aktifPeynir.hide();
                        toplam++;
                        aktifPeynirIndex++;
                        peynirSayaci = 0;
                        peynirYemeSesi.play(0.6f);
                    }
                }
            }

            if (aktifPeynirIndex >= peynirler.size && toplam == peynirler.size) {
                yeniLevelAktif = true;
            } else if (aktifPeynirIndex >= peynirler.size) {
                oyunBitti = true;
            }
        }

        batch.begin();
        batch.draw(gameBackground, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        for (Platform platform : platformlar) platform.draw(batch);
        for (Cheese p : peynirler) p.draw(batch);
        mouse.draw(batch);
        butonlar.draw(batch);

        if (oyunBitti) {
            batch.draw(tekrarDeneTexture, tekrarDeneButtonBounds.x, tekrarDeneButtonBounds.y,
                tekrarDeneButtonBounds.width, tekrarDeneButtonBounds.height);
        } else if (yeniLevelAktif) {
            batch.draw(yeniLevelTexture, yeniLevelButtonBounds.x, yeniLevelButtonBounds.y,
                yeniLevelButtonBounds.width, yeniLevelButtonBounds.height);
        }
        batch.end();

        if (!oyunBitti && !yeniLevelAktif) {
            mouse.setMovingLeft(false);
            mouse.setMovingRight(false);
            for (int i = 0; i < 5; i++) {
                if (Gdx.input.isTouched(i)) {
                    Vector3 touchPos = new Vector3(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                    camera.unproject(touchPos);
                    if (butonlar.isRightButtonPressed(touchPos)) mouse.setMovingRight(true);
                    if (butonlar.isLeftButtonPressed(touchPos)) mouse.setMovingLeft(true);
                    if (butonlar.isJumpButtonPressed(touchPos)) mouse.jump();
                }
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) mouse.jump();
            mouse.update(delta, platformlar);

        } else if (oyunBitti) {
            for (int i = 0; i < 5; i++) {
                if (Gdx.input.isTouched(i)) {
                    Vector3 touchPos = new Vector3(Gdx.input.getX(i), Gdx.input.getY(i), 0);
                    camera.unproject(touchPos);
                    if (tekrarDeneButtonBounds.contains(touchPos.x, touchPos.y)) {
                        oyunBitti = false;
                        toplam = 0;
                        aktifPeynirIndex = 0;
                        peynirSayaci = 0;
                        for (Cheese p : peynirler) p.hide();
                        mouse = new Mouse(30, 190, "fare_sag.png", "fare_sol.png");
                        break;
                    }
                }
            }
        }
        if (yeniLevelAktif && !yeniLevelBaslatildi) {
            if (Gdx.input.justTouched()) {
                Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                camera.unproject(touchPos);
                if (yeniLevelButtonBounds.contains(touchPos.x, touchPos.y)) {
                    yeniLevelBaslatildi = true;
                    oyun.yeniLevelBaslat();


                    oyunBitti = false;
                    yeniLevelAktif = false;
                    toplam = 0;
                    aktifPeynirIndex = 0;
                    peynirSayaci = 0;
                    for (Cheese p : peynirler) p.hide();


                    mouse = new Mouse(30, 190, "fare_sag.png", "fare_sol.png");

                }
            }
        }

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        if (platformlar.size == 0) {
            platformlar.add(new Platform(0, 425, 200, 50, "platform.png"));
            platformlar.add(new Platform(250, 300, 185, 45, "platform.png"));
            platformlar.add(new Platform(300, 535, 180, 44, "platform.png"));
            platformlar.add(new Platform(730, 270, 300, 50, "platform.png"));
            platformlar.add(new Platform(550, 370, 250, 60, "platform.png"));
            platformlar.add(new Platform(850, 510, 160, 40, "platform.png"));
            platformlar.add(new Platform(1060, 580, 160, 40, "platform.png"));
            platformlar.add(new Platform(1060, 380, 220, 50, "platform.png"));
            altPlatform = new Platform(0, 0, 1280, 180, "alt.png");
            platformlar.add(altPlatform);
        }
    }

    @Override public void dispose() {
        batch.dispose();
        gameBackground.dispose();
        tekrarDeneTexture.dispose();
        yeniLevelTexture.dispose();
        for (Platform platform : platformlar) platform.dispose();
        mouse.dispose();
        if (peynirYemeSesi != null) {
            peynirYemeSesi.dispose();
        }
    }

    @Override public void show() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    public void reset() {
      }
}
