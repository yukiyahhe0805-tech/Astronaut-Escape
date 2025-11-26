package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Game.Entities.Entity;
import Game.Entities.MON_Alien;
import Game.Entities.Player;
<<<<<<< HEAD
import Game.GameManagement.Board;
import Game.GameManagement.KeyHandler;
=======
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f
import Game.Interfaces.UI;
import Game.MapManagement.CollisionChecker;
import Game.Objects.OBJ_Wrench;
import Game.Objects.SuperObject;
import Game.Tools.Timer;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private TestBoard board;
    private Player player;
    private KeyHandler keyH;

    // ----------------------------------------------------------------------
    // Minimal stub Board
    // ----------------------------------------------------------------------
    static class TestBoard extends Board {
        public TestBoard() {
            super();
            this.ui = new TestUI(this);
            this.timer = new Timer(180);
            this.keyH = new KeyHandler(this);
            this.checker = new CollisionChecker(this);
            this.obj = new SuperObject[10];
            this.aliens = new MON_Alien[0];
        }
    }

    // ----------------------------------------------------------------------
    // UI Stub
    // ----------------------------------------------------------------------
    static class TestUI extends UI {
        String lastMsg = "";
        public TestUI(Board b) { super(b); }
        @Override
        public void showMessage(String msg) { lastMsg = msg; }
    }

    @BeforeEach
    void setUp() {
        board = new TestBoard();
        keyH = board.keyH;
        player = new Player(board, keyH);
    }

    // ----------------------------------------------------------------------
    // TESTS
    // ----------------------------------------------------------------------

    @Test
    @DisplayName("reset() sets default values correctly")
    void testReset() {
        player.hasKeys = 5;
        player.spriteNum = 4;
        player.keyH.rightPressed = true;
        player.applyStun(1);

        player.reset();

        assertEquals(0, player.hasKeys);
        assertEquals(1, player.spriteNum);
        assertFalse(player.keyH.rightPressed);
        assertFalse(player.isStunned());
    }

    @Test
    @DisplayName("Initial values are set correctly")
    void testInitialValues() {
        assertEquals(10, player.life);
        assertEquals("down", player.gravityDirection);
        assertTrue(player.worldX >= 0);
        assertTrue(player.worldY >= 0);
    }

    @Test
    @DisplayName("Player moves correctly according to key input")
    void testMovement() {
        int prevX = player.worldX;
        keyH.leftPressed = true;
        player.update();
        assertTrue(player.worldX < prevX, "Left key moves player left");

        prevX = player.worldX;
        keyH.leftPressed = false;
        keyH.rightPressed = true;
        player.update();
        assertTrue(player.worldX > prevX, "Right key moves player right");
    }

    @Test
    @DisplayName("Gravity flips correctly")
    void testGravity() {
        int prevY = player.worldY;
        keyH.gravityUpPressed = true;
        player.update();
        assertEquals("up", player.gravityDirection);
        assertTrue(player.worldY < prevY);

        prevY = player.worldY;
        keyH.gravityDownPressed = true;
        player.update();
        assertEquals("down", player.gravityDirection);
        assertTrue(player.worldY > prevY);
    }

    @Test
    @DisplayName("Idle state resets direction, spriteNum, and spriteCounter")
    void testIdleState() {
        player.direction = "left";
        player.spriteNum = 3;
        player.spriteCounter = 5;
        keyH.leftPressed = false;
        keyH.rightPressed = false;

        player.update();

        assertEquals("idle", player.direction);
        assertEquals(1, player.spriteNum);
        assertEquals(1, player.spriteCounter, "spriteCounter increments to 1 after idle");
    }

    @Test
    @DisplayName("Player moving updates spriteCounter and loops spriteNum correctly")
    void testSpriteAnimationLoop() {
        player.direction = "right";
        player.spriteNum = 4;
        player.spriteCounter = 8;
        keyH.rightPressed = true;

        player.update();

        assertEquals(0, player.spriteCounter, "spriteCounter should reset after threshold");
        assertEquals(1, player.spriteNum, "spriteNum should loop back to 1");
    }

    @Test
    @DisplayName("Player cannot move while stunned and stun expires correctly")
    void testStun() throws InterruptedException {
        int prevX = player.worldX;
        player.applyStun(1);
        keyH.rightPressed = true;

        player.update();
        assertEquals(prevX, player.worldX, "Player should not move while stunned");

        Thread.sleep(1100);
        player.update();
        assertFalse(player.isStunned(), "Player should no longer be stunned");
    }

    @Test
    @DisplayName("Player cannot move outside world bounds")
    void testWorldBounds() {
        board.checker = new CollisionChecker(board) {
            @Override
            public void checkTile(Entity e) { }
        };

        // Minimum bounds
        player.worldX = -50;
        player.worldY = -30;
        player.update();
        assertEquals(0, player.worldX);
        assertEquals(0, player.worldY);

        // Maximum bounds
        int maxX = Math.min(board.worldWidth - board.tileSize * 2, board.tileM.mapTileNum.length * board.tileSize - 1);
        int maxY = Math.min(board.worldHeight - board.tileSize * 2, board.tileM.mapTileNum[0].length * board.tileSize - 1);

        player.worldX = maxX + 1000;
        player.worldY = maxY + 1000;
        player.update();
        assertEquals(board.worldWidth - board.tileSize * 2, player.worldX);
        assertEquals(board.worldHeight - board.tileSize * 2, player.worldY);
    }

    @Test
    @DisplayName("Player draw method executes without exception for all directions, sprites, stun, and missing images")
    void testDrawComprehensive() {
        BufferedImage dummyImage = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dummyImage.createGraphics();

        String[] gravities = {"up", "down"};
        String[] directions = {"idle", "left", "right"};
        int[] sprites = {1, 2, 3, 4};

        for (String g : gravities) {
            player.gravityDirection = g;
            for (String dir : directions) {
                player.direction = dir;
                for (int s : sprites) {
                    player.spriteNum = s;
                    assertDoesNotThrow(() -> player.draw(g2));
                }
            }
        }

        assertDoesNotThrow(() -> player.setup("non_existent_image"));
        assertDoesNotThrow(() -> player.draw(g2));

        g2.dispose();
    }

    // ----------------------------------------------------------------------
    // Object interactions: Key, Door, Wrench, null
    // ----------------------------------------------------------------------

    @Test
    @DisplayName("Picking up a key increases key count and removes object")
    void testPickUpKey() {
        SuperObject key = new SuperObject();
        key.name = "Key";

        board.obj[0] = key;
        player.objectInteract(0);

        assertEquals(1, player.hasKeys);
        assertNull(board.obj[0]);
    }

    @Test
    @DisplayName("Player interacts with Door correctly")
    void testInteractDoor() {
        SuperObject door = new SuperObject();
        door.name = "Door";
        board.obj[0] = door;

        player.hasKeys = 2;
        player.objectInteract(0);
        assertNotNull(board.obj[0]);
        assertEquals("You Need 3 Keys to Open the Door!", ((TestUI)board.ui).lastMsg);
        assertFalse(board.ui.gameFinished);

        player.hasKeys = 3;
        player.objectInteract(0);
        assertNull(board.obj[0]);
        assertEquals(2, player.hasKeys);
        assertEquals("You Escaped!", ((TestUI)board.ui).lastMsg);
        assertTrue(board.ui.gameFinished);
        assertEquals("escaped", board.ui.gameOverReason);
    }

    @Test
    @DisplayName("Player pickup wrench increases wrench count")
    void testPickUpWrench() {
        OBJ_Wrench wrench = new OBJ_Wrench(board);
        wrench.name = "Wrench";

        board.obj[1] = wrench;
        int prev = player.hasWrenches;
        player.objectInteract(1);

        assertEquals(prev + 1, player.hasWrenches);
        assertNull(board.obj[1]);
    }

    @Test
    @DisplayName("objectInteract does nothing when object has no name")
    void testInteractNullObjectDoesNothing() {
        board.obj[0] = new SuperObject(); // name = null
        assertDoesNotThrow(() -> player.objectInteract(0));
        assertEquals(0, player.hasKeys);
    }

    @Test
    @DisplayName("Player takes damage correctly and life clamps at zero")
    void testDamageAndClamp() {
        int prev = player.life;
        player.takeDamage(1);
        assertEquals(prev - 1, player.life);

        player.takeDamage(999);
        assertEquals(0, player.life);
    }

    @Test
    @DisplayName("Player speed affects movement amount")
    void testPlayerSpeedAffectsMovement() {
        player.speed = 10;
        int prevX = player.worldX;

        keyH.rightPressed = true;
        player.update();

        assertEquals(prevX + 10, player.worldX);
    }
}
