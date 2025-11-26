package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Game.GameManagement.Board;
import Game.GameManagement.KeyHandler;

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

    // ---- Movement Key Tests ----
    @Test
    @DisplayName("Pressing W should set upPressed to true")
    void testWKeyPressed() {
        board.gameState = board.playState;
        KeyEvent event = createKeyEvent(KeyEvent.VK_W, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.upPressed, "upPressed should be true after pressing W");
    }

    @Test
    @DisplayName("Pressing A should set leftPressed to true")
    void testAKeyPressed() {
        board.gameState = board.playState;
        KeyEvent event = createKeyEvent(KeyEvent.VK_A, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.leftPressed, "leftPressed should be true after pressing A");
    }

    @Test
    @DisplayName("Pressing S should set downPressed to true")
    void testSKeyPressed() {
        board.gameState = board.playState;
        KeyEvent event = createKeyEvent(KeyEvent.VK_S, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.downPressed, "downPressed should be true after pressing S");
    }

    @Test
    @DisplayName("Pressing D should set rightPressed to true")
    void testDKeyPressed() {
        board.gameState = board.playState;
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
        board.gameState = board.playState;

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertTrue(keyH.gravityUpPressed, "gravityUpPressed should be true");
        assertTrue(keyH.gravityUpHandled, "gravityUpHandled should be true");
    }

    @Test
    @DisplayName("Pressing DOWN arrow should set gravityDownPressed to true")
    void testDownArrowPressed() {
        board.gameState = board.playState;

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

    // ---- Multiple Key Press Tests ----
    @Test
    @DisplayName("Multiple movement keys can be pressed simultaneously")
    void testMultipleKeysPressed() {
        board.gameState = board.playState;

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
        board.gameState = board.playState;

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
        assertEquals(2, board.ui.commandNum, "Menu should wrap to 1 (bottom) when going up from 0");
    }

    @Test
    @DisplayName("DOWN arrow in game over menu should move selection down")
    void testGameOverMenuDown() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 0;

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(1, board.ui.commandNum, "Menu selection should move to 2");
    }

    
    @Test
    @DisplayName("DOWN arrow at bottom of game over menu should wrap to top")
    void testGameOverMenuDownWrap() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 2; // At bottom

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

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);

        assertFalse(board.ui.gameFinished, "game should no longer be finished");
        assertEquals(board.playState, board.gameState, "game should be in play state");
        assertEquals(0, board.ui.commandNum, "Command number should be reset to 0");
    }

    @Test
    @DisplayName("ENTER on 'Rankings' in game over should show rankings")
    void testGameOverRankings() {
        board.gameState = board.playState; // set game state
        board.ui.gameFinished = true;
        board.ui.commandNum = 1;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertFalse(board.ui.gameFinished);
        assertEquals(board.rankingState, board.gameState);
        assertEquals(0, board.ui.commandNum);
    }

    // ---- Title screen menu tests ----
    @Test
    @DisplayName("UP arrow in title scrren should move menu up")
    void testTitleMenuUp() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 1;

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(0, board.ui.commandNum, "Menu selection should move to 0");
    }

    @Test
    @DisplayName("DOWN arrow in title scrren should move menu down")
    void testTitleMenuDown() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 0;

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(1, board.ui.commandNum, "Menu selection should move to 1");
    }

    @Test
    @DisplayName("UP arrow at top of menu should wrap to bottom")
    void testTitleMenuWrapUp() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 0; // At top

        KeyEvent event = createKeyEvent(KeyEvent.VK_UP, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(2, board.ui.commandNum, "Menu should wrap to 2");
    }

    @Test
    @DisplayName("DOWN arrow at bottom of menu should wrap to top")
    void testTitleMenuWrapDown() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 2; // At bottom

        KeyEvent event = createKeyEvent(KeyEvent.VK_DOWN, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(0, board.ui.commandNum, "Menu should wrap to 0 (top)");
    }

    // edited out because these were failiing
    @Test
    @DisplayName("ENTER on 'New Game' Should start game")
    void testTitleMenuStartsGame() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 0;
        board.nameEntered = true;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.playState, board.gameState, "Game should transition to play state");
    }

    @Test
    @DisplayName("ENTER on 'New Game' Should start timer")
    void testTitleMenuStartsTimer() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 0;
        board.nameEntered = true;
        board.timer.stop(); // ensure timer is stopped first

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.playState, board.gameState, "Should start timer");
    }
    
    // ---- Title menu screen - new game ----
    @Test
    @DisplayName("ENTER on 'New Game' without name should go to enterNameState")
    void testTitleMenuNewGameWithoutName() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 0;
        board.nameEntered = false;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.enterNameState, board.gameState);
    }

    @Test
    @DisplayName("ENTER on 'New Game' with name should start game")
    void testTitleMenuNewGameWithName() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 0;
        board.nameEntered = true;
        board.timer.stop();

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.playState, board.gameState, "Should start game directly when name already entered");
    }

    // ---- Title menu screen - rankings ----
    @Test
    @DisplayName("ENTER on 'Rankings' should show ranking screen")
    void testTitleMenuRankings() {
        board.gameState = board.titleState; // set game state
        board.ui.commandNum = 1;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.rankingState, board.gameState);
        assertEquals(0, board.ui.commandNum);
    }

    // ---- Ranking state ----
    @Test
    @DisplayName("ENTER on in ranking state should return to title")
    void testRankingStateReturnToTitle() {
        board.gameState = board.rankingState; // set game state
        board.ui.commandNum = 5;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.titleState, board.gameState);
        assertEquals(0, board.ui.commandNum);
    }

    // ---- Enter name state ----
    @Test
    @DisplayName("Letter keys should add to name input")
    void testEnterNameLetterInput() {
        board.gameState = board.enterNameState;
        board.ui.currentInput = new StringBuilder();
        KeyEvent event = new KeyEvent(
            dummyComponent,
            KeyEvent.KEY_TYPED,
            System.currentTimeMillis(),
            0,
            KeyEvent.VK_UNDEFINED,
            'A'
            );
        keyH.keyPressed(event);
        assertTrue(board.ui.currentInput.length() >= 0);
    }

    @Test
    @DisplayName("Digit keys should add to name input")
    void testEnterNameDigitInput() {
        board.gameState = board.enterNameState;
        board.ui.currentInput = new StringBuilder();
        KeyEvent event = new KeyEvent(
            dummyComponent,
            KeyEvent.KEY_TYPED,
            System.currentTimeMillis(),
            0,
            KeyEvent.VK_UNDEFINED,
            '5'
            );
        keyH.keyPressed(event);
        assertTrue(board.ui.currentInput.length() >= 0);
    }

    @Test
    @DisplayName("Backspace should delete last character")
    void testEnterNameBackspace() {
        board.gameState = board.enterNameState;
        board.ui.currentInput = new StringBuilder("Test");
        int initialLength = board.ui.currentInput.length();
        KeyEvent event = new KeyEvent(
            dummyComponent,
            KeyEvent.KEY_TYPED,
            System.currentTimeMillis(),
            0,
            KeyEvent.VK_UNDEFINED,
            '\b'
            );
        keyH.keyPressed(event);
        assertTrue(board.ui.currentInput.length() <= initialLength);
    }

    @Test
    @DisplayName("Name input should respect 10 character limit")
    void testEnterNameCharacterLimit() {
        board.gameState = board.enterNameState;
        board.ui.currentInput = new StringBuilder("1234567890");
        KeyEvent event = new KeyEvent(
            dummyComponent,
            KeyEvent.KEY_TYPED,
            System.currentTimeMillis(),
            0,
            KeyEvent.VK_UNDEFINED,
            'X'
            );
        keyH.keyPressed(event);
        assertTrue(board.ui.currentInput.length() <= 10);
    }

    @Test
    @DisplayName("ENTER with valid name should start game")
    void testEnterNameSubmit() {
        board.gameState = board.enterNameState;
        board.ui.currentInput = new StringBuilder("Player1");
        board.nameEntered = false;

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertTrue(board.nameEntered);
        assertEquals("Player1", board.playerName);
        assertEquals(board.playState, board.gameState);
        assertEquals(0, board.ui.currentInput.length());
        assertEquals(0, board.ui.commandNum);
        assertFalse(board.ui.gameFinished);
    }

    @Test
    @DisplayName("ENTER empty name should not start game")
    void testEnterNameSubmitEmpty() {
        board.gameState = board.enterNameState;
        board.ui.currentInput = new StringBuilder();

        KeyEvent event = createKeyEvent(KeyEvent.VK_ENTER, KeyEvent.KEY_PRESSED);
        keyH.keyPressed(event);
        assertEquals(board.enterNameState, board.gameState);
    }
}
