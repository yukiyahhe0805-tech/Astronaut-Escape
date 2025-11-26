package Game.Tools;

import Game.GameManagement.Board;

/**
 * Calculates the score based on time, key, and wrench
 */
public final class ScoreCalculator {

    private ScoreCalculator() { /* static utility */ }

    /**
     * Calculates the player's current score based on time and collected items.
     * @return Total score value.
     */
    public static int calculateScore(Board board) {
        if (board == null || board.timer == null || board.player == null) {
            return 0;
        }
        int timeScore = Math.max(0, (int)(board.timer.getTimeLeft() * 10));
        int keyScore = board.player.hasKeys * 50;
        int wrenchScore = board.player.hasWrenches * 100;

        return timeScore + keyScore + wrenchScore;
    }
}
