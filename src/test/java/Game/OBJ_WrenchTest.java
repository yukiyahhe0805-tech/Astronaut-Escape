package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
        assertEquals(wrench.isActive, "Wrench should be active when created");
    }

    @Test
    @DisplayName("Wrench lifetime counter should start as 0")
    void testWrenchInitialLifetime() {
        assertEquals(0, wrench.lifetimeCounter, "Lifetime counter should start at 0");
    }

}
