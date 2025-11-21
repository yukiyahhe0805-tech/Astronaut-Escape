package Game;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;


/**
 * Represents an alien enemy in the game.
 * The alien moves randomly around the map and occasionally chases the player.
 * Contact with the alien results in game over for the player.
 */
public class MON_Alien extends Entity {

    private static final int SOLID_AREA_OFFSET_X = 8;
    private static final int SOLID_AREA_OFFSET_Y = 16;
    private static final int SOLID_AREA_SIZE = 48;
    private static final int SAFE_SPAWN_ATTEMPT_LIMIT = 500;
    private static final int MIN_SPAWN_MARGIN = 2;
    private static final int MAX_MOVE_LIMIT_BASE = 60;
    private static final int CHASE_PROBABILITY = 99;
    private static final double SPRITE_SCALE_FACTOR = 1.8;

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
        initializeBasicProperties();
        initializeSolidArea();
        initializeSprites();
        findSafeSpawnPosition();
        initializeMovementParameters();
    }
    private void initializeBasicProperties() {
        name = "Alien";
        speed = 2;
        direction = "right";
    }

    private void initializeSolidArea() {
        solidArea = new Rectangle();
        solidArea.x = SOLID_AREA_OFFSET_X;
        solidArea.y = SOLID_AREA_OFFSET_Y;
        solidArea.width = SOLID_AREA_SIZE;
        solidArea.height = SOLID_AREA_SIZE;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }

    private void initializeSprites() {
        getAlienImages();
    }

    private void initializeMovementParameters() {
        moveCounter = 0;
        moveLimit = 60 + rand.nextInt(60);
    }

    private void findSafeSpawnPosition() {
        boolean safeSpot = false;
        int attempts = 0;

        while (!safeSpot && attempts < SAFE_SPAWN_ATTEMPT_LIMIT) {
            attempts++;
            int col = rand.nextInt(board.maxWorldCol - (MIN_SPAWN_MARGIN * 2)) + MIN_SPAWN_MARGIN;
            int row = rand.nextInt(board.maxWorldRow - (MIN_SPAWN_MARGIN * 2)) + MIN_SPAWN_MARGIN;

            if (isValidSpawn(col, row)) {
                worldX = col * board.tileSize;
                worldY = row * board.tileSize;
                safeSpot = true;
            }
        }

        if (!safeSpot) {
            worldX = 0;
            worldY = 0;
        }
    }

    private boolean isValidSpawn(int col, int row) {
        int tileNum = board.tileM.mapTileNum[col][row];
        if (board.tileM.tile[tileNum].collision) return false;

        int oldX = worldX;
        int oldY = worldY;

        worldX = col * board.tileSize;
        worldY = row * board.tileSize;

        collisionOn = false;
        board.checker.checkTile(this);

        boolean valid =
            !collisionOn &&
            Math.abs(col - board.player.worldX / board.tileSize) > 8 &&
            Math.abs(row - board.player.worldY / board.tileSize) > 8;

        worldX = oldX;
        worldY = oldY;

        return valid;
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

    moveInCurrentDirection();
    handleTileCollision();
    updateChaseOrRandom();
    updateSpriteAnimation();
    }

    private void moveInCurrentDirection() {
    switch (direction) {
        case "up": worldY -= speed; break;
        case "down": worldY += speed; break;
        case "left": worldX -= speed; break;
        case "right": worldX += speed; break;
    }
    }
    private void handleTileCollision() {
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
}
    private void updateChaseOrRandom() {
        if (moveCounter >= moveLimit) {
            moveCounter = 0;
            moveLimit = MAX_MOVE_LIMIT_BASE + rand.nextInt(MAX_MOVE_LIMIT_BASE);

            if (rand.nextInt(100) < CHASE_PROBABILITY) {
                chasePlayer();
            } else {
                randomDirection();
            }
        }
    }

    private void chasePlayer() {
        int dx = board.player.worldX - worldX;
        int dy = board.player.worldY - worldY;

        if (Math.abs(dx) > Math.abs(dy)) {
            direction = (dx > 0) ? "right" : "left";
        } else {
            direction = (dy > 0) ? "down" : "up";
        }
    }

    private void randomDirection() {
        int d = rand.nextInt(4);
        if (d == 0) direction = "up";
        else if (d == 1) direction = "down";
        else if (d == 2) direction = "left";
        else direction = "right";
    }
    private void updateSpriteAnimation() {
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

        g2.drawImage(image, screenX, screenY,(int)(board.tileSize * SPRITE_SCALE_FACTOR),(int)(board.tileSize * SPRITE_SCALE_FACTOR),null);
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