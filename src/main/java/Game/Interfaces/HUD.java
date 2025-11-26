package Game.Interfaces;

import java.awt.*;
import java.awt.image.BufferedImage;

import Game.Board;
import Game.Tools.ScoreCalculator;

public class HUD {
    Graphics2D g2;
    Board board;
    protected Font titleFont;
    BufferedImage keyImage;
    public boolean messageOn = false;
    public String message = "";
    int messageTime = 0;
    BufferedImage Heart_Full, Heart_Half, Heart_Empty;
    public boolean gameFinished = false;
    public String gameOverReason = "";

    /** Draws the main in-game HUD with timer, score, and messages. */
    public void drawHUD() {
        g2.setFont(titleFont.deriveFont(Font.BOLD, 40F));
        g2.setColor(Color.white);
        g2.drawImage(keyImage, board.tileSize / 2, board.tileSize * 2, board.tileSize, board.tileSize, null);
        g2.drawString(board.player.hasKeys + "/3", 75, board.tileSize * 2 + 40);

        int seconds = board.timer.getTimeLeft();
        String timeText = String.format("Time: %3d", seconds);
        g2.drawString(timeText, board.tileSize * 24, 65);

        int score = ScoreCalculator.calculateScore(board);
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

}
