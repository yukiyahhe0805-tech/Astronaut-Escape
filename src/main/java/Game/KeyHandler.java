package Game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Handles keyboard input for the game.
 * Processes player movement controls (arrow keys) and gravity direction changes (W/S keys).
 * Also handles pause functionality (P key) and game state transitions.
 */
public class KeyHandler implements KeyListener{

    Board board;
    public boolean upPressed, downPressed, leftPressed, rightPressed, gravityUpPressed, gravityDownPressed;
    public boolean gravityUpHandled, gravityDownHandled = false;

    /**
     * Constructs a new KeyHandler.
     *
     * @param board the game board reference
     */
    public KeyHandler(Board board) {
        this.board = board;
    }

    /**
     * Invoked when a key has been typed (not used in this game).
     *
     * @param e the key event
     */
    @Override
    public void keyTyped(KeyEvent e) {}

    /**
     * Invoked when a key has been pressed.
     * Processes arrow keys for movement, W/S for gravity, and P for pause.
     *
     * @param e the key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // TITLE MENU
        if (board.gameState == board.titleState) {
            if (code == KeyEvent.VK_UP) {
                board.ui.commandNum--;
                if(board.ui.commandNum < 0) {
                    board.ui.commandNum = 1;
                }
            }
            if (code == KeyEvent.VK_DOWN) {
                board.ui.commandNum++;
                if(board.ui.commandNum > 1) {
                    board.ui.commandNum = 0;
                }
            }
            if (code == KeyEvent.VK_ENTER) {
                if (board.ui.commandNum == 0) {
                    board.gameState = board.playState;
                    // start timer AFTER the player presses enter
                    board.timer.start();
                }
                if(board.ui.commandNum == 1) {
                    System.exit(0);
                }
            }
        }

        // GAME OVER MENU
        if (board.ui.gameFinished) {
            if (code == KeyEvent.VK_UP) {
                board.ui.commandNum--;
                if (board.ui.commandNum < 0) board.ui.commandNum = 1;
            }
            if (code == KeyEvent.VK_DOWN) {
                board.ui.commandNum++;
                if (board.ui.commandNum > 1) board.ui.commandNum = 0;
            }
            // RESTART GAME
            if (code == KeyEvent.VK_ENTER) {
                if (board.ui.commandNum == 0) {
                    board.setupGame();
                    board.ui.gameFinished = false;
                    board.ui.commandNum = 0;
                    board.ui.messageOn = false;
                    board.player.reset();
                    board.timer = new Timer(board.START_SECONDS);
                    board.wrenchSpawnTimer = 0;
                    board.gameState = board.playState;
                } else if (board.ui.commandNum == 1) {
                    System.exit(0);
                }
            }
        }
        
        // Implements walking directions using WASD keys
        if (code == KeyEvent.VK_W) upPressed = true;
        if (code == KeyEvent.VK_A) leftPressed = true;
        if (code == KeyEvent.VK_S) downPressed = true;
        if (code == KeyEvent.VK_D) rightPressed = true;

        // Key input for pause state
        if (code == KeyEvent.VK_P) {
            if (board.gameState == board.playState) {
                board.gameState = board.pauseState;
                board.timer.stop();
            }
            else if (board.gameState == board.pauseState) {
                board.gameState = board.playState;
                board.timer.resume();
            }
        }

        // Implements gravity controller
        // Allows user to use the UP/DOWN arrow keys to control their gravity
        if (code == KeyEvent.VK_UP && !gravityUpHandled) {
            gravityUpPressed = true;
            gravityUpHandled = true;
        }
        if (code == KeyEvent.VK_DOWN && !gravityDownHandled) {
            gravityDownPressed = true;
            gravityDownHandled = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) upPressed = false;
        if (code == KeyEvent.VK_A) leftPressed = false;
        if (code == KeyEvent.VK_S) downPressed = false;
        if (code == KeyEvent.VK_D) rightPressed = false;

        if (code == KeyEvent.VK_UP) {
            gravityUpPressed = false;
            gravityUpHandled = false;
        }
        if (code == KeyEvent.VK_DOWN) {
            gravityDownPressed = false;
            gravityDownHandled = false;
        }
    }
}