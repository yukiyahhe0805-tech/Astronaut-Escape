package Game;

import java.util.Random;

public class ResourceSetter {
    
    Board board;

    public ResourceSetter(Board board) {
        this.board = board;
    }

    // instantiate objects and place on the map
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
        board.obj[2].worldX = 27 * board.tileSize;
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
        System.out.println("Total objects placed: Key, Door, Wrench, " + countWireTraps() + " wire traps, " + board.aliens.length + " aliens");
    }

    private int countWireTraps() {
        int count = 0;
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && board.obj[i] instanceof OBJ_WireTrap) {
                count++;
            }
        }
        return count;
    }

    public void setWireTraps() {
        Random rand = new Random();
        int trapsPlaced = 0;
        int maxAttempts = 200;
        int attempts = 0;

        while (trapsPlaced < 3 && attempts < maxAttempts) {
            attempts++;

            // Generate random position
            int col = rand.nextInt(board.maxWorldCol - 4) + 2;
            int row = rand.nextInt(board.maxWorldRow - 4) + 2;

            // Check if this position is a WALL tile (tile type 0)
            if (board.tileM.mapTileNum[col][row] == 0) {
                // Count adjacent walls (in all 4 directions)
                int wallCount = 0;

                if (board.tileM.mapTileNum[col - 1][row] == 0) wallCount++; // Left
                if (board.tileM.mapTileNum[col + 1][row] == 0) wallCount++; // Right
                if (board.tileM.mapTileNum[col][row - 1] == 0) wallCount++; // Top
                if (board.tileM.mapTileNum[col][row + 1] == 0) wallCount++; // Bottom

                // Place trap if there are at least 2 adjacent walls
                if (wallCount >= 2) {
                    int index = findEmptySlot();
                    if (index != -1) {
                        board.obj[index] = new OBJ_WireTrap(board);
                        board.obj[index].worldX = col * board.tileSize;
                        board.obj[index].worldY = row * board.tileSize;
                        trapsPlaced++;
                        System.out.println("Wire trap " + trapsPlaced + " placed at col=" + col + ", row=" + row + " (on wall)");
                    }
                }
            }
        }

        if (trapsPlaced < 3) {
            System.out.println("Warning: Only placed " + trapsPlaced + " wire traps out of 3");
        }
    }

    private int findEmptySlot() {
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] == null) return i;
        }
        return -1;
    }
}
