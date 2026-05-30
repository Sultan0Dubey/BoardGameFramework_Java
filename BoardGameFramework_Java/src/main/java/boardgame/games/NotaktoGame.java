package boardgame.games;

import boardgame.core.*;
import boardgame.players.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class NotaktoGame extends AbstractGame {

    private static final int NUM_BOARDS = 3;
    private static final int BOARD_SIZE = 3;

    private Board[] boards;
    private boolean[] dead;

    @Override
    public String getGameType() { return "Notakto"; }

    @Override
    protected void initializeBoard() {
        boards = new Board[NUM_BOARDS];
        dead = new boolean[NUM_BOARDS];
        for (int i = 0; i < NUM_BOARDS; i++) boards[i] = new Board(BOARD_SIZE, BOARD_SIZE);
    }

    @Override
    protected Move parseMove(String input, String[] errorMessage) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 2) {
            errorMessage[0] = "Enter: <board> <position>  e.g. '1 5' (board 1-3, position 1-9)";
            return null;
        }
        int boardNum, pos;
        try { boardNum = Integer.parseInt(parts[0]); pos = Integer.parseInt(parts[1]); }
        catch (NumberFormatException e) { errorMessage[0] = "Enter: <board> <position>  e.g. '1 5'"; return null; }
        if (boardNum < 1 || boardNum > NUM_BOARDS) { errorMessage[0] = "Board must be 1, 2, or 3."; return null; }
        if (pos < 1 || pos > 9) { errorMessage[0] = "Position must be 1-9."; return null; }
        errorMessage[0] = "";
        pos--;
        return new Move(pos / BOARD_SIZE, pos % BOARD_SIZE, "X", boardNum - 1, currentPlayerIndex);
    }

    @Override
    protected boolean isValidMove(Move move, String[] errorMessage) {
        if (dead[move.getBoardIndex()]) {
            errorMessage[0] = "Board " + (move.getBoardIndex() + 1) + " is dead (has 3-in-a-row). Choose another board.";
            return false;
        }
        if (!boards[move.getBoardIndex()].isCellEmpty(move.getRow(), move.getCol())) {
            errorMessage[0] = "Cell already occupied.";
            return false;
        }
        errorMessage[0] = "";
        return true;
    }

    @Override
    protected void applyMove(Move move) {
        boards[move.getBoardIndex()].setCell(move.getRow(), move.getCol(), "X");
        if (hasThreeInRow(boards[move.getBoardIndex()])) dead[move.getBoardIndex()] = true;
    }

    private static boolean hasThreeInRow(Board b) {
        for (int r = 0; r < 3; r++)
            if ("X".equals(b.getCell(r, 0)) && "X".equals(b.getCell(r, 1)) && "X".equals(b.getCell(r, 2))) return true;
        for (int c = 0; c < 3; c++)
            if ("X".equals(b.getCell(0, c)) && "X".equals(b.getCell(1, c)) && "X".equals(b.getCell(2, c))) return true;
        if ("X".equals(b.getCell(0, 0)) && "X".equals(b.getCell(1, 1)) && "X".equals(b.getCell(2, 2))) return true;
        if ("X".equals(b.getCell(0, 2)) && "X".equals(b.getCell(1, 1)) && "X".equals(b.getCell(2, 0))) return true;
        return false;
    }

    @Override
    protected GameResult checkGameOver(Move lastMove) {
        boolean allDead = true;
        for (boolean d : dead) if (!d) { allDead = false; break; }
        if (allDead) {
            String loser = players[currentPlayerIndex].getName();
            String winner = players[(currentPlayerIndex + 1) % 2].getName();
            GameResult r = new GameResult();
            r.setStatus(GameStatus.WIN);
            r.setWinnerName(winner);
            r.setMessage(loser + " completed the last board - " + winner + " wins!");
            return r;
        }
        return new GameResult();
    }

    @Override
    protected BoardSnapshot takeSnapshot() {
        List<String> allCells = new ArrayList<>();
        for (int b = 0; b < NUM_BOARDS; b++)
            for (String c : boards[b].flatten()) allCells.add(c);
        StringBuilder deadStr = new StringBuilder();
        for (int b = 0; b < NUM_BOARDS; b++) {
            if (b > 0) deadStr.append(",");
            deadStr.append(dead[b] ? "1" : "0");
        }
        allCells.add(deadStr.toString());
        return new BoardSnapshot(allCells.toArray(new String[0]), currentPlayerIndex);
    }

    @Override
    protected void restoreSnapshot(BoardSnapshot snapshot) {
        String[] all = snapshot.getCells();
        int cellsPerBoard = BOARD_SIZE * BOARD_SIZE;
        for (int b = 0; b < NUM_BOARDS; b++) {
            String[] slice = Arrays.copyOfRange(all, b * cellsPerBoard, (b + 1) * cellsPerBoard);
            boards[b].unflatten(slice);
        }
        String deadEncoded = all[NUM_BOARDS * cellsPerBoard];
        String[] deadParts = deadEncoded != null ? deadEncoded.split(",") : new String[0];
        for (int b = 0; b < NUM_BOARDS; b++)
            dead[b] = b < deadParts.length && "1".equals(deadParts[b]);
        currentPlayerIndex = snapshot.getPlayerIndex();
        result = new GameResult();
    }

    @Override
    public void displayBoard() {
        System.out.println();
        for (int b = 0; b < NUM_BOARDS; b++) {
            String status = dead[b] ? " [DEAD]" : "";
            System.out.println("  Board " + (b + 1) + status + ":");
            for (int r = 0; r < BOARD_SIZE; r++) {
                System.out.print("  ");
                for (int c = 0; c < BOARD_SIZE; c++) {
                    String cell = boards[b].getCell(r, c) != null ? boards[b].getCell(r, c) : String.valueOf(r * BOARD_SIZE + c + 1);
                    System.out.printf(" %s ", cell);
                    if (c < BOARD_SIZE - 1) System.out.print("|");
                }
                System.out.println();
                if (r < BOARD_SIZE - 1) System.out.println("  -----------");
            }
            System.out.println();
        }
    }

    @Override
    public void displayHelp() {
        System.out.println("=== Notakto Help ===");
        System.out.println("Enter: <board> <position>   e.g. '2 5'");
        System.out.println("Board: 1, 2, or 3. Position: 1-9 (left-right, top-bottom).");
        System.out.println("Both players place X. A board with 3-in-a-row is DEAD.");
        System.out.println("The player who fills the LAST board loses!");
        System.out.println("Commands: [board pos] | save | load | undo | redo | help | quit");
    }

    @Override
    public GameState getState() {
        BoardSnapshot snap = takeSnapshot();
        GameState state = new GameState();
        state.setGameType(getGameType());
        state.setBoardRows(BOARD_SIZE);
        state.setBoardCols(BOARD_SIZE);
        state.setPlayer1Name(players[0].getName());
        state.setPlayer2Name(players[1].getName());
        state.setPlayer1IsHuman(players[0].isHuman());
        state.setPlayer2IsHuman(players[1].isHuman());
        state.setCurrentPlayerIndex(currentPlayerIndex);
        List<String> cells = new ArrayList<>();
        for (String c : snap.getCells()) cells.add(c);
        state.setBoardCells(cells);
        state.setUndoStack(saveStackToList(undoStack));
        state.setRedoStack(saveStackToList(redoStack));
        return state;
    }

    @Override
    public void loadState(GameState state, Player[] players) {
        this.players = players;
        boards = new Board[NUM_BOARDS];
        dead = new boolean[NUM_BOARDS];
        for (int i = 0; i < NUM_BOARDS; i++) boards[i] = new Board(BOARD_SIZE, BOARD_SIZE);
        BoardSnapshot snap = new BoardSnapshot(state.getBoardCells().toArray(new String[0]), state.getCurrentPlayerIndex());
        restoreSnapshot(snap);
        loadStackFromList(state.getUndoStack(), undoStack);
        loadStackFromList(state.getRedoStack(), redoStack);
    }

    @Override
    public String getComputerMoveInput() {
        Random rand = new Random();
        List<Integer> aliveBoards = new ArrayList<>();
        for (int b = 0; b < NUM_BOARDS; b++) if (!dead[b]) aliveBoards.add(b);
        if (aliveBoards.isEmpty()) return null;

        if (aliveBoards.size() == 1) {
            int b = aliveBoards.get(0);
            List<Integer> empties = new ArrayList<>();
            for (int i = 0; i < 9; i++)
                if (boards[b].isCellEmpty(i / 3, i % 3)) empties.add(i + 1);
            List<String> safeMoves = new ArrayList<>();
            for (int pos : empties) {
                int r = (pos - 1) / 3, c = (pos - 1) % 3;
                boards[b].setCell(r, c, "X");
                boolean completes = hasThreeInRow(boards[b]);
                boards[b].setCell(r, c, null);
                if (!completes) safeMoves.add((b + 1) + " " + pos);
            }
            if (!safeMoves.isEmpty()) return safeMoves.get(rand.nextInt(safeMoves.size()));
            return empties.isEmpty() ? null : (b + 1) + " " + empties.get(rand.nextInt(empties.size()));
        }

        List<String> allMoves = new ArrayList<>();
        for (int b : aliveBoards)
            for (int i = 0; i < 9; i++)
                if (boards[b].isCellEmpty(i / 3, i % 3)) allMoves.add((b + 1) + " " + (i + 1));
        return allMoves.isEmpty() ? null : allMoves.get(rand.nextInt(allMoves.size()));
    }
}
