package Game;

import java.awt.image.BufferedImage;
import java.awt.Graphics2D;

public class SuperObject {
    
    public BufferedImage image;
    public String name;
    public boolean collision = false;
    public int worldX, worldY;

    public void draw (Graphics2D g2, Board board) {

        int screenX = worldX - board.player.worldX + board.player.screenX;
        int screenY = worldY - board.player.worldY + board.player.screenY;

        if (worldX + board.tileSize > board.player.worldX - board.player.screenX &&
            worldX - board.tileSize < board.player.worldX + board.player.screenX &&
            worldY + board.tileSize > board.player.worldY - board.player.screenY &&
            worldY - board.tileSize < board.player.worldY + board.player.screenY) {

                g2.drawImage(image, screenX, screenY, board.tileSize, board.tileSize, null);

            }
    }
}

