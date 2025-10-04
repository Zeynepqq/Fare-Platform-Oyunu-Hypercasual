package com.zeynep.oyun;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Platform {
    private Texture texture;
    private float x, y;
    private float width, height;
    private Rectangle bounds;
    private String type;
    // Hareket için ek
    private float velocityX = 0;
    private int direction = 1; // 1 sağa, -1 sola

    private float baslangicX;
    private float maxKaymaMesafesi = 270f;

    private boolean visible = true;
    private float previousX;


    // Type belirtilmeyen constructor, diğerine yönlendirir
    public Platform(float x, float y, float width, float height, String texturePath) {
        this(x, y, width, height, texturePath, "normal");

    }

    // Type belirtilen constructor
    public Platform(float x, float y, float width, float height, String texturePath, String type) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.texture = new Texture(texturePath);
        this.type = type;
        this.bounds = new Rectangle(x, y, width, height);
        if (type.equals("kayan")) {
            velocityX = 130f; // hareket hızı (örnek)
            baslangicX = x;

        }
    }
    public Platform(float x, float y, float width, float height, String texturePath, String type, float maxKaymaMesafesi) {
        this(x, y, width, height, texturePath, type);
        if (type.equals("kayan")) {
            this.maxKaymaMesafesi = maxKaymaMesafesi;
        }
    }

    // Platform hareketi güncellemesi (kayan platformlar için)
    public void update(float delta) {
        if (type.equals("kayan")) {
            x += velocityX * direction * delta;
            if (x > baslangicX + maxKaymaMesafesi) {
                x = baslangicX + maxKaymaMesafesi;
                direction = -1;
            } else if (x < baslangicX) {
                x = baslangicX;
                direction = 1;
            }
            bounds.setPosition(x, y);
        }
    }
    public void draw(SpriteBatch batch) {
        if (visible) {
            batch.draw(texture, x, y, width, height);
        }
    }

    public void dispose() {
        texture.dispose();
    }

    public Rectangle getBounds() {
        return visible ? bounds : new Rectangle(0, 0, 0, 0);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        bounds.setPosition(x, y);
    }

    public float getX() { return x; }

    public float getY() { return y; }

    public float getWidth() { return width; }

    public float getHeight() { return height; }

    public String getType() { return type; }
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public boolean isVisible() {
        return visible;
    }

}
