package Game.Tools;

import Game.GameManagement.Board;

import java.awt.Graphics2D;
import java.awt.FontMetrics;

public class UIHelper {

    /** Returns the X coordinate needed to center text horizontally. */
    public static int getCenterX(Board board, Graphics2D g2, String text){

        FontMetrics fm = g2.getFontMetrics();

        int length = fm.stringWidth(text);

        return board.screenWidth/2 - length/2;
    }
}
