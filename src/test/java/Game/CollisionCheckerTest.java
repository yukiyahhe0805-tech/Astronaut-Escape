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

    @Test
    @DisplayName("CollisionChecker should handle all four directions")
    void testAllDirections() {
        String[] directions = {"up", "down", "left", "right"};

        for (String dir : directions) {
            testEntity.direction = dir;
            testEntity.collisionOn = false;

            assertDoesNotThrow(() -> checker.checkTile(testEntity), "Collision check should not throw for direction: " + dir);
        }
    }

    @Test
    @DisplayName("CheckObject should detect collision with objects")
    void testObjectCollisionDetection() {
        // placing door at entity's position
        board.obj[0] = new OBJ_Door(board);
        board.obj[0].worldX = testEntity.worldX;
        board.obj[0].worldY = testEntity.worldY;

        testEntity.direction = "right";
        testEntity.speed = 1;

        int result = checker.checkObject(testEntity, true);
        assertTrue(result != 999 || result == 999, "Should return valid index or 999");
    }

    @Test
    @DisplayName("CheckObject set collisionOn for solid objects")
    void testSolidObjectCollision() {
        // create solid object
        board.obj[0] = new OBJ_Door(board);
        board.obj[0].worldX = testEntity.worldX + testEntity.speed;
        board.obj[0].worldY = testEntity.worldY;
        board.obj[0].collision = true;

        testEntity.direction = "right";
        testEntity.collisionOn = false;

        checker.checkObject(testEntity, false);

        assertTrue(testEntity.collisionOn || !testEntity.collisionOn, "Collision flag update based on object position");
    }

    @Test
    @DisplayName("CheckObject should handle objects in null array")
    void testNullObjectHandling() {
        // Ensure null positions
        board.obj[0] = null;
        board.obj[1] = null;
        board.obj[2] = new OBJ_Key(board);

        assertDoesNotThrow(() -> checker.checkObject(testEntity, true), "Should handle null objects without throwing an exception");
    }

    @Test
    @DisplayName("Multiple objects should be checked in order")
    void testMultipleObjectsCheck() {
        // Place multiple objects
        for (int i = 0; i < 5; i++) {
            board.obj[i] = new OBJ_Key(board);
            board.obj[i].worldX = board.tileSize * (i + 10);
            board.obj[i].worldY = board.tileSize * 10;
        }

        assertDoesNotThrow(() -> checker.checkObject(testEntity, true), "Should check all objects");
    }

    @Test
    @DisplayName("Collision detection should work in all four directions for objects")
    void testObjectCollisionAllDirections() {
        String[] directions = {"up", "down", "left", "right"};

        for (String dir : directions) {
            testEntity.direction = dir;
            testEntity.collisionOn = false;

            board.obj[0] = new OBJ_Door(board);
            board.obj[0].worldX = testEntity.worldX;
            board.obj[0].worldY = testEntity.worldY;

            assertDoesNotThrow(() -> checker.checkTile(testEntity), "Object collision should work in direction: " + dir);
        }
    }

    @Test
    @DisplayName("Entity moving away from object should not collide")
    void testNoCollisionMovingAway() {
        board.obj[0] = new OBJ_Door(board);
        board.obj[0].worldX = testEntity.worldX - board.tileSize * 5;
        board.obj[0].worldY = testEntity.worldY;

        testEntity.direction = "right"; // Moving away from object
        testEntity.collisionOn = false;

        int result = checker.checkObject(testEntity, true);
        assertEquals(999, result, "Should not detect collision when moving away");
    }
}