package boardgame.core;

import java.util.ArrayList;
import java.util.List;

/** Serialisable full game state for save/load. */
public class GameState {
    private String gameType = "";
    private int boardRows;
    private int boardCols;
    private String player1Name = "";
    private String player2Name = "";
    private boolean player1IsHuman = true;
    private boolean player2IsHuman = true;
    private int currentPlayerIndex;
    private List<String> boardCells = new ArrayList<>();
    private List<SnapshotRecord> undoStack = new ArrayList<>();
    private List<SnapshotRecord> redoStack = new ArrayList<>();
    private String extraData;

    public String getGameType() { return gameType; }
    public void setGameType(String gameType) { this.gameType = gameType; }

    public int getBoardRows() { return boardRows; }
    public void setBoardRows(int boardRows) { this.boardRows = boardRows; }

    public int getBoardCols() { return boardCols; }
    public void setBoardCols(int boardCols) { this.boardCols = boardCols; }

    public String getPlayer1Name() { return player1Name; }
    public void setPlayer1Name(String player1Name) { this.player1Name = player1Name; }

    public String getPlayer2Name() { return player2Name; }
    public void setPlayer2Name(String player2Name) { this.player2Name = player2Name; }

    public boolean isPlayer1IsHuman() { return player1IsHuman; }
    public void setPlayer1IsHuman(boolean player1IsHuman) { this.player1IsHuman = player1IsHuman; }

    public boolean isPlayer2IsHuman() { return player2IsHuman; }
    public void setPlayer2IsHuman(boolean player2IsHuman) { this.player2IsHuman = player2IsHuman; }

    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }

    public List<String> getBoardCells() { return boardCells; }
    public void setBoardCells(List<String> boardCells) { this.boardCells = boardCells; }

    public List<SnapshotRecord> getUndoStack() { return undoStack; }
    public void setUndoStack(List<SnapshotRecord> undoStack) { this.undoStack = undoStack; }

    public List<SnapshotRecord> getRedoStack() { return redoStack; }
    public void setRedoStack(List<SnapshotRecord> redoStack) { this.redoStack = redoStack; }

    public String getExtraData() { return extraData; }
    public void setExtraData(String extraData) { this.extraData = extraData; }
}
