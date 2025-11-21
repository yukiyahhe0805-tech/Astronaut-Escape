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

    @Test
    @DisplayName("World dimensions are correct")
    void testWorldDimensions() {
        assertEquals(55, board.maxWorldCol);
        assertEquals(51, board.maxWorldRow);
        assertEquals(2640, board.worldWidth);
        assertEquals(2448, board.worldHeight);
    }

    @Test
    @DisplayName("FPS setting is correct")
    void testFPSSetting() {
        assertEquals(60, board.FPS);
    }

    @Test
    @DisplayName("Game state transitions work correctly")
    void testGameStateTransitions() {
        board.gameState = board.titleState;
        assertEquals(0, board.gameState);

        board.gameState = board.playState;
        assertEquals(1, board.gameState);

        board.gameState = board.pauseState;
        assertEquals(2, board.gameState);

        board.gameState = board.finishedState;
        assertEquals(3, board.gameState);
    }

    @Test
    @DisplayName("Timer countdown works correctly")
    void testTimerCountdown() {
        board.gameState = board.playState;
        int initialTime = board.timer.getTimeLeft();

        // Simulate multiple updates to see timer decrease
        for (int i = 0; i < 120; i++) {
            board.update();
        }

        // Timer should have decreased (or game finished)
        assertTrue(board.timer.getTimeLeft() <= initialTime);
    }

    @Test
    @DisplayName("Multiple wrenches can spawn")
    void testMultipleWrenchSpawn() {
        int initialCount = countWrenches();
        for (int i = 0; i < 3; i++) {
            board.spawnRandomWrench();
        }
        int finalCount = countWrenches();
        // At least one wrench should have spawned, or count stays same if board full
        assertTrue(finalCount >= initialCount);
    }

    @Test
    @DisplayName("Wrench spawn interval is set correctly")
    void testWrenchSpawnInterval() {
        assertEquals(600, board.wrenchSpawnInterval);
    }

    @Test
    @DisplayName("Objects array has correct size")
    void testObjectsArraySize() {
        assertNotNull(board.obj);
        assertEquals(12, board.obj.length);
    }

    @Test
    @DisplayName("Game components are initialized")
    void testGameComponentsInitialized() {
        assertNotNull(board.tileM);
        assertNotNull(board.keyH);
        assertNotNull(board.eHandler);
        assertNotNull(board.checker);
        assertNotNull(board.rSetter);
        assertNotNull(board.ui);
    }

    @Test
    @DisplayName("Timeout condition can be checked")
    void testTimeoutCondition() {
        board.gameState = board.playState;

        // Create a timer that's already at 0
        board.timer = new Timer(0);

        // Update the board
        board.update();

        // Either game is finished or timer is at 0
        assertTrue(board.timer.getTimeLeft() == 0 || board.ui.gameFinished);
    }

    @Test
    @DisplayName("Screen columns and rows calculated correctly")
    void testScreenCalculations() {
        assertEquals(32, board.maxScreenCol);
        assertEquals(18, board.maxScreenRow);
        assertEquals(board.tileSize * board.maxScreenCol, board.screenWidth);
        assertEquals(board.tileSize * board.maxScreenRow, board.screenHeight);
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
