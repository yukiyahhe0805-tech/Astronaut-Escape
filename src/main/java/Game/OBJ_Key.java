package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Key extends SuperObject {

    Board board;

    public OBJ_Key(Board board) {

        this.board = board;

        name = "Key";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Key.png"));
            image = uTool.scaleImage(image, board.tileSize, board.tileSize);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
