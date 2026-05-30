package boardgame.core;

/** Generic 2D grid board. */
public class Board {
    private final String[][] cells;
    private final int rows;
    private final int cols;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new String[rows][cols];
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }

    public String getCell(int row, int col) { return cells[row][col]; }
    public void setCell(int row, int col, String value) { cells[row][col] = value; }
    public boolean isCellEmpty(int row, int col) { return cells[row][col] == null; }

    public boolean isFull() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (cells[r][c] == null) return false;
        return true;
    }

    public String[] flatten() {
        String[] arr = new String[rows * cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                arr[r * cols + c] = cells[r][c];
        return arr;
    }

    public void unflatten(String[] arr) {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                cells[r][c] = arr[r * cols + c];
    }

    public void clear() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                cells[r][c] = null;
    }
}
