package Game;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;

public class MON_Alien extends Entity {

    private int moveCounter = 0;
    private int moveLimit;
    private BufferedImage image;
    private Random rand = new Random();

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

        // Random safe spawn
        boolean safeSpot = false;
        int col = 0, row = 0;

        while (!safeSpot) {
            col = rand.nextInt(board.maxWorldCol - 2);
            row = rand.nextInt(board.maxWorldRow - 2);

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

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/aliens/Alienfront1.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        moveLimit = 60 + rand.nextInt(60);
    }

    @Override
    public void update() {
        moveCounter++;

        // Movement by direction
        switch (direction) {
            case "up": worldY -= speed; break;
            case "down": worldY += speed; break;
            case "left": worldX -= speed; break;
            case "right": worldX += speed; break;
        }

        // Check for wall collision
        collisionOn = false;
        board.checker.checkTile(this);

        // Reverse direction if collided
        if (collisionOn) {
            switch (direction) {
                case "up": direction = "down"; break;
                case "down": direction = "up"; break;
                case "left": direction = "right"; break;
                case "right": direction = "left"; break;
            }
        }

        // When move limit reached, decide a new direction
        if (moveCounter >= moveLimit) {
            moveCounter = 0;
            moveLimit = 60 + rand.nextInt(60);

            // 20% chance to move toward player
            if (rand.nextInt(100) < 20) {
                int dx = board.player.worldX - worldX;
                int dy = board.player.worldY - worldY;

                if (Math.abs(dx) > Math.abs(dy)) {
                    direction = (dx > 0) ? "right" : "left";
                } else {
                    direction = (dy > 0) ? "down" : "up";
                }
            } 
            // Otherwise random movement
            else {
                int d = rand.nextInt(4);
                if (d == 0) direction = "up";
                else if (d == 1) direction = "down";
                else if (d == 2) direction = "left";
                else direction = "right";
            }
        }
    }

    public void draw(java.awt.Graphics2D g2) {
        int screenX = worldX - board.player.worldX + board.player.screenX;
        int screenY = worldY - board.player.worldY + board.player.screenY;
        g2.drawImage(image, screenX, screenY, (int)(board.tileSize * 1.8), (int)(board.tileSize * 1.8), null);
    }
}
