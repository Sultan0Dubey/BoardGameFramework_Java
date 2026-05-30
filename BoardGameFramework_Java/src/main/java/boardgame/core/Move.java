package boardgame.core;

/** Represents a single game move (Command pattern). */
public class Move {
    private final int row;
    private final int col;
    private final String value;
    private final int boardIndex;
    private final int playerIndex;

    public Move(int row, int col, String value, int boardIndex, int playerIndex) {
        this.row = row;
        this.col = col;
        this.value = value;
        this.boardIndex = boardIndex;
        this.playerIndex = playerIndex;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public String getValue() { return value; }
    public int getBoardIndex() { return boardIndex; }
    public int getPlayerIndex() { return playerIndex; }
}
