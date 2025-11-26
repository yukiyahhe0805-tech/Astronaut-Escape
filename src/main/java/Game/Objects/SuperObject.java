package Game.Objects;

import java.awt.image.BufferedImage;

import Game.GameManagement.Board;
import Game.Tools.UtilityTool;

import java.awt.Rectangle;
import java.awt.Graphics2D;

/**
 * Base class for all game objects such as keys, doors, wrenches, and wire traps.
 * Provides common properties and behaviors for collectible and interactive items.
 */
public class SuperObject {
    
    public BufferedImage image, image2, image3;
    public String name;
    public boolean collision = false;
    public int worldX, worldY;
    public Rectangle solidArea = new Rectangle(0, 0, 48, 48);
    public int solidAreaDefaultX = 0;
    public int solidAreaDefaultY = 0;
    UtilityTool uTool = new UtilityTool();

    // for resizing objects
    public int widthInTiles = 1;
    public int heightInTiles = 1;

    /**
     * Draws the object on the screen if it's within the visible camera area.
     *
     * @param g2 the Graphics2D context for rendering
     * @param board the game board reference for camera positioning
     */
    public void draw (Graphics2D g2, Board board) {

        int screenX = worldX - board.player.worldX + board.player.screenX;
        int screenY = worldY - board.player.worldY + board.player.screenY;

        // calculate pixel size dimensions based on width and height of specified object
        int pixelWidth = board.tileSize * widthInTiles;
        int pixelHeight = board.tileSize * heightInTiles;

        if (worldX + pixelWidth > board.player.worldX - board.player.screenX &&
            worldX - board.tileSize < board.player.worldX + board.player.screenX &&
            worldY + pixelHeight > board.player.worldY - board.player.screenY &&
            worldY - board.tileSize < board.player.worldY + board.player.screenY) {

                g2.drawImage(image, screenX, screenY, pixelWidth, pixelHeight, null);

            }
    }
}
