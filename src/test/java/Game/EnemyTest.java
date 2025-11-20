package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class EnemyTest {

    // ------- Fake Helpers (Board / Player / Checker / TileManager) ----------

    static class FakeTile {
        boolean collision = false;
    }

    static class FakeTileManager extends TileManager {
        public FakeTile[][] tile = new FakeTile[60][60];
        public int[][] mapTileNum = new int[60][60];

        public FakeTileManager(Board b) {
            super(b);
            // 初始化全部为 walkable tile
            for (int i = 0; i < 60; i++) {
                for (int j = 0; j < 60; j++) {
                    tile[i][j] = new FakeTile();
                    mapTileNum[i][j] = 0;
                }
            }
        }
    }

    static class FakeChecker extends CollisionChecker {
        public boolean forceCollision = false;

        public FakeChecker(Board b) {
            super(b);
        }

        @Override
        public void checkTile(Entity e) {
            e.collisionOn = forceCollision;
        }
    }

    static class FakeBoard extends Board {
        public FakeBoard() {
            super();
            this.tileM = new FakeTileManager(this);
            this.checker = new FakeChecker(this);
        }
    }

    static class FakePlayer extends Player {
        public FakePlayer(Board b) { super(b, null); }
    }

    // -------------------------------------------------------------------------

    FakeBoard board;
    FakePlayer player;

    @BeforeEach
    void setup() {
        board = new FakeBoard();
        player = new FakePlayer(board);

        player.worldX = 300;
        player.worldY = 300;
        player.solidArea = new Rectangle(0, 0, 48, 48);
        board.player = player;
        board.ui.showMessage(""); 
    }

    private MON_Alien newAlien() throws Exception {
    Constructor<MON_Alien> c = MON_Alien.class.getDeclaredConstructor(Board.class);
    c.setAccessible(true);

    MON_Alien alien = (MON_Alien)
            sun.reflect.ReflectionFactory.getReflectionFactory()
                    .newConstructorForSerialization(
                            MON_Alien.class,
                            Object.class.getDeclaredConstructor())
                    .newInstance();

    // ----- inject board -----
    Field boardField = Entity.class.getDeclaredField("board");
    boardField.setAccessible(true);
    boardField.set(alien, board);

    // ----- essential fields -----
    alien.solidArea = new Rectangle(8, 16, 48, 48);


    Field dir = Entity.class.getDeclaredField("direction");
    dir.setAccessible(true);
    dir.set(alien, "right");


    Field randField = alien.getClass().getDeclaredField("rand");
    randField.setAccessible(true);
    randField.set(alien, new java.util.Random());

    Field moveLimitField = alien.getClass().getDeclaredField("moveLimit");
    moveLimitField.setAccessible(true);
    moveLimitField.set(alien, 9999);

    Field moveCounterField = alien.getClass().getDeclaredField("moveCounter");
    moveCounterField.setAccessible(true);
    moveCounterField.set(alien, 0);

    return alien;
}
    @Test
    void testMovement() throws Exception {
        MON_Alien a = newAlien();
        a.speed = 2;

        a.worldX = 100; a.worldY = 100;

        // RIGHT
        a.direction = "right";
        a.update();
        assertEquals(102, a.worldX);

        // LEFT
        a.direction = "left";
        a.update();
        assertEquals(100, a.worldX);

        // DOWN
        a.direction = "down";
        a.update();
        assertEquals(102, a.worldY);

        // UP
        a.direction = "up";
        a.update();
        assertEquals(100, a.worldY);
    }

    @Test
    void testReverseOnCollision() throws Exception {
        MON_Alien a = newAlien();
        a.worldX = 200; a.worldY = 200;
        a.direction = "right";
        a.speed = 2;

        ((FakeChecker)board.checker).forceCollision = true;

        a.update();
        assertEquals("left", a.direction);
    }

    @Test
    void testMoveLimitChasePlayer() throws Exception {
        MON_Alien a = newAlien();
        a.worldX = 100;
        a.worldY = 100;

        Field moveCounter = a.getClass().getDeclaredField("moveCounter");
        moveCounter.setAccessible(true);
        moveCounter.set(a, 1000);

        Field moveLimit = a.getClass().getDeclaredField("moveLimit");
        moveLimit.setAccessible(true);
        moveLimit.set(a, 1);


        player.worldX = 300;
        player.worldY = 100;

        a.direction = "left"; 
        a.update();

        assertEquals("right", a.direction);
    }

    @Test
    void testRandomDirectionBranch() throws Exception {
        MON_Alien a = newAlien();

        Field moveCounter = a.getClass().getDeclaredField("moveCounter");
        moveCounter.setAccessible(true);
        moveCounter.set(a, 1000);

        Field moveLimit = a.getClass().getDeclaredField("moveLimit");
        moveLimit.setAccessible(true);
        moveLimit.set(a, 1);

        Field randField = a.getClass().getDeclaredField("rand");
        randField.setAccessible(true);
        randField.set(a, new java.util.Random(999)); 

        a.update();

        assertNotNull(a.direction);
    }

    @Test
    void testCheckCollisionDamagesPlayer() throws Exception {
        MON_Alien a = newAlien();
        a.worldX = 300;
        a.worldY = 300;

        player.lastHitTime = 0;
        player.life = 10;
        player.worldX = 300;
        player.worldY = 300;

        a.checkCollision();

        assertEquals(8, player.life);
        assertTrue(player.isStunned());
    }

    @Test
    void testCheckCollisionInvincible() throws Exception {
        MON_Alien a = newAlien();
        a.worldX = 300;
        a.worldY = 300;

        player.lastHitTime = System.currentTimeMillis();
        player.life = 10;

        a.checkCollision();
        assertEquals(10, player.life); 
    }

}