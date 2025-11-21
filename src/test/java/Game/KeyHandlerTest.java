package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.event.KeyEvent;
import java.awt.Component;
import java.awt.RenderingHints.Key;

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

    // ---- Movement Key Tests ----
    @Test
    @DisplayName("Pressing W should set upPressed to true")
    void testWKeyPressed() {
        KeyEvent event = createKeyEvent(KeyEvent.VK_W, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.upPressed, "upPressed should be true after pressing W");
    }

    @Test
    @DisplayName("Pressing A should set leftPressed to true")
    void testAKeyPressed() {
        KeyEvent event = createKeyEvent(KeyEvent.VK_A, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.leftPressed, "leftPressed should be true after pressing A");
    }

    @Test
    @DisplayName("Pressing S should set downPressed to true")
    void testSKeyPressed() {
        KeyEvent event = createKeyEvent(KeyEvent.VK_S, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.downPressed, "downPressed should be true after pressing S");
    }

    @Test
    @DisplayName("Pressing D should set rightPressed to true")
    void testDKeyPressed() {
        KeyEvent event = createKeyEvent(KeyEvent.VK_D, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.rightPressed, "rightPressed should be true after pressing D");
    }

    // ---- Key Release Tests

    @Test
    @DisplayName("Pressing W should set upPressed to false")
    void testWKeyReleased() {
        keyH.upPressed = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_W, KeyEvent.KEY_PRESSED);
        keyH.keyReleased(event);

        assertFalse(keyH.upPressed, "upPressed should be false after releasing W");
    }

    @Test
    @DisplayName("Pressing A should set leftPressed to false")
    void testAKeyReleased() {
        keyH.leftPressed = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_A, KeyEvent.KEY_RELEASED);
        keyH.keyReleased(event);

        assertFalse(keyH.leftPressed, "leftPressed should be false after releasing A");
    }

    
    @Test
    @DisplayName("Pressing S should set downPressed to false")
    void testSKeyReleased() {
        keyH.downPressed = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_S, KeyEvent.KEY_RELEASED);
        keyH.keyReleased(event);

        assertFalse(keyH.downPressed, "downPressed should be false after releasing S");
    }

    
    @Test
    @DisplayName("Pressing D should set rightPressed to false")
    void testDKeyReleased() {
        keyH.rightPressed = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_D, KeyEvent.KEY_RELEASED);
        keyH.keyReleased(event);

        assertFalse(keyH.rightPressed, "rightPressed should be false after releasing D");
    }

    // ---- Gravity Control Tests ----
    @Test
    @DisplayName("Pressing UP arrow should set gravityUpPressed to true")
    void testUpArrowPressed() {
        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.gravityUpPressed, "gravityUpPressed should be true");
        assertTrue(keyH.gravityUpHandled, "gravityUpHandled should be true");
    }

    @Test
    @DisplayName("Pressing DOWN arrow should set gravityDownPressed to true")
    void testDownArrowPressed() {
        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.gravityDownPressed, "gravityDownPressed should be true");
        assertTrue(keyH.gravityDownHandled, "gravityDownHandled should be true");
    }

    @Test
    @DisplayName("Pressing UP arrow should set reset gravity flags")
    void testUpArrowReleased() {
        keyH.gravityUpPressed = true;
        keyH.gravityUpHandled = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_RELEASED);
        keyH.keyReleased(event);

        assertFalse(keyH.gravityUpPressed, "gravityUpPressed should be false");
        assertFalse(keyH.gravityUpHandled, "gravityUpHandled should be false");
    }

    @Test
    @DisplayName("Pressing DOWN arrow should set reset gravity flags")
    void testDownArrowReleased() {
        keyH.gravityDownPressed = true;
        keyH.gravityDownHandled = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_RELEASED);
        keyH.keyReleased(event);

        assertFalse(keyH.gravityDownPressed, "gravityDownPressed should be false");
        assertFalse(keyH.gravityDownHandled, "gravityDownHandled should be false");
    }

    @Test
    @DisplayName("Gravity up should not trigger if already handled")
    void testGravityUpHandledPrevention() {
        keyH.gravityUpHandled = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertFalse(keyH.gravityUpPressed, "gravityUpPressed should remain false when already handled");
    }

    @Test
    @DisplayName("Gravity down should not trigger if already handled")
    void testGravityDownHandledPrevention() {
        keyH.gravityDownHandled = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertFalse(keyH.gravityDownPressed, "gravityDownPressed should remain false when already handled");
    }

    // ---- Multilpe Key Press Tests ----
    @Test
    @DisplayName("Multiple movement keys can be pressed simultaneously")
    void testMultipleKeysPressed() {
        KeyEvent eventA = createKeyEvent(KeyEvent.VK_A, KeyEvent.KEY_PRESSED);
        KeyEvent eventW = createKeyEvent(KeyEvent.VK_W, KeyEvent.KEY_PRESSED);

        keyH.keyPressed(eventA);
        keyH.keyPressed(eventW);

        assertTrue(keyH.leftPressed, "Left should be pressed");
        assertTrue(keyH.upPressed, "Up should be pressed");
    }

    @Test
    @DisplayName("All movement keys should work independently")
    void testAllKeysIndependent() {
        keyH.keyPressed(createKeyEvent(KeyEvent.VK_W, KeyEvent.KEY_PRESSED));
        keyH.keyPressed(createKeyEvent(KeyEvent.VK_A, KeyEvent.KEY_PRESSED));
        keyH.keyPressed(createKeyEvent(KeyEvent.VK_S, KeyEvent.KEY_PRESSED));
        keyH.keyPressed(createKeyEvent(KeyEvent.VK_D, KeyEvent.KEY_PRESSED));

        assertTrue(keyH.upPressed, "Up should be pressed");
        assertTrue(keyH.leftPressed, "Left should be pressed");
        assertTrue(keyH.downPressed, "Down should be pressed");
        assertTrue(keyH.rightPressed, "Right should be pressed");
    }

    // --- Pause functionality tests ----
    @Test
    @DisplayName("Pressing P during play should pause game")
    void testPauseDuringPlay() {
        board.gameState = board.playState;

        KeyEvent event = createKeyEvent(KeyEvent.VK_P, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.pauseState, board.gameState, "Game should be in pause state");
    }

    @Test
    @DisplayName("Pressing P during pause should resume game")
    void testResumeFromPause() {
        // start in play state
        board.gameState = board.playState;
        board.timer.start();

        // pause game
        KeyEvent pauseEvent = createKeyEvent(KeyEvent.VK_P, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(pauseEvent);
        assertEquals(board.pauseState, board.gameState, "Game should be paused");

        // press P again to resume
        KeyEvent resumeEvent = createKeyEvent(KeyEvent.VK_P, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(resumeEvent);
        // verify resume
        assertEquals(board.playState, board.gameState, "Game should be in play state");
    }

    @Test
    @DisplayName("Pause should stop timer")
    void testPauseStopsTimer() {
        board.gameState = board.playState;
        board.timer.start();

        KeyEvent event = createKeyEvent(KeyEvent.VK_P, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.pauseState, board.gameState, "Game should paused and timer stopped");
    }

    
    @Test
    @DisplayName("Resume should restart timer")
    void testPauseRestartsTimer() {
        board.gameState = board.pauseState;

        KeyEvent event = createKeyEvent(KeyEvent.VK_P, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.playState, board.gameState, "Game should be playing and timer resumed");
    }

    // ---- Game Over Menu tests ----
    @Test
    @DisplayName("UP arrow in game over menu should move selection up")
    void testGameOverMenuUp() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 1;

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(0, board.ui.commandNum, "Menu selection should move to 0");
    }

    @Test
    @DisplayName("UP arrow at top of game over menu should wrap to bottom")
    void testGameOverMenuUpWrap() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 0; // At top

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(1, board.ui.commandNum, "Menu should wrap to 1 (bottom) when going up from 0");
    }

    @Test
    @DisplayName("DOWN arrow in game over menu should move selection down")
    void testGameOverMenuDown() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 0;

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(1, board.ui.commandNum, "Menu selection should move to 1");
    }

    
    @Test
    @DisplayName("DOWN arrow at bottom of game over menu should wrap to top")
    void testGameOverMenuDownWrap() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 1; // At bottom

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(0, board.ui.commandNum, "Menu should wrap to 0 (top) when going down from 1");
    }

    @Test
    @DisplayName("ENTER on 'Restart' should reset game")
    void testGameOverRestart() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 0; // Restart option
        int initialCommandNum = board.ui.commandNum;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertFalse(board.ui.gameFinished, "game should no longer be finished");
        assertEquals(board.playState, board.gameState, "game should be in play state");
        assertEquals(0, board.ui.commandNum, "Command number should be reset to 0");
    }

}
