package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Heart extends SuperObject {

    Board board;

    public OBJ_Heart(Board board) {

        this.board = board;
        
        name = "Heart";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Heart_Full.png"));
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Heart_Half.png"));
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Heart_Empty.png"));
            // scaling?

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
