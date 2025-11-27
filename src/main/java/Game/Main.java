package Game;

import javax.swing.JFrame;

import Game.GameManagement.Board;

/**
 * Main entry point for the SPACESCAPE game application.
 * This class initializes and launches the game window.
 */
public class Main {
    /**
     * Main method that creates and configures the game window.
     * Sets up a fullscreen, undecorated JFrame window and initializes the game board.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("SPACESCAPE");

        window.setExtendedState(JFrame.MAXIMIZED_BOTH);
        window.setUndecorated(true);

        Board board = new Board();
        window.add(board);

        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        board.setupGame();
        board.startGameThread();
    }
}