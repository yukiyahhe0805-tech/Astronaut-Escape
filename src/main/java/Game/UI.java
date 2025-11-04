package Game;

import java.awt.Graphics2D;
import java.awt.Font;

public class UI {
    Board board;

    public UI (Board board) {
        this.board = board;
    }

    public void draw(Graphics2D g2) {

        g2.setFont(new Font("Arial", Font.PLAIN, 40));
    }
}
