package Game.MapManagement;

import Game.Entities.MON_Alien;
import Game.GameManagement.Board;
import Game.Objects.OBJ_Door;
import Game.Objects.OBJ_Key;
import Game.Objects.OBJ_WireTrap;
import Game.MapManagement.GridPos;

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
        // empty object array
        for (int i = 0; i < board.obj.length; i++) {
            board.obj[i] = null;
        }
        board.aliens = null;

        // key positions
        GridPos[] keyPositions = {
                new GridPos(4, 20),
                new GridPos(31, 46),
                new GridPos(26, 16)
        };


        // Add keys
        for (int i = 0; i < keyPositions.length; i++) {
            int col = keyPositions[i].col;
            int row = keyPositions[i].row;


            board.obj[i] = new OBJ_Key(board);
            board.obj[i].worldX = col * board.tileSize;
            board.obj[i].worldY = row * board.tileSize;
            
            // debug line for position and index
            //System.out.println("Key " + (i+1) + " placed at (" + col + "," + row + ") with index " + i);
        }

        board.obj[3] = new OBJ_Door(board);
        board.obj[3].worldX = 48 * board.tileSize;
        board.obj[3].worldY = 4 * board.tileSize;

        // Add 3 wire traps at random positions
        setWireTraps();

        // Spawn aliens
        board.aliens = new MON_Alien[5];
        //Random rand = new Random();
        for (int i = 0; i < board.aliens.length; i++) {
            board.aliens[i] = new MON_Alien(board);
            //System.out.println("Alien " + (i+1) + " spawned at (" + board.aliens[i].worldX + ", " + board.aliens[i].worldY + ")");
        }
        //System.out.println("Total objects placed: Key, Door, Wrench, wire traps, " + board.aliens.length + " aliens");
    }

    public void setWireTraps() {
        // Wire trap positions
        GridPos[] trapPositions = {
                new GridPos(5, 18),
                new GridPos(33, 45),
                new GridPos(27, 16),
                new GridPos(17, 30),
                new GridPos(39, 35),
                new GridPos(36, 3),
                new GridPos(35, 40)
        };


        for (int i = 0; i < trapPositions.length; i++) {
            int index = findEmptySlot();
            if (index != -1) {
                int col = trapPositions[i].col;
                int row = trapPositions[i].row;


                board.obj[index] = new OBJ_WireTrap(board);
                board.obj[index].worldX = col * board.tileSize;
                board.obj[index].worldY = row * board.tileSize;

                //System.out.println("Wire trap " + (i+1) + " placed at (" + col + "," + row + ") with index " + index);
            } else {
                System.out.println("No empty slot found for wire trap " + (i + 1));
            }
        }
    }

    private int findEmptySlot() {
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] == null) return i;
        }
        return -1;
    }
}