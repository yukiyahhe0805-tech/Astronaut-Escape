package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Door extends SuperObject{
    
    public OBJ_Door() {

        name = "Door";

        // make the door 2x2
        widthInTiles = 2;
        heightInTiles = 2;

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Door.png"));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
