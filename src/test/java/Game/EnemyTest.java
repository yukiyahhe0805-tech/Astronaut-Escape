package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Game.Entities.Entity;
import Game.Entities.MON_Alien;
import Game.Entities.Player;
<<<<<<< HEAD
import Game.GameManagement.Board;
import Game.MapManagement.CollisionChecker;
=======
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f
import Game.MapManagement.TileManager;

import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.awt.image.BufferedImage;


import static org.junit.jupiter.api.Assertions.*;

public class EnemyTest {

    // ---------------- Fake Tile & Manager ----------------
    static class FakeTile {
        boolean collision = false;
    }

    static class FakeTileManager extends TileManager {
        public FakeTile[][] tile = new FakeTile[60][60];
        public int[][] mapTileNum = new int[60][60];

        public FakeTileManager(Board b) {
            super(b);
            for (int i = 0; i < 60; i++) {
                for (int j = 0; j < 60; j++) {
                    tile[i][j] = new FakeTile();
                    mapTileNum[i][j] = 0;
                }
            }
        }
    }

    // ---------------- Fake CollisionChecker ----------------
    static class FakeChecker extends CollisionChecker {
        public boolean forceCollision = false;

        public FakeChecker(Board b) { super(b); }

        @Override
        public void checkTile(Entity e) {
            e.collisionOn = forceCollision;
        }
    }

    // ---------------- FakeBoard ----------------
    static class FakeBoard extends Board {
        public FakeBoard() {
            super();
            this.tileM = new FakeTileManager(this);
            this.checker = new FakeChecker(this);
        }
    }

    // ---------------- Fake Player ----------------
    static class FakePlayer extends Player {
        public FakePlayer(Board b) { super(b, null); }
    }

    // ======================================================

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

    // ======================================================
    //  Create alien with constructor bypass
    // ======================================================

    private MON_Alien newAlien() throws Exception {
        Constructor<MON_Alien> c = MON_Alien.class.getDeclaredConstructor(Board.class);
        c.setAccessible(true);

        MON_Alien alien =
                (MON_Alien) sun.reflect.ReflectionFactory.getReflectionFactory()
                        .newConstructorForSerialization(
                                MON_Alien.class,
                                Object.class.getDeclaredConstructor())
                        .newInstance();

        Field boardField = Entity.class.getDeclaredField("board");
        boardField.setAccessible(true);
        boardField.set(alien, board);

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

    // ======================================================
    //  Basic movement
    // ======================================================

    @Test
    void testMovement() throws Exception {
        MON_Alien a = newAlien();
        a.speed = 2;
        a.worldX = 100;
        a.worldY = 100;

        a.direction = "right";
        a.update();
        assertEquals(102, a.worldX);

        a.direction = "left";
        a.update();
        assertEquals(100, a.worldX);

        a.direction = "down";
        a.update();
        assertEquals(102, a.worldY);

        a.direction = "up";
        a.update();
        assertEquals(100, a.worldY);
    }

    // ======================================================
    //  Reverse movement on collision
    // ======================================================

    @Test
    void testReverseOnCollisionAllDirections() throws Exception {
        MON_Alien a = newAlien();
        ((FakeChecker) board.checker).forceCollision = true;

        a.direction = "right";
        a.update();
        assertEquals("left", a.direction);

        a.direction = "left";
        a.update();
        assertEquals("right", a.direction);

        a.direction = "up";
        a.update();
        assertEquals("down", a.direction);

        a.direction = "down";
        a.update();
        assertEquals("up", a.direction);
    }

    // ======================================================
    //  Chase logic – 4 quadrants
    // ======================================================

    @Test
    void testChaseTowardsAllQuadrants() throws Exception {
        MON_Alien a = newAlien();

        Field moveCounter = a.getClass().getDeclaredField("moveCounter");
        Field moveLimit = a.getClass().getDeclaredField("moveLimit");
        moveCounter.setAccessible(true);
        moveLimit.setAccessible(true);

        a.worldX = 100;
        a.worldY = 100;
        moveLimit.set(a, 1);

        // →
        moveCounter.set(a, 999);
        player.worldX = 200;
        player.worldY = 100;
        a.update();
        assertEquals("right", a.direction);

        // ←
        moveCounter.set(a, 999);
        player.worldX = 0;
        a.update();
        assertEquals("left", a.direction);

        // ↑
        moveCounter.set(a, 999);
        player.worldX = 100;
        player.worldY = 0;
        a.update();
        assertEquals("up", a.direction);

        // ↓
        moveCounter.set(a, 999);
        player.worldX = 100;
        player.worldY = 200;
        a.update();
        assertEquals("down", a.direction);
    }

    // ======================================================
    //  Random direction branch
    // ======================================================

    @Test
    void testRandomDirectionBranchSimple() throws Exception {
        MON_Alien a = newAlien();

        Field moveCounter = a.getClass().getDeclaredField("moveCounter");
        Field moveLimit = a.getClass().getDeclaredField("moveLimit");
        Field randField = a.getClass().getDeclaredField("rand");
        moveCounter.setAccessible(true);
        moveLimit.setAccessible(true);
        randField.setAccessible(true);

        moveCounter.set(a, 9999);
        moveLimit.set(a, 1);

        java.util.Random fixedRandom = new java.util.Random() {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };

        randField.set(a, fixedRandom);

        a.update();

        assertTrue(
                a.direction.equals("up") ||
                        a.direction.equals("down") ||
                        a.direction.equals("left") ||
                        a.direction.equals("right")
        );
    }

    // ======================================================
    //  Collision with player
    // ======================================================

    @Test
    void testCheckCollisionDamagesPlayer() throws Exception {
        MON_Alien a = newAlien();

        a.worldX = 300;
        a.worldY = 300;
        player.life = 10;
        player.lastHitTime = 0;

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

    @Test
    void testCheckCollisionNoHit() throws Exception {
        MON_Alien a = newAlien();

        a.worldX = 300;
        a.worldY = 360;
        player.worldX = 300;
        player.worldY = 300;
        player.life = 10;

        a.checkCollision();

        assertEquals(10, player.life);
    }

    @Test
    void testHitAfterStunEnds() throws Exception {
        MON_Alien a = newAlien();

        a.worldX = player.worldX = 300;
        a.worldY = player.worldY = 300;

        player.life = 10;
        player.lastHitTime = 0;

        a.checkCollision();
        assertEquals(8, player.life);

        player.lastHitTime = System.currentTimeMillis() - 3000;

        a.checkCollision();
        assertEquals(6, player.life);
    }
    @Test
void testDrawAllDirections() throws Exception {
    MON_Alien a = newAlien();

    // === fake images ===
    BufferedImage fakeImg = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);

    Field left1 = a.getClass().getDeclaredField("left1");
    Field right2 = a.getClass().getDeclaredField("right2");
    Field front1 = a.getClass().getDeclaredField("front1");

    left1.setAccessible(true);
    right2.setAccessible(true);
    front1.setAccessible(true);

    left1.set(a, fakeImg);
    right2.set(a, fakeImg);
    front1.set(a, fakeImg);

    // === reflect spriteNum (defined in Entity) ===
    Field spriteNumField = Entity.class.getDeclaredField("spriteNum");
    spriteNumField.setAccessible(true);

    // === fake canvas ===
    BufferedImage canvas = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = canvas.createGraphics();

    // === anchor player at (0,0) => screenX/screenY = 0 ===
    board.player.worldX = 0;
    board.player.worldY = 0;

    // === place alien ===
    a.worldX = 50;
    a.worldY = 50;

    // ---------------------------
    // 1) LEFT + spriteNum = 1
    // ---------------------------
    a.direction = "left";
    spriteNumField.set(a, 1);
    assertDoesNotThrow(() -> a.draw(g2));

    // ---------------------------
    // 2) RIGHT + spriteNum = 2
    // ---------------------------
    a.direction = "right";
    spriteNumField.set(a, 2);
    assertDoesNotThrow(() -> a.draw(g2));

    // ---------------------------
    // 3) FRONT fallback
    // ---------------------------
    a.direction = "idle_or_unknown";
    spriteNumField.set(a, 1);
    assertDoesNotThrow(() -> a.draw(g2));
}

}

