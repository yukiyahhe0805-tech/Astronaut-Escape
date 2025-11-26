package Game.Objects;

import javax.imageio.ImageIO;

import Game.GameManagement.Board;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.io.IOException;

/**
 * Represents an electrified wire trap that stuns the player on contact.
 * When triggered, the trap stuns the player for 5 seconds and reduces the timer by 5 seconds.
 * Has a 6-second cooldown after being triggered to prevent instant re-triggering.
 */
public class OBJ_WireTrap extends SuperObject {
    Board board;
    private long lastTriggerTime = 0;
    private static final long COOLDOWN_MS = 6000; // 6 seconds cooldown after 5-second stun

    // Visual size control - Change these values to adjust wire trap size
    private int displayWidth = 144;   // Width in pixels (48 = 1 tile, 96 = 2 tiles, 144 = 3 tiles)
    private int displayHeight = 48;  // Height in pixels

    /**
     * Constructs a new Wire Trap object.
     * Loads the wire trap sprite and sets up collision boundaries.
     *
     * @param board the game board reference
     */
    public OBJ_WireTrap(Board board) {
        this.board = board;
        name = "WireTrap";

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/tiles/BrokenWireWall.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        collision = false; // Don't block movement, just trigger effect
        solidArea = new Rectangle(0, 0, 144, 60); // Match collision area to display size
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
    }

    public void checkCollision() {
        long currentTime = System.currentTimeMillis();

        // Check if cooldown period has passed
        if (currentTime - lastTriggerTime < COOLDOWN_MS) {
            return;
        }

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
            lastTriggerTime = currentTime;
            // Apply electrocution effects
            board.player.applyStun(3); // 3-second stun
            board.timer.subtractTime(20); // Reduce time by 20 seconds
            board.ui.showMessage("Electrocuted! Stunned for 3 seconds and lost 20 seconds!");
        }
    }

    @Override
    public void draw(Graphics2D g2, Board board) {
        // Custom draw with specific size control
        int screenX = worldX - board.player.worldX + board.player.screenX;
        int screenY = worldY - board.player.worldY + board.player.screenY;

        // Only draw if on screen
        if (worldX + displayWidth > board.player.worldX - board.player.screenX &&
            worldX - board.tileSize < board.player.worldX + board.player.screenX &&
            worldY + displayHeight > board.player.worldY - board.player.screenY &&
            worldY - board.tileSize < board.player.worldY + board.player.screenY) {

            // Draw with custom size
            g2.drawImage(image, screenX, screenY, displayWidth, displayHeight, null);
        }
    }
}

