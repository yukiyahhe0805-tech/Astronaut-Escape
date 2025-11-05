package Game;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Player extends Entity{
    Board board;
    KeyHandler keyH;

    public final int screenX;
    public final int screenY;

    // to store number of keys player has
    public int hasKeys = 0;
    public int keysNeeded = 3;
    public int hasWrenches = 0;

    // Stun mechanics
    private boolean isStunned = false;
    private long stunEndTime = 0;

    public Player(Board board, KeyHandler keyH) {

        this.board = board;
        this.keyH = keyH;

        // middle of screen
        // these make the character fixed to the middle of the screen - CAN CHANGE THIS BACK
        screenX = board.screenWidth/2 - (board.tileSize/2);
        screenY = board.screenHeight/2 - (board.tileSize/2);

        // for player collision
        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        // changed from 32 to 80
        solidArea.width = 80;
        solidArea.height = 80;

        solidAreaDefaultX = solidArea.x = 8;
        solidAreaDefaultY = solidArea.y = 16;

        setDefaultValues();
        getPlayerImage();
    }

    public void setDefaultValues() {

        // set where the initial spawn point is
        worldX = board.tileSize * 20;
        worldY = board.tileSize * 44;
        // worldY = board.screenHeight - board.tileSize * 2;
        speed = 4;
        direction = "idle";
        gravityDirection = "down";
        /*spriteNum = 1;
        spriteCounter = 0;*/

        // PLAYER STATUS
        maxLife = 10; // 5 hearts
        // current life
        life = maxLife;
    }

    public void reset() {
        worldX = board.tileSize * 25;  // setDefaultValues()와 동일
        worldY = board.tileSize * 27;

        direction = "idle";
        gravityDirection = "down";

        life = maxLife;
        hasKeys = 0;

        isStunned = false;
        stunEndTime = 0;

        spriteNum = 1;
        spriteCounter = 0;

        keyH.upPressed = false;
        keyH.downPressed = false;
        keyH.leftPressed = false;
        keyH.rightPressed = false;
        keyH.gravityUpPressed = false;
        keyH.gravityDownPressed = false;
    }


    public void getPlayerImage() {

        idle1 = setup("idle1");
        idle2 = setup("idle2");
        idle1UP = setup("idle1UP");
        idle2UP = setup("idle2UP");

        left1 = setup("left1");
        left2 = setup("left2");
        left3 = setup("left3");
        left4 = setup("left4");
        left1UP = setup("left1UP");
        left2UP = setup("left2UP");
        left3UP = setup("left3UP");
        left4UP = setup("left4UP");

        right1 = setup("right1");
        right2 = setup("right2");
        right3 = setup("right3");
        right4 = setup("right4");
        right1UP = setup("right1UP");
        right2UP = setup("right2UP");
        right3UP = setup("right3UP");
        right4UP = setup("right4UP");

    }

    public BufferedImage setup(String imageName) {

        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

        try {
            image = ImageIO.read(getClass().getResourceAsStream("/player/" + imageName + ".png"));
            image = uTool.scaleImage(image, board.tileSize * 2, board.tileSize * 2);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }

    public void update() {
        // Check if player is stunned
        if (isStunned) {
            if (System.currentTimeMillis() >= stunEndTime) {
                isStunned = false;
            } else {
                // Player is stunned, skip all movement logic
                return;
            }
        }

        boolean moving = false;

        // gravity changed
        if (keyH.gravityUpPressed) {
            gravityDirection = "up";
            keyH.gravityUpPressed = false;
        }
        if (keyH.gravityDownPressed) {
            gravityDirection = "down";
            keyH.gravityDownPressed = false;
        }

        // left right movement
        if (keyH.leftPressed == true) {
            direction = "left";
           // worldX -= speed;
            moving = true;
        } else if (keyH.rightPressed == true) {
            direction = "right";
           // worldX += speed;
            moving = true;
        } else {
            // idle
            if (!direction.equals("idle")) {
                direction = "idle";
                spriteNum = 1;
                spriteCounter = 0;
            }
        }

        // set gravity directions
        String previousDirection = direction;
        if ("down".equals(gravityDirection)) {
            direction = "down";
        } else if ("up".equals(gravityDirection)) {
            direction = "up";
        }

        /* gravity method before collision
        // apply gravity change 
        if ("down".equals(gravityDirection)) {
            worldY += speed;
            if( worldY > board.screenHeight - board.tileSize*2) {
                worldY = board.screenHeight - board.tileSize*2;
            }
        } else if ("up".equals(gravityDirection)) {
            worldY -= speed;
            if(worldY < 0) worldY = 0;
        }

        */

        // add collision checking
        collisionOn = false;
        board.checker.checkTile(this);

        // apply gravity if collision is false
        if (collisionOn == false) {
            if ("down".equals(gravityDirection)) {
                worldY += speed;
            } else if ("up".equals(gravityDirection)) {
                worldY -= speed;
            }
        }

        // CHECK OBJECT COLLISION -- only works for UP/DOWN
        //int objIndex = board.checker.checkObject(this, true);

        // restore horizontal direction for left / right movement check
        direction = previousDirection;

        if (!direction.equals("idle")) {
            collisionOn = false;
            board.checker.checkTile(this);
            // IF COLLISION IS FALSE, PLAYER CAN MOVE
            if(collisionOn == false) {
                switch(direction) {
                case "left": worldX -= speed; break;
                case "right": worldX += speed; break;
                }
            }
        }

        // CHECK OBJECT COLLISION -- only works for LEFT/RIGHT
        int objIndex = board.checker.checkObject(this, true);
        objectInteract(objIndex);

        // BOUNDARY CHECKING
        if (worldX < 0) worldX = 0;
        if (worldY < 0) worldY = 0;
        if (worldX > board.worldWidth - board.tileSize*2) worldX = board.worldWidth - board.tileSize * 2;
        if (worldY > board.worldHeight - board.tileSize*2) worldY = board.worldHeight - board.tileSize * 2;
            
        spriteCounter++;

        if (moving) {
            // moving
            if (spriteCounter > 8) {
                spriteCounter = 0;
                spriteNum++;
                if (spriteNum > 4) spriteNum = 1;
            }
        } else { 
            // idle
            if (spriteCounter > 20) {
                spriteCounter = 0;
                spriteNum++;
                if (spriteNum > 2) spriteNum = 1;
            }
        }
    }

    public void objectInteract(int i) {
        // touching object if index is 999
        if (i != 999) {
            
            String objectName = board.obj[i].name;

            switch (objectName) {
            case "Key":
                hasKeys++;
                board.obj[i] = null;
                // Display number of keys
                board.ui.showMessage("You Picked Up a Key!");
                break;

            case "Door":
                // if the player has a key, remove door and subtract key
                if (hasKeys == 3) {
                    board.obj[i] = null;
                    hasKeys--;
                    board.ui.showMessage("You Escaped!");

                    // Set game over reason and record time
                    board.ui.gameOverReason = "escaped";
                    board.ui.playTime = board.START_SECONDS - board.timer.getTimeLeft();
                    board.ui.gameFinished = true;
                }
                else {
                    board.ui.showMessage("You Need 3 Keys to Open the Door!");
                }
                break;

            case "Wrench":
                board.obj[i] = null;
                hasWrenches++;
                board.timer.addTime(5); // Add 5 seconds to the countdown timer
                board.ui.showMessage("You Picked Up a Wrench! +5 seconds!");
                break;
            }
        }
    }

    public void applyStun(int seconds) {
        isStunned = true;
        stunEndTime = System.currentTimeMillis() + (seconds * 1000L);
    }

    public boolean isStunned() {
        return isStunned;
    }


    // change player image depending on current direction
    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        if (gravityDirection.equals("up")) {
            switch(direction) {
            case "idle":
                if(spriteNum == 1) {
                    image = idle1UP;
                }
                if(spriteNum == 2) {
                    image = idle2UP;
                }
                break;

            case "left":
                if(spriteNum == 1) {
                    image = left1UP;
                }
                if(spriteNum == 2) {
                    image = left2UP;
                }
                if(spriteNum == 3) {
                    image = left3UP;
                }
                if(spriteNum == 4) {
                    image = left4UP;
                }
                break;

            case "right":
                if(spriteNum == 1) {
                    image = right1UP;
                }
                if(spriteNum == 2) {
                    image = right2UP;
                }
                if(spriteNum == 3) {
                    image = right3UP;
                }
                if(spriteNum == 4) {
                    image = right4UP;
                }
                break;
            }

        }
        else {
        switch(direction) {
            case "idle":
                if(spriteNum == 1) {
                    image = idle1;
                }
                if(spriteNum == 2) {
                    image = idle2;
                }
                break;

            case "left":
                if(spriteNum == 1) {
                    image = left1;
                }
                if(spriteNum == 2) {
                    image = left2;
                }
                if(spriteNum == 3) {
                    image = left3;
                }
                if(spriteNum == 4) {
                    image = left4;
                }
                break;

            case "right":
                if(spriteNum == 1) {
                    image = right1;
                }
                if(spriteNum == 2) {
                    image = right2;
                }
                if(spriteNum == 3) {
                    image = right3;
                }
                if(spriteNum == 4) {
                    image = right4;
                }
                break;
            }
        }

        // Draw player with flashing effect if stunned
        if (isStunned) {
            // Flash effect: alternate visibility every 200ms
            long timeRemaining = stunEndTime - System.currentTimeMillis();
            if ((timeRemaining / 200) % 2 == 0) {
                // Draw with yellow tint to indicate electrocution
                g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.7f));
            }
        }

        // board.tileSize * 2, board.tileSize * 2 was double -- TODO change back
        g2.drawImage(image, screenX, screenY, board.tileSize * 2, board.tileSize * 2, null);

        // Reset composite
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 1.0f));
    }
}
