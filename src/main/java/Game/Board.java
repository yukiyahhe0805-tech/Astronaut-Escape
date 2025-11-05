package Game;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;

public class Board extends JPanel implements Runnable{
    // screen setting
    final int originalTileSize = 16; // 16X16 tile
    final int scale = 3; // 16*3

    public final int tileSize = originalTileSize * scale; // 48X48 tile
    public final int maxScreenCol = 32;
    public final int maxScreenRow = 18;
    public final int screenWidth = tileSize * maxScreenCol; // 1536 pixels
    public final int screenHeight = tileSize * maxScreenRow; // 864 pixels

    // WORLD SETTINGS - might need to change
    public final int maxWorldCol = 55;
    public final int maxWorldRow = 33;
    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    // FPS
    int FPS = 60;

    // SYSTEM
    TileManager tileM = new TileManager(this);
    KeyHandler keyH = new KeyHandler(this);
    public EventHandler eHandler = new EventHandler(this);
    // instantiate collision checking
    public CollisionChecker checker = new CollisionChecker(this);
    public ResourceSetter rSetter = new ResourceSetter(this);
    public UI ui = new UI(this);
    Thread gameThread;
    
    // ENTITY AND OBJECT
    public Player player = new Player(this, keyH);
    // set to display up to 10 objects at a time for now
    public SuperObject obj[] = new SuperObject[10];

    // GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int finishedState = 2;

    public Board() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
    }

    public void setupGame() {
        rSetter.setObject();
        gameState = playState;
        // gameState = titleState;
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();

    }

    // Game loop (Core)
    @Override
    public void run() {
        double drawInterval = 1000000000/FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0;


        while (gameThread != null) {

            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval;

            timer += (currentTime - lastTime);

            lastTime = currentTime;

            if(delta >= 1) {
                update();
                repaint();
                delta--;
                drawCount++;
            }

            // Check FPS
            if(timer >= 1000000000) {
                System.out.println("FPS: " + drawCount);
                drawCount = 0;
                timer = 0;
            }
        }
    }

    public void update() {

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

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D)g;

        // TITLE SCREEN
        /*if (gameState == titleState) {
            ui.draw(g2);
        }
            */

        // OTHERS
        // else {
            // draw on tile first before player
            // we want the tiles to be below the player
            // TILE
            tileM.draw(g2);

            // OBJECT
            for (int i = 0; i < obj.length; i++) {
                if (obj[i] != null) {
                    obj[i].draw(g2, this);
                }
            }

            // PLAYER
            player.draw(g2);

            // UI
            ui.draw(g2);
            // }
        g2.dispose();
    }
}