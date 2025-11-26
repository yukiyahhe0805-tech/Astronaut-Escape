package Game.Interfaces;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import Game.GameManagement.Board;
import Game.Objects.OBJ_Heart;
import Game.Objects.OBJ_Key;
import Game.Objects.SuperObject;
import Game.Tools.RankingManager;
import Game.Tools.UIHelper;
import Game.GameManagement.ScoreEntry;

/**
 * Handles all user interface rendering, including HUD, title screen,
 * pause menu, and game-over screens.
 */
public class UI {
    
    public Board board;
    public Graphics2D g2;
    Font arial40;
    Font arial80B;
    public Font titleFont;

    private final TitleScreenUI titleScreenUI;
    private final GameOverUI gameOverUI;

    private final HUD hud;

    BufferedImage keyImage;
    BufferedImage Heart_Full, Heart_Half, Heart_Empty;

    public boolean messageOn = false;
    public String message = "";
    public int messageTime = 0;

    private StarBackground starBackground;

    public boolean gameFinished = false;
    public boolean gamePaused = false;
    public String gameOverReason = "";
    public int commandNum = 0;
    public int finalScore = 0;

    public double playTime;
    public RankingManager rankingManager = new RankingManager();
    public int score;
    DecimalFormat dFormat = new DecimalFormat("#0.00");

    private List<ScoreEntry> topScores = new ArrayList<>();

    public List<ScoreEntry> getTopScores() {
        return List.copyOf(topScores); // Only used for testing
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

    public StringBuilder currentInput = new StringBuilder();

    /**
     * Initializes fonts, images, and visual effects for the user interface.
     * @param board The main game board reference.
     */
    public UI (Board board) {
        this.board = board;
        starBackground = new StarBackground(100, board.screenWidth, board.screenHeight);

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

        OBJ_Key key = new OBJ_Key(board);
        keyImage = key.image;

        SuperObject heart = new OBJ_Heart(board);
        Heart_Full = heart.image;
        Heart_Half = heart.image2;
        Heart_Empty = heart.image3;

        this.hud = new HUD(board, titleFont, keyImage, Heart_Full, Heart_Half, Heart_Empty);

        this.titleScreenUI = new TitleScreenUI(board, titleFont, starBackground);
        this.gameOverUI = new GameOverUI(board, titleFont, dFormat);
    }

    // Only used for testing
    protected InputStream getFontStream() {
        return getClass().getResourceAsStream("/fonts/ShapeBit.ttf");
    }

    public void showMessage(String text) {
        this.hud.showMessage(text);

        this.message = text;
        this.messageOn = true;
        this.messageTime = 0;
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
            titleScreenUI.drawTitleScreen(g2, commandNum);
            return;
        }

        if (board.gameState == board.playState) {
            this.hud.drawHUD(g2);
            this.hud.drawPlayerLife(g2);

            if (board.player != null && board.player.life <= 0 && !gameFinished) {
                gameFinished = true;
                gameOverReason = "caught";
            }
        }
        
        if (board.gameState == board.finishedState || board.ui.gameFinished) {
            gameOverUI.drawGameOverScreen(g2, gameOverReason, playTime, commandNum);
            return;
        }

        if (board.gameState == board.pauseState) {
            drawPauseScreen();
        }

        if (board.gameState == board.rankingState) {
            drawRankingScreen();
        }
    }

    public void drawEnterNameScreen() {
        starBackground.draw(g2);

        g2.setFont(titleFont.deriveFont(Font.BOLD, 90F));
        String prompt = "Enter Your Name";
        int promptX = UIHelper.getCenterX(board, g2, prompt);
        int promptY = board.screenHeight / 2 - 5;

        g2.setColor(Color.WHITE);
        g2.drawString(prompt, promptX, promptY);

        // cursor
        String input = currentInput.toString() + (System.currentTimeMillis() / 500 % 2 == 0 ? "|" : "");
        g2.setFont(titleFont.deriveFont(Font.BOLD, 70F));
        int inputX = UIHelper.getCenterX(board, g2, input);
        int inputY = board.screenHeight / 2 + 100;

        g2.setColor(Color.WHITE);
        g2.drawString(input, inputX, inputY);
    }

    public void drawRankingScreen() {
        starBackground.draw(g2);

        g2.setColor(Color.WHITE);
        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));

        if (topScores.isEmpty()) {
            String text = "NO SCORES YET";
            g2.drawString(text, UIHelper.getCenterX(board, g2, text), board.tileSize*5);

            g2.setFont(titleFont.deriveFont(Font.BOLD, 50F));
            g2.setColor(Color.YELLOW);
            String msg = "Be the first to escape!";
            g2.drawString(msg, UIHelper.getCenterX(board, g2, msg), board.screenHeight / 2);
        } else {
            String text = "TOP 5 SCORES";
            g2.drawString(text, UIHelper.getCenterX(board, g2, text), board.tileSize*4);
            g2.setFont(titleFont.deriveFont(Font.BOLD, 50F));
            int y = board.tileSize*6;
            int maxDisplay = Math.min(topScores.size(), 5);
            for (int i = 0; i < maxDisplay; i++) {
                ScoreEntry entry = topScores.get(i);
                String line = (i+1) + ".  " + entry.name + "  " + entry.score;

                if (i == 0) {
                    g2.setColor(Color.YELLOW);
                } else {
                    g2.setColor(Color.WHITE);
                }

                g2.drawString(line, UIHelper.getCenterX(board, g2, line), y);
                y += board.tileSize*2;
            }
        }

        g2.setFont(titleFont.deriveFont(Font.BOLD,36F));
        g2.setColor(Color.WHITE);
        String msg = "Press ENTER to return to Title";
        g2.drawString(msg, UIHelper.getCenterX(board, g2, msg), board.screenHeight - board.tileSize*2);
    }

    /** Draws a translucent pause overlay and pause message. */
    public void drawPauseScreen() {
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRect(0, 0, board.screenWidth, board.screenHeight);

        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));
        String title = "GAME PAUSED";
        int titleX = UIHelper.getCenterX(board, g2, title);
        int titleY = board.screenHeight / 2 - 5;

        g2.setColor(Color.WHITE);
        g2.drawString(title, titleX, titleY);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 45F));
        String msg = "Press 'P' to Resume";
        int msgX = UIHelper.getCenterX(board, g2, msg);
        int msgY = board.screenHeight / 2 + 70;

        g2.setColor(new Color(255, 255, 255, 200));
        g2.drawString(msg, msgX, msgY);
    }

    public String getMessage() {
        return this.hud.getMessage();
    }

    public void testDrawHUD() {
        if (this.hud != null && this.g2 != null) {
            this.hud.drawHUD(this.g2);
        }
 
        if (messageOn) {
            messageTime++;
            if (messageTime > 100) {
                messageOn = false;
                messageTime = 0;
            }
        }
    }

    public void testDrawTitleScreen(Graphics2D g2) {
        titleScreenUI.drawTitleScreen(g2, commandNum);
    }

    public void testDrawGameOverScreen(Graphics2D g2) {
        this.g2 = g2;
        gameOverUI.drawGameOverScreen(g2, gameOverReason, playTime, commandNum);
    }

    public void clearTopScoresForTest() {
        topScores.clear();
    }

    // Public accessor for drawing player life -- because we need to keep UI class handling state controls
    public void drawPlayerLife(Graphics2D g2) {
        if (this.hud != null) {
            this.hud.drawPlayerLife(g2);
        }
    }
}
