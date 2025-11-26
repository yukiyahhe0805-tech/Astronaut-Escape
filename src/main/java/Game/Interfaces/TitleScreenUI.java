package Game.Interfaces;

import Game.GameManagement.*;
import Game.Tools.UIHelper;
import Game.Interfaces.StarBackground;
import java.awt.*;
import java.util.List;
import java.text.DecimalFormat;
import java.awt.image.BufferedImage;

public class TitleScreenUI {
    private final Board board;
    private final Font titleFont;
    private final StarBackground starBackground;

    public TitleScreenUI(Board board, Font titleFont, StarBackground starBackground) {
        this.board = board;
        this.titleFont = titleFont;
        this.starBackground = starBackground;
    }
    
    /** Draws the animated title screen with menu options. */
    public void drawTitleScreen(Graphics2D g2, int commandNum) {
        starBackground.draw(g2);

        g2.setFont(titleFont.deriveFont(Font.BOLD, 110F));
        String text = "SPACESCAPE";
        int x = UIHelper.getCenterX(board, g2, text);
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

            int optionX = UIHelper.getCenterX(board, g2, option);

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
        g2.drawString(credit, UIHelper.getCenterX(board, g2, credit), board.screenHeight - 44);
    }

}
