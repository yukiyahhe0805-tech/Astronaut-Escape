package Game.MapManagement;

import Game.Entities.Entity;
import Game.GameManagement.Board;

/**
 * Handles collision detection for entities in the game.
 * Checks for collisions between entities and tiles, as well as between entities and objects.
 */
public class CollisionChecker {

    public Board board;

    /**
     * Constructs a new CollisionChecker.
     *
     * @param board the game board reference
     */
    public CollisionChecker(Board board) {
        this.board = board;
    }

    /**
     * Checks if an entity is colliding with any tiles (walls).
     * Updates the entity's collisionOn flag if a collision is detected.
     *
     * @param entity the entity to check for tile collisions
     */
    public void checkTile(Entity entity) {

        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX/board.tileSize;
        int entityRightCol = entityRightWorldX/board.tileSize;
        int entityTopRow = entityTopWorldY/board.tileSize;
        int entityBottomRow = entityBottomWorldY/board.tileSize;

        // ADD DEBUG PRINTS TO SEE WHY PLAYER GETS BLOCKED

        int tileNum1, tileNum2;

        switch(entity.direction) {
        case "up":
            entityTopRow = (entityTopWorldY - entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = board.tileM.mapTileNum[entityRightCol][entityTopRow];

            /* System.out.println("Checking Tiles: " + entityLeftCol + entityBottomRow + " = " + tileNum1
                                + " and " + entityRightCol + entityBottomRow + " = " + tileNum2); */

            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
                // System.out.println("Collision Detected! UP");
            }
            break;
        case "down":
            entityBottomRow = (entityBottomWorldY + entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            tileNum2 = board.tileM.mapTileNum[entityRightCol][entityBottomRow];

            /* System.out.println("Checking Tiles: " + entityLeftCol + entityBottomRow + " = " + tileNum1
                                + " and " + entityRightCol + entityBottomRow + " = " + tileNum2); */

            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
                // System.out.println("Collision Detected! DOWN");
            }
            break;
        case "left":
            entityLeftCol= (entityLeftWorldX - entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = board.tileM.mapTileNum[entityLeftCol][entityBottomRow];

            /* System.out.println("Checking Tiles: " + entityLeftCol + entityBottomRow + " = " + tileNum1
                                + " and " + entityLeftCol + entityBottomRow + " = " + tileNum2); */

            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
                //System.out.println("Collision Detected! LEFT");
            }
            break;
        case "right":
            entityRightCol = (entityRightWorldX + entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityRightCol][entityTopRow];
            tileNum2 = board.tileM.mapTileNum[entityRightCol][entityBottomRow];

            /* System.out.println("Checking Tiles: " + entityRightCol + entityBottomRow + " = " + tileNum1
                                + " and " + entityRightCol + entityBottomRow + " = " + tileNum2); */

            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
                // System.out.println("Collision Detected! RIGHT");
            }
            break;   

        }
    }

    public int checkObject(Entity entity, boolean player) {

        int index = 999;

        // scanning object array
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null) {

                // get entity's solid area position
                entity.solidArea.x = entity.worldX + entity.solidArea.x;
                entity.solidArea.y = entity.worldY + entity.solidArea.y;

                // get object's solid area postiion
                board.obj[i].solidArea.x = board.obj[i].worldX + board.obj[i].solidArea.x;
                board.obj[i].solidArea.y = board.obj[i].worldY + board.obj[i].solidArea.y;

                // positions after moving
                switch (entity.direction) {
                case "up":
                    entity.solidArea.y -= entity.speed;
                    // checks if two rectangles are colliding
                    if (entity.solidArea.intersects(board.obj[i].solidArea)) {
                        //System.out.println("Collision UP!");

                        // check if object is solid
                        if (board.obj[i].collision == true) {
                            entity.collisionOn = true;
                        }
                        // check if the player is colliding
                        if (player == true) {
                            index = i;
                        }

                    }
                    break;
                case "down":
                    entity.solidArea.y += entity.speed;
                    if (entity.solidArea.intersects(board.obj[i].solidArea)) {
                        //System.out.println("Collision DOWN!");
                        if (board.obj[i].collision == true) {
                            entity.collisionOn = true;
                        }
                        if (player == true) {
                            index = i;
                        }
                    }
                    break;
                case "left":
                    entity.solidArea.x -= entity.speed;
                    if (entity.solidArea.intersects(board.obj[i].solidArea)) {
                        //System.out.println("Collision LEFT!");
                        if (board.obj[i].collision == true) {
                            entity.collisionOn = true;
                        }
                        if (player == true) {
                            index = i;
                        }
                    }
                    break;
                case "right":
                    entity.solidArea.x += entity.speed;
                    if (entity.solidArea.intersects(board.obj[i].solidArea)) {
                        //System.out.println("Collision RIGHT!");
                        if (board.obj[i].collision == true) {
                            entity.collisionOn = true;
                        }
                        if (player == true) {
                            index = i;
                        }
                    }
                    break;
                }

                // reset
                entity.solidArea.x = entity.solidAreaDefaultX;
                entity.solidArea.y = entity.solidAreaDefaultY;
                board.obj[i].solidArea.x = board.obj[i].solidAreaDefaultX;
                board.obj[i].solidArea.y = board.obj[i].solidAreaDefaultY;

            }
        }

        return index;

    }

}