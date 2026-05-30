package boardgame.games;

import boardgame.core.*;
import boardgame.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ConnectFourGame extends AbstractGame {

    private Board board;
    private final int boardRows = 6;
    private final int boardCols = 7;
    private static final int WIN_LENGTH = 4;

    @Override
    public String getGameType() { return "ConnectFour"; }

    @Override
    protected void initializeBoard() { board = new Board(boardRows, boardCols); }

    @Override
    protected Move parseMove(String input, String[] errorMessage) {
        int col;
        try { col = Integer.parseInt(input.trim()); }
        catch (NumberFormatException e) {
            errorMessage[0] = "Enter a column number 1-" + boardCols + ".";
            return null;
        }
        if (col < 1 || col > boardCols) {
            errorMessage[0] = "Enter a column number 1-" + boardCols + ".";
            return null;
        }
        col--;
        int row = -1;
        for (int r = boardRows - 1; r >= 0; r--) {
            if (board.isCellEmpty(r, col)) { row = r; break; }
        }
        if (row == -1) { errorMessage[0] = "Column " + (col + 1) + " is full."; return null; }
        errorMessage[0] = "";
        return new Move(row, col, players[currentPlayerIndex].getSymbol(), 0, currentPlayerIndex);
    }

    @Override
    protected boolean isValidMove(Move move, String[] errorMessage) { errorMessage[0] = ""; return true; }

    @Override
    protected void applyMove(Move move) { board.setCell(move.getRow(), move.getCol(), move.getValue()); }

    @Override
    protected GameResult checkGameOver(Move lastMove) {
        String sym = players[currentPlayerIndex].getSymbol();
        if (checkFourInRow(board, sym)) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.WIN);
            r.setWinnerName(players[currentPlayerIndex].getName());
            r.setMessage(players[currentPlayerIndex].getName() + " wins with 4 in a row!");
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

    private static boolean checkFourInRow(Board board, String sym) {
        int rows = board.getRows(), cols = board.getCols();
        int[][] dirs = {{0,1},{1,0},{1,1},{1,-1}};
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                if (!sym.equals(board.getCell(r, c))) continue;
                for (int[] d : dirs) {
                    int count = 1;
                    for (int k = 1; k < WIN_LENGTH; k++) {
                        int nr = r + d[0]*k, nc = c + d[1]*k;
                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols || !sym.equals(board.getCell(nr, nc))) break;
                        count++;
                    }
                    if (count >= WIN_LENGTH) return true;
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
        System.out.print(" ");
        for (int c = 0; c < boardCols; c++) System.out.printf("  %d ", c + 1);
        System.out.println();
        System.out.println(" " + "-".repeat(boardCols * 4 + 1));
        for (int r = 0; r < boardRows; r++) {
            System.out.print(" |");
            for (int c = 0; c < boardCols; c++) {
                String cell = board.getCell(r, c) != null ? board.getCell(r, c) : " ";
                System.out.printf(" %s |", cell);
            }
            System.out.println();
        }
        System.out.println(" " + "-".repeat(boardCols * 4 + 1));
        System.out.println();
    }

    @Override
    public void displayHelp() {
        System.out.println("=== Connect Four Help ===");
        System.out.println("Board: " + boardRows + " rows x " + boardCols + " columns. Pieces fall with gravity.");
        System.out.println("Enter a column number (1-" + boardCols + ") to drop your piece.");
        System.out.println("First to get 4 in a row (horizontal/vertical/diagonal) wins.");
        System.out.println("Commands: [column] | save | load | undo | redo | help | quit");
    }

    @Override
    public GameState getState() {
        GameState state = new GameState();
        state.setGameType(getGameType());
        state.setBoardRows(boardRows);
        state.setBoardCols(boardCols);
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
        board = new Board(boardRows, boardCols);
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
        for (int c = 0; c < boardCols; c++) {
            int r = getDropRow(c);
            if (r == -1) continue;
            board.setCell(r, c, mySym);
            boolean wins = checkFourInRow(board, mySym);
            board.setCell(r, c, null);
            if (wins) return String.valueOf(c + 1);
        }
        for (int c = 0; c < boardCols; c++) {
            int r = getDropRow(c);
            if (r == -1) continue;
            board.setCell(r, c, oppSym);
            boolean oppWins = checkFourInRow(board, oppSym);
            board.setCell(r, c, null);
            if (oppWins) return String.valueOf(c + 1);
        }
        List<Integer> validCols = IntStream.rangeClosed(1, boardCols)
                .filter(c -> getDropRow(c - 1) != -1).boxed().collect(Collectors.toList());
        return validCols.isEmpty() ? null : String.valueOf(validCols.get(rand.nextInt(validCols.size())));
    }

    private int getDropRow(int col) {
        for (int r = boardRows - 1; r >= 0; r--)
            if (board.isCellEmpty(r, col)) return r;
        return -1;
    }
}
