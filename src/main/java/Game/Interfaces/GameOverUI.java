package Game.Interfaces;

import Game.GameManagement.*;
import Game.Tools.ScoreCalculator;
import Game.Tools.UIHelper;
import java.awt.*;
import java.text.DecimalFormat;

public class GameOverUI {

    private final Board board;
    private final Font titleFont;
    private final DecimalFormat dFormat;

    public GameOverUI(Board board, Font titleFont, DecimalFormat dFormat) {
        this.board = board;
        this.titleFont = titleFont;
        this.dFormat = dFormat;
    }

    /** Draws the game over screen, handling each ending condition. */
    public void drawGameOverScreen(Graphics2D g2, String gameOverReason, double playTime, int commandNum) {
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
        int x = UIHelper.getCenterX(board, g2, mainText);
        g2.drawString(mainText, x, y);

        if ("escaped".equals(gameOverReason)) {
            g2.setColor(Color.WHITE);
            int finalScore = ScoreCalculator.calculateScore(board);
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
            g2.drawString(scoreValue, UIHelper.getCenterX(board, g2, scoreValue), scoreValueY);

            String timeText = "Escaped in " + dFormat.format(playTime) + " s";
            g2.setFont(titleFont.deriveFont(Font.BOLD, 45F));
            int timeY = scoreValueY + (int)(board.tileSize * 1.2);
            g2.setColor(Color.WHITE);
            g2.drawString(timeText, UIHelper.getCenterX(board, g2, timeText), timeY);
            drawGameOverMenu(g2, commandNum, y + board.tileSize * 5);
        } else {
            drawGameOverMenu(g2, commandNum, y + board.tileSize * 2);
        }
    }

    /** Draws restart/quit options on the game over screen. */
    private void drawGameOverMenu(Graphics2D g2, int commandNum, int yStart) {
        String[] options = {"RESTART","RANKING", "QUIT"};
        int baseFontSize = 46;
        int selectedFontSize = 58;

        int spacing = baseFontSize + 24;;

        for (int i = 0; i < options.length; i++) {
            String option = options[i];
            int fontSize = (commandNum == i) ? selectedFontSize : baseFontSize;
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, fontSize));

            int optionX = UIHelper.getCenterX(board, g2, option);
            int optionY = yStart + i * spacing;
            g2.setColor(Color.WHITE);
            g2.drawString(option, optionX, optionY);

            if (commandNum == i) {
                g2.drawString(">", optionX - board.tileSize, optionY);
            }
        }
    }

}
