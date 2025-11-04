package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Wrench extends SuperObject {

    Board board;

    public OBJ_Wrench(Board board) {

        this.board = board;

        name = "Wrench";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Wrench.png"));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
