package Game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener{

    public boolean upPressed, downPressed, leftPressed, rightPressed, gravityUpPressed, gravityDownPressed;
    public boolean gravityUpHandled, gravityDownHandled = false;

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // Implements walking directions using WASD keys
        if (code == KeyEvent.VK_W) upPressed = true;
        if (code == KeyEvent.VK_A) leftPressed = true;
        if (code == KeyEvent.VK_S) downPressed = true;
        if (code == KeyEvent.VK_D) rightPressed = true;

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
