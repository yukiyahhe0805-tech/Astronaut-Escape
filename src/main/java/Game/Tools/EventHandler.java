package Game.GameManagement;
package Game.Tools;

import java.awt.Rectangle;

import Game.Board;

/**
 * Handles special events that occur at specific locations on the game map.
 * Manages event triggers and their effects on gameplay.
 */
public class EventHandler {

    Board board;
    Rectangle eventRect;
    int eventRectDefaultX, eventRectDefaultY;

    /**
     * Constructs a new EventHandler.
     * Initializes the event detection rectangle.
     *
     * @param board the game board reference
     */
    public EventHandler(Board board) {
        this.board = board;

        eventRect = new Rectangle();
        eventRect.x = 26;
        eventRect.y = 16;
        eventRect.width = 2;
        eventRect.height = 2;
        eventRectDefaultX = eventRect.x;
        eventRectDefaultY = eventRect.y;
    }

    public void checkEvent() {

    }

    public boolean hit(int eventCol, int eventRow, String reqDirection) {

        boolean hit = false;

        board.player.solidArea.x = board.player.worldX + board.player.solidArea.x;
        board.player.solidArea.y = board.player.worldY + board.player.solidArea.y;
        eventRect.x = eventCol*board.tileSize + eventRect.x;
        eventRect.y = eventRow*board.tileSize + eventRect.y;

        if (board.player.solidArea.intersects(eventRect)) {
            if (board.player.direction.contentEquals(reqDirection) || reqDirection.contentEquals("any")) {
                hit = true;
            }
        }

        board.player.solidArea.x = board.player.solidAreaDefaultX;
        board.player.solidArea.y = board.player.solidAreaDefaultY;
        eventRect.x = eventRectDefaultX;
        eventRect.y = eventRectDefaultY;

        return hit;
    }
}