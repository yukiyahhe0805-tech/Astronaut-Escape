package Game;

public class Timer {

    private int timeLeft;
    private boolean running = true;
    private long lastMs;
    private long carryMs;

    public Timer(int startSeconds) {
        this.timeLeft = startSeconds;
        this.lastMs = System.currentTimeMillis();
        this.carryMs = 0L;
    }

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

    public void addTime(int seconds) {
        timeLeft += seconds;
    }

    public void subtractTime(int seconds) {
        timeLeft -= seconds;
        if (timeLeft < 0) timeLeft = 0;
    }

    public int getTimeLeft() {
        return timeLeft;
    }

    public boolean isFinished() {
        return timeLeft <= 0;
    }

    public void stop() {
        running = false;
    }

    public void start() {
        running = true;
        lastMs = System.currentTimeMillis();
    }
}
