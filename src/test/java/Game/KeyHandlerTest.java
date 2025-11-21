package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.event.KeyEvent;
import java.awt.Component;

public class KeyHandlerTest {
    private Board board;
    private KeyHandler keyH;
    private Component dummyComponent;

    @BeforeEach
    void setup() {
        board = new Board();
        board.setupGame();
        keyH = board.keyH;
        dummyComponent = new Component() {};
    }

    // ---- HELPER TO CREATE KEY EVENTS ----
    private KeyEvent createKeyEvent(int keyCode, int eventType) {
        return new KeyEvent (
            dummyComponent,
            eventType,
            System.currentTimeMillis(),
            0,
            keyCode,
            KeyEvent.CHAR_UNDEFINED
        );
    }

    // ---- Initialization Tests ----
    @Test
    @DisplayName("All key flags should start as false")
    void testInitialKeyStates() {
        assertFalse(keyH.upPressed, "upPressed should start false");
        assertFalse(keyH.downPressed, "downPressed should start false");
        assertFalse(keyH.leftPressed, "leftPressed should start false");
        assertFalse(keyH.rightPressed, "rightPressed should start false");
        assertFalse(keyH.gravityUpPressed, "gravityUpPressed should start false");
        assertFalse(keyH.gravityDownPressed, "gravityDownPressed should start false");

    }
}
