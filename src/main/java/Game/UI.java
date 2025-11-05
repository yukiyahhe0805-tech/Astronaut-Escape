package Game;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;

public class UI {
    
    Board board;
    Graphics2D g2;
    Font arial40;
    Font arial80B;
    private Font titleFont;
    BufferedImage keyImage; // ----------
    BufferedImage Heart_Full, Heart_Half, Heart_Empty;
    public boolean messageOn = false;
    public String message = "";
    int messageTime = 0;
    public boolean gameFinished = false;
    public String gameOverReason = "";
    public int commandNum = 0;

    public double playTime;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    public UI (Board board) {
        this.board = board;

        arial40 = new Font("Arial", Font.PLAIN, 40);
        arial80B = new Font("Arial", Font.BOLD, 80);
        // NEW FONT
        try {
            InputStream is = getClass().getResourceAsStream("/fonts/ShapeBit.ttf");
            if (is == null) throw new IOException("Font file not found!");
            titleFont = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(Font.BOLD, 96f);
        } catch (Exception e) {
            e.printStackTrace();
            titleFont = new Font("Arial", Font.BOLD, 96);
        }



        OBJ_Key key = new OBJ_Key(board); // ----------
        keyImage = key.image;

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
            drawTitleScreen();
        }

        if (board.gameState == board.playState) {
            drawPlayerLife();

            // Draw game HUD (keys, timer, messages)
            if (gameFinished) {
                // Game over screen
                g2.setFont(arial40);
                g2.setColor(Color.white);

                String text;
                int textLength;
                int x;
                int y;

                if (gameOverReason.equals("escaped")) {
                    text = "You Escaped!";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2 - (board.tileSize * 3);
                    g2.drawString(text, x, y);

                    g2.setFont(arial80B);
                    g2.setColor(Color.yellow);
                    text = "Congratulations!";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2 + (board.tileSize * 2);
                    g2.drawString(text, x, y);

                    g2.setFont(arial40);
                    g2.setColor(Color.white);
                    text = "Your Time was: " + dFormat.format(playTime) + "s";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2 + (board.tileSize * 4);
                    g2.drawString(text, x, y);
                } else if (gameOverReason.equals("caught")) {
                    g2.setColor(Color.red);
                    text = "You were caught by an Alien!";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2;
                    g2.drawString(text, x, y);
                } else if (gameOverReason.equals("timeout")) {
                    g2.setColor(Color.orange);
                    text = "Time's up!";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2;
                    g2.drawString(text, x, y);
                } else {
                    text = "Game Over!";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2;
                    g2.drawString(text, x, y);
                }

                board.gameThread = null;
            } else {
                // Normal gameplay HUD
                g2.setFont(arial40);
                g2.setColor(Color.white);

                // Draw key counter (moved down to avoid overlapping hearts)
                g2.drawImage(keyImage, board.tileSize / 2, board.tileSize * 2, board.tileSize, board.tileSize, null);
                g2.drawString("x " + board.player.hasKeys, 75, board.tileSize * 2 + 40);

                // Draw timer
                int seconds = board.timer.getTimeLeft();
                g2.drawString("Time: " + seconds + "s", board.tileSize * 25, 65);

                // Draw messages (pickup notifications, etc.)
                if (messageOn) {
                    g2.setFont(g2.getFont().deriveFont(35F));
                    g2.drawString(message, board.tileSize / 2, board.tileSize * 17);
                    messageTime++;
                    if (messageTime > 100) {
                        messageTime = 0;
                        messageOn = false;
                    }
                }
            }
        }

        if (board.gameState == board.pauseState) {
            drawPlayerLife();
            drawPauseScreen();
        }

        if (board.gameState == board.finishedState) {
            // Future implementation
        }
    }

    public void drawTitleScreen() {

        g2.setColor(new Color(0,0,0));
        g2.fillRect(0,0,board.screenWidth, board.screenHeight);

        // TITLE NAME
        //g2.setFont(new Font("Courier New", Font.BOLD, 96));        // idk what our game title is yet
        g2.setFont(titleFont);
        String text = "SPACESCAPE";
        int x = getCenterX(text);
        int y = board.tileSize*3;

        // SHADOW
        g2.setColor(Color.black);
        g2.drawString(text, x+5, y+5);
        // MAIN COLOR
        g2.setColor(Color.white);
        g2.drawString(text, x, y);
        // GMAE IMAGE
        x = board.screenWidth/2 - (board.tileSize*2)/2;
        y += board.tileSize*2;
        g2.drawImage(board.player.idle1, x, y, board.tileSize*4, board.tileSize*4, null);

        // MENU
        g2.setFont(g2.getFont().deriveFont(Font.BOLD,48F));

        text = "NEW GAME";
        x = getCenterX(text);
        y += board.tileSize*8;
        g2.drawString(text, x, y);
        if(commandNum == 0) {
            g2.drawString(">", x-board.tileSize, y);
        }

        text = "QUIT";
        x = getCenterX(text);
        y += board.tileSize*3;
        g2.drawString(text, x, y);
        if(commandNum == 1) {
            g2.drawString(">", x-board.tileSize, y);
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

}
