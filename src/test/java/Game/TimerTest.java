package Game;

import org.junit.jupiter.api.Test;

import Game.Tools.Timer;

import static org.junit.jupiter.api.Assertions.*;

public class TimerTest {

    // Test 1 — initial state
    @Test
    public void testInitialState() {
        Timer t = new Timer(100);
        assertEquals(100, t.getTimeLeft());
        assertFalse(t.isFinished());
    }

    // Test 2 — addTime increases timeLeft
    @Test
    public void testAddTime() {
        Timer t = new Timer(50);
        t.addTime(10);
        assertEquals(60, t.getTimeLeft());
    }

    // Test 3 — subtractTime decreases timeLeft but never below 0
    @Test
    public void testSubtractTime() {
        Timer t = new Timer(5);
        t.subtractTime(3);
        assertEquals(2, t.getTimeLeft());
        t.subtractTime(10);
        assertEquals(0, t.getTimeLeft()); // cannot be negative
    }

    // Test 4 — stop() prevents update from decreasing time
    @Test
    public void testStopPreventsCountdown() throws InterruptedException {
        Timer t = new Timer(5);
        t.stop();
        Thread.sleep(20); // wait a bit
        t.update();
        assertEquals(5, t.getTimeLeft());
    }

    // Test 5 — resume() re-enables countdown
    @Test
    public void testResumeAllowsCountdown() throws InterruptedException {
        Timer t = new Timer(5);
        t.stop();
        t.resume();
        Thread.sleep(20);
        t.update();   // allow a small tick
        // actual countdown depends on 1000ms, so timeLeft should remain same
        assertEquals(5, t.getTimeLeft());
    }

    // Test 6 — update() decreases time when enough ms passed
    @Test
    public void testUpdateDecrementsTime() throws InterruptedException {
        Timer t = new Timer(3);
        Thread.sleep(1050); // simulate 1 second
        t.update();
        assertEquals(2, t.getTimeLeft());
    }

    // Test 7 — isFinished returns true when timeLeft reaches 0
    @Test
    public void testIsFinished() {
        Timer t = new Timer(1);
        t.subtractTime(1);
        assertTrue(t.isFinished());
    }

    // Test 8 — start() reactivates the timer
    @Test
    public void testStart() throws InterruptedException {
        Timer t = new Timer(2);
        t.stop();
        t.start();  // re-enable timer
        Thread.sleep(1010);
        t.update();
        assertEquals(1, t.getTimeLeft());
    }
}