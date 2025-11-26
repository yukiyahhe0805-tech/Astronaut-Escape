package Game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Game.Entities.Player;
import Game.GameManagement.Board;
import Game.GameManagement.KeyHandler;

import Game.Interfaces.UI;
import Game.Tools.Timer;
import Game.Tools.UIHelper;
import Game.Tools.ScoreCalculator;
import Game.GameManagement.ScoreEntry;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the UI class.
 * Uses a minimal TestBoard to avoid full game initialization.
 */
class UITest {

    private UI ui;
    private TestBoard board;
    private BufferedImage dummyImage;
    private Graphics2D g2;

    // ----------------------------------------------------------------------
    // Minimal stub Board
    // ----------------------------------------------------------------------
    static class TestBoard extends Board {
        public TestBoard() {
            super();
            this.timer = new Timer(60);
            this.player = new Player(this, new KeyHandler(this));
            this.ui = new UI(this);
            this.gameState = titleState;
        }
    }

    @BeforeEach
    void setUp() {
        board = new TestBoard();
        ui = new UI(board);
        dummyImage = new BufferedImage(800, 600, BufferedImage.TYPE_INT_ARGB);
        g2 = dummyImage.createGraphics();
    }

    @Test
    @DisplayName("showMessage sets message and messageOn correctly")
    void testShowMessage() {
        ui.showMessage("Hello");
        assertEquals("Hello", ui.getMessage());
        assertTrue(ui.messageOn);
    }

    @Test
    @DisplayName("calculateScore computes correctly from player state and timer")
    void testCalculateScore() {
        board.player.hasKeys = 2;
        board.player.hasWrenches = 1;
        board.timer.setTimeLeft(10); // 10 seconds

        int expected = 10*10 + 2*50 + 1*100; // time*10 + keys*50 + wrenches*100
        assertEquals(expected, ScoreCalculator.calculateScore(board));
    }

    @Test
    @DisplayName("addScoreToRanking adds and sorts top scores correctly")
    void testAddScoreToRanking() {
        ui.addScoreToRanking("Alice", 100, 10.0);
        ui.addScoreToRanking("Bob", 150, 12.0);
        ui.addScoreToRanking("Charlie", 100, 8.0); // same score as Alice, faster time should come first

        List<ScoreEntry> scores = ui.getTopScores(); // getter 사용
        assertEquals(3, scores.size());
        assertEquals("Bob", scores.get(0).name);
        assertEquals("Charlie", scores.get(1).name);
        assertEquals("Alice", scores.get(2).name);
    }

    @Test
    @DisplayName("addScoreToRanking truncates to top 5 scores")
    void testTopScoresTruncate() {
        Board dummyBoard = new Board();
        UI ui = new UI(dummyBoard);

        ui.addScoreToRanking("Player1", 100, 10.0);
        ui.addScoreToRanking("Player2", 90, 12.0);
        ui.addScoreToRanking("Player3", 80, 15.0);
        ui.addScoreToRanking("Player4", 70, 20.0);
        ui.addScoreToRanking("Player5", 60, 25.0);
        ui.addScoreToRanking("Player6", 50, 30.0);

        List<ScoreEntry> top = ui.getTopScores();
        assertEquals(5, top.size());
        assertFalse(top.stream().anyMatch(e -> e.name.equals("Player6")));
    }


    @Test
    @DisplayName("draw executes without exception for all game states")
    void testDrawAllStates() {
        board.gameState = board.enterNameState;
        assertDoesNotThrow(() -> ui.draw(g2));

        board.gameState = board.titleState;
        assertDoesNotThrow(() -> ui.draw(g2));

        board.gameState = board.playState;
        board.player.life = 5;
        assertDoesNotThrow(() -> ui.draw(g2));

        board.gameState = board.pauseState;
        ui.gamePaused = true;
        assertDoesNotThrow(() -> ui.draw(g2));

        board.gameState = board.finishedState;
        ui.gameFinished = true;
        ui.gameOverReason = "escaped";
        ui.playTime = 12.34;
        assertDoesNotThrow(() -> ui.draw(g2));

        board.gameState = board.rankingState;
        assertDoesNotThrow(() -> ui.draw(g2));
    }

    @Test
    @DisplayName("drawPlayerLife updates gameFinished when life <= 0")
    void testDrawPlayerLife() {
        board.player.life = 0;
        ui.gameFinished = false;
        ui.g2 = g2;

        ui.drawPlayerLife(g2);

        board.gameState = board.playState;
        ui.draw(g2);

        assertTrue(ui.gameFinished);
        assertEquals("caught", ui.gameOverReason);
    }

    @Test
    @DisplayName("getCenterX computes a valid center position")
    void testGetCenterX() {
        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        ui.g2 = g2;
        int x = UIHelper.getCenterX(board, g2, "Test");
        assertTrue(x >= 0 && x <= board.screenWidth);
    }

    @Test
    @DisplayName("drawHUD, drawTitleScreen, drawEnterNameScreen, drawRankingScreen, drawPauseScreen execute safely")
    void testDrawIndividualScreens() {
        ui.g2 = g2;
        board.gameState = board.playState;
        assertDoesNotThrow(() -> ui.testDrawHUD());

        board.gameState = board.titleState;
        assertDoesNotThrow(() -> ui.testDrawTitleScreen(g2));

        board.gameState = board.enterNameState;
        ui.currentInput.append("Player1");
        assertDoesNotThrow(() -> ui.drawEnterNameScreen());

        board.gameState = board.rankingState;
        ui.clearTopScoresForTest();
        assertDoesNotThrow(() -> ui.drawRankingScreen());

        board.gameState = board.pauseState;
        assertDoesNotThrow(() -> ui.drawPauseScreen());
    }

    @Test
    @DisplayName("drawRankingScreen executes safely with scores")
    void testDrawRankingScreenWithScores() {
        ui.g2 = g2;
        board.gameState = board.rankingState;

        ui.addScoreToRanking("Alice", 100, 10.0);
        ui.addScoreToRanking("Bob", 150, 12.0);
        ui.addScoreToRanking("Charlie", 120, 8.0);

        assertDoesNotThrow(() -> ui.drawRankingScreen());
    }

    @Test
    @DisplayName("drawGameOverScreen executes for all reasons")
    void testDrawGameOverScreen() {
        String[] reasons = {"escaped", "caught", "timeout", "other"};
        for (String reason : reasons) {
            ui.g2 = g2;
            ui.gameOverReason = reason;
            ui.playTime = 15.0;
            assertDoesNotThrow(() -> ui.testDrawGameOverScreen(g2));
        }
    }

    @Test
    @DisplayName("drawHUD executes safely with messageOn")
    void testDrawHUDWithMessage() {
        ui.g2 = g2;
        board.gameState = board.playState;

        ui.message = "Hello World";
        ui.messageOn = true;

        assertDoesNotThrow(() -> ui.testDrawHUD());
    }

    @Test
    @DisplayName("drawHUD messageOn block is covered")
    void testDrawHUDMessageOn() {
        Board dummyBoard = new Board();
        dummyBoard.timer = new Timer(180);
        dummyBoard.player.hasKeys = 1;
        dummyBoard.player.life = 3;

        UI ui = new UI(dummyBoard);

        BufferedImage dummyImage = new BufferedImage(dummyBoard.screenWidth, dummyBoard.screenHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dummyImage.createGraphics();
        ui.g2 = g2;

        ui.messageOn = true;
        ui.message = "Test Message";
        ui.messageTime = 101;

        ui.testDrawHUD();

        assertFalse(ui.messageOn);
        assertEquals(0, ui.messageTime);
    }

    @Test
    @DisplayName("UI constructor falls back to default font if font file missing")
    void testUIConstructorMissingFont() {
        Board dummyBoard = new Board();

        UI ui = new UI(dummyBoard) {
            @Override
            protected InputStream getFontStream() {
                return null;
            }
        };

        assertNotNull(ui.titleFont);
        assertEquals("Arial", ui.titleFont.getName());
        assertEquals(Font.BOLD, ui.titleFont.getStyle());
    }

}
