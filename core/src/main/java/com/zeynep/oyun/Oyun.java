package com.zeynep.oyun;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class Oyun extends Game {
    private OyunEkrani oyunEkrani;
    private OyunEkrani2 oyunEkrani2;
    private Music backgroundMusic;

    @Override
    public void create() {
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("oyunmuziki.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.5f);  
        backgroundMusic.play();
        setScreen(new Menu(this));
    }

    public void startGame() {
        if (oyunEkrani == null) {
            oyunEkrani = new OyunEkrani(this);
        } else {
            oyunEkrani.reset();
        }
        setScreen(oyunEkrani);
    }

    public void yeniLevelBaslat() {
        if (oyunEkrani2 == null) {
            oyunEkrani2 = new OyunEkrani2(this);
        } else {
            oyunEkrani2.reset();
        }
        setScreen(oyunEkrani2);
    }
    public void stopMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    public void playMusic() {
        if (backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void disposeMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.dispose();
        }
    }
}


