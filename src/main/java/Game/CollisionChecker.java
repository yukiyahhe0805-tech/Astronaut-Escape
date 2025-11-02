package Game;

public class CollisionChecker {

    Board board;

    public CollisionChecker(Board board) {
        this.board = board;
    }

    public void checkTile(Entity entity) {

        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX/board.tileSize;
        int entityRightCol = entityRightWorldX/board.tileSize;
        int entityTopRow = entityTopWorldY/board.tileSize;
        int entityBottomRow = entityBottomWorldY/board.tileSize;

        int tileNum1, tileNum2;

        switch(entity.direction) {
        case "up":
            entityTopRow = (entityTopWorldY - entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = board.tileM.mapTileNum[entityRightCol][entityTopRow];
            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
            }
            break;
        case "down":
            entityBottomRow = (entityBottomWorldY + entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            tileNum2 = board.tileM.mapTileNum[entityRightCol][entityBottomRow];
            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
            }
            break;
        case "left":
            entityLeftCol= (entityLeftWorldX - entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityLeftCol][entityTopRow];
            tileNum2 = board.tileM.mapTileNum[entityLeftCol][entityBottomRow];
            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
            }
            break;
        case "right":
            entityRightCol = (entityRightWorldX + entity.speed)/board.tileSize;
            tileNum1 = board.tileM.mapTileNum[entityRightCol][entityTopRow];
            tileNum2 = board.tileM.mapTileNum[entityRightCol][entityBottomRow];
            if (board.tileM.tile[tileNum1].collision == true || board.tileM.tile[tileNum2].collision == true) {
                entity.collisionOn = true;
            }
            break;   

        }
    }
}
