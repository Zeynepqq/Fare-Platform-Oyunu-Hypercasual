package com.zeynep.oyun;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
public class Buton {

    private Texture leftButtonTexture, rightButtonTexture, jumpButtonTexture;
    private Rectangle leftButtonBounds, rightButtonBounds, jumpButtonBounds;

    public Buton() {
        leftButtonTexture = new Texture("left_button.png");
        rightButtonTexture = new Texture("right_button.png");
        jumpButtonTexture = new Texture("jump_button.png");


        leftButtonBounds = new Rectangle(1020, 50, 125, 125);
        rightButtonBounds = new Rectangle(1130, 50, 125, 125);
        jumpButtonBounds = new Rectangle(50, 50, 125, 125);
    }


    public void draw(SpriteBatch batch) {
        batch.draw(leftButtonTexture, leftButtonBounds.x, leftButtonBounds.y, leftButtonBounds.width, leftButtonBounds.height);
        batch.draw(rightButtonTexture, rightButtonBounds.x, rightButtonBounds.y, rightButtonBounds.width, rightButtonBounds.height);
        batch.draw(jumpButtonTexture, jumpButtonBounds.x, jumpButtonBounds.y, jumpButtonBounds.width, jumpButtonBounds.height);
    }

    public boolean isLeftButtonPressed(Vector3 touchPos) {
        return leftButtonBounds.contains(touchPos.x, touchPos.y);
    }

    public boolean isRightButtonPressed(Vector3 touchPos) {
        return rightButtonBounds.contains(touchPos.x, touchPos.y);
    }

    public boolean isJumpButtonPressed(Vector3 touchPos) {
        return jumpButtonBounds.contains(touchPos.x, touchPos.y);
    }

    public void dispose() {
        leftButtonTexture.dispose();
        rightButtonTexture.dispose();
        jumpButtonTexture.dispose();
    }
}
