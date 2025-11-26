package Game.Tools;

import java.awt.image.BufferedImage;
import java.awt.Graphics2D;

/**
 * Provides utility methods for common game operations such as image scaling.
 */
public class UtilityTool {
    
    /**
     * Scales an image to the specified width and height.
     *
     * @param original the original image to scale
     * @param width the target width in pixels
     * @param height the target height in pixels
     * @return the scaled image
     */
    public BufferedImage scaleImage(BufferedImage original, int width, int height) {

        BufferedImage scaledImage = new BufferedImage(width, height, original.getType());
        Graphics2D g2 = scaledImage.createGraphics();
        g2.drawImage(original, 0, 0, width, height, null);
        g2.dispose();

        return scaledImage;
    }
    
}