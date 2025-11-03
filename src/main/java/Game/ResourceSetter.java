package Game;

public class ResourceSetter {
    
    Board board;

    public ResourceSetter(Board board) {
        this.board = board;
    }

    // instantiate objects and place on the map
    public void setObject() {

        board.obj[0] = new OBJ_Key();
        // object location
        board.obj[0].worldX = 10 * board.tileSize;
        board.obj[0].worldY = 17 * board.tileSize;

        board.obj[1] = new OBJ_Door();
        board.obj[1].worldX = 41 * board.tileSize;
        board.obj[1].worldY = 9 * board.tileSize;


    }
}
