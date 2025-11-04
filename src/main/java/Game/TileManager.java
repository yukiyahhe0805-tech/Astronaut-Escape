package Game;

import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;

// TODO:
// fix map text file size - generation is not matching up with size limits

public class TileManager {

    Board board;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(Board board) {
        this.board = board;

        // creating 10 different types of tiles
        tile = new Tile[10];

        mapTileNum = new int[board.maxWorldCol][board.maxWorldRow];

        getTileImage();
        loadMap("/maps/map01.txt");
    }

    public void getTileImage(){
        try {

            tile[0] = new Tile();
            tile[0].image = ImageIO.read(getClass().getResourceAsStream("/tiles/wall.png"));

            // setting the floors to be solid for now
            tile[1] = new Tile();
            tile[1].image = ImageIO.read(getClass().getResourceAsStream("/tiles/floor.png"));
            tile[1].collision = true;

            tile[2] = new Tile();
            tile[2].image = ImageIO.read(getClass().getResourceAsStream("/tiles/star1.png"));

            tile[3] = new Tile();
            tile[3].image = ImageIO.read(getClass().getResourceAsStream("/tiles/void.png"));

            /* to add more:
            tile[1] = new Tile();
            tile[1].image = ImageIO.read(getClass().getResourceAsStream("/tiles/floor.png"));

            tile[2] = new Tile();
            tile[2].image = ImageIO.read(getClass().getResourceAsStream("/tiles/floor.png"));
            */

        } catch(IOException e) {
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
                    g2.drawImage(tile[tileNum].image, screenX, screenY, board.tileSize, board.tileSize, null);
                }

            worldCol++;

            if (worldCol == board.maxWorldCol) 
            {
                worldCol = 0;
                worldRow++;
            }
        }

    }
}
