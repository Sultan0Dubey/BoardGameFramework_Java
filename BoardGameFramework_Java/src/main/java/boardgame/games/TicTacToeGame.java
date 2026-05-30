package boardgame.games;

import boardgame.core.*;
import boardgame.players.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TicTacToeGame extends AbstractGame {

    protected Board board;
    protected int boardSize = 3;

    @Override
    public String getGameType() { return "TicTacToe"; }

    public int getBoardSize() { return boardSize; }
    public void setBoardSize(int size) { this.boardSize = size; }

    @Override
    protected void initializeBoard() {
        board = new Board(boardSize, boardSize);
    }

    @Override
    protected Move parseMove(String input, String[] errorMessage) {
        input = input.trim();
        int pos;
        try {
            pos = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            errorMessage[0] = "Enter a number between 1 and " + (boardSize * boardSize) + ".";
            return null;
        }
        if (pos < 1 || pos > boardSize * boardSize) {
            errorMessage[0] = "Enter a number between 1 and " + (boardSize * boardSize) + ".";
            return null;
        }
        pos--;
        errorMessage[0] = "";
        return new Move(pos / boardSize, pos % boardSize, players[currentPlayerIndex].getSymbol(), 0, currentPlayerIndex);
    }

    @Override
    protected boolean isValidMove(Move move, String[] errorMessage) {
        if (!board.isCellEmpty(move.getRow(), move.getCol())) {
            errorMessage[0] = "That cell is already occupied. Choose another.";
            return false;
        }
        errorMessage[0] = "";
        return true;
    }

    @Override
    protected void applyMove(Move move) {
        board.setCell(move.getRow(), move.getCol(), move.getValue());
    }

    @Override
    protected GameResult checkGameOver(Move lastMove) {
        String sym = players[currentPlayerIndex].getSymbol();
        if (checkWin(board, sym, boardSize)) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.WIN);
            r.setWinnerName(players[currentPlayerIndex].getName());
            r.setMessage(players[currentPlayerIndex].getName() + " wins!");
            return r;
        }
        if (board.isFull()) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.DRAW);
            r.setMessage("It's a draw!");
            return r;
        }
        return new GameResult();
    }

    protected static boolean checkWin(Board board, String sym, int n) {
        // Rows
        for (int r = 0; r < n; r++) {
            boolean win = true;
            for (int c = 0; c < n; c++) if (!sym.equals(board.getCell(r, c))) { win = false; break; }
            if (win) return true;
        }
        // Cols
        for (int c = 0; c < n; c++) {
            boolean win = true;
            for (int r = 0; r < n; r++) if (!sym.equals(board.getCell(r, c))) { win = false; break; }
            if (win) return true;
        }
        // Main diagonal
        { boolean win = true;
          for (int i = 0; i < n; i++) if (!sym.equals(board.getCell(i, i))) { win = false; break; }
          if (win) return true; }
        // Anti diagonal
        { boolean win = true;
          for (int i = 0; i < n; i++) if (!sym.equals(board.getCell(i, n - 1 - i))) { win = false; break; }
          if (win) return true; }
        return false;
    }

    @Override
    protected BoardSnapshot takeSnapshot() {
        return new BoardSnapshot(board.flatten(), currentPlayerIndex);
    }

    @Override
    protected void restoreSnapshot(BoardSnapshot snapshot) {
        board.unflatten(snapshot.getCells());
        currentPlayerIndex = snapshot.getPlayerIndex();
        result = new GameResult();
    }

    @Override
    public void displayBoard() {
        System.out.println();
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                String cell = board.getCell(r, c) != null ? board.getCell(r, c) : String.valueOf(r * boardSize + c + 1);
                System.out.printf(" %2s ", cell);
                if (c < boardSize - 1) System.out.print("|");
            }
            System.out.println();
            if (r < boardSize - 1) System.out.println("-".repeat(boardSize * 4 - 1));
        }
        System.out.println();
    }

    @Override
    public void displayHelp() {
        System.out.println("=== Tic-Tac-Toe Help ===");
        System.out.println("Enter a number 1-" + (boardSize * boardSize) + " to place your piece.");
        System.out.println("Positions are numbered left-to-right, top-to-bottom.");
        System.out.println("Commands: [number] | save | load | undo | redo | help | quit");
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
        // Try to win
        for (int i = 0; i < boardSize * boardSize; i++) {
            int r = i / boardSize, c = i % boardSize;
            if (!board.isCellEmpty(r, c)) continue;
            board.setCell(r, c, mySym);
            boolean wins = checkWin(board, mySym, boardSize);
            board.setCell(r, c, null);
            if (wins) return String.valueOf(i + 1);
        }
        // Block opponent
        String oppSym = players[(currentPlayerIndex + 1) % 2].getSymbol();
        for (int i = 0; i < boardSize * boardSize; i++) {
            int r = i / boardSize, c = i % boardSize;
            if (!board.isCellEmpty(r, c)) continue;
            board.setCell(r, c, oppSym);
            boolean oppWins = checkWin(board, oppSym, boardSize);
            board.setCell(r, c, null);
            if (oppWins) return String.valueOf(i + 1);
        }
        // Random
        List<Integer> empties = new ArrayList<>();
        for (int i = 0; i < boardSize * boardSize; i++)
            if (board.isCellEmpty(i / boardSize, i % boardSize)) empties.add(i + 1);
        return empties.isEmpty() ? null : String.valueOf(empties.get(rand.nextInt(empties.size())));
    }
}
