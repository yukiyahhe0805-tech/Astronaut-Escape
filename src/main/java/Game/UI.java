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

import Game.Objects.OBJ_Heart;
import Game.Objects.OBJ_Key;
import Game.Objects.SuperObject;

/**
 * Handles all user interface rendering, including HUD, title screen,
 * pause menu, and game-over screens.
 */
public class UI {
    
    Board board;
    Graphics2D g2;
    Font arial40;
    Font arial80B;
    protected Font titleFont;
    BufferedImage keyImage;
    BufferedImage Heart_Full, Heart_Half, Heart_Empty;
    public boolean messageOn = false;
    public String message = "";
    int messageTime = 0;
    public boolean gameFinished = false;
    public boolean gamePaused = false;
    public String gameOverReason = "";
    public int commandNum = 0;
    public int finalScore = 0;

    public double playTime;
    public int score;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    private final List<Star> stars = new ArrayList<>();
    private final int STAR_COUNT = 100;

    public static class ScoreEntry {
            String name;
            int score;
            double time;

            public ScoreEntry(String name, int score, double time) {
                this.name = name;
                this.score = score;
                this.time = time;
            }
        }
    private List<ScoreEntry> topScores = new ArrayList<>();

    public List<ScoreEntry> getTopScores() {
        return List.copyOf(topScores); // Only used for testing
    }

    public StringBuilder currentInput = new StringBuilder();

    /**
     * Initializes fonts, images, and visual effects for the user interface.
     * @param board The main game board reference.
     */
    public UI (Board board) {
        this.board = board;

        arial40 = new Font("Arial", Font.PLAIN, 40);
        arial80B = new Font("Arial", Font.BOLD, 80);

        Font loadedFont;
        try {
            InputStream is = getFontStream();
            if (is == null) throw new IOException("Font file not found!");
            loadedFont = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(Font.BOLD, 96f);
        } catch (Exception e) {
            e.printStackTrace();
            loadedFont = new Font("Arial", Font.BOLD, 96);
        }
        titleFont = loadedFont;

        for (int i = 0; i < STAR_COUNT; i++) {
            int x = (int)(Math.random() * board.screenWidth);
            int y = (int)(Math.random() * board.screenHeight);
            double phase = Math.random() * Math.PI * 2;
            int size = Math.random() < 0.2 ? 3 : 2;
            stars.add(new Star(x, y, phase, size));
        }

        OBJ_Key key = new OBJ_Key(board);
        keyImage = key.image;

        SuperObject heart = new OBJ_Heart(board);
        Heart_Full = heart.image;
        Heart_Half = heart.image2;
        Heart_Empty = heart.image3;
    }

    // Only used for testing
    protected InputStream getFontStream() {
        return getClass().getResourceAsStream("/fonts/ShapeBit.ttf");
    }

    /** Displays a temporary message on the screen. */
    public void showMessage(String text) {
        message = text;
        messageOn = true;
        messageTime = 0;
    }

    /** Represents an animated background star for the title screen. */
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

    /**
     * Calculates the player's current score based on time and collected items.
     * @return Total score value.
     */
    public int calculateScore() {
        int timeScore = Math.max(0, (int)(board.timer.getTimeLeft() * 10));
        int keyScore = board.player.hasKeys * 50;
        int wrenchScore = board.player.hasWrenches * 100;
        return timeScore + keyScore + wrenchScore;
    }

    public void addScoreToRanking(String name, int score, double time) {
        topScores.add(new ScoreEntry(name, score, time));

        topScores.sort((a, b) -> {
            if (b.score != a.score) {
                return b.score - a.score;
            } else {
                return Double.compare(a.time, b.time); // if same score, faster gets highter place
            }
        });

        if (topScores.size() > 5) {
            topScores = new ArrayList<>(topScores.subList(0, 5));
        }
    }

    /**
     * Draws all UI layers according to the current game state.
     */
    public void draw(Graphics2D g2) {
        this.g2 = g2;

        if (board.gameState == board.enterNameState) {
            drawEnterNameScreen();
            return;
        }
        
        if (board.gameState == board.titleState) {
            drawTitleScreen();
            return;
        }

        if (board.gameState == board.playState) {
            drawHUD();
            drawPlayerLife();
        }
        
        if (board.gameState == board.finishedState || board.ui.gameFinished) {
            drawGameOverScreen();
            return;
        }

        if (board.gameState == board.pauseState) {
            drawPauseScreen();
        }

        if (board.gameState == board.rankingState) {
            drawRankingScreen();
        }
    }

    /** Draws the main in-game HUD with timer, score, and messages. */
    private void drawHUD() {
        g2.setFont(titleFont.deriveFont(Font.BOLD, 40F));
        g2.setColor(Color.white);
        g2.drawImage(keyImage, board.tileSize / 2, board.tileSize * 2, board.tileSize, board.tileSize, null);
        g2.drawString(board.player.hasKeys + "/3", 75, board.tileSize * 2 + 40);

        int seconds = board.timer.getTimeLeft();
        String timeText = String.format("Time: %3d", seconds);
        g2.drawString(timeText, board.tileSize * 24, 65);

        int score = calculateScore();
        g2.drawString("Score: " + score, board.tileSize * 24, 110);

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

    /** Draws the animated title screen with menu options. */
    public void drawTitleScreen() {
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 10, 30),
                0, board.screenHeight, Color.BLACK));
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        double time = System.currentTimeMillis() / 1000.0;
        for (Star s : stars) {
            double v = Math.sin(time * 6 + s.phase) * 0.5 + 0.5;
            int brightness = (int)(80 + 175 * v);
            g2.setColor(new Color(brightness, brightness, brightness));
            g2.fillRect(s.x, s.y, s.size, s.size);
        }

        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));
        String text = "SPACESCAPE";
        int x = getCenterX(text);
        int y = board.tileSize*4;

        java.awt.font.FontRenderContext frc = g2.getFontRenderContext();
        java.awt.font.TextLayout layout = new java.awt.font.TextLayout(text, titleFont.deriveFont(110f), frc);
        java.awt.geom.AffineTransform transform = java.awt.geom.AffineTransform.getTranslateInstance(x, y);
        java.awt.Shape outline = layout.getOutline(transform);

        g2.setStroke(new java.awt.BasicStroke(20));
        g2.setColor(Color.black);
        g2.draw(outline);

        g2.setColor(Color.WHITE);
        g2.fill(outline);

        double timeSec = System.currentTimeMillis() / 800.0;
        boolean useIdle1 = (Math.floor(timeSec * 2) % 2 == 0);
        BufferedImage currentIdle = useIdle1 ? board.player.idle1 : board.player.idle2;
        
        int imgWidth = board.tileSize * 5;
        int imgHeight = board.tileSize * 5;

        x = board.screenWidth / 2 - imgWidth / 2;
        y += board.tileSize * 2;
        g2.drawImage(currentIdle, x, y, imgWidth, imgHeight, null);  

        String[] options = {"NEW GAME","RANKING", "QUIT"};
        int baseFontSize = 46;
        int selectedFontSize = 58;

        int spacing = baseFontSize + 24;;

        for (int i = 0; i < options.length; i++) {
            String option = options[i];
            int fontSize = (commandNum == i) ? selectedFontSize : baseFontSize;
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, fontSize));

            int optionX = getCenterX(option);

            int optionY = y + board.tileSize * 7 + i * spacing;
            g2.setColor(Color.WHITE);
            g2.drawString(option, optionX, optionY);

            if (commandNum == i) {
                g2.drawString(">", optionX - board.tileSize, optionY);
            }
        }

        g2.setFont(g2.getFont().deriveFont(Font.BOLD,24F));
        g2.setColor(Color.gray);
        String credit = "Developed by Group 11 (CMPT 276)";
        g2.drawString(credit, getCenterX(credit), board.screenHeight - 44);
    }

    public void drawEnterNameScreen() {
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 10, 30),
                0, board.screenHeight, Color.BLACK));
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        double time = System.currentTimeMillis() / 1000.0;
        for (Star s : stars) {
            double v = Math.sin(time * 6 + s.phase) * 0.5 + 0.5;
            int brightness = (int)(80 + 175 * v);
            g2.setColor(new Color(brightness, brightness, brightness));
            g2.fillRect(s.x, s.y, s.size, s.size);
        }

        g2.setFont(titleFont.deriveFont(Font.BOLD, 90F));
        String prompt = "Enter Your Name";
        int promptX = getCenterX(prompt);
        int promptY = board.screenHeight / 2 - 5;

        g2.setColor(Color.WHITE);
        g2.drawString(prompt, promptX, promptY);

        // cursor
        String input = currentInput.toString() + (System.currentTimeMillis() / 500 % 2 == 0 ? "|" : "");
        g2.setFont(titleFont.deriveFont(Font.BOLD, 70F));
        int inputX = getCenterX(input);
        int inputY = board.screenHeight / 2 + 100;

        g2.setColor(Color.WHITE);
        g2.drawString(input, inputX, inputY);
    }

    public void drawRankingScreen() {
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 10, 30),
                0, board.screenHeight, Color.BLACK));
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        double time = System.currentTimeMillis() / 1000.0;
        for (Star s : stars) {
            double v = Math.sin(time * 6 + s.phase) * 0.5 + 0.5;
            int brightness = (int)(80 + 175 * v);
            g2.setColor(new Color(brightness, brightness, brightness));
            g2.fillRect(s.x, s.y, s.size, s.size);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));

        if (topScores.isEmpty()) {
            String text = "NO SCORES YET";
            g2.drawString(text, getCenterX(text), board.tileSize*5);

            g2.setFont(titleFont.deriveFont(Font.BOLD, 50F));
            g2.setColor(Color.YELLOW);
            String msg = "Be the first to escape!";
            g2.drawString(msg, getCenterX(msg), board.screenHeight / 2);
        } else {
            String text = "TOP 5 SCORES";
            g2.drawString(text, getCenterX(text), board.tileSize*4);

            g2.setFont(titleFont.deriveFont(Font.BOLD, 50F));
            int y = board.tileSize*6;
            int maxDisplay = Math.min(topScores.size(), 5);  // 최대 5개
            for (int i = 0; i < maxDisplay; i++) {
                ScoreEntry entry = topScores.get(i);
                String line = (i+1) + ".  " + entry.name + "  " + entry.score;

                if (i == 0) {
                    g2.setColor(Color.YELLOW);
                } else {
                    g2.setColor(Color.WHITE);
                }

                g2.drawString(line, getCenterX(line), y);
                y += board.tileSize*2;
            }
        }

        g2.setFont(titleFont.deriveFont(Font.BOLD,36F));
        g2.setColor(Color.WHITE);
        String msg = "Press ENTER to return to Title";
        g2.drawString(msg, getCenterX(msg), board.screenHeight - board.tileSize*2);
    }

    /** Draws a translucent pause overlay and pause message. */
    public void drawPauseScreen() {
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));
        String title = "GAME PAUSED";
        int titleX = getCenterX(title);
        int titleY = board.screenHeight / 2 - 5;

        g2.setColor(Color.WHITE);
        g2.drawString(title, titleX, titleY);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 45F));
        String msg = "Press 'P' to Resume";
        int msgX = getCenterX(msg);
        int msgY = board.screenHeight / 2 + 70;

        g2.setColor(new Color(255, 255, 255, 200));
        g2.drawString(msg, msgX, msgY);
    }

    /** Draws the game over screen, handling each ending condition. */
    private void drawGameOverScreen() {
        g2.setFont(titleFont.deriveFont(Font.BOLD, 85F));

        String mainText;
        Color overlayColor;

        int y;

        switch (gameOverReason) {
            case "escaped":
                mainText = "Score";
                y = board.screenHeight / 2 - board.tileSize * 2;
                overlayColor = new Color(0, 0, 0, 220);
                break;
            case "caught":
                mainText = "Game Over";
                y = board.screenHeight / 2 - (int)(board.tileSize * 1);
                overlayColor = new Color(100, 0, 0, 200);
                break;
            case "timeout":
                mainText = "Time's up!";
                y = board.screenHeight / 2 - board.tileSize;
                overlayColor = new Color(100, 0, 0, 200);
                break;
            default:
                mainText = "Game Over!";
                y = board.screenHeight / 2 - board.tileSize;
                overlayColor = new Color(100, 0, 0, 200);
                break;
        }

        g2.setColor(overlayColor);
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        g2.setColor(Color.WHITE);
        int x = getCenterX(mainText);
        g2.drawString(mainText, x, y);

        if ("escaped".equals(gameOverReason)) {
            g2.setColor(Color.WHITE);
            int finalScore = calculateScore();
            String scoreValue = String.valueOf(finalScore);

            // score
            long time = System.nanoTime();
            double pulse = Math.sin(time / 3.0e8);  // frequency
            float baseFontSize = 120F;
            float pulseRange = 10F;                 // font pulse range
            float animatedFontSize = baseFontSize + (float)(pulse * pulseRange);

            g2.setFont(titleFont.deriveFont(Font.BOLD, animatedFontSize));

            int scoreValueY = y + (int)(board.tileSize * 2.4);
            g2.setColor(Color.YELLOW);
            g2.drawString(scoreValue, getCenterX(scoreValue), scoreValueY);

            String timeText = "Escaped in " + dFormat.format(playTime) + " s";
            g2.setFont(titleFont.deriveFont(Font.BOLD, 45F));
            int timeY = scoreValueY + (int)(board.tileSize * 1.2);
            g2.setColor(Color.WHITE);
            g2.drawString(timeText, getCenterX(timeText), timeY);
            drawGameOverMenu(y + board.tileSize * 5);
        } else {
            drawGameOverMenu(y + board.tileSize * 2);
        }
    }

    /** Draws restart/quit options on the game over screen. */
    private void drawGameOverMenu(int yStart) {
        String[] options = {"RESTART","RANKING", "QUIT"};
        int baseFontSize = 46;
        int selectedFontSize = 58;

        int spacing = baseFontSize + 24;;

        for (int i = 0; i < options.length; i++) {
            String option = options[i];
            int fontSize = (commandNum == i) ? selectedFontSize : baseFontSize;
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, fontSize));

            int optionX = getCenterX(option);
            int optionY = yStart + i * spacing;
            g2.setColor(Color.WHITE);
            g2.drawString(option, optionX, optionY);

            if (commandNum == i) {
                g2.drawString(">", optionX - board.tileSize, optionY);
            }
        }
    }

    /** Returns the X coordinate needed to center text horizontally. */
    public int getCenterX(String text){
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        return board.screenWidth/2 - length/2;
    }
    
    /** Draws heart icons representing the player's current life. */
    public void drawPlayerLife() {
        int x = board.tileSize / 2;
        int y = board.tileSize / 2;
        int life = board.player.life;

        for (int i = 0; i < board.player.maxLife / 2; i++) {
            if (life >= 2) {
                g2.drawImage(Heart_Full, x, y, null);
                life -= 2;
            } else if (life == 1) {
                g2.drawImage(Heart_Half, x, y, null);
                life -= 1;
            } else {
                g2.drawImage(Heart_Empty, x, y, null);
            }
            x += board.tileSize;
        }

        if (board.player.life <= 0 && !gameFinished) {
            gameFinished = true;
            gameOverReason = "caught";
        }
    }

    public String getMessage() {
        return message;
    }

    public void testDrawHUD() {
        drawHUD();
    }

    public void testDrawGameOverScreen() {
        drawGameOverScreen();
    }

    public void clearTopScoresForTest() {
        topScores.clear();
    }
}
