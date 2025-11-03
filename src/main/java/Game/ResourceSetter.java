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
        board.obj[0].worldY = 18 * board.tileSize;

        
    }
}
