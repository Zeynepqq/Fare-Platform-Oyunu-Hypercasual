package com.zeynep.oyun;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
public class Mouse {
    private final Texture textureSag;
    private final Texture textureSol;
    private Texture aktifTexture;
    private float x, y;
    private final float width = 100;
    private final float height = 100;
    private final Rectangle bounds;
    private boolean movingRight = false;
    private boolean movingLeft = false;
    private boolean isJumping = false;
    private boolean isOnGround = false;
    private float velocityY = 0;
    private float delta;
    private final float gravity = -1200f;
    private final float jumpPower = 600f;
    private final float moveSpeed = 250f;
    public Mouse(float x, float y, String sagTexturePath, String solTexturePath) {
        this.x = x;
        this.y = y;
        textureSag = new Texture(sagTexturePath);
        textureSol = new Texture(solTexturePath);
        aktifTexture = textureSag;
        bounds = new Rectangle(x, y, width, height);
    }
    public void moveRightStep() {
        x += moveSpeed * delta;
        aktifTexture = textureSag;
    }
    public void moveLeftStep() {
        x -= moveSpeed * delta;
        aktifTexture = textureSol;
    }
    public void setMovingRight(boolean movingRight) {
        this.movingRight = movingRight;
    }
    public void setMovingLeft(boolean movingLeft) {
        this.movingLeft = movingLeft;
    }
    public void jump() {
        if (isOnGround && !isJumping) {
            isJumping = true;
            velocityY = jumpPower;
            isOnGround = false;
        }
    }
    public void update(float delta, Array<Platform> platformlar) {
        if (movingRight) {
            x += moveSpeed * delta;
            aktifTexture = textureSag;}
         if (movingLeft) {
            x -= moveSpeed * delta;
            aktifTexture = textureSol;
        }

        velocityY += gravity * delta;
        y += velocityY * delta;
        bounds.setPosition(x, y);


        isOnGround = false;
        for (Platform platform : platformlar) {
            Rectangle pBounds = platform.getBounds();
            if (bounds.overlaps(pBounds)) {

                if (y >= pBounds.y + pBounds.height / 2f && velocityY <= 0) {
                    y = pBounds.y + pBounds.height;
                    velocityY = 0;
                    isJumping = false;
                    isOnGround = true;
                    break;
                }
            }

            float platformCenter = pBounds.x + pBounds.width / 2f;
            float allowedRangeX = pBounds.width * 0.5f;


            boolean xOrtasinda = x + width / 2f > platformCenter - allowedRangeX / 2f &&
                x + width / 2f < platformCenter + allowedRangeX / 2f;

            boolean yukaridanIniyor = y >= pBounds.y + pBounds.height * 0.9f && velocityY <= 0;

            boolean alttanCarpiyor = y + height <= pBounds.y +3 && velocityY > 0;

            if (bounds.overlaps(pBounds) && xOrtasinda && yukaridanIniyor) {
                y = pBounds.y + pBounds.height;
                velocityY = 0;
                isJumping = false;
                isOnGround = true;
                break;
            }

            if (bounds.overlaps(pBounds) && xOrtasinda && alttanCarpiyor) {
                y = pBounds.y - height;
                velocityY = 0;
            }

        }

        if (x < 0) x = 0;
        if (x + width > 1280) x = 1280 - width;
        if (y < 0) {
            y = 0;
            velocityY = 0;
            isJumping = false;
        }
        bounds.setPosition(x, y);
    }
    public void draw(SpriteBatch batch) {
        batch.draw(aktifTexture, x, y, width, height);
    }
    public float getX() {
        return x;
    }
    public float getY() {
        return y;
    }
    public void dispose() {
        textureSag.dispose();
        textureSol.dispose();
    }
    public Rectangle getRectangle() {
        return new Rectangle(x, y, width, height);
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        bounds.setPosition(x, y);
    }
}

