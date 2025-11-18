package Game;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Minimal unit tests for Player class.
 * Simplified version (no complex stubs).
 */
public class PlayerTest {

    Player player;
    TestBoard board;
    KeyHandler keyH;

    // ------------------------------------------------------------
    // Minimal Board stub (respecting final fields)
    // ------------------------------------------------------------
    static class TestBoard extends Board {

        public TestBoard() {
            super();  // Board() sets all final fields
            this.ui = new TestUI(this);
            this.timer = new Timer(180);
            this.checker = new CollisionChecker(this);
            this.obj = new SuperObject[10];
            this.aliens = new MON_Alien[0];
        }
    }

    // ------------------------------------------------------------
    // Minimal UI stub (real constructor requires Board)
    // ------------------------------------------------------------
    static class TestUI extends UI {
        public String message = "";
        public TestUI(Board b) { super(b); }

        @Override
        public void showMessage(String msg) {
            message = msg;
        }
    }

    @BeforeEach
    void setup() {
        board = new TestBoard();
        keyH = new KeyHandler(board);
        player = new Player(board, keyH);
    }

    // ------------------------------------------------------------
    // TESTS
    // ------------------------------------------------------------

    @Test
    void testInitialValues() {
        assertEquals(10, player.life);
        assertEquals("down", player.gravityDirection);
    }

    @Test
    void testMoveLeft() {
        int prev = player.worldX;
        keyH.leftPressed = true;

        player.update();

        assertTrue(player.worldX < prev);
    }

    @Test
    void testMoveRight() {
        int prev = player.worldX;
        keyH.rightPressed = true;

        player.update();

        assertTrue(player.worldX > prev);
    }

    @Test
    void testGravityUp() {
        int prev = player.worldY;
        keyH.gravityUpPressed = true;

        player.update();

        assertEquals("up", player.gravityDirection);
        assertTrue(player.worldY < prev);
    }

    @Test
    void testGravityDown() {
        int prev = player.worldY;
        keyH.gravityDownPressed = true;

        player.update();

        assertEquals("down", player.gravityDirection);
        assertTrue(player.worldY > prev);
    }

    @Test
    void testPickUpKey() {
        SuperObject key = new SuperObject();
        key.name = "Key";

        board.obj[0] = key;

        player.objectInteract(0);

        assertEquals(1, player.hasKeys);
        assertNull(board.obj[0]);
    }
}
