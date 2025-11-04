package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Door extends SuperObject{

    Board board;
    
    public OBJ_Door(Board board) {

        this.board = board;

        name = "Door";

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Door.png"));
            uTool.scaleImage(image, board.tileSize * 2, board.tileSize * 2);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
