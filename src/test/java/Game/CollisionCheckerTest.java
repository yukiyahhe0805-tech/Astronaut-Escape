package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class CollisionCheckerTest {

    private Board board;
    private CollisionChecker checker;

    @BeforeEach
    void setup() {
        board = new Board();
        board.setupGame();
        checker = board.checker;

    }

    @Test
    @DisplayName("CollisionChecker should initialize with board reference")
    void testCollisionCheckerInitialization() {
        assertNotNull(checker, "CollisionChecker should not be NULL");
        
    }


}