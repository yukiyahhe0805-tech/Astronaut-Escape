package Game.Tools;

/**
 * Manages the countdown timer for the game.
 * The timer counts down from a starting value and triggers game over when it reaches zero.
 * Time can be added or subtracted based on game events (collecting wrenches or hitting wire traps).
 */
public class Timer {

    private int timeLeft;
    private boolean running = true;
    private long lastMs;
    private long carryMs;

    /**
     * Constructs a new Timer with the specified starting time.
     *
     * @param startSeconds the initial time in seconds
     */
    public Timer(int startSeconds) {
        this.timeLeft = startSeconds;
        this.lastMs = System.currentTimeMillis();
        this.carryMs = 0L;
    }

    /**
     * Updates the timer, decrementing the time left by one second every 1000 milliseconds.
     */
    public void update() {
        if (!running || timeLeft <= 0) return;
        long now = System.currentTimeMillis();
        long elapsed = now - lastMs;
        lastMs = now;
        carryMs += elapsed;
        while (carryMs >= 1000 && timeLeft > 0) {
            timeLeft--;
            carryMs -= 1000;
        }
    }

    /**
     * Adds time to the timer (e.g., when collecting a wrench).
     *
     * @param seconds the number of seconds to add
     */
    public void addTime(int seconds) {
        timeLeft += seconds;
    }

    /**
     * Subtracts time from the timer (e.g., when hitting a wire trap).
     *
     * @param seconds the number of seconds to subtract
     */
    public void subtractTime(int seconds) {
        timeLeft -= seconds;
        if (timeLeft < 0) timeLeft = 0;
    }

    /**
     * Gets the remaining time in seconds.
     *
     * @return the time left in seconds
     */
    public int getTimeLeft() {
        return timeLeft;
    }
    /** 
     * Sets the remaining time in seconds. (Only used for testing)
     */
    public void setTimeLeft(int seconds) {
        this.timeLeft = seconds;
        if (this.timeLeft < 0) this.timeLeft = 0;
    }

    /**
     * Checks if the timer has reached zero.
     *
     * @return true if time is up, false otherwise
     */
    public boolean isFinished() {
        return timeLeft <= 0;
    }

    /**
     * Stops the timer from counting down.
     */
    public void stop() {
        running = false;
    }

    /**
     * Resumes the timer after pause.
     */
    public void resume() {
        running = true;
        lastMs = System.currentTimeMillis(); // prevent time jump
    }

    /**
     * Starts or resumes the timer countdown.
     */
    public void start() {
        running = true;
        lastMs = System.currentTimeMillis();
    }
}