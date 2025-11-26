package Game.MapManagement;

import java.awt.image.BufferedImage;

/**
 * Represents a single tile in the game map.
 * Each tile has an image and collision properties determining if entities can pass through it.
 */
public class Tile {
    public BufferedImage image;

    // set true for tiles
    public boolean collision = false;

}