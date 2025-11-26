package Game.Entities;

import java.awt.image.BufferedImage;

<<<<<<< HEAD
import Game.GameManagement.Board;
=======
import Game.Board;
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f

import java.awt.Rectangle;

/**
 * Base class for all game entities including players and monsters.
 * Provides common properties and behaviors such as position, movement, sprites, and collision detection.
 */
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

    /**
     * Constructs an Entity with a reference to the game board.
     *
     * @param board the game board reference
     */
    public Entity(Board board) {
        this.board = board;
    }

    /**
     * Default constructor for Entity.
     */
    public Entity() {}

    /**
     * Updates the entity's state. Intended to be overridden by subclasses.
     */
    public void update() {}
}