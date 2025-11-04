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
            image2 = ImageIO.read(getClass().getResourceAsStream("/objects/Heart_Half.png"));
            image3 = ImageIO.read(getClass().getResourceAsStream("/objects/Heart_Empty.png"));
            image = uTool.scaleImage(image, board.tileSize, board.tileSize);
            image2 = uTool.scaleImage(image2, board.tileSize, board.tileSize);
            image3 = uTool.scaleImage(image3, board.tileSize, board.tileSize);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
