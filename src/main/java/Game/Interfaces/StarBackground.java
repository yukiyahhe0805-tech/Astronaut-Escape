package Game.Interfaces;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles animated star background for title / ranking / name-entry screens.
 */
public class StarBackground {

    /** Represents a single animated star. */
    private static class Star {
        int x, y, size;
        double phase;
        Star(int x, int y, double phase, int size) {
            this.x = x;
            this.y = y;
            this.phase = phase;
            this.size = size;
        }
    }

    private final int screenWidth;
    private final int screenHeight;
    private final List<Star> stars = new ArrayList<>();

    /**
     * Builds a starfield of given size.
     */
    public StarBackground(int count, int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        for (int i = 0; i < count; i++) {
            int x = (int)(Math.random() * screenWidth);
            int y = (int)(Math.random() * screenHeight);
            double phase = Math.random() * Math.PI * 2;
            int size = Math.random() < 0.2 ? 3 : 2;
            stars.add(new Star(x, y, phase, size));
        }
    }

    /**
     * Draws gradient background + animated stars.
     */
    public void draw(Graphics2D g2) {
        // background gradient
        g2.setPaint(new GradientPaint(
                0, 0, new Color(10, 10, 30),
                0, screenHeight, Color.BLACK));
        g2.fillRect(0, 0, screenWidth, screenHeight);

        // star twinkle
        double time = System.currentTimeMillis() / 1000.0;

        for (Star s : stars) {
            double v = Math.sin(time * 6 + s.phase) * 0.5 + 0.5;
            int brightness = (int)(80 + 175 * v);
            g2.setColor(new Color(brightness, brightness, brightness));
            g2.fillRect(s.x, s.y, s.size, s.size);
        }
    }
}
