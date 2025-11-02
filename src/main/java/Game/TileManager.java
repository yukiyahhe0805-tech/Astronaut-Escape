package Game;

import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;

public class TileManager {

    Board gp;
    Tile[] tile;

    public TileManager(Board gp) {
        this.gp = gp;

        // creating 10 different types of tiles
        tile = new Tile[10];

        getTileImage();
    }

    public void getTileImage(){
        try {

            tile[0] = new Tile();
            tile[0].image = ImageIO.read(getClass().getResourceAsStream("/tiles/floor.png"));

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

    public void draw(Graphics2D g2) {

        g2.drawImage(tile[0].image, 0, 0, gp.tileSize, gp.tileSize, null);
    }
}
