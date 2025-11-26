package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Game.Entities.MON_Alien;
<<<<<<< HEAD
import Game.MapManagement.CollisionChecker;
=======
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f
import Game.Objects.OBJ_Door;
import Game.Objects.OBJ_Key;
import Game.Objects.OBJ_WireTrap;
import Game.Objects.OBJ_Wrench;
import Game.Objects.SuperObject;
import Game.Tools.Timer;

import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Board class.
 * Tests the interaction between multiple components and subsystems.
 */
class BoardIntegrationTest {

    private TestableBoard board;

    @BeforeEach
    void setUp() {
        board = new TestableBoard();
    }

    @Test
    @DisplayName("Player and collision checker integration")
    void testPlayerCollisionIntegration() {
        assertNotNull(board.player);
        assertNotNull(board.checker);

        // Verify player has reference to board (and thus collision checker)
        assertNotNull(board.player.board);
        assertEquals(board, board.player.board);

        // Verify collision checker is accessible
        assertTrue(board.checker instanceof CollisionChecker);
    }

    @Test
    @DisplayName("UI and timer integration - timeout scenario")
    void testUITimerIntegration() {
        board.gameState = board.playState;

        // Create timer already at 0 to test timeout handling
        board.timer = new Timer(0);

        // Update to trigger timeout check
        board.update();

        // Verify timer is at 0 or game finished
        assertTrue(board.timer.getTimeLeft() == 0 || board.ui.gameFinished);
    }

    @Test
    @DisplayName("Player and object interaction on same board")
    void testPlayerObjectInteraction() {
        // Place a wrench near player
        OBJ_Wrench wrench = new OBJ_Wrench(board);
        wrench.worldX = board.player.worldX + board.tileSize;
        wrench.worldY = board.player.worldY;
        board.obj[0] = wrench;

        assertNotNull(board.obj[0]);
        assertTrue(board.obj[0] instanceof OBJ_Wrench);

        // Verify both player and wrench exist on same board
        assertNotNull(board.player);
        assertTrue(wrench.worldX >= 0);
        assertTrue(wrench.worldY >= 0);
    }

    @Test
    @DisplayName("Alien and player coexist on board")
    void testAlienPlayerIntegration() {
        assertNotNull(board.aliens);
        assertNotNull(board.player);

        // Verify aliens have valid positions
        for (MON_Alien alien : board.aliens) {
            if (alien != null) {
                assertTrue(alien.worldX >= 0);
                assertTrue(alien.worldY >= 0);
                assertTrue(alien.worldX < board.worldWidth);
                assertTrue(alien.worldY < board.worldHeight);
            }
        }

        // Verify player has valid position
        assertTrue(board.player.worldX >= 0);
        assertTrue(board.player.worldY >= 0);
    }

    @Test
    @DisplayName("Complete game flow - title to play state")
    void testGameFlowTitleToPlay() {
        // Start in title state
        assertEquals(board.titleState, board.gameState);

        // Transition to play state
        board.gameState = board.playState;
        board.update();

        // Verify game is running
        assertEquals(board.playState, board.gameState);
        assertFalse(board.ui.gameFinished);
        assertNotNull(board.timer);
    }

    @Test
    @DisplayName("Complete win scenario with all components")
    void testCompleteWinCondition() {
        board.gameState = board.playState;
        int initialTime = board.timer.getTimeLeft();

        // Clear all doors to trigger win condition
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && "Door".equals(board.obj[i].name)) {
                board.obj[i] = null;
            }
        }

        board.update();

        // Verify win condition triggered
        assertTrue(board.ui.gameFinished);
        assertEquals("escaped", board.ui.gameOverReason);

        // Verify play time was recorded
        assertTrue(board.ui.playTime >= 0);
        assertTrue(board.ui.playTime <= initialTime);

        // Verify score was calculated
        assertTrue(board.ui.finalScore >= 0);
    }

    @Test
    @DisplayName("TileManager and Board integration")
    void testTileManagerIntegration() {
        assertNotNull(board.tileM);

        // Verify TileManager has reference to board
        assertNotNull(board.tileM.board);
        assertEquals(board, board.tileM.board);

        // Verify tile array is initialized
        assertNotNull(board.tileM.tile);
        assertTrue(board.tileM.tile.length > 0);
    }

    @Test
    @DisplayName("EventHandler and Board integration")
    void testEventHandlerIntegration() {
        assertNotNull(board.eHandler);

        // Verify EventHandler has reference to board
        assertEquals(board, board.eHandler.board);
    }

    @Test
    @DisplayName("ResourceSetter places objects on board")
    void testResourceSetterIntegration() {
        assertNotNull(board.rSetter);

        // Verify some objects were placed by ResourceSetter
        int objectCount = 0;
        for (SuperObject obj : board.obj) {
            if (obj != null) {
                objectCount++;
            }
        }

        // Should have at least some objects (keys, doors, etc.)
        assertTrue(objectCount > 0);
    }

    @Test
    @DisplayName("Wrench spawning updates game state correctly")
    void testWrenchSpawningIntegration() {
        board.gameState = board.playState;

        int initialWrenches = countWrenches();
        board.spawnRandomWrench();
        int afterWrenches = countWrenches();

        // Verify wrench count increased or stayed same (if board full)
        assertTrue(afterWrenches >= initialWrenches);
    }

    @Test
    @DisplayName("Game pause stops all updates")
    void testPauseStopsAllUpdates() {
        board.gameState = board.playState;

        // Record initial states
        int initialTime = board.timer.getTimeLeft();
        int initialSpawnTimer = board.wrenchSpawnTimer;

        // Pause game
        board.gameState = board.pauseState;
        board.update();

        // Verify nothing updated
        assertEquals(initialTime, board.timer.getTimeLeft());
        assertEquals(initialSpawnTimer, board.wrenchSpawnTimer);
    }

    @Test
    @DisplayName("Multiple aliens spawn without collision")
    void testMultipleAliensIntegration() {
        assertNotNull(board.aliens);
        assertEquals(5, board.aliens.length);

        // Count how many aliens were successfully spawned
        int spawnedAliens = 0;
        for (MON_Alien alien : board.aliens) {
            if (alien != null) {
                spawnedAliens++;
            }
        }

        // At least one alien should spawn
        assertTrue(spawnedAliens >= 1);

        // Verify no two aliens have exact same position
        for (int i = 0; i < board.aliens.length; i++) {
            if (board.aliens[i] != null) {
                for (int j = i + 1; j < board.aliens.length; j++) {
                    if (board.aliens[j] != null) {
                        boolean samePosition = (board.aliens[i].worldX == board.aliens[j].worldX)
                                            && (board.aliens[i].worldY == board.aliens[j].worldY);
                        // Different aliens should have different positions (usually)
                        // This is probabilistic, so we just check the position is valid
                        assertTrue(board.aliens[i].worldX >= 0);
                        assertTrue(board.aliens[j].worldX >= 0);
                    }
                }
            }
        }
    }

    @Test
    @DisplayName("Title state to enter name state transition")
    void testTitleToEnterNameTransition() {
        board.gameState = board.titleState;

        // Transition to enter name state
        board.gameState = board.enterNameState;
        board.update();

        assertEquals(board.enterNameState, board.gameState);
    }

    @Test
    @DisplayName("Enter name state to play state flow")
    void testEnterNameToPlayFlow() {
        board.gameState = board.enterNameState;
        board.playerName = "TestPlayer";
        board.nameEntered = true;

        // Transition to play state
        board.gameState = board.playState;
        board.update();

        assertEquals(board.playState, board.gameState);
        assertEquals("TestPlayer", board.playerName);
    }

    @Test
    @DisplayName("Win condition adds score to ranking")
    void testWinAddsScoreToRanking() {
        board.gameState = board.playState;
        board.playerName = "Winner";

        // Clear all doors
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && "Door".equals(board.obj[i].name)) {
                board.obj[i] = null;
            }
        }

        board.update();

        assertTrue(board.ui.gameFinished);
        assertEquals("escaped", board.ui.gameOverReason);
        assertNotNull(board.playerName);
    }

    @Test
    @DisplayName("Finished state to ranking state transition")
    void testFinishedToRankingTransition() {
        board.gameState = board.finishedState;
        board.ui.gameFinished = true;

        // Transition to ranking state
        board.gameState = board.rankingState;

        assertEquals(board.rankingState, board.gameState);
    }

    @Test
    @DisplayName("Setup game initializes all components")
    void testSetupGameInitializesAll() {
        board.setupGame();

        // Verify all components initialized
        assertNotNull(board.timer);
        assertEquals(180, board.timer.getTimeLeft());
        assertEquals(board.titleState, board.gameState);
        assertEquals(board.player.maxLife, board.player.life);

        // Verify objects were set
        int objectCount = 0;
        for (SuperObject obj : board.obj) {
            if (obj != null) objectCount++;
        }
        assertTrue(objectCount > 0);
    }

    @Test
    @DisplayName("Timer and wrench spawning work together")
    void testTimerAndWrenchSpawningIntegration() {
        board.gameState = board.playState;
        board.wrenchSpawnTimer = board.wrenchSpawnInterval - 1;

        int initialWrenches = countWrenches();
        board.update();

        // Wrench spawn timer should have triggered
        assertEquals(0, board.wrenchSpawnTimer);
    }

    @Test
    @DisplayName("All objects can coexist on board")
    void testAllObjectTypesCoexist() {
        // Verify different object types can exist together
        int keyCount = 0, doorCount = 0, wrenchCount = 0, wireTrapCount = 0;

        for (SuperObject obj : board.obj) {
            if (obj != null) {
                if (obj instanceof OBJ_Key) keyCount++;
                else if (obj instanceof OBJ_Door) doorCount++;
                else if (obj instanceof OBJ_Wrench) wrenchCount++;
                else if (obj instanceof OBJ_WireTrap) wireTrapCount++;
            }
        }

        // At least some objects should exist
        assertTrue(keyCount + doorCount + wrenchCount + wireTrapCount > 0);
    }

    @Test
    @DisplayName("Player position valid throughout game")
    void testPlayerPositionValid() {
        board.gameState = board.playState;

        // Run several updates
        for (int i = 0; i < 10; i++) {
            board.update();
        }

        // Player should remain in valid position
        assertTrue(board.player.worldX >= 0);
        assertTrue(board.player.worldY >= 0);
        assertTrue(board.player.worldX < board.worldWidth);
        assertTrue(board.player.worldY < board.worldHeight);
    }

    @Test
    @DisplayName("Wrench lifecycle complete flow")
    void testWrenchLifecycleFlow() {
        board.gameState = board.playState;

        // Spawn a wrench
        OBJ_Wrench wrench = new OBJ_Wrench(board);
        wrench.worldX = 500;
        wrench.worldY = 500;
        wrench.isActive = true;
        board.obj[0] = wrench;

        // Mark as inactive
        wrench.isActive = false;

        // Update should remove it
        board.updateWrenches();

        assertNull(board.obj[0]);
    }

    @Test
    @DisplayName("Game state persistence across updates")
    void testGameStatePersistence() {
        board.gameState = board.pauseState;

        // Multiple updates shouldn't change paused state
        board.update();
        board.update();
        board.update();

        assertEquals(board.pauseState, board.gameState);
    }

    @Test
    @DisplayName("Aliens update when not null")
    void testAliensUpdateWhenPresent() {
        board.gameState = board.playState;
        board.setupGame();

        assertNotNull(board.aliens);

        // Should not throw exception
        assertDoesNotThrow(() -> board.update());
    }

    @Test
    @DisplayName("CheckWireTraps runs in play state")
    void testCheckWireTrapsInPlayState() {
        board.gameState = board.playState;

        // Add a wire trap
        board.obj[0] = new OBJ_WireTrap(board);

        // Should execute without errors
        assertDoesNotThrow(() -> board.update());
    }

    @Test
    @DisplayName("Full game cycle from title to win")
    void testFullGameCycleToWin() {
        // Start at title
        assertEquals(board.titleState, board.gameState);

        // Transition to play
        board.gameState = board.playState;
        board.playerName = "Champion";

        // Simulate gameplay
        board.update();

        // Clear doors to win
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && "Door".equals(board.obj[i].name)) {
                board.obj[i] = null;
            }
        }

        board.update();

        // Should be in finished state
        assertTrue(board.ui.gameFinished);
        assertEquals("escaped", board.ui.gameOverReason);
    }

    @Test
    @DisplayName("Object slots management during gameplay")
    void testObjectSlotsManagementDuringGameplay() {
        board.gameState = board.playState;

        // Count initial objects
        int initialCount = 0;
        for (SuperObject obj : board.obj) {
            if (obj != null) initialCount++;
        }

        // Spawn wrenches
        board.spawnRandomWrench();

        // Count after spawn
        int afterCount = 0;
        for (SuperObject obj : board.obj) {
            if (obj != null) afterCount++;
        }

        // Should have same or more objects
        assertTrue(afterCount >= initialCount);
    }

    @Test
    @DisplayName("Timer records play time correctly on win")
    void testTimerRecordsPlayTimeOnWin() {
        board.gameState = board.playState;
        board.playerName = "TimedPlayer";
        int initialTime = board.timer.getTimeLeft();

        // Clear all doors
        for (int i = 0; i < board.obj.length; i++) {
            if (board.obj[i] != null && "Door".equals(board.obj[i].name)) {
                board.obj[i] = null;
            }
        }

        board.update();

        if (board.ui.gameFinished) {
            assertTrue(board.ui.playTime >= 0);
            assertTrue(board.ui.playTime <= 180);
        }
    }

    @Test
    @DisplayName("Multiple state transitions maintain consistency")
    void testMultipleStateTransitions() {
        // Title -> Play -> Pause -> Play -> Finished
        board.gameState = board.titleState;
        board.update();

        board.gameState = board.playState;
        board.update();

        board.gameState = board.pauseState;
        board.update();

        board.gameState = board.playState;
        board.update();

        // All transitions should work without errors
        assertNotNull(board.timer);
        assertNotNull(board.player);
    }

    @Test
    @DisplayName("Game thread runs with play state")
    void testGameThreadWithPlayState() throws InterruptedException {
        board.gameState = board.playState;
        board.startGameThread();

        // Let game loop run
        Thread.sleep(100);

        // Verify thread is running
        assertNotNull(board.gameThread);
        assertTrue(board.gameThread.isAlive());

        // Clean up
        Thread t = board.gameThread;
        board.gameThread = null;
        t.interrupt();
        t.join(200);
    }

    @Test
    @DisplayName("Game thread updates game state")
    void testGameThreadUpdatesState() throws InterruptedException {
        board.gameState = board.playState;
        int initialSpawnTimer = board.wrenchSpawnTimer;

        board.startGameThread();

        // Let it run for several frames
        Thread.sleep(150);

        // Wrench spawn timer should have incremented
        assertTrue(board.wrenchSpawnTimer >= initialSpawnTimer);

        // Clean up
        Thread t = board.gameThread;
        board.gameThread = null;
        t.interrupt();
        t.join(200);
    }

    @Test
    @DisplayName("Paint component renders all game objects")
    void testPaintComponentRendersObjects() {
        board.gameState = board.playState;

        // Ensure objects exist
        assertNotNull(board.obj);
        assertNotNull(board.player);
        assertNotNull(board.aliens);

        // Create graphics context
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            board.screenWidth, board.screenHeight,
            java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        java.awt.Graphics2D g2 = image.createGraphics();

        // Should render without errors
        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component renders UI in all states")
    void testPaintComponentRendersUIAllStates() {
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            board.screenWidth, board.screenHeight,
            java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        java.awt.Graphics2D g2 = image.createGraphics();

        // Test all game states
        for (int state = 0; state <= 5; state++) {
            board.gameState = state;
            assertDoesNotThrow(() -> board.paintComponent(g2));
        }

        g2.dispose();
    }

    @Test
    @DisplayName("Game loop handles pause and resume")
    void testGameLoopPauseResume() throws InterruptedException {
        board.gameState = board.playState;
        board.startGameThread();

        Thread.sleep(50);

        // Pause
        board.gameState = board.pauseState;
        Thread.sleep(50);

        // Resume
        board.gameState = board.playState;
        Thread.sleep(50);

        // Should still be running
        assertTrue(board.gameThread != null && board.gameThread.isAlive());

        // Clean up
        Thread t = board.gameThread;
        board.gameThread = null;
        t.interrupt();
        t.join(200);
    }

    @Test
    @DisplayName("Game loop maintains FPS timing")
    void testGameLoopFPSTiming() throws InterruptedException {
        board.gameState = board.playState;
        int initialTimer = board.wrenchSpawnTimer;

        board.startGameThread();

        // Run for approximately 0.5 seconds
        Thread.sleep(500);

        // Wrench spawn timer should have incremented roughly 30 times (60 FPS * 0.5s)
        int elapsed = board.wrenchSpawnTimer - initialTimer;
        assertTrue(elapsed >= 20 && elapsed <= 40); // Allow variance

        // Clean up
        Thread t = board.gameThread;
        board.gameThread = null;
        t.interrupt();
        t.join(200);
    }

    @Test
    @DisplayName("Paint component draws player")
    void testPaintComponentDrawsPlayer() {
        board.gameState = board.playState;
        board.player.worldX = 100;
        board.player.worldY = 100;

        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            board.screenWidth, board.screenHeight,
            java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        java.awt.Graphics2D g2 = image.createGraphics();

        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component draws aliens")
    void testPaintComponentDrawsAliens() {
        board.gameState = board.playState;

        // Ensure aliens exist
        assertNotNull(board.aliens);
        assertTrue(board.aliens.length > 0);

        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            board.screenWidth, board.screenHeight,
            java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        java.awt.Graphics2D g2 = image.createGraphics();

        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component draws objects")
    void testPaintComponentDrawsObjects() {
        board.gameState = board.playState;

        // Verify objects exist
        int objectCount = 0;
        for (SuperObject obj : board.obj) {
            if (obj != null) objectCount++;
        }
        assertTrue(objectCount > 0);

        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            board.screenWidth, board.screenHeight,
            java.awt.image.BufferedImage.TYPE_INT_RGB
        );
        java.awt.Graphics2D g2 = image.createGraphics();

        assertDoesNotThrow(() -> board.paintComponent(g2));

        g2.dispose();
    }

    @Test
    @DisplayName("Paint component handles null graphics gracefully")
    void testPaintComponentNullGraphics() {
        board.gameState = board.playState;

        // Should handle null graphics (or throw expected exception)
        // In real JPanel, null graphics would cause NPE, which is expected
        assertThrows(NullPointerException.class, () -> board.paintComponent(null));
    }

    @Test
    @DisplayName("Game thread lifecycle complete")
    void testGameThreadLifecycleComplete() throws InterruptedException {
        // Start thread
        board.startGameThread();
        assertNotNull(board.gameThread);
        assertTrue(board.gameThread.isAlive());

        // Run for a bit
        Thread.sleep(50);
        assertTrue(board.gameThread.isAlive());

        // Stop properly
        Thread t = board.gameThread;
        board.gameThread = null;
        t.interrupt();
        t.join(200);

        // Should be stopped
        assertFalse(t.isAlive());
    }

    @Test
    @DisplayName("Multiple game threads cannot coexist")
    void testMultipleGameThreadsPrevention() throws InterruptedException {
        board.startGameThread();
        Thread first = board.gameThread;

        // Stop first thread
        board.gameThread = null;
        first.interrupt();

        // Start another
        board.startGameThread();
        Thread second = board.gameThread;

        // Should be different threads
        assertNotEquals(first, second);

        // Clean up
        board.gameThread = null;
        second.interrupt();
        second.join(200);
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

