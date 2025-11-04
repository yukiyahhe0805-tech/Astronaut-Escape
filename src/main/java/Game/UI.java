package Game;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;

public class UI {
    
    Board board;
    Font arial40;

    public UI (Board board) {
        this.board = board;
        arial40 = new Font("Arial", Font.PLAIN, 40);
    }

    public void draw(Graphics2D g2) {

        // font type, style, size
        g2.setFont(arial40);
        g2.setColor(Color.white);

        // TODO: probably have to adjust x and y position
        g2.drawString("# Keys: " + board.player.hasKeys, 50, 50);
    }
}
