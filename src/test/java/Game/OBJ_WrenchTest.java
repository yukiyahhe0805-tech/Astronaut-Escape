package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Game.GameManagement.Board;
import Game.Objects.OBJ_Wrench;

import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

public class OBJ_WrenchTest {
    
    private Board board;
    private OBJ_Wrench wrench;

    @BeforeEach
    void setup() {
        board = new Board();
        board.setupGame();
        wrench = new OBJ_Wrench(board);
    }

    @Test
    @DisplayName("Wrench should initialize with correct name")
    void testWrenchName() {
        assertEquals("Wrench", wrench.name, "Wrench name should be 'Wrench'");
    }

    @Test
    @DisplayName("Wrench should start as active")
    void testWrenchInitialState() {
        assertTrue(wrench.isActive, "Wrench should be active when created");
    }

    @Test
    @DisplayName("Wrench lifetime counter should start as 0")
    void testWrenchInitialLifetime() {
        assertEquals(0, wrench.lifetimeCounter, "Lifetime counter should start at 0");
    }

    @Test
    @DisplayName("Wrench max lifetime should be 300 frames")
    void testMaxLifetime() {
        assertEquals(300, wrench.maxlifeTime, "Max Lifetime should be 300 frames (5 seconds at 60 FPS)");
    }

    @Test
    @DisplayName("Wrench image should be loaded")
    void testWrenchImage() {
        assertNotNull(wrench.image, "Wrench image should be loaded");
    }

    @Test
    @DisplayName("Wrench lifetime counter should should increment on update")
    void testLifetimeCounterIncrement() {
        int initialCounter = wrench.lifetimeCounter;

        wrench.update();

        assertEquals(initialCounter + 1, wrench.lifetimeCounter, "Lifetime counter should increment by 1");
    }

    @Test
    @DisplayName("Wrench should become inactive after max lifetime")
    void testWrenchDeactivation() {
        wrench.lifetimeCounter = wrench.maxlifeTime - 1;

        wrench.update();

        assertFalse(wrench.isActive, "Wrench should become inactive after max lifetime");
    }

    @Test
    @DisplayName("Wrench should remain active before max lifetime")
    void testWrenchRemainsActive() {
        wrench.lifetimeCounter = 100;

        wrench.update();

        assertTrue(wrench.isActive, "Wrench should remain active before reaching max lifetime");
    }

    @Test
    @DisplayName("Inactive wrench should not update counter")
    void testInactiveWrenchNoUpdate() {
        wrench.isActive = false;
        int countBeforeUpdate = wrench.lifetimeCounter;

        wrench.update();

        assertEquals(countBeforeUpdate, wrench.lifetimeCounter, "Inactive wrench counter should not increment");
    }

    @Test
    @DisplayName("Wrench counter should not exceed max lifetime")
    void testCounterDoesNotExceedMax() {
        // set counter near max
        wrench.lifetimeCounter = wrench.maxlifeTime - 1;

        // update multiple times
        for (int i = 0 ; i < 10; i++) {
            wrench.update();
        }

        wrench.update();

        assertFalse(wrench.isActive, "Wrench should remain inactive after deactivation");
    }

    @Test
    @DisplayName("Multiple Wrenches should have independent lifetimes")
    void testIndependentWrenches() {
        OBJ_Wrench wrench2 = new OBJ_Wrench(board);

        wrench.lifetimeCounter = 100;
        wrench2.lifetimeCounter = 50;

        wrench.update();
        wrench2.update();

        assertEquals(101, wrench.lifetimeCounter);
        assertEquals(51, wrench2.lifetimeCounter);
        assertTrue(wrench.isActive);
        assertTrue(wrench2.isActive);
    }

}
