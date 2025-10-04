package com.zeynep.oyun;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Cheese {
    private final float x;
    private final float y;
    private boolean visible;
    private final boolean collected;
    private final Texture texture;
    public Cheese(float x, float y) {
        this.x = x;
        this.y = y;
        this.visible = false;
        this.collected = false;
        texture = new Texture("peynir.png");
    }
    public Rectangle getRectangle() {
        return new Rectangle(x, y, texture.getWidth(), texture.getHeight());
    }

    public void show() {
        visible = true;
    }
    public void hide() {
        visible = false;
    }

    public boolean isVisible() {
        return visible;
    }
    public void draw(SpriteBatch batch) {
        if (visible && !collected) {
            batch.draw(texture, x, y, 60, 60);
        }
    }
    public void dispose() {
        texture.dispose();
    }

}
