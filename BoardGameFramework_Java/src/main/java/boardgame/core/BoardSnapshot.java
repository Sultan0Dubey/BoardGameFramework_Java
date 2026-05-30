package boardgame.core;

/** Immutable board snapshot for undo/redo (Memento pattern). */
public final class BoardSnapshot {
    private final String[] cells;
    private final int playerIndex;

    public BoardSnapshot(String[] cells, int playerIndex) {
        this.cells = cells.clone();
        this.playerIndex = playerIndex;
    }

    public String[] getCells() { return cells.clone(); }
    public int getPlayerIndex() { return playerIndex; }
}
