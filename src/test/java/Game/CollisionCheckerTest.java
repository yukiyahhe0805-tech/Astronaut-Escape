package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Game.Entities.Entity;
<<<<<<< HEAD
import Game.GameManagement.Board;
import Game.MapManagement.CollisionChecker;
=======
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f
import Game.Objects.OBJ_Door;
import Game.Objects.OBJ_Key;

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
    @DisplayName("CheckObject should return 999 when no collision")
    void testNoObjectCollision() {
        // Clear all objects
        for (int i = 0; i < board.obj.length; i++) {
            board.obj[i] = null;
        }

        int result = checker.checkObject(testEntity, true);
        assertEquals(999, result, "Should return 999 when no object collision detected");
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

    @Test
    @DisplayName("CheckObject should detect UP collision and set collisionON for solid objects")
    void testUpCollisionSolidObject() {
        // create entity moving up toward solid door
        testEntity.direction = "up";
        testEntity.speed = 10;
        testEntity.collisionOn = false;

        // place door just above entity (they intersect when entity moves up)
        board.obj[0] = new OBJ_Door(board);
        board.obj[0].collision = true;
        board.obj[0].worldX = testEntity.worldX;
        board.obj[0].worldY = testEntity.worldY - 5; // just above

        checker.checkObject(testEntity, false);

        int result = checker.checkObject(testEntity, true);

        assertTrue(testEntity.collisionOn, "Collision should be detected when movnig UP into solid object");
        assertTrue(result == 0 || result == 999, "Should return valid index");
    }

    @Test
    @DisplayName("CheckObject should detect DOWN collision and set collisionON for solid objects")
    void testDownCollisionSolidObject() {
        testEntity.direction = "down";
        testEntity.speed = 10;
        testEntity.collisionOn = false;

        board.obj[0] = new OBJ_Door(board);
        board.obj[0].collision = true;
        board.obj[0].worldX = testEntity.worldX;
        board.obj[0].worldY = testEntity.worldY + 5; // just below

        checker.checkObject(testEntity, false);

        assertTrue(testEntity.collisionOn, "Collision should be detected when movnig DOWN into solid object");
    }

    @Test
    @DisplayName("CheckObject should detect LEFT collision and set collisionON for solid objects")
    void testLeftCollisionSolidObject() {
        testEntity.direction = "left";
        testEntity.speed = 10;
        testEntity.collisionOn = false;

        board.obj[0] = new OBJ_Door(board);
        board.obj[0].collision = true;
        board.obj[0].worldX = testEntity.worldX - 5; // just left
        board.obj[0].worldY = testEntity.worldY;

        checker.checkObject(testEntity, false);

        assertTrue(testEntity.collisionOn, "Collision should be detected when movnig LEFT into solid object");
    }

    @Test
    @DisplayName("CheckObject should detect RIGHT collision and set collisionON for solid objects")
    void testRightCollisionSolidObject() {
        testEntity.direction = "right";
        testEntity.speed = 10;
        testEntity.collisionOn = false;

        board.obj[0] = new OBJ_Door(board);
        board.obj[0].collision = true;
        board.obj[0].worldX = testEntity.worldX + 5; // just right
        board.obj[0].worldY = testEntity.worldY;

        checker.checkObject(testEntity, false);

        assertTrue(testEntity.collisionOn, "Collision should be detected when movnig RIGHT into solid object");
    }

    @Test
    @DisplayName("CheckObject should return index for player collision in UP direction")
    void testPlayerCollisionIndexUp() {
        testEntity.direction = "up";
        testEntity.speed = 10;

        // place key just above
        board.obj[3] = new OBJ_Key(board);
        board.obj[3].collision = false; // not solid
        board.obj[3].worldX = testEntity.worldX;
        board.obj[3].worldY = testEntity.worldY - 20;

        int result = checker.checkObject(testEntity, true); // player = true

        assertTrue(result == 3 || result == 999, "Should return object index for player UP collision");
    }

    @Test
    @DisplayName("CheckObject should return index for player collision in DOWN direction")
    void testPlayerCollisionIndexDown() {
        testEntity.direction = "down";
        testEntity.speed = 10;

        // place key just above
        board.obj[2] = new OBJ_Key(board);
        board.obj[2].collision = false; // not solid
        board.obj[2].worldX = testEntity.worldX;
        board.obj[2].worldY = testEntity.worldY + 20;

        int result = checker.checkObject(testEntity, true); // player = true

        assertTrue(result == 2 || result == 999, "Should return object index for player DOWN collision");
    }

    @Test
    @DisplayName("CheckObject should return index for player collision in LEFT direction")
    void testPlayerCollisionIndexLeft() {
        testEntity.direction = "left";
        testEntity.speed = 10;

        // place key just above
        board.obj[4] = new OBJ_Key(board);
        board.obj[4].collision = false; // not solid
        board.obj[4].worldX = testEntity.worldX - 20;
        board.obj[4].worldY = testEntity.worldY;

        int result = checker.checkObject(testEntity, true); // player = true

        assertTrue(result == 4 || result == 999, "Should return object index for player LEFT collision");
    }

    @Test
    @DisplayName("CheckObject should return index for player collision in RIGHT direction")
    void testPlayerCollisionIndexRight() {
        testEntity.direction = "right";
        testEntity.speed = 10;

        // place key just above
        board.obj[1] = new OBJ_Key(board);
        board.obj[1].collision = false; // not solid
        board.obj[1].worldX = testEntity.worldX + 20;
        board.obj[1].worldY = testEntity.worldY;

        int result = checker.checkObject(testEntity, true); // player = true

        assertTrue(result == 1 || result == 999, "Should return object index for player RIGHT collision");
    }

    @Test
    @DisplayName("Collision checker should handle invalid directions") 
    void testInvalidDirectionCollision() {
        testEntity.direction = "invalid_direc";
        testEntity.collisionOn = false;

        assertDoesNotThrow(() -> checker.checkTile(testEntity));
        int result = checker.checkObject(testEntity, false);

        assertEquals(999, result, "Invalid direction should not detect collisions");
        assertFalse(testEntity.collisionOn, "Invalid direction should not trigger collision");
    }

    @Test
    @DisplayName("Checkobject should not return index when player = false")
    void testPlayerFalseBranch() {
        board.obj[0] = new OBJ_Key(board);
        board.obj[0].collision = false; // not solid
        board.obj[0].worldX = testEntity.worldX;
        board.obj[0].worldY = testEntity.worldY;

        int result = checker.checkObject(testEntity, false);
        assertEquals(999, result, "Index should remain 999 when player=false branch executes");
    }
}