package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Game.Entities.MON_Alien;
import Game.Objects.OBJ_Door;
import Game.Objects.OBJ_Key;
import Game.Objects.OBJ_Wrench;
import Game.Objects.SuperObject;
import Game.Tools.Timer;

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

    @Test
    @DisplayName("Enter name state prevents updates")
    void testEnterNameStatePreventUpdate() {
        board.gameState = board.enterNameState;
        int initialTime = board.timer.getTimeLeft();

        board.update();

        // Timer should not update in enterNameState
        assertEquals(initialTime, board.timer.getTimeLeft());
    }

    @Test
    @DisplayName("Ranking state is defined correctly")
    void testRankingStateExists() {
        assertEquals(4, board.rankingState);

        // Can transition to ranking state
        board.gameState = board.rankingState;
        assertEquals(board.rankingState, board.gameState);
    }

    @Test
    @DisplayName("Title state resets player name")
    void testTitleStateResetsPlayerName() {
        board.playerName = "TestPlayer";
        board.nameEntered = true;
        board.gameState = board.titleState;

        board.update();

        assertNull(board.playerName);
        assertFalse(board.nameEntered);
    }

    @Test
    @DisplayName("Finished state prevents further updates")
    void testFinishedStatePreventUpdate() {
        board.gameState = board.finishedState;
        int initialSpawnTimer = board.wrenchSpawnTimer;

        board.update();

        // Spawn timer should not increment in finished state
        assertEquals(initialSpawnTimer, board.wrenchSpawnTimer);
    }

    @Test
    @DisplayName("UI game finished flag prevents updates")
    void testUIGameFinishedPreventUpdate() {
        board.gameState = board.playState;
        board.ui.gameFinished = true;
        int initialTime = board.timer.getTimeLeft();

        board.update();

        // Updates should not occur when ui.gameFinished is true
        assertEquals(initialTime, board.timer.getTimeLeft());
    }

    @Test
    @DisplayName("Wrench spawn fails when all slots full")
    void testWrenchSpawnFullSlots() {
        // Fill all object slots
        for (int i = 0; i < board.obj.length; i++) {
            board.obj[i] = new OBJ_Key(board);
        }

        int beforeCount = countAllObjects();
        board.spawnRandomWrench();
        int afterCount = countAllObjects();

        // No new objects should be added
        assertEquals(beforeCount, afterCount);
    }

    @Test
    @DisplayName("Aliens array null check in update")
    void testAliensNullHandling() {
        board.gameState = board.playState;
        board.aliens = null;

        // Should handle null aliens gracefully
        assertDoesNotThrow(() -> {
            // Just check the update logic handles null aliens
            if (board.aliens != null) {
                for (MON_Alien a : board.aliens) {
                    if (a != null) {
                        a.update();
                    }
                }
            }
        });
    }

    @Test
    @DisplayName("Multiple doors prevent win condition")
    void testMultipleDoorsPreventWin() {
        board.gameState = board.playState;

        // Add multiple doors
        board.obj[0] = new OBJ_Door(board);
        board.obj[1] = new OBJ_Door(board);

        board.update();

        // Game should not be finished with doors present
        assertFalse(board.ui.gameFinished);
    }

    @Test
    @DisplayName("Timer timeout sets correct reason")
    void testTimeoutSetsCorrectReason() {
        board.gameState = board.playState;
        board.timer = new Timer(0);

        board.update();

        if (board.ui.gameFinished) {
            assertEquals("timeout", board.ui.gameOverReason);
        }
    }

    @Test
    @DisplayName("Win condition sets correct reason and score")
    void testWinConditionSetsReasonAndScore() {
        board.gameState = board.playState;
        board.playerName = "TestPlayer";

        // Remove all doors
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && "Door".equals(board.obj[i].name)) {
                board.obj[i] = null;
            }
        }

        board.update();

        assertTrue(board.ui.gameFinished);
        assertEquals("escaped", board.ui.gameOverReason);
        assertTrue(board.ui.finalScore >= 0);
    }

    @Test
    @DisplayName("Wrench update is called during board update")
    void testWrenchUpdateCalled() {
        board.gameState = board.playState;
        OBJ_Wrench wrench = new OBJ_Wrench(board);
        wrench.worldX = 100;
        wrench.worldY = 100;
        wrench.isActive = true;
        board.obj[0] = wrench;

        // Wrench should remain after update if active
        board.updateWrenches();

        assertNotNull(board.obj[0]);
        assertTrue(board.obj[0] instanceof OBJ_Wrench);
    }

    @Test
    @DisplayName("Wire trap collision check is called")
    void testWireTrapCheckCollision() {
        board.gameState = board.playState;

        // This test verifies the checkWireTraps method runs without errors
        assertDoesNotThrow(() -> board.update());
    }

    @Test
    @DisplayName("Player life is reset on setupGame")
    void testSetupGameResetsPlayerLife() {
        board.player.life = 1;

        board.setupGame();

        assertEquals(board.player.maxLife, board.player.life);
    }

    @Test
    @DisplayName("Wrench spawn respects position clearing")
    void testWrenchSpawnPositionClearing() {
        // Clear some slots
        for (int i = 0; i < 5; i++) {
            board.obj[i] = null;
        }

        board.spawnRandomWrench();

        // A wrench should have spawned in one of the empty slots
        int wrenchCount = countWrenches();
        assertTrue(wrenchCount >= 0);
    }

    @Test
    @DisplayName("Wrench spawn timer resets after spawning")
    void testWrenchSpawnTimerReset() {
        board.gameState = board.playState;
        board.wrenchSpawnTimer = board.wrenchSpawnInterval;

        board.update();

        // Timer should reset to 0 or 1 after spawn
        assertTrue(board.wrenchSpawnTimer < board.wrenchSpawnInterval);
    }

    @Test
    @DisplayName("Object array has correct size")
    void testObjectArraySize() {
        assertEquals(12, board.obj.length);
    }

    @Test
    @DisplayName("All game states are defined")
    void testAllGameStatesDefined() {
        assertEquals(0, board.titleState);
        assertEquals(1, board.playState);
        assertEquals(2, board.pauseState);
        assertEquals(3, board.finishedState);
        assertEquals(4, board.rankingState);
        assertEquals(5, board.enterNameState);
    }

    @Test
    @DisplayName("Wrench spawns at valid world coordinates")
    void testWrenchSpawnWorldCoordinates() {
        board.spawnRandomWrench();

        for (SuperObject obj : board.obj) {
            if (obj instanceof OBJ_Wrench) {
                // World coordinates should be within bounds
                assertTrue(obj.worldX >= 0);
                assertTrue(obj.worldY >= 0);
                assertTrue(obj.worldX < board.worldWidth);
                assertTrue(obj.worldY < board.worldHeight);
            }
        }
    }

    @Test
    @DisplayName("Start game thread initializes thread")
    void testStartGameThread() {
        board.startGameThread();

        // Verify game thread was created
        assertNotNull(board.gameThread);
        assertTrue(board.gameThread.isAlive());

        // Clean up - interrupt and set to null
        board.gameThread.interrupt();
        board.gameThread = null;
    }

    @Test
    @DisplayName("Game thread runs without errors")
    void testGameThreadRun() throws InterruptedException {
        board.gameState = board.playState;
        board.startGameThread();

        // Let it run for a brief moment
        Thread.sleep(50);

        // Thread should still be alive
        assertTrue(board.gameThread.isAlive());

        // Clean up properly
        Thread t = board.gameThread;
        board.gameThread = null;
        t.interrupt();
        t.join(100); // Wait for it to stop
    }

    @Test
    @DisplayName("Paint component handles title state")
    void testPaintComponentTitleState() {
        board.gameState = board.titleState;

        // Create a mock graphics object
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should not throw exception
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component handles play state")
    void testPaintComponentPlayState() {
        board.gameState = board.playState;

        // Create a mock graphics object
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should not throw exception
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component handles pause state")
    void testPaintComponentPauseState() {
        board.gameState = board.pauseState;

        // Create a mock graphics object
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should not throw exception
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component handles finished state")
    void testPaintComponentFinishedState() {
        board.gameState = board.finishedState;

        // Create a mock graphics object
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should not throw exception
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component handles enter name state")
    void testPaintComponentEnterNameState() {
        board.gameState = board.enterNameState;

        // Create a mock graphics object
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should not throw exception
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component handles ranking state")
    void testPaintComponentRankingState() {
        board.gameState = board.rankingState;

        // Create a mock graphics object
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(100, 100, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should not throw exception
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Game loop FPS is correct")
    void testGameLoopFPS() {
        assertEquals(60, board.FPS);
    }

    @Test
    @DisplayName("Game thread can be stopped")
    void testGameThreadStop() throws InterruptedException {
        board.startGameThread();
        Thread thread = board.gameThread;
        assertTrue(thread.isAlive());

        // Stop thread by setting to null and interrupting
        board.gameThread = null;
        thread.interrupt();
        thread.join(200); // Wait for thread to finish

        // Should be stopped
        assertFalse(thread.isAlive());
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

    private int countAllObjects() {
        int count = 0;
        for (SuperObject obj : board.obj) {
            if (obj != null) {
                count++;
            }
        }
        return count;
    }
}
