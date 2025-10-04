package com.zeynep.oyun;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.audio.Sound;

public class OyunEkrani2 implements Screen {
    private final Texture background;
    private final SpriteBatch batch;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Oyun oyun;
    private Array<Platform> platformlar;
    private Platform altPlatform;
    private Mouse mouse;
    private final Buton butonlar;
    private final Array<Cheese> peynirler;
    private int aktifPeynirIndex;
    private float peynirSayaci;
    private int toplam;
    private final float[] peynirGorunmeSureleri;
    private Texture tekrarDeneTexture;
    private Rectangle tekrarDeneButtonBounds;
    private boolean oyunBitti = false; // zaten var

    private boolean yeniLevelAktif = false;  // Yeni level durumu, gerekirse
    private Texture yeniLevelTexture;
    private Rectangle yeniLevelButtonBounds;
    private boolean yeniLevelBaslatildi = false;
    private Sound peynirYemeSesi;

    public OyunEkrani2(Oyun oyun) {
        platformlar = new Array<>();
        this.oyun = oyun;
        batch = new SpriteBatch();
        background = new Texture("arkpln2.png");
        camera = new OrthographicCamera();
        viewport = new StretchViewport(1280, 720, camera);
        camera.position.set(1280 / 2f, 720 / 2f, 0);
        camera.update();

        this.mouse = new Mouse(30, 150, "fare_sag.png", "fare_sol.png");
        butonlar = new Buton();
        toplam = 0;
        peynirler = new Array<>();
        peynirler.add(new Cheese(55, 635));
        peynirler.add(new Cheese(55, 285));
        peynirler.add(new Cheese(1225, 270));
        peynirler.add(new Cheese(225, 370));
        peynirler.add(new Cheese(780, 640));
        peynirler.add(new Cheese(1225, 590));
        peynirGorunmeSureleri = new float[]{7f, 6f, 9f, 11f, 9f,6f};
        for (Cheese p : peynirler) {
            p.hide();
        }

        aktifPeynirIndex = 0;
        peynirSayaci = 0;
        tekrarDeneTexture = new Texture("tekrar_dene.png");
        tekrarDeneButtonBounds = new Rectangle(1280 / 2f - 250, 720 / 2f - 50, 430, 150);

        yeniLevelTexture = new Texture("yenii_level.png");
        yeniLevelButtonBounds = new Rectangle(1280 / 2f - 250, 720 / 2f - 50, 470, 150);

        oyunBitti = false;
        yeniLevelAktif = false;
        yeniLevelBaslatildi = false;
        peynirYemeSesi = Gdx.audio.newSound(Gdx.files.internal("yemee.mp3"));
    }

    @Override
    public void render(float delta) {
        for (Platform platform : platformlar) {
            platform.update(delta);
        }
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


        for (Platform p : platformlar) {
            if (p.getType().equals("kaybolan") && p.isVisible()) {
                if (mouse.getBounds().overlaps(p.getBounds())) {
                    p.setVisible(false); // fare temas ettiyse kaybol
                }
            }
        }


        if (!oyunBitti) {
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
                    }
                }
            }
        }

        batch.begin();
        batch.draw(background, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        for (Platform platform : platformlar) platform.draw(batch);
        for (Cheese p : peynirler) {
            if (p.isVisible()) {
                p.draw(batch);
            }
        }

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
                        mouse = new Mouse(30, 150, "fare_sag.png", "fare_sol.png");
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

                    oyunBitti = false;
                    yeniLevelAktif = false;
                    toplam = 0;
                    aktifPeynirIndex = 0;
                    peynirSayaci = 0;
                    for (Cheese p : peynirler) p.hide();

                    mouse = new Mouse(30, 150, "fare_sag.png", "fare_sol.png");
                }
            }
        }


        if (!oyunBitti) {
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

        }

    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        if (platformlar.size == 0) {
            platformlar.add(new Platform(0, 250, 110, 35, "platform2.png"));
            platformlar.add(new Platform(0, 425, 110, 35, "platform2.png"));
            platformlar.add(new Platform(0, 600, 110, 35, "platform2.png"));
            platformlar.add(new Platform(170, 335, 110, 35, "platform2.png"));
            platformlar.add(new Platform(170, 510, 110, 35, "platform2.png"));
            platformlar.add(new Platform(300, 390, 120, 25, "platform2.png", "kayan", 590f));//kayan 590
            platformlar.add(new Platform(300, 590, 120, 25, "platform2.png", "kayan", 270f));//kayan 270
            platformlar.add(new Platform(690, 600, 180, 40, "platform2.png"));
            platformlar.add(new Platform(1170, 555, 110, 35, "platform2.png"));
            platformlar.add(new Platform(1010, 410, 110, 25, "platform2.png"));
            platformlar.add(new Platform(1190, 240, 90, 30, "platform2.png", "kaybolan"));// kaybolan platform
            altPlatform = new Platform(0, 0, 1280, 155, "alt2.png");
            platformlar.add(altPlatform);
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        background.dispose();
        for (Platform platform : platformlar) platform.dispose();
        mouse.dispose();
        butonlar.dispose();
        if (peynirYemeSesi != null) {
            peynirYemeSesi.dispose();
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                Vector3 touchPos = new Vector3(screenX, screenY, 0);
                camera.unproject(touchPos);

                if (butonlar.isRightButtonPressed(touchPos)) {
                    mouse.setMovingRight(true);
                } else if (butonlar.isLeftButtonPressed(touchPos)) {
                    mouse.setMovingLeft(true);
                } else if (butonlar.isJumpButtonPressed(touchPos)) {
                    mouse.jump();
                }
                return true;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                mouse.setMovingRight(false);
                mouse.setMovingLeft(false);
                return true;
            }
        });
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    public void reset() {
    }

}

