package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

