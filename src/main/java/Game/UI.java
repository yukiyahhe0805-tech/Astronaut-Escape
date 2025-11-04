package Game;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;

public class UI {
    
    Board board;
    Font arial40;
    BufferedImage keyImage;
    public boolean messageON = false;
    public String message = "";

    public UI (Board board) {
        this.board = board;
        arial40 = new Font("Arial", Font.PLAIN, 40);

        OBJ_Key key = new OBJ_Key();
        keyImage = key.image;
    }

    public void showMessage(String text) {
        message = text;
        messageON = true;
    }

    public void draw(Graphics2D g2) {

        // font type, style, size
        g2.setFont(arial40);
        g2.setColor(Color.white);
        g2.drawImage(keyImage, board.tileSize/2, board.tileSize/2, board.tileSize, board.tileSize, null);

        // TODO: probably have to adjust x and y position
        g2.drawString("x " + board.player.hasKeys, 75, 65);

        // MESSAGE
        if (messageON == true) {
            // set font size
            g2.setFont(g2.getFont().deriveFont(35F));

            g2.drawString(message, board.tileSize/2, board.tileSize*17);
        }
    }
}
