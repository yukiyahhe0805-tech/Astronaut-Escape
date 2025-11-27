package Game.GameManagement;

import javax.swing.JPanel;

import Game.Entities.MON_Alien;
import Game.Entities.Player;
import Game.Interfaces.UI;
import Game.MapManagement.CollisionChecker;
import Game.MapManagement.ResourceSetter;
import Game.MapManagement.TileManager;
import Game.Objects.OBJ_WireTrap;
import Game.Objects.OBJ_Wrench;
import Game.Objects.SuperObject;
import Game.Tools.ScoreCalculator;
import Game.Tools.Timer;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.util.Random;

// === BGM imports ===
import javax.sound.sampled.Clip;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;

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
    public int wrenchSpawnInterval = 600; // Spawn a new wrench every 10 seconds

    // FPS
    public int FPS = 60;

    // SYSTEM
    public TileManager tileM = new TileManager(this);
    public KeyHandler keyH = new KeyHandler(this);
    public EventHandler eHandler = new EventHandler(this);
    public Thread gameThread;
    public CollisionChecker checker = new CollisionChecker(this);

    public ResourceSetter rSetter = new ResourceSetter(this);
    public UI ui = new UI(this);

    public final int START_SECONDS = 180;
    public Timer timer; // countdown

    // ENTITY AND OBJECT
    public Player player = new Player(this, keyH);
    public SuperObject obj[] = new SuperObject[12];
    public MON_Alien[] aliens;

    // GAME STATE
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int finishedState = 3;
    public final int rankingState = 4;
    public final int enterNameState = 5;

    // PLAYER NAME
    public String playerName = null;
    public boolean nameEntered = false;

    // === BGM fields ===
    private Clip bgmClip;
    private boolean bgmStarted = false;

    public Board() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.black);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
    }


    private boolean isTestEnvironment() {
        for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
            if (e.getClassName().contains("org.junit")) {
                return true;
            }
        }
        return false;
    }

    // === BGM play method ===
    public void playBGM(String filePath) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(filePath));
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audioStream);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY); // infinite loop
            bgmClip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setupGame() {
        rSetter.setObject();
        timer = new Timer(START_SECONDS);
        gameState = titleState;
        player.life = player.maxLife;
    }

    public void startGameThread() {
      
        if (!isTestEnvironment() && !bgmStarted) {
            playBGM("src/main/resources/bgm/background.wav");
            bgmStarted = true;
        }

        gameThread = new Thread(this);
        gameThread.start();
    }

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

    public void update() {

        if (!isGameUpdatable()) {
            return;
        }

        updateTimerLogic();
        if (ui.gameFinished) return;

        updatePlayer();
        checkWireTraps();
        updateWrenches();
        handleWrenchSpawning();

        updateAliens();
        checkWinCondition();
    }

    private boolean isGameUpdatable() {
        if (gameState == titleState) {
            playerName = null;
            nameEntered = false;
            return false;
        }
        if (gameState == enterNameState || gameState == pauseState) {
            return false;
        }
        if (gameState != playState) {
            return false;
        }
        if (gameState == finishedState || ui.gameFinished) {
            return false;
        }
        return true;
    }

    private void updateTimerLogic() {
        timer.update();
        if (timer.isFinished()) {
            ui.gameOverReason = "timeout";
            ui.playTime = START_SECONDS - timer.getTimeLeft();
            ui.gameFinished = true;
        }
    }

    private void updatePlayer() {
        player.update();
    }

    
    private void handleWrenchSpawning() {
        wrenchSpawnTimer++;
        if (wrenchSpawnTimer >= wrenchSpawnInterval) {
            spawnRandomWrench();
            wrenchSpawnTimer = 0;
        }
    }

    private void updateAliens() {
        if (aliens != null) {
            for (MON_Alien a : aliens) {
                if (a != null) {
                    a.update();
                }
            }
        }
    }

    private void checkWinCondition() {
        boolean doorExists = false;

        for (SuperObject o : obj) {
            if (o != null && "Door".equals(o.name)) {
                doorExists = true;
                break;
            }
        }

        if (!doorExists) {
            ui.gameOverReason = "escaped";
            ui.playTime = START_SECONDS - timer.getTimeLeft();
            ui.finalScore = ScoreCalculator.calculateScore(this);
            ui.rankingManager.add(playerName, ui.finalScore, ui.playTime);
            ui.gameFinished = true;
        }
    }

    private void checkWireTraps() {
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] != null && obj[i] instanceof OBJ_WireTrap) {
                ((OBJ_WireTrap) obj[i]).checkCollision();
            }
        }
    }

    public void updateWrenches() {
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] != null && obj[i] instanceof OBJ_Wrench) {
                OBJ_Wrench wrench = (OBJ_Wrench) obj[i];
                wrench.update();

                if (!wrench.isActive) {
                    obj[i] = null;
                    System.out.println("Wrench despawned at index " + i);
                }
            }
        }
    }

    public void spawnRandomWrench() {
        int emptyslot = -1;
        for (int i = 0; i < obj.length; i++) {
            if (obj[i] == null) {
                emptyslot = i;
                break;
            }
        }

        if (emptyslot == -1) {
            System.out.println("No empty slot for wrench to spawn");
            return;
        }

        Random rand = new Random();
        int maxAttempts = 100;
        int attempts = 0;

        while (attempts < maxAttempts) {
            attempts++;
            int col = rand.nextInt(maxWorldCol - 8) + 4;
            int row = rand.nextInt(maxWorldRow - 8) + 4;

            if (tileM.mapTileNum[col][row] != 1) {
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

                if (positionClear) {
                    obj[emptyslot] = new OBJ_Wrench(this);
                    obj[emptyslot].worldX = worldX;
                    obj[emptyslot].worldY = worldY;
                    System.out.println("Wrench spawned at (" + col + "," + row + ")");
                    return;
                }

            }

        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        double scaleX = (double) getWidth() / screenWidth;
        double scaleY = (double) getHeight() / screenHeight;
        double scale = Math.min(scaleX, scaleY);

        int offsetX = (int) ((getWidth() - screenWidth * scale) / 2);
        int offsetY = (int) ((getHeight() - screenHeight * scale) / 2);

        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        if (gameState == titleState) {
            ui.draw(g2);
        }
        else {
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
