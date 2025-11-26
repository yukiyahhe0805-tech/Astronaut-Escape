package Game.Objects;

import java.io.IOException;
import javax.imageio.ImageIO;

import Game.GameManagement.Board;

/**
 * Represents a heart object used to display player health in the HUD.
 * Contains three states: full heart, half heart, and empty heart.
 */
public class OBJ_Heart extends SuperObject {

    Board board;

    /**
     * Constructs a new Heart object.
     * Loads and scales the heart sprite images (full, half, and empty).
     *
     * @param board the game board reference
     */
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