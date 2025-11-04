package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Door extends SuperObject{

    Board board;
    
    public OBJ_Door(Board board) {
        
        this.board = board;

        name = "Door";

        // make the door 2x2
        widthInTiles = 2;
        heightInTiles = 2;

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Door.png"));

        } catch (IOException e) {
            e.printStackTrace();
        }

        // set solid area -- test values for now
        solidArea.x = 80;
        solidArea.y = 160;

        // collision = true; // not colliding for now so comment out

    }
}
