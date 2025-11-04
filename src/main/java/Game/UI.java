package Game;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;

public class UI {
    
    Board board;
    Graphics2D g2;
    Font arial40;
    Font arial80B;
    // BufferedImage keyImage;
    BufferedImage Heart_Full, Heart_Half, Heart_Empty;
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

        // OBJ_Key key = new OBJ_Key(board);
        // keyImage = key.image;

        // CREATE HUD OBJECT
        SuperObject heart = new OBJ_Heart(board);
        Heart_Full = heart.image;
        Heart_Half = heart.image2;
        Heart_Empty = heart.image3;
    }

    public void showMessage(String text) {
        message = text;
        messageOn = true;
    }

    public void draw(Graphics2D g2) {

        this.g2 = g2;
        g2.setFont(arial40);
        g2.setColor(Color.white);

        if (board.gameState == board.titleState) {
            // drawTitleScreen();
        }

        if (board.gameState == board.playState) {
            drawPlayerLife();

        }

        if (board.gameState == board.pauseState) {
            drawPlayerLife();
            drawPauseScreen();
        }
    }

    public void drawPauseScreen() {

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 80F));
        String text = "GAME PAUSED";
        int x = getCenterX(text);

        int y = board.screenHeight/2;
        g2.drawString(text, x, y);

    }

    public int getCenterX(String text){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = board.screenWidth/2 - length/2;
        return x;
    }
    
    public void drawPlayerLife() {
        int x = board.tileSize/2;
        int y = board.tileSize/2;
        int i = 0;

        // DRAW MAX LIFE
        while (i < board.player.maxLife/2) {
            g2.drawImage(Heart_Empty, x, y, null);
            i++;
            x += board.tileSize;
        }

        // RESET
        x = board.tileSize/2;
        y = board.tileSize/2;
        i = 0;

        // DRAW CURRENT LIFE
        while (i < board.player.life) {
            g2.drawImage(Heart_Half, x, y, null);
            i++;
            if (i < board.player.life) {
                g2.drawImage(Heart_Full, x, y, null);
            }
            i++;
            x += board.tileSize;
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
