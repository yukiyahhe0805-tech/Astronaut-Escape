package Game.Objects;

import java.io.IOException;
import javax.imageio.ImageIO;

import Game.GameManagement.Board;

/**
 * Represents a key object that the player can collect.
 * The player needs to collect all keys to unlock the door and escape.
 */
public class OBJ_Key extends SuperObject {

    Board board;

    /**
     * Constructs a new Key object.
     * Loads and scales the key sprite image.
     *
     * @param board the game board reference
     */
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