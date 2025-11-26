package Game.Interfaces;

import java.awt.*;
import java.awt.image.BufferedImage;

import Game.GameManagement.Board;
import Game.Tools.ScoreCalculator;

public class HUD {
    public final Board board;
    public final Font titleFont;

    private final BufferedImage keyImage;
    private final BufferedImage Heart_Full, Heart_Half, Heart_Empty;

    public boolean messageOn = false;
    public String message = "";
    int messageTime = 0;

    public HUD(Board board, Font titleFont, BufferedImage keyImage, BufferedImage Heart_Full, BufferedImage Heart_Half, BufferedImage Heart_Empty) {
        this.board = board;
        this.titleFont = titleFont;
        this.keyImage = keyImage;
        this.Heart_Full = Heart_Full;
        this.Heart_Half = Heart_Half;
        this.Heart_Empty = Heart_Empty;
    }

    /** Draws the main in-game HUD with timer, score, and messages. */
    public void drawHUD(Graphics2D g2) {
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
    public void drawPlayerLife(Graphics2D g2) {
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
    }

    /** Displays a temporary message on the screen. */
    public void showMessage(String text) {
        this.message = text;
        this.messageOn = true;
        this.messageTime = 0;
    }

    public String getMessage() {
        return this.message;
    }


}
