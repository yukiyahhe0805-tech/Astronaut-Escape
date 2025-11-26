package Game.Objects;

import java.io.IOException;
import javax.imageio.ImageIO;

import Game.GameManagement.Board;

/**
 * Represents the exit door that the player must reach to escape.
 * The door requires the player to have collected all keys before it can be opened.
 * Opening the door successfully completes the game.
 */
public class OBJ_Door extends SuperObject{

    Board board;
    
    /**
     * Constructs a new Door object.
     * Loads and scales the door sprite image (2x2 tiles in size).
     *
     * @param board the game board reference
     */
    public OBJ_Door(Board board) {

        this.board = board;

        name = "Door";

        widthInTiles = 2;
        heightInTiles = 2;

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Door.png"));
            image = uTool.scaleImage(image, board.tileSize * 2, board.tileSize * 2);

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}