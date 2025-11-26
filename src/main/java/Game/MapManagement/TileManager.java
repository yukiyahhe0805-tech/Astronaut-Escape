package Game.MapManagement;

import java.io.IOException;
import javax.imageio.ImageIO;

import Game.GameManagement.Board;
import Game.Entities.*;
import Game.Tools.UtilityTool;

import java.awt.Graphics2D;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;

/**
 * Manages all tile-related functionality including loading tile images and map data.
 * Handles the rendering of the game map based on tile data from text files.
 */
public class TileManager {

    public Board board;
    public Tile[] tile;
    public int mapTileNum[][];

    /**
     * Constructs a new TileManager and initializes the game map.
     * Loads tile images and reads the map layout from a file.
     *
     * @param board the game board reference
     */
    public TileManager(Board board) {
        this.board = board;

        // creating 10 different types of tiles
        tile = new Tile[10];

        mapTileNum = new int[board.maxWorldCol][board.maxWorldRow];

        getTileImage();
        loadMap("/maps/map01.txt");
    }

    public void getTileImage(){
            setup(0, "wallblue3", false);
            setup(1, "floor", true);
            setup(2, "star1", true);
            setup(3, "void", true);

            setup(4, "windowbotleft", false);
            setup(5, "windowbotmid", false);
            setup(6, "windowbotright", false);
            setup(7, "windowtopleft", false);
            setup(8, "windowtopmid", false);
            // setup(9, "windowtopright", false);

            setup(9, "cellblue", false);
    }

    public void setup(int index, String imageName, boolean collision) {

        UtilityTool uTool = new UtilityTool();
        try {
            tile[index] = new Tile();
            tile[index].image = ImageIO.read(getClass().getResourceAsStream("/tiles/" + imageName + ".png"));
            tile[index].image = uTool.scaleImage(tile[index].image, board.tileSize, board.tileSize);
            tile[index].collision = collision;

        } catch (IOException e){
            e.printStackTrace();
        }
    }

    public void loadMap(String mapFile) {

        try {
            InputStream is = getClass().getResourceAsStream(mapFile);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            int col = 0;
            int row = 0;

            // while loop to read map text file
            // read map line by line
            while (col < board.maxWorldCol && row < board.maxWorldRow) {

                String line = br.readLine();

                while (col < board.maxWorldCol) {
                    // store numbers from text file into array
                    String numbers[] = line.split(" ");

                    // change from string to integer
                    int num = Integer.parseInt(numbers[col]);

                    mapTileNum[col][row] = num;
                    col++;
                }

                if (col == board.maxWorldCol) {
                    col = 0;
                    row++;
                }
            }
            br.close();

        } catch(Exception e) {

        }
    }
    public void draw(Graphics2D g2) {

        int worldCol = 0;
        int worldRow = 0;

        // automate tile drawing
        while (worldCol < board.maxWorldCol && worldRow < board.maxWorldRow) {
            
            // decides which tile image to use
            int tileNum = mapTileNum[worldCol][worldRow];

            int worldX = worldCol * board.tileSize;
            int worldY = worldRow * board.tileSize;
            int screenX = worldX - board.player.worldX + board.player.screenX;
            int screenY = worldY - board.player.worldY + board.player.screenY;

            if (worldX + board.tileSize > board.player.worldX - board.player.screenX &&
                worldX - board.tileSize < board.player.worldX + board.player.screenX &&
                worldY + board.tileSize > board.player.worldY - board.player.screenY &&
                worldY - board.tileSize < board.player.worldY + board.player.screenY) {

                    g2.drawImage(tile[tileNum].image, screenX, screenY, null);
                }

            worldCol++;

            if (worldCol == board.maxWorldCol) 
            {
                worldCol = 0;
                worldRow++;
            }
        }

    }
    public boolean isSafeSpawn(int col, int row, Entity entity) {

        int tileNum = mapTileNum[col][row];
        if (tile[tileNum].collision) {
            return false;
        }

        int playerCol = board.player.worldX / board.tileSize;
        int playerRow = board.player.worldY / board.tileSize;

        if (Math.abs(col - playerCol) <= 8 && Math.abs(row - playerRow) <= 8) {
            return false;
        }

        int oldX = entity.worldX;
        int oldY = entity.worldY;

        entity.worldX = col * board.tileSize;
        entity.worldY = row * board.tileSize;

        entity.collisionOn = false;
        board.checker.checkTile(entity);

        boolean noCollision = !entity.collisionOn;
        entity.worldX = oldX;
        entity.worldY = oldY;

        return noCollision;
    }
}