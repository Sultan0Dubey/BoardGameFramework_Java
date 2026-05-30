package boardgame.core;

import boardgame.players.Player;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Template Method pattern: defines the game algorithm skeleton.
 * Subclasses implement game-specific steps.
 */
public abstract class AbstractGame implements IGame {

    protected Player[] players = new Player[0];
    protected int currentPlayerIndex;
    protected GameResult result = new GameResult();
    protected Deque<BoardSnapshot> undoStack = new ArrayDeque<>();
    protected Deque<BoardSnapshot> redoStack = new ArrayDeque<>();

    @Override
    public GameResult getResult() { return result; }

    @Override
    public boolean isGameOver() { return result.getStatus() != GameStatus.IN_PROGRESS; }

    @Override
    public void initialize(Player[] players) {
        this.players = players;
        this.currentPlayerIndex = 0;
        this.result = new GameResult();
        this.undoStack.clear();
        this.redoStack.clear();
        initializeBoard();
    }

    protected abstract void initializeBoard();

    @Override
    public Player getCurrentPlayer() { return players[currentPlayerIndex]; }

    /** Template Method: parse -> validate -> snapshot -> apply -> check -> switch. */
    @Override
    public boolean tryMakeMove(String input, String[] errorMessage) {
        Move move = parseMove(input, errorMessage);
        if (move == null) return false;
        if (!isValidMove(move, errorMessage)) return false;

        undoStack.push(takeSnapshot());
        redoStack.clear();

        applyMove(move);
        result = checkGameOver(move);

        if (!isGameOver())
            currentPlayerIndex = (currentPlayerIndex + 1) % players.length;

        errorMessage[0] = "";
        return true;
    }

    @Override
    public boolean tryUndo(String[] errorMessage) {
        if (undoStack.isEmpty()) { errorMessage[0] = "Nothing to undo."; return false; }
        redoStack.push(takeSnapshot());
        restoreSnapshot(undoStack.pop());
        errorMessage[0] = "";
        return true;
    }

    @Override
    public boolean tryRedo(String[] errorMessage) {
        if (redoStack.isEmpty()) { errorMessage[0] = "Nothing to redo."; return false; }
        undoStack.push(takeSnapshot());
        restoreSnapshot(redoStack.pop());
        errorMessage[0] = "";
        return true;
    }

    protected abstract Move parseMove(String input, String[] errorMessage);
    protected abstract boolean isValidMove(Move move, String[] errorMessage);
    protected abstract void applyMove(Move move);
    protected abstract GameResult checkGameOver(Move lastMove);
    protected abstract BoardSnapshot takeSnapshot();
    protected abstract void restoreSnapshot(BoardSnapshot snapshot);

    // Helper: push undo/redo stack from saved list in correct order
    protected void loadStackFromList(List<SnapshotRecord> records, Deque<BoardSnapshot> stack) {
        stack.clear();
        List<SnapshotRecord> reversed = new ArrayList<>(records);
        Collections.reverse(reversed);
        for (SnapshotRecord r : reversed) {
            stack.push(new BoardSnapshot(r.getCells().toArray(new String[0]), r.getPlayerIndex()));
        }
    }

    // Helper: save stack to list (top-first order)
    protected List<SnapshotRecord> saveStackToList(Deque<BoardSnapshot> stack) {
        List<SnapshotRecord> list = new ArrayList<>();
        for (BoardSnapshot s : stack) {
            SnapshotRecord rec = new SnapshotRecord();
            List<String> cells = new ArrayList<>();
            for (String c : s.getCells()) cells.add(c);
            rec.setCells(cells);
            rec.setPlayerIndex(s.getPlayerIndex());
            list.add(rec);
        }
        return list;
    }
}
