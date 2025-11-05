package Game;

//import java.awt.Graphics2D;
//import java.awt.Color;
//import java.awt.Font;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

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

    private final List<Star> stars = new ArrayList<>();
    private final int STAR_COUNT = 100;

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

        // STAR INITIATE
        for (int i = 0; i < STAR_COUNT; i++) {
            int x = (int)(Math.random() * board.screenWidth);
            int y = (int)(Math.random() * board.screenHeight);
            double phase = Math.random() * Math.PI * 2;
            int size = Math.random() < 0.2 ? 3 : 2;
            stars.add(new Star(x, y, phase, size));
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

<<<<<<< HEAD
    private static class Star {
        int x, y, size;
        double phase;
        Star(int x, int y, double phase, int size) {
            this.x = x;
            this.y = y;
            this.phase = phase;
            this.size = size;
        }
    }

    /*public void draw(Graphics2D g2) {
    public int calculateScore() {

        int timeScore = Math.max(0, (int)(board.timer.getTimeLeft() * 10)); // 10 points per second left
        int keyScore = board.player.hasKeys * 50; // 50 points per key collected
        int wrenchScore = board.player.hasWrenches * 100; // 100 points per wrench collected

        int totalScore = timeScore + keyScore + wrenchScore;
        return totalScore;
    }

    public void draw(Graphics2D g2) {
>>>>>>> a609746 (Added score calculation based off time, keys, and wrenches)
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

                // GAME WIN SCREEN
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

                    g2.setFont(arial40);
                    g2.setColor(Color.white);
                    text = "Final Score: " + calculateScore() + "points";
                    textLength = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
                    x = board.screenWidth / 2 - textLength / 2;
                    y = board.screenHeight / 2 + (board.tileSize * 5); // below time
                    g2.drawString(text, x, y);

                // GAME LOSS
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
                g2.drawString(board.player.hasKeys + "/" + board.player.keysNeeded, 75, board.tileSize * 2 + 40);

                // Display Time
                int seconds = board.timer.getTimeLeft();
                g2.drawString("Time: " + seconds + "s", board.tileSize * 25, 65);

                // Display Score
                g2.drawString("Score: " + calculateScore(), board.tileSize * 20, 65);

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
    }*/

    public void draw(Graphics2D g2) {
        this.g2 = g2;

        if (board.gameState == board.titleState) {
            drawTitleScreen();
            return;
        }

        drawPlayerLife();

        if (gameFinished) {
            drawGameOverScreen();
            return;
        }

        if (board.gameState == board.playState) {
            drawHUD();
        } else if (board.gameState == board.pauseState) {
            drawPauseScreen();
        }
    }

    private void drawHUD() {
        g2.setFont(arial40);
        g2.setColor(Color.white);
        g2.drawImage(keyImage, board.tileSize / 2, board.tileSize * 2, board.tileSize, board.tileSize, null);
        g2.drawString("x " + board.player.hasKeys, 75, board.tileSize * 2 + 40);

        int seconds = board.timer.getTimeLeft();
        g2.drawString("Time: " + seconds + "s", board.tileSize * 25, 65);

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

    public void drawTitleScreen() {
        // GRADATION BACKGROUND
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 10, 30),
                0, board.screenHeight, Color.BLACK));
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);


        // TWINKILING STAR
        double time = System.currentTimeMillis() / 1000.0;
        for (Star s : stars) {
            double v = Math.sin(time * 6 + s.phase) * 0.5 + 0.5;
            int brightness = (int)(80 + 175 * v);
            g2.setColor(new Color(brightness, brightness, brightness));
            g2.fillRect(s.x, s.y, s.size, s.size);
        }

        // TITLE TEXT
        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));
        String text = "SPACESCAPE";
        int x = getCenterX(text);
        int y = board.tileSize*4;

        // GRADATION TITLE
        /*double phase = (Math.sin(time / 1.5) * 0.5 + 0.5);
        int r = (int)(100 + 155 * phase);
        int g = (int)(160 + 95 * phase);
        int b = (int)(255 - 100 * phase);
        Color fillColor = new Color(r, g, b);*/

        // SHADOW
        /*g2.setColor(Color.gray);
        g2.drawString(text, x+6, y+6);*/

        // STROKE
        java.awt.font.FontRenderContext frc = g2.getFontRenderContext();
        java.awt.font.TextLayout layout = new java.awt.font.TextLayout(text, titleFont.deriveFont(110f), frc);
        java.awt.geom.AffineTransform transform = java.awt.geom.AffineTransform.getTranslateInstance(x, y);
        java.awt.Shape outline = layout.getOutline(transform);

        g2.setStroke(new java.awt.BasicStroke(20));
        g2.setColor(Color.black);
        g2.draw(outline);

        g2.setColor(Color.WHITE);
        g2.fill(outline);

        // GAME IMAGE
        double timeSec = System.currentTimeMillis() / 800.0;
        boolean useIdle1 = (Math.floor(timeSec * 2) % 2 == 0);
        BufferedImage currentIdle = useIdle1 ? board.player.idle1 : board.player.idle2;
        
        // IMAGE SIZE
        int imgWidth = board.tileSize * 5;
        int imgHeight = board.tileSize * 5;

        x = board.screenWidth / 2 - imgWidth / 2;
        y += board.tileSize * 2;
        g2.drawImage(currentIdle, x, y, imgWidth, imgHeight, null);  

        // MENU
        String[] options = {"NEW GAME", "QUIT"};
        int baseFontSize = 46;
        int selectedFontSize = 58;

        y += board.tileSize * 7.5;

        for (int i = 0; i < options.length; i++) {
            text = options[i];
            // Change size for selected option
            if (commandNum == i) {
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, selectedFontSize));
            } else {
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, baseFontSize));
            }

            x = getCenterX(text);
            g2.setColor(Color.white);
            g2.drawString(text, x, y + (int)(i * board.tileSize * 1.8));

            if (commandNum == i) {
                g2.drawString(">", x - board.tileSize, y + (int)(i * board.tileSize * 1.7));
            }
        }

        // CREDIT
        g2.setFont(g2.getFont().deriveFont(Font.BOLD,24F));
        g2.setColor(Color.gray);
        String credit = "Developed by Group 11 (CMPT 276)";
        g2.drawString(credit, getCenterX(credit), board.screenHeight - 57);
    }

    public void drawPauseScreen() {
        // TRANSPARENT BACKGROUND
        g2.setColor(new Color(0, 0, 0, 200)); // BLACK OVERLAY
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));
        String title = "GAME PAUSED";
        int titleX = getCenterX(title);
        int titleY = board.screenHeight / 2 - 5;

        g2.setColor(Color.WHITE);
        g2.drawString(title, titleX, titleY);

        // RESUME TEXT
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 45F));
        String msg = "Press 'P' to Resume";
        int msgX = getCenterX(msg);
        int msgY = board.screenHeight / 2 + 70;

        g2.setColor(new Color(255, 255, 255, 200));
        g2.drawString(msg, msgX, msgY);

    }

    private void drawGameOverScreen() {
        g2.setFont(titleFont.deriveFont(Font.BOLD, 80F));
        g2.setColor(Color.WHITE);

        String mainText;
        switch (gameOverReason) {
            case "escaped": mainText = "You Escaped!"; break;
            case "caught": mainText = "You were caught by an Alien!"; break;
            case "timeout": mainText = "Time's up!"; break;
            default: mainText = "Game Over!"; break;
        }

        int x = getCenterX(mainText);
        int y = board.screenHeight / 2 - board.tileSize * 2;
        g2.drawString(mainText, x, y);

        if ("escaped".equals(gameOverReason)) {
            g2.setColor(Color.yellow);
            String congrats = "Congratulations!";
            g2.setFont(titleFont.deriveFont(Font.BOLD, 60F));
            g2.drawString(congrats, getCenterX(congrats), y + board.tileSize * 3);

            g2.setFont(titleFont.deriveFont(Font.BOLD, 40F));
            g2.setColor(Color.WHITE);
            String timeText = "Your Time was: " + dFormat.format(playTime) + "s";
            g2.drawString(timeText, getCenterX(timeText), y + board.tileSize * 5);
        }

        drawGameOverMenu(y + board.tileSize * 7);
    }

    private void drawGameOverMenu(int yStart) {
        String[] options = {"RESTART", "QUIT"};
        int baseFontSize = 46;
        int selectedFontSize = 58;

        for (int i = 0; i < options.length; i++) {
            String option = options[i];
            int fontSize = (commandNum == i) ? selectedFontSize : baseFontSize;
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, fontSize));

            int optionX = getCenterX(option);
            int optionY = yStart + i * board.tileSize * 2;
            g2.setColor(Color.WHITE);
            g2.drawString(option, optionX, optionY);

            if (commandNum == i) {
                g2.drawString(">", optionX - board.tileSize, optionY);
            }
        }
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
