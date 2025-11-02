package Game;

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

    }
}
