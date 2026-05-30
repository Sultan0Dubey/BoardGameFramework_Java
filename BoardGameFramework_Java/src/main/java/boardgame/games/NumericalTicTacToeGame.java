package boardgame.games;

import boardgame.core.*;
import boardgame.players.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class NumericalTicTacToeGame extends AbstractGame {

    private Board board;
    private int boardSize = 3;
    private int winSum;
    private Set<Integer> p1Available = new HashSet<>();
    private Set<Integer> p2Available = new HashSet<>();

    @Override
    public String getGameType() { return "NumericalTicTacToe"; }

    public void setBoardSize(int size) { this.boardSize = size; }

    @Override
    protected void initializeBoard() {
        board = new Board(boardSize, boardSize);
        winSum = boardSize * (boardSize * boardSize + 1) / 2;
        p1Available = IntStream.rangeClosed(1, boardSize * boardSize)
                .filter(x -> x % 2 == 1).boxed().collect(Collectors.toCollection(HashSet::new));
        p2Available = IntStream.rangeClosed(1, boardSize * boardSize)
                .filter(x -> x % 2 == 0).boxed().collect(Collectors.toCollection(HashSet::new));
    }

    @Override
    protected Move parseMove(String input, String[] errorMessage) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 2) {
            errorMessage[0] = "Enter: <position> <number>  e.g. '5 3'";
            return null;
        }
        int pos, num;
        try { pos = Integer.parseInt(parts[0]); num = Integer.parseInt(parts[1]); }
        catch (NumberFormatException e) { errorMessage[0] = "Enter: <position> <number>  e.g. '5 3'"; return null; }
        if (pos < 1 || pos > boardSize * boardSize) {
            errorMessage[0] = "Position must be 1-" + (boardSize * boardSize) + ".";
            return null;
        }
        errorMessage[0] = "";
        pos--;
        return new Move(pos / boardSize, pos % boardSize, String.valueOf(num), 0, currentPlayerIndex);
    }

    @Override
    protected boolean isValidMove(Move move, String[] errorMessage) {
        if (!board.isCellEmpty(move.getRow(), move.getCol())) {
            errorMessage[0] = "Cell already occupied."; return false;
        }
        int num = Integer.parseInt(move.getValue());
        boolean isOdd = num % 2 == 1;
        boolean p1Turn = currentPlayerIndex == 0;
        if (p1Turn && !isOdd) { errorMessage[0] = "Player 1 must use odd numbers."; return false; }
        if (!p1Turn && isOdd) { errorMessage[0] = "Player 2 must use even numbers."; return false; }
        Set<Integer> available = p1Turn ? p1Available : p2Available;
        if (!available.contains(num)) { errorMessage[0] = "Number " + num + " already used."; return false; }
        errorMessage[0] = "";
        return true;
    }

    @Override
    protected void applyMove(Move move) {
        board.setCell(move.getRow(), move.getCol(), move.getValue());
        int num = Integer.parseInt(move.getValue());
        if (currentPlayerIndex == 0) p1Available.remove(num);
        else p2Available.remove(num);
    }

    @Override
    protected GameResult checkGameOver(Move lastMove) {
        if (checkLineSumWin()) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.WIN);
            r.setWinnerName(players[currentPlayerIndex].getName());
            r.setMessage(players[currentPlayerIndex].getName() + " wins with sum " + winSum + "!");
            return r;
        }
        if (board.isFull()) {
            GameResult r = new GameResult();
            r.setStatus(GameStatus.DRAW);
            r.setMessage("Draw! Board full.");
            return r;
        }
        return new GameResult();
    }

    private boolean checkLineSumWin() {
        int n = boardSize;
        // Rows
        for (int r = 0; r < n; r++) {
            int sum = 0; boolean full = true;
            for (int c = 0; c < n; c++) {
                String v = board.getCell(r, c);
                if (v == null) { full = false; break; }
                sum += Integer.parseInt(v);
            }
            if (full && sum == winSum) return true;
        }
        // Cols
        for (int c = 0; c < n; c++) {
            int sum = 0; boolean full = true;
            for (int r = 0; r < n; r++) {
                String v = board.getCell(r, c);
                if (v == null) { full = false; break; }
                sum += Integer.parseInt(v);
            }
            if (full && sum == winSum) return true;
        }
        // Main diagonal
        { int sum = 0; boolean full = true;
          for (int i = 0; i < n; i++) { String v = board.getCell(i, i); if (v == null) { full = false; break; } sum += Integer.parseInt(v); }
          if (full && sum == winSum) return true; }
        // Anti diagonal
        { int sum = 0; boolean full = true;
          for (int i = 0; i < n; i++) { String v = board.getCell(i, n - 1 - i); if (v == null) { full = false; break; } sum += Integer.parseInt(v); }
          if (full && sum == winSum) return true; }
        return false;
    }

    @Override
    protected BoardSnapshot takeSnapshot() {
        List<String> cells = new ArrayList<>();
        for (String c : board.flatten()) cells.add(c);
        cells.add(p1Available.stream().map(String::valueOf).collect(Collectors.joining(",")));
        cells.add(p2Available.stream().map(String::valueOf).collect(Collectors.joining(",")));
        return new BoardSnapshot(cells.toArray(new String[0]), currentPlayerIndex);
    }

    @Override
    protected void restoreSnapshot(BoardSnapshot snapshot) {
        int boardCells = boardSize * boardSize;
        String[] all = snapshot.getCells();
        String[] boardPart = new String[boardCells];
        System.arraycopy(all, 0, boardPart, 0, boardCells);
        board.unflatten(boardPart);
        p1Available = parseNumberSet(all[boardCells]);
        p2Available = parseNumberSet(all[boardCells + 1]);
        currentPlayerIndex = snapshot.getPlayerIndex();
        result = new GameResult();
    }

    private Set<Integer> parseNumberSet(String s) {
        Set<Integer> set = new HashSet<>();
        if (s != null && !s.isEmpty()) {
            for (String part : s.split(",")) {
                if (!part.isEmpty()) set.add(Integer.parseInt(part));
            }
        }
        return set;
    }

    @Override
    public void displayBoard() {
        System.out.println();
        System.out.println("  Win target sum: " + winSum);
        System.out.println("  P1 (odd) available: " + p1Available.stream().sorted().collect(Collectors.toList()));
        System.out.println("  P2 (even) available: " + p2Available.stream().sorted().collect(Collectors.toList()));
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
        System.out.println("=== Numerical Tic-Tac-Toe Help ===");
        System.out.println("Enter: <position> <number>   e.g. '5 3'");
        System.out.println("Positions: 1 = top-left, counted left-to-right, top-to-bottom.");
        System.out.println("Player 1 uses ODD numbers, Player 2 uses EVEN numbers.");
        System.out.println("First to make a line summing to " + winSum + " wins.");
        System.out.println("Commands: [pos num] | save | load | undo | redo | help | quit");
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
        BoardSnapshot snap = takeSnapshot();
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
        boardSize = state.getBoardRows();
        board = new Board(boardSize, boardSize);
        winSum = boardSize * (boardSize * boardSize + 1) / 2;
        BoardSnapshot snap = new BoardSnapshot(state.getBoardCells().toArray(new String[0]), state.getCurrentPlayerIndex());
        restoreSnapshot(snap);
        loadStackFromList(state.getUndoStack(), undoStack);
        loadStackFromList(state.getRedoStack(), redoStack);
    }

    @Override
    public String getComputerMoveInput() {
        Random rand = new Random();
        Set<Integer> available = currentPlayerIndex == 0 ? p1Available : p2Available;
        for (int num : available) {
            for (int i = 0; i < boardSize * boardSize; i++) {
                int r = i / boardSize, c = i % boardSize;
                if (!board.isCellEmpty(r, c)) continue;
                board.setCell(r, c, String.valueOf(num));
                boolean wins = checkLineSumWin();
                board.setCell(r, c, null);
                if (wins) return (i + 1) + " " + num;
            }
        }
        List<Integer> empties = new ArrayList<>();
        for (int i = 0; i < boardSize * boardSize; i++)
            if (board.isCellEmpty(i / boardSize, i % boardSize)) empties.add(i + 1);
        if (empties.isEmpty() || available.isEmpty()) return null;
        int pos = empties.get(rand.nextInt(empties.size()));
        int num = available.stream().skip(rand.nextInt(available.size())).findFirst().orElse(-1);
        return num == -1 ? null : pos + " " + num;
    }
}
