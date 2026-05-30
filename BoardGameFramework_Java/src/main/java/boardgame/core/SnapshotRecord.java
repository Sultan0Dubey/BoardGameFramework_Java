package boardgame.core;

import java.util.ArrayList;
import java.util.List;

public class SnapshotRecord {
    private List<String> cells = new ArrayList<>();
    private int playerIndex;

    public List<String> getCells() { return cells; }
    public void setCells(List<String> cells) { this.cells = cells; }

    public int getPlayerIndex() { return playerIndex; }
    public void setPlayerIndex(int playerIndex) { this.playerIndex = playerIndex; }
}
