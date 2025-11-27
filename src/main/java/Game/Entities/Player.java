package Game.Entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import Game.GameManagement.Board;
import Game.GameManagement.KeyHandler;
import Game.Tools.UtilityTool;

/**
 * Represents the player character controlled by keyboard input.
 * Handles player movement, gravity switching, collisions, and object interactions.
 */
public class Player extends Entity {

    public Board board;
    public KeyHandler keyH;

    public final int screenX;
    public final int screenY;

    public int hasKeys = 0;
    public int keysNeeded = 3;
    public int hasWrenches = 0;
    public long lastHitTime = 0;

    private boolean isStunned = false;
    private long stunEndTime = 0;

    /**
     * Constructs the player with references to the board and key handler.
     * Initializes position, collision area, and sprite images.
     */
    public Player(Board board, KeyHandler keyH) {
        this.board = board;
        this.keyH = keyH;

        screenX = board.screenWidth / 2 - (board.tileSize / 2);
        screenY = board.screenHeight / 2 - (board.tileSize / 2);

        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidArea.width = 80;
        solidArea.height = 80;

        solidAreaDefaultX = solidArea.x = 8;
        solidAreaDefaultY = solidArea.y = 16;

        setDefaultValues();
        getPlayerImage();

        spriteWidth = idle1.getWidth();
        spriteHeight = idle1.getHeight();
    }

    /** Sets the default spawn position, stats, and gravity direction. */
    public void setDefaultValues() {
        worldX = board.tileSize * 20;
        worldY = board.tileSize * 44;
        speed = 8;
        direction = "idle";
        gravityDirection = "down";
        maxLife = 10;
        life = maxLife;
    }

    /** Resets player status, key counts, and input states. */
    public void reset() {
        setDefaultValues();
        hasKeys = 0;
        isStunned = false;
        stunEndTime = 0;
        spriteNum = 1;
        spriteCounter = 0;
        keyH.upPressed = false;
        keyH.downPressed = false;
        keyH.leftPressed = false;
        keyH.rightPressed = false;
        keyH.gravityUpPressed = false;
        keyH.gravityDownPressed = false;
    }

    /** Loads and scales all player animation images. */
    public void getPlayerImage() {
        idle1 = setup("idle1");
        idle2 = setup("idle2");

        idle1UP = setup("idle1UP");
        idle2UP = setup("idle2UP");

        left1 = setup("left1");
        left2 = setup("left2");
        left3 = setup("left3");
        left4 = setup("left4");

        left1UP = setup("left1UP");
        left2UP = setup("left2UP");
        left3UP = setup("left3UP");
        left4UP = setup("left4UP");

        right1 = setup("right1");
        right2 = setup("right2");
        right3 = setup("right3");
        right4 = setup("right4");
        
        right1UP = setup("right1UP");
        right2UP = setup("right2UP");
        right3UP = setup("right3UP");
        right4UP = setup("right4UP");
    }

    /** Helper method to load and scale an image resource. */
    public BufferedImage setup(String imageName) {
        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;
        try {
            InputStream is = getClass().getResourceAsStream("/player/" + imageName + ".png");
            if (is != null) {
                image = ImageIO.read(is);
                image = uTool.scaleImage(image, board.tileSize * 2, board.tileSize * 2);
            } else {
                throw new IOException("Image not found: " + imageName);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }

    public void updateSolidArea() {
        if ("up".equals(gravityDirection)) {
            // flip solid area vertically
            solidArea.y = spriteHeight - solidArea.height - solidAreaDefaultY;
        } else {
            // normal gravity (down)
            solidArea.y = solidAreaDefaultY;
        }

        // X remains same
        solidArea.x = solidAreaDefaultX;
    }

    /**
     * Updates player movement, gravity direction, and object interactions.
     * Also checks collisions, applies gravity, and handles stun behavior.
     */
    public void update() {
        if (board.ui.gamePaused) return;

        if (isStunned) {
            if (System.currentTimeMillis() >= stunEndTime) {
                isStunned = false;
            } else return;
        }

        boolean moving = false;

        if (keyH.gravityUpPressed) {
            gravityDirection = "up";
            keyH.gravityUpPressed = false;
        }
        if (keyH.gravityDownPressed) {
            gravityDirection = "down";
            keyH.gravityDownPressed = false;
        }

        updateSolidArea();

        if (keyH.leftPressed) {
            direction = "left";
            moving = true;
        } else if (keyH.rightPressed) {
            direction = "right";
            moving = true;
        } else {
            if (!direction.equals("idle")) {
                direction = "idle";
                spriteNum = 1;
                spriteCounter = 0;
            }
        }

        String previousDirection = direction;
        if ("down".equals(gravityDirection)) direction = "down";
        else if ("up".equals(gravityDirection)) direction = "up";

        collisionOn = false;
        board.checker.checkTile(this);

        if (!collisionOn) {
            if ("down".equals(gravityDirection)) worldY += speed;
            else if ("up".equals(gravityDirection)) worldY -= speed;
        }

        direction = previousDirection;

        if (!direction.equals("idle")) {
            collisionOn = false;
            board.checker.checkTile(this);
            if (!collisionOn) {
                switch (direction) {
                    case "left": worldX -= speed; break;
                    case "right": worldX += speed; break;
                }
            }
        }

        int objIndex = board.checker.checkObject(this, true);
        objectInteract(objIndex);

        if (worldX < 0) worldX = 0;
        if (worldY < 0) worldY = 0;
        if (worldX > board.worldWidth - board.tileSize * 2)
            worldX = board.worldWidth - board.tileSize * 2;
        if (worldY > board.worldHeight - board.tileSize * 2)
            worldY = board.worldHeight - board.tileSize * 2;

        spriteCounter++;
        if (moving) {
            if (spriteCounter > 8) {
                spriteCounter = 0;
                spriteNum++;
                if (spriteNum > 4) spriteNum = 1;
            }
        } else {
            if (spriteCounter > 20) {
                spriteCounter = 0;
                spriteNum++;
                if (spriteNum > 2) spriteNum = 1;
            }
        }
        for (MON_Alien alien : board.aliens) {
            if (alien != null) {
                alien.checkCollision();
            }
        }

    }

    public void takeDamage(int dmg) {
        life -= dmg;
        // ADDED - TESTING
        // need score decrease

        if (life < 0) life = 0;
        
        if (life <= 0) {
            board.ui.gameFinished = true;
            board.ui.gameOverReason = "caught";
        }
    }

    // Handles interaction between the player and game objects.
    public void objectInteract(int i) {
        if (i != 999 && board.obj[i] != null) {
            String objectName = board.obj[i].name;
            if (objectName == null) return;
            switch (objectName) {
                case "Key":
                    hasKeys++;
                    board.obj[i] = null;
                    board.ui.showMessage("You Picked Up a Key!");
                    break;
                case "Door":
                    if (hasKeys == 3) {
                        board.obj[i] = null;
                        hasKeys--;
                        board.ui.showMessage("You Escaped!");
                        board.ui.gameOverReason = "escaped";
                        board.ui.playTime = board.START_SECONDS - board.timer.getTimeLeft();
                        board.ui.gameFinished = true;
                    } else {
                        board.ui.showMessage("You Need 3 Keys to Open the Door!");
                    }
                    break;
                case "Wrench":
                    board.obj[i] = null;
                    hasWrenches++;
                    board.timer.addTime(5);
                    board.ui.showMessage("You Picked Up a Wrench! +5 seconds!");
                    break;
            }
        }
    }

    /** Applies stun effect for a set duration in seconds. */
    public void applyStun(int seconds) {
        isStunned = true;
        stunEndTime = System.currentTimeMillis() + (seconds * 1000L);
    }

    /** Returns whether the player is currently stunned. */
    public boolean isStunned() {
        return isStunned;
    }

    /** Draws the player sprite based on direction, gravity, and animation frame. */
    public void draw(Graphics2D g2) {
        BufferedImage image = null;

        if (gravityDirection.equals("up")) {
            switch (direction) {
                case "idle": image = (spriteNum == 1) ? idle1UP : idle2UP; break;
                case "left":
                    if (spriteNum == 1) image = left1UP;
                    if (spriteNum == 2) image = left2UP;
                    if (spriteNum == 3) image = left3UP;
                    if (spriteNum == 4) image = left4UP;
                    break;
                case "right":
                    if (spriteNum == 1) image = right1UP;
                    if (spriteNum == 2) image = right2UP;
                    if (spriteNum == 3) image = right3UP;
                    if (spriteNum == 4) image = right4UP;
                    break;
            }
        } else {
            switch (direction) {
                case "idle": image = (spriteNum == 1) ? idle1 : idle2; break;
                case "left":
                    if (spriteNum == 1) image = left1;
                    if (spriteNum == 2) image = left2;
                    if (spriteNum == 3) image = left3;
                    if (spriteNum == 4) image = left4;
                    break;
                case "right":
                    if (spriteNum == 1) image = right1;
                    if (spriteNum == 2) image = right2;
                    if (spriteNum == 3) image = right3;
                    if (spriteNum == 4) image = right4;
                    break;
            }
        }

        if (isStunned) {
            long timeRemaining = stunEndTime - System.currentTimeMillis();
            if ((timeRemaining / 200) % 2 == 0) {
                g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.7f));
            }
        }

        g2.drawImage(image, screenX, screenY, board.tileSize * 2, board.tileSize * 2, null);
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 1.0f));
    }
}
