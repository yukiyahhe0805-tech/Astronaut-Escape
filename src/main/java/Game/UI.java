package Game;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;

public class UI {
    
    Board board;
    Font arial40;
    Font arial80B;
    BufferedImage keyImage;
    public boolean messageOn = false;
    public String message = "";
    int messageTime = 0;
    public boolean gameFinished = false;

    double playTime;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    public UI (Board board) {
        this.board = board;

        // new fonts here
        arial40 = new Font("Arial", Font.PLAIN, 40);
        arial80B = new Font("Arial", Font.BOLD, 80);

        OBJ_Key key = new OBJ_Key();
        keyImage = key.image;
    }

    public void showMessage(String text) {
        message = text;
        messageOn = true;
    }

    public void draw(Graphics2D g2) {

        if (gameFinished == true) {

            g2.setFont(arial40);
            g2.setColor(Color.white);

            String text;
            int textLength;
            int x;
            int y;

            text = "You Escaped!";
            textLength = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
            // get coordinates of where to display game finish message
            x = board.screenWidth/2 - textLength/2;
            y = board.screenHeight/2 - (board.tileSize*3);
            g2.drawString(text, x, y);

            text = "Your Time was: " + dFormat.format(playTime) + "s";
            textLength = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
            // get coordinates of where to display game finish message
            x = board.screenWidth/2 - textLength/2;
            y = board.screenHeight/2 + (board.tileSize*4);
            g2.drawString(text, x, y);

            g2.setFont(arial80B);
            g2.setColor(Color.yellow);
            text = "Congratulations!";
            textLength = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
            x = board.screenWidth/2 - textLength/2;
            y = board.screenHeight/2 + (board.tileSize*2);
            g2.drawString(text, x, y);

            // stop game thread to end the game
            board.gameThread = null;


        } else {

            /* if (board.gameState == board.titleState) {
                drawTitleScreen();
            }
                */

            // font type, style, size
            g2.setFont(arial40);
            g2.setColor(Color.white);
            g2.drawImage(keyImage, board.tileSize/2, board.tileSize/2, board.tileSize, board.tileSize, null);

            // TODO: probably have to adjust x and y position
            g2.drawString("x " + board.player.hasKeys, 75, 65);

            // TIME
            playTime += (double)1/60;
            g2.drawString("Time : " + dFormat.format(playTime) + "s", board.tileSize*27, 65);

            // MESSAGE
            if (messageOn == true) {
                // set font size
                g2.setFont(g2.getFont().deriveFont(35F));

                g2.drawString(message, board.tileSize/2, board.tileSize*17);

                messageTime++;

                // stop displaying message after certain amount of time (in frames - right now its after 100 frames)
                if (messageTime > 100) {
                    messageTime = 0;
                    messageOn = false;
                }
            }
        }
    }

    /* finish later
    public void drawTitleScreen() {

        // TITLE NAME
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 96F));
        // idk what our game title is yet
        String text = "Escape The Alien Spaceship";
        
    }
    */
}
