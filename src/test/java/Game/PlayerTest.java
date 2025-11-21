package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Player class.
 * Uses TestBoard to avoid GUI + rendering initialization.
 */
class PlayerTest {

    private TestBoard board;
    private Player player;
    private KeyHandler keyH;

    // ----------------------------------------------------------------------
    // Minimal stub Board (similar structure to your BoardTest)
    // ----------------------------------------------------------------------
    static class TestBoard extends Board {

        public TestBoard() {
            super();

            // Replace components with test-safe versions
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
        public void showMessage(String msg) {
            lastMsg = msg;
        }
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
    @DisplayName("Initial values are set correctly")
    void testInitialValues() {
        assertEquals(10, player.life);
        assertEquals("down", player.gravityDirection);
        assertTrue(player.worldX >= 0);
        assertTrue(player.worldY >= 0);
    }

    @Test
    @DisplayName("Player moves left when left key is pressed")
    void testMoveLeft() {
        int prev = player.worldX;
        keyH.leftPressed = true;

        player.update();

        assertTrue(player.worldX < prev);
    }

    @Test
    @DisplayName("Player moves right when right key is pressed")
    void testMoveRight() {
        int prev = player.worldX;
        keyH.rightPressed = true;

        player.update();

        assertTrue(player.worldX > prev);
    }

    @Test
    @DisplayName("Gravity flips upward correctly")
    void testGravityUp() {
        int prevY = player.worldY;
        keyH.gravityUpPressed = true;

        player.update();

        assertEquals("up", player.gravityDirection);
        assertTrue(player.worldY < prevY);
    }

    @Test
    @DisplayName("Gravity flips downward correctly")
    void testGravityDown() {
        int prevY = player.worldY;
        keyH.gravityDownPressed = true;

        player.update();

        assertEquals("down", player.gravityDirection);
        assertTrue(player.worldY > prevY);
    }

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
    @DisplayName("Player takes damage correctly")
    void testDamage() {
        int prev = player.life;
        player.takeDamage(1);

        assertEquals(prev - 1, player.life);
    }

    @Test
    @DisplayName("Life cannot go below zero")
    void testLifeClamp() {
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

    @Test
    @DisplayName("Pause state prevents movement by ignoring speed-based motion")
    void testPausePreventsMovement() {
        board.gameState = board.pauseState;
        board.ui.gamePaused = true;

        int before = player.worldX;
        keyH.rightPressed = true;

        player.update();

        int after = player.worldX;

        assertEquals(before, after);
    }

    @Test
    @DisplayName("Gravity direction toggles correctly between updates")
    void testGravityToggleEndsUpCorrect() {
        keyH.gravityUpPressed = true;
        player.update(); // up

        assertEquals("up", player.gravityDirection);

        keyH.gravityDownPressed = true;
        player.update(); // down

        assertEquals("down", player.gravityDirection);
    }

    @Test
    @DisplayName("objectInteract does nothing when object has no name")
    void testInteractNullObjectDoesNothing() {
        // Put an empty SuperObject instead of null
        board.obj[0] = new SuperObject(); // name = null

        assertDoesNotThrow(() -> player.objectInteract(0));
        // Expect that nothing changed
        assertEquals(0, player.hasKeys);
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
    @DisplayName("Player cannot move outside world bounds")
    void testWorldBounds() {
        player.worldX = 0;
        keyH.leftPressed = true;
        player.update();

        assertTrue(player.worldX >= 0);
    }

}
