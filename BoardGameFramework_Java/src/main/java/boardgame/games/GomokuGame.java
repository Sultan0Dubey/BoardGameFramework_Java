package boardgame.games;

import boardgame.core.*;
import boardgame.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GomokuGame extends AbstractGame {

    private Board board;
    private int boardSize = 15;
    private static final int WIN_LENGTH = 5;

    @Override
    public String getGameType() { return "Gomoku"; }

    public void setBoardSize(int size) { this.boardSize = Math.max(9, Math.min(19, size)); }

    @Override
    protected void initializeBoard() { board = new Board(boardSize, boardSize); }

    @Override
    protected Move parseMove(String input, String[] errorMessage) {
        input = input.trim();
        int[] rc = tryParseChessNotation(input);
        if (rc != null) {
            errorMessage[0] = "";
            return new Move(rc[0], rc[1], players[currentPlayerIndex].getSymbol(), 0, currentPlayerIndex);
        }
        String[] parts = input.split("\\s+");
        if (parts.length == 2) {
            try {
                int row = Integer.parseInt(parts[0]) - 1;
                int col = Integer.parseInt(parts[1]) - 1;
                if (row < 0 || row >= boardSize || col < 0 || col >= boardSize) {
                    errorMessage[0] = "Row and column must be 1-" + boardSize + ".";
                    return null;
                }
                errorMessage[0] = "";
                return new Move(row, col, players[currentPlayerIndex].getSymbol(), 0, currentPlayerIndex);
            } catch (NumberFormatException e) { /* fall through */ }
        }
        errorMessage[0] = "Enter: <row> <col>  e.g. '8 8' or chess notation 'H8'";
        return null;
    }

    private int[] tryParseChessNotation(String s) {
        if (s.length() < 2) return null;
        char colChar = Character.toUpperCase(s.charAt(0));
        if (colChar < 'A' || colChar > 'Z') return null;
        try {
            int rowNum = Integer.parseInt(s.substring(1));
            int col = colChar - 'A';
            int row = rowNum - 1;
            if (row >= 0 && row < boardSize && col >= 0 && col < boardSize) return new int[]{row, col};
        } catch (NumberFormatException e) { /* fall through */ }
        return null;
    }

    @Override
    protected boolean isValidMove(Move move, String[] errorMessage) {
        if (!board.isCellEmpty(move.getRow(), move.getCol())) { errorMessage[0] = "Cell occupied."; return false; }
        errorMessage[0] = ""; return true;
    }

    @Override
    protected void applyMove(Move move) { board.setCell(move.getRow(), move.getCol(), move.getValue()); }

    @Override
    protected GameResult checkGameOver(Move lastMove) {
        String sym = players[currentPlayerIndex].getSymbol();
        if (checkFiveInRow(board, sym)) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.WIN);
            r.setWinnerName(players[currentPlayerIndex].getName());
            r.setMessage(players[currentPlayerIndex].getName() + " wins with 5 in a row!");
            return r;
        }
        if (board.isFull()) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.DRAW);
            r.setMessage("Draw! Board is full.");
            return r;
        }
        return new GameResult();
    }

    private static boolean checkFiveInRow(Board board, String sym) {
        int n = board.getRows(), m = board.getCols();
        int[][] dirs = {{0,1},{1,0},{1,1},{1,-1}};
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                if (!sym.equals(board.getCell(r, c))) continue;
                for (int[] d : dirs) {
                    int count = 1;
                    for (int k = 1; k < WIN_LENGTH; k++) {
                        int nr = r + d[0]*k, nc = c + d[1]*k;
                        if (nr < 0 || nr >= n || nc < 0 || nc >= m || !sym.equals(board.getCell(nr, nc))) break;
                        count++;
                    }
                    if (count >= WIN_LENGTH) return true;
                }
            }
        }
        return false;
    }

    @Override
    protected BoardSnapshot takeSnapshot() { return new BoardSnapshot(board.flatten(), currentPlayerIndex); }

    @Override
    protected void restoreSnapshot(BoardSnapshot snapshot) {
        board.unflatten(snapshot.getCells());
        currentPlayerIndex = snapshot.getPlayerIndex();
        result = new GameResult();
    }

    @Override
    public void displayBoard() {
        System.out.println();
        System.out.print("   ");
        for (int c = 0; c < boardSize; c++) System.out.printf("%2c", 'A' + c);
        System.out.println();
        for (int r = 0; r < boardSize; r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < boardSize; c++) {
                String cell = board.getCell(r, c) != null ? board.getCell(r, c) : ".";
                System.out.printf("%2s", cell);
            }
            System.out.println();
        }
        System.out.println();
    }

    @Override
    public void displayHelp() {
        System.out.println("=== Gomoku Help ===");
        System.out.println("Board size: " + boardSize + "x" + boardSize + ". First to 5 in a row wins.");
        System.out.println("Enter: <row> <col>  e.g. '8 8'  or  chess notation: 'H8'");
        System.out.println("Commands: [row col] | save | load | undo | redo | help | quit");
    }

    @Override
    public GameState getState() {
        GameState state = new GameState();
        state.setGameType(getGameType());
        state.setBoardRows(boardSize);
        state.setBoardCols(boardSize);
        state.setPlayer1Name(players[0].getName());
        state.setPlayer2Name(players[1].getName());
        state.setPlayer1IsHuman(players[0].isHuman());
        state.setPlayer2IsHuman(players[1].isHuman());
        state.setCurrentPlayerIndex(currentPlayerIndex);
        List<String> cells = new ArrayList<>();
        for (String c : board.flatten()) cells.add(c);
        state.setBoardCells(cells);
        state.setUndoStack(saveStackToList(undoStack));
        state.setRedoStack(saveStackToList(redoStack));
        return state;
    }

    @Override
    public void loadState(GameState state, Player[] players) {
        this.players = players;
        boardSize = state.getBoardRows();
        board = new Board(boardSize, boardSize);
        board.unflatten(state.getBoardCells().toArray(new String[0]));
        currentPlayerIndex = state.getCurrentPlayerIndex();
        result = new GameResult();
        loadStackFromList(state.getUndoStack(), undoStack);
        loadStackFromList(state.getRedoStack(), redoStack);
    }

    @Override
    public String getComputerMoveInput() {
        Random rand = new Random();
        String mySym = players[currentPlayerIndex].getSymbol();
        String oppSym = players[(currentPlayerIndex + 1) % 2].getSymbol();
        for (int r = 0; r < boardSize; r++)
            for (int c = 0; c < boardSize; c++) {
                if (!board.isCellEmpty(r, c)) continue;
                board.setCell(r, c, mySym);
                boolean wins = checkFiveInRow(board, mySym);
                board.setCell(r, c, null);
                if (wins) return (r + 1) + " " + (c + 1);
            }
        for (int r = 0; r < boardSize; r++)
            for (int c = 0; c < boardSize; c++) {
                if (!board.isCellEmpty(r, c)) continue;
                board.setCell(r, c, oppSym);
                boolean oppWins = checkFiveInRow(board, oppSym);
                board.setCell(r, c, null);
                if (oppWins) return (r + 1) + " " + (c + 1);
            }
        List<int[]> empties = new ArrayList<>();
        for (int r = 0; r < boardSize; r++)
            for (int c = 0; c < boardSize; c++)
                if (board.isCellEmpty(r, c)) empties.add(new int[]{r, c});
        if (empties.isEmpty()) return null;
        int[] chosen = empties.get(rand.nextInt(empties.size()));
        return (chosen[0] + 1) + " " + (chosen[1] + 1);
    }
}
