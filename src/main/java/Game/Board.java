package Game;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.Random;

/**
 * Main game board panel that handles the game loop, rendering, and game state management.
 * This class extends JPanel and implements Runnable to provide the game's update/render cycle.
 * It manages all game entities including the player, aliens, objects, and UI elements.
 */
public class Board extends JPanel implements Runnable {

    // SCREEN SETTING
    final int originalTileSize = 16;
    final int scale = 3;
    public final int tileSize = originalTileSize * scale;
    public final int maxScreenCol = 32;
    public final int maxScreenRow = 18;
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    // WORLD SETTINGS
    public final int maxWorldCol = 55;
    public final int maxWorldRow = 51;
    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    public int wrenchSpawnTimer = 0;
    public int wrenchSpawnInterval = 600;

    // FPS
    int FPS = 60;

    // SYSTEM
    TileManager tileM = new TileManager(this);
    KeyHandler keyH = new KeyHandler(this);
    public EventHandler eHandler = new EventHandler(this);
    Thread gameThread;
    public CollisionChecker checker = new CollisionChecker(this);

    public ResourceSetter rSetter = new ResourceSetter(this);
    public UI ui = new UI(this);

    final int START_SECONDS = 180;
    public Timer timer; // countdown

    // ENTITY AND OBJECT
    public Player player = new Player(this, keyH);
    public SuperObject obj[] = new SuperObject[10];
    public MON_Alien[] aliens;

    // GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int finishedState = 3;

    /**
     * Constructs the main Board and initializes rendering settings.
     */
    public Board() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
    }

    /**
     * Sets up all objects, aliens, and the timer before the game starts.
     */
    public void setupGame() {
        rSetter.setObject();
        aliens = new MON_Alien[5];
        int count = 0;
        for (int i = 0; i < 20 && count < 5; i++) {
            MON_Alien a = new MON_Alien(this);
            if (a.worldX != 0 || a.worldY != 0) {
                aliens[count++] = a;
            }
        }
        timer = new Timer(START_SECONDS);
        gameState = titleState;
    }

    /**
     * Starts the main game thread that runs the game loop.
     */
    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    /**
     * Core game loop that updates and redraws the game at a fixed frame rate.
     */
    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timerCounter = 0;
        int drawCount = 0;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            timerCounter += (currentTime - lastTime);
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
                drawCount++;
            }

            if (timerCounter >= 1000000000) {
                System.out.println("FPS: " + drawCount);
                drawCount = 0;
                timerCounter = 0;
            }
        }
    }

    /**
     * Updates all active entities and handles game logic such as collisions and time.
     */
    public void update() {

        if (gameState == pauseState) return;
        if (gameState != playState) return;
        if (ui.gameFinished) return;

        timer.update();
        if (timer.isFinished()) {
            ui.gameOverReason = "timeout";
            ui.showMessage("Time's up!");
            ui.playTime = START_SECONDS - timer.getTimeLeft();
            ui.gameFinished = true;
            return;
        }

        // player update
        player.update();

        // check wire traps
        checkWireTraps();

        // update wrenches
        updateWrenches();

        // spawn new wrenches
        wrenchSpawnTimer++;
        if (wrenchSpawnTimer >= wrenchSpawnInterval) {
            spawnRandomWrench();
            wrenchSpawnTimer = 0;
        }

        // aliens
        if (aliens != null) {
            for (MON_Alien a : aliens) {
                if (a != null) {
                    a.update();

                    Rectangle playerArea = new Rectangle(
                            player.worldX + player.solidArea.x,
                            player.worldY + player.solidArea.y,
                            player.solidArea.width,
                            player.solidArea.height
                    );

                    Rectangle alienArea = new Rectangle(
                            a.worldX + a.solidArea.x,
                            a.worldY + a.solidArea.y,
                            a.solidArea.width,
                            a.solidArea.height
                    );

                    if (playerArea.intersects(alienArea)) {
                        player.life = 0;
                        ui.gameOverReason = "caught";
                        ui.showMessage("You were caught by an Alien!");
                        ui.playTime = START_SECONDS - timer.getTimeLeft();
                        ui.finalScore = ui.calculateScore();
                        ui.gameFinished = true;
                        return;
                    }
                }
            }
        }

        // Win condition: all doors gone
        boolean doorExists = false;
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] != null && "Door".equals(obj[i].name)) {
                doorExists = true;
                break;
            }
        }
        if (!doorExists) {
            ui.gameOverReason = "escaped";
            ui.showMessage("You Escaped!");
            ui.playTime = START_SECONDS - timer.getTimeLeft();
            ui.finalScore = ui.calculateScore();
            ui.gameFinished = true;
        }
    }

    /**
     * Checks player collisions with wire traps.
     */
    private void checkWireTraps() {
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] != null && obj[i] instanceof OBJ_WireTrap) {
                ((OBJ_WireTrap) obj[i]).checkCollision();
            }
        }

        if (gameState == playState) {
            player.update();
        }
        if (gameState == pauseState) {
            // do nothing while paused
        }
        if (gameState == finishedState) {
            // idk yet
            player.update();
        }

    }

    /**
     * Updates all wrenches and removes inactive ones.
     */
    public void updateWrenches() {
           for (int i = 0; i < obj.length; i++) {
            if (obj[i] != null && obj[i] instanceof OBJ_Wrench) {
                OBJ_Wrench wrench = (OBJ_Wrench) obj[i];
                wrench.update();

                // Remove inactive wrenches
                if (!wrench.isActive) {
                    obj[i] = null;
                    // display for now where wrench despawned
                    // System.out.println("Wrench despawned at index " + i);
                }
            }
        }
    }

    /**
     * Randomly spawns a new wrench on an empty tile.
     */
    public void spawnRandomWrench() {
        // find empty slot for wrench
        int emptyslot = -1;
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] == null) {
                emptyslot = i;
                break;
            }
        }
        if (emptyslot == -1) return;

        Random rand = new Random();
        int maxAttempts = 100;
        int attempts = 0;

        while (attempts < maxAttempts) {
            attempts++;
            int col = rand.nextInt(maxWorldCol - 8) + 4;
            int row = rand.nextInt(maxWorldRow - 8) + 4;

            // check if position is collidable / not a floor
            // TODO may need to adjust
            if (tileM.mapTileNum[col][row] != 1) {
                // check if no other object is here
                boolean positionClear = true;
                int worldX = col * tileSize;
                int worldY = row * tileSize;

                for (int i = 0; i < obj.length; i++) {
                    if (obj[i] != null) {
                        if (obj[i].worldX == worldX && obj[i].worldY == worldY) {
                            positionClear = false;
                            break;
                        }
                    }
                }

                // spawn wrench in empty slot
                if (positionClear) {
                    obj[emptyslot] = new OBJ_Wrench(this);
                    obj[emptyslot].worldX = worldX;
                    obj[emptyslot].worldY = worldY;
                    // add debug lines if i need to check position
                    return;
                }

            }

        }
    }

    /**
     * Renders all tiles, objects, aliens, and the player on screen.
     */
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Get current screen size
        double scaleX = (double) getWidth() / screenWidth;
        double scaleY = (double) getHeight() / screenHeight;
        double scale = Math.min(scaleX, scaleY);

        // Offset for center align
        int offsetX = (int) ((getWidth() - screenWidth * scale) / 2);
        int offsetY = (int) ((getHeight() - screenHeight * scale) / 2);

        // Apply scale
        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        // TITLE SCREEN
        if (gameState == titleState) {
            ui.draw(g2);
        } else {
            tileM.draw(g2);
            for (int i = 0; i < obj.length; i++) {
                if (obj[i] != null) obj[i].draw(g2, this);
            }
            if (aliens != null) {
                for (MON_Alien a : aliens) {
                    if (a != null) a.draw(g2);
                }
            }
            player.draw(g2);
            ui.draw(g2);
            g2.dispose();
        }
    }
}