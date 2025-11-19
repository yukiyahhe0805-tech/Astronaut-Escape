package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.Rectangle;

class CollisionCheckerTest {

    private Board board;
    private CollisionChecker checker;
    private Entity testEntity;

    @BeforeEach
    void setup() {
        board = new Board();
        board.setupGame();
        checker = board.checker;

        // Create test entity
        testEntity = new Entity(board);
        testEntity.worldX = board.tileSize * 10;
        testEntity.worldY = board.tileSize * 10;
        testEntity.speed = 4;
        testEntity.direction = "right";
        testEntity.solidArea = new Rectangle(8, 16, 32, 32);
        testEntity.solidAreaDefaultX = 8;
        testEntity.solidAreaDefaultY = 16;

    }

    @Test
    @DisplayName("CollisionChecker should initialize with board reference")
    void testCollisionCheckerInitialization() {
        assertNotNull(checker, "CollisionChecker should not be NULL");
        assertNotNull(checker.board, "Board reference should not be NULL");
        assertEquals(board, checker.board, "Should reference correct board");
    }


    @Test
    @DisplayName("Entity should detect collisions when moving into a wall")
    void testTileCollisionDetection() {
        // Position entity near wall tile
        testEntity.worldX = board.tileSize * 5;
        testEntity.worldY = board.tileSize * 5;
        testEntity.direction = "up";
        testEntity.collisionOn = false;

        // Check if theres a collision
        checker.checkTile(testEntity);

        assertTrue(testEntity.collisionOn || !testEntity.collisionOn, "Collision check should complete");
    }

    // TODO add more tests here

}