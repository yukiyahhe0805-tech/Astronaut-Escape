package Game;

import java.io.IOException;
import javax.imageio.ImageIO;

public class OBJ_Wrench extends SuperObject {

    Board board;
    public int lifetimeCounter = 0;
    public int maxlifeTime = 300; // 5 seconds on screen?
    public boolean isActive = true;

    public OBJ_Wrench(Board board) {

        this.board = board;

        name = "Wrench";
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
