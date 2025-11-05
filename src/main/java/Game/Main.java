package Game;

import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("SPACESCAPE");

        //window.setExtendedState(JFrame.MAXIMIZED_BOTH);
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
