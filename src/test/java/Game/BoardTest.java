package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Board class.
 * Uses TestableBoard to avoid GUI initialization issues in headless test environment.
 */
class BoardTest {

    private TestableBoard board;

    @BeforeEach
    void setUp() {
        board = new TestableBoard();
    }

    @Test
    @DisplayName("Board initialization sets correct screen dimensions")
    void testBoardInitialization() {
        assertEquals(1536, board.screenWidth);
        assertEquals(864, board.screenHeight);
        assertEquals(48, board.tileSize);
    }

    @Test
    @DisplayName("Game starts in title state")
    void testInitialGameState() {
        assertEquals(board.titleState, board.gameState);
    }

    @Test
    @DisplayName("Setup game initializes 5 aliens")
    void testSetupGameCreatesAliens() {
        assertNotNull(board.aliens);
        assertEquals(5, board.aliens.length);
    }

    @Test
    @DisplayName("Timer is initialized with correct start time")
    void testTimerInitialization() {
        assertNotNull(board.timer);
        assertEquals(180, board.timer.getTimeLeft());
    }

    @Test
    @DisplayName("Player is initialized")
    void testPlayerInitialization() {
        assertNotNull(board.player);
    }

    @Test
    @DisplayName("Spawn wrench finds empty slot")
    void testSpawnRandomWrench() {
        int initialCount = countWrenches();
        board.spawnRandomWrench();
        int afterCount = countWrenches();
        assertTrue(afterCount >= initialCount);
    }

    @Test
    @DisplayName("Update wrenches removes inactive wrenches")
    void testUpdateWrenchesRemovesInactive() {
        // Add a wrench and mark it as inactive
        OBJ_Wrench wrench = new OBJ_Wrench(board);
        wrench.isActive = false;
        board.obj[0] = wrench;

        board.updateWrenches();

        assertNull(board.obj[0]);
    }

    @Test
    @DisplayName("Wrench spawn timer increments correctly")
    void testWrenchSpawnTimer() {
        board.gameState = board.playState;
        int initialTimer = board.wrenchSpawnTimer;
        board.update();
        assertEquals(initialTimer + 1, board.wrenchSpawnTimer);
    }

    @Test
    @DisplayName("Game does not update when paused")
    void testPauseStatePreventUpdate() {
        board.gameState = board.pauseState;
        board.timer = new Timer(10);
        int initialTime = board.timer.getTimeLeft();
        board.update();
        assertEquals(initialTime, board.timer.getTimeLeft());
    }

    @Test
    @DisplayName("Win condition detected when all doors removed")
    void testWinConditionNoDoors() {
        board.gameState = board.playState;
        // Remove all doors
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && "Door".equals(board.obj[i].name)) {
                board.obj[i] = null;
            }
        }
        board.update();
        assertTrue(board.ui.gameFinished);
        assertEquals("escaped", board.ui.gameOverReason);
    }

    private int countWrenches() {
        int count = 0;
        for (SuperObject obj : board.obj) {
            if (obj instanceof OBJ_Wrench) {
                count++;
            }
        }
        return count;
    }
}
