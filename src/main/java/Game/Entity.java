package Game;

import java.awt.image.BufferedImage;
import java.awt.Rectangle;

public class Entity {
    public int worldX, worldY;
    public int speed;

    public BufferedImage idle1, idle2, left1, left2, left3, left4, right1, right2, right3, right4;
    public BufferedImage idle1UP, idle2UP, left1UP, left2UP, left3UP, left4UP, right1UP, right2UP, right3UP, right4UP;
    public String gravityDirection, direction;

    public int spriteCounter = 0;
    public int spriteNum = 1;

    public Rectangle solidArea;
    public int solidAreaDefaultX, solidAreaDefaultY;

    public boolean collisionOn = false;

    // CHARACTER STATUS
    // shared by players and monsters
    public int maxLife;
    public int life;

    public String name = "";
    protected Board board = null;

    public Entity(Board board) {
        this.board = board;
    }

    public Entity() {}

    public void update() {}
}
