package Game.Entities;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

<<<<<<< HEAD
import Game.GameManagement.Board;
=======
import Game.Board;
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f

/**
 * Represents an alien enemy in the game.
 * The alien moves randomly around the map and occasionally chases the player.
 * Contact with the alien results in game over for the player.
 */
public class MON_Alien extends Entity {

    private int moveCounter = 0;
    private int moveLimit;
    private Random rand = new Random();

    private BufferedImage left1, left2, right1, right2, front1;

    /**
     * Constructs a new Alien enemy.
     * Initializes alien position in a safe location away from walls and the player,
     * loads alien sprites, and sets up movement patterns.
     *
     * @param board the game board reference
     */
    public MON_Alien(Board board) {
        super(board);
        name = "Alien";
        speed = 2;
        direction = "right";

        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidArea.width = 48;
        solidArea.height = 48;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;

        boolean safeSpot = false;
        int col = 0, row = 0;
        int attempts = 0;


        while (!safeSpot && attempts < 500) {
            attempts++;
            col = rand.nextInt(board.maxWorldCol - 4) + 2;
            row = rand.nextInt(board.maxWorldRow - 4) + 2;
            int tileNum = board.tileM.mapTileNum[col][row];
            if (!board.tileM.tile[tileNum].collision) {
                worldX = col * board.tileSize;
                worldY = row * board.tileSize;
                collisionOn = false;
                board.checker.checkTile(this);
                if (!collisionOn &&
                        Math.abs(col - board.player.worldX / board.tileSize) > 8 &&
                        Math.abs(row - board.player.worldY / board.tileSize) > 8) {
                    safeSpot = true;
                }
            }
        }
        if (!safeSpot) {
            worldX = 0;
            worldY = 0;
            return;
        }

        getAlienImages();
        moveLimit = 60 + rand.nextInt(60);
    }

    public void getAlienImages() {
        try {
            left1 = ImageIO.read(getClass().getResourceAsStream("/aliens/Alienleft1.png"));
            left2 = ImageIO.read(getClass().getResourceAsStream("/aliens/Alienleft2.png"));
            right1 = ImageIO.read(getClass().getResourceAsStream("/aliens/Alienright1.png"));
            right2 = ImageIO.read(getClass().getResourceAsStream("/aliens/Alienright2.png"));
            front1 = ImageIO.read(getClass().getResourceAsStream("/aliens/Alienfront1.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update() {
        moveCounter++;

        switch (direction) {
            case "up": worldY -= speed; break;
            case "down": worldY += speed; break;
            case "left": worldX -= speed; break;
            case "right": worldX += speed; break;
        }

        collisionOn = false;
        board.checker.checkTile(this);

        if (collisionOn) {
            switch (direction) {
                case "up": direction = "down"; break;
                case "down": direction = "up"; break;
                case "left": direction = "right"; break;
                case "right": direction = "left"; break;
            }
        }

        if (moveCounter >= moveLimit) {
            moveCounter = 0;
            moveLimit = 60 + rand.nextInt(60);
            if (rand.nextInt(100) < 99) {
                int dx = board.player.worldX - worldX;
                int dy = board.player.worldY - worldY;
                if (Math.abs(dx) > Math.abs(dy)) {
                    direction = (dx > 0) ? "right" : "left";
                } else {
                    direction = (dy > 0) ? "down" : "up";
                }
            } else {
                int d = rand.nextInt(4);
                if (d == 0) direction = "up";
                else if (d == 1) direction = "down";
                else if (d == 2) direction = "left";
                else direction = "right";
            }
        }

        spriteCounter++;
        if (spriteCounter > 8) {
            spriteCounter = 0;
            spriteNum++;
            if (spriteNum > 2) spriteNum = 1;
        }
    }

    public void draw(java.awt.Graphics2D g2) {
        BufferedImage image = null;

        if (direction.equals("left")) {
            if (spriteNum == 1) image = left1;
            if (spriteNum == 2) image = left2;
        } else if (direction.equals("right")) {
            if (spriteNum == 1) image = right1;
            if (spriteNum == 2) image = right2;
        } else {
            image = front1;
        }

        int screenX = worldX - board.player.worldX + board.player.screenX;
        int screenY = worldY - board.player.worldY + board.player.screenY;

        g2.drawImage(image, screenX, screenY, (int)(board.tileSize * 1.8), (int)(board.tileSize * 1.8), null);
    }

    public void checkCollision() {
        long currentTime = System.currentTimeMillis();
        long invincibilityDuration = 2000;

        Rectangle playerArea = new Rectangle(
            board.player.worldX + board.player.solidArea.x,
            board.player.worldY + board.player.solidArea.y,
            board.player.solidArea.width,
            board.player.solidArea.height
        );

        Rectangle trapArea = new Rectangle(
            worldX + solidArea.x,
            worldY + solidArea.y,
            solidArea.width,
            solidArea.height
        );

        if (playerArea.intersects(trapArea)) {
            if (currentTime - board.player.lastHitTime > invincibilityDuration) {
            board.player.takeDamage(2);
            board.player.applyStun(1);
            board.player.lastHitTime = currentTime;
            board.ui.showMessage("Hit by Alien!");
            }
        }
    }
}