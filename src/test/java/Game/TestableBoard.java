package Game;

import java.awt.Dimension;

import Game.Entities.Player;
<<<<<<< HEAD
import Game.GameManagement.Board;
import Game.GameManagement.EventHandler;
import Game.GameManagement.KeyHandler;
=======
>>>>>>> f2261977c0e2ade4a329f4ce7bbd18d03c020e1f
import Game.Interfaces.UI;
import Game.MapManagement.CollisionChecker;
import Game.MapManagement.ResourceSetter;
import Game.MapManagement.TileManager;
import Game.Tools.EventHandler;

import java.awt.Color;

/**
 * A testable version of Board that bypasses GUI initialization for unit testing.
 * This class extends Board but overrides GUI-related methods to prevent
 * NullPointerExceptions in headless test environments.
 */
public class TestableBoard extends Board {

    /**
     * Constructor that skips JPanel initialization to allow testing without GUI.
     */
    public TestableBoard() {
        // Don't call super() to avoid JPanel initialization
        initializeForTest();
    }

    /**
     * Initializes the board for testing with mock or simplified components.
     */
    public void initializeForTest() {
        // Initialize only what's needed for tests
        // tileSize, screenWidth, screenHeight are already set by field initializers

        // Create minimal components
        this.tileM = new TileManager(this);
        this.keyH = new KeyHandler(this);
        this.eHandler = new EventHandler(this);
        this.checker = new CollisionChecker(this);
        this.rSetter = new ResourceSetter(this);
        this.ui = new UI(this);
        this.player = new Player(this, keyH);

        // Initialize game
        setupGame();
    }

    @Override
    public void setPreferredSize(Dimension d) {
        // Skip in tests - no GUI needed
    }

    @Override
    public void setBackground(Color c) {
        // Skip in tests - no GUI needed
    }

    @Override
    public void setDoubleBuffered(boolean b) {
        // Skip in tests - no GUI needed
    }

    @Override
    public void setFocusable(boolean focusable) {
        // Skip in tests - no GUI needed
    }

    @Override
    public void repaint() {
        // Skip in tests - no GUI needed
    }
}

