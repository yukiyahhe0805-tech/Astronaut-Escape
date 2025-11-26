package Game.Objects;

import java.io.IOException;
import javax.imageio.ImageIO;

import Game.GameManagement.Board;

/**
 * Represents a wrench power-up that adds time to the countdown timer.
 * When collected, the wrench adds 5 seconds to the player's remaining time.
 * Wrenches have a limited lifetime and disappear after a certain duration.
 */
public class OBJ_Wrench extends SuperObject {

    Board board;
    public int lifetimeCounter = 0;
    public int maxlifeTime = 300; // 5 seconds on screen?
    public boolean isActive = true;

    /**
     * Constructs a new Wrench object.
     * Loads and scales the wrench sprite image.
     *
     * @param board the game board reference
     */
    public OBJ_Wrench(Board board) {

        this.board = board;

        name = "Wrench";

        widthInTiles = (int)(1.5);
        heightInTiles = (int)(1.5);

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/Wrench.png"));
            image = uTool.scaleImage(image, board.tileSize, board.tileSize);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // handle disappearing wrenches
    public void update() {
        if (isActive) {
            lifetimeCounter++;
            if (lifetimeCounter >= maxlifeTime) {
                isActive = false;
            }
        }
    }
}