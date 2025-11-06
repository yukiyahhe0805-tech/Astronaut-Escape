package Game;

import java.util.Random;

/**
 * Handles the placement and spawning of game objects and entities.
 * Places keys, doors, wrenches, wire traps, and aliens on the game map at fixed or random positions.
 */
public class ResourceSetter {
    
    Board board;

    /**
     * Constructs a new ResourceSetter.
     *
     * @param board the game board reference
     */
    public ResourceSetter(Board board) {
        this.board = board;
    }

    /**
     * Initializes and places all game objects on the map.
     * Sets up keys, doors, wrenches, wire traps, and spawns aliens at their starting positions.
     */
    public void setObject() {

        // object type
        board.obj[0] = new OBJ_Key(board);
        // object location
        board.obj[0].worldX = 5 * board.tileSize;
        board.obj[0].worldY = 20 * board.tileSize;

        board.obj[1] = new OBJ_Key(board);
        // object location
        board.obj[1].worldX = 31 * board.tileSize;
        board.obj[1].worldY = 46 * board.tileSize;

        board.obj[2] = new OBJ_Key(board);
        // object location
        board.obj[2].worldX = 26 * board.tileSize;
        board.obj[2].worldY = 16 * board.tileSize;

        board.obj[4] = new OBJ_Door(board);
        board.obj[4].worldX = 48 * board.tileSize;
        board.obj[4].worldY = 4 * board.tileSize;

        // Add 3 wire traps at random positions
        setWireTraps();

        // Spawn aliens
        board.aliens = new MON_Alien[1];
        Random rand = new Random();
        for (int i = 0; i < board.aliens.length; i++) {
            board.aliens[i] = new MON_Alien(board);
            System.out.println("Alien " + (i+1) + " spawned at x=" + board.aliens[i].worldX + ", y=" + board.aliens[i].worldY);
        }
        System.out.println("Total objects placed: Key, Door, Wrench,  wire traps, " + board.aliens.length + " aliens");
    }



    public void setWireTraps() {
        // Wire Trap 1
        int index1 = findEmptySlot();
        if (index1 != -1) {
            board.obj[index1] = new OBJ_WireTrap(board);
            board.obj[index1].worldX = 5 * board.tileSize;  // Change X coordinate
            board.obj[index1].worldY = 18 * board.tileSize; // Change Y coordinate
            System.out.println("Wire trap 1 placed at (5, 18)");
        }

        // Wire Trap 2
        int index2 = findEmptySlot();
        if (index2 != -1) {
            board.obj[index2] = new OBJ_WireTrap(board);
            board.obj[index2].worldX = 33 * board.tileSize;
            board.obj[index2].worldY = 45 * board.tileSize;
            System.out.println("Wire trap 2 placed at (30, 46)");
        }

        // Wire Trap 3
        int index3 = findEmptySlot();
        if (index3 != -1) {
            board.obj[index3] = new OBJ_WireTrap(board);
            board.obj[index3].worldX = 27 * board.tileSize;
            board.obj[index3].worldY = 16 * board.tileSize;
            System.out.println("Wire trap 3 placed at (27, 15)");
        }

        // Wire Trap 4
        int index4 = findEmptySlot();
        if (index4 != -1) {
            board.obj[index4] = new OBJ_WireTrap(board);
            board.obj[index4].worldX = 17 * board.tileSize;
            board.obj[index4].worldY = 30 * board.tileSize;
            System.out.println("Wire trap 4 placed at (15, 30)");
        }

        // Wire Trap 5
        int index5 = findEmptySlot();
        if (index5 != -1) {
            board.obj[index5] = new OBJ_WireTrap(board);
            board.obj[index5].worldX = 39 * board.tileSize;
            board.obj[index5].worldY = 35 * board.tileSize;
            System.out.println("Wire trap 5 placed at (40, 35)");
        }

        // Wire Trap 6
        int index6 = findEmptySlot();
        if (index6 != -1) {
            board.obj[index5] = new OBJ_WireTrap(board);
            board.obj[index5].worldX = 36 * board.tileSize;
            board.obj[index5].worldY = 3 * board.tileSize;
            System.out.println("Wire trap 6 placed at (40, 35)");
        }

        // Wire Trap 7
        int index7 = findEmptySlot();
        if (index7 != -1) {
            board.obj[index7] = new OBJ_WireTrap(board);
            board.obj[index7].worldX = 35 * board.tileSize;  // Change X coordinate
            board.obj[index7].worldY = 40 * board.tileSize;  // Change Y coordinate
            System.out.println("Wire trap 7 placed at (10, 10)");
        }

    }




    private int findEmptySlot() {
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] == null) return i;
        }
        return -1;
    }
}