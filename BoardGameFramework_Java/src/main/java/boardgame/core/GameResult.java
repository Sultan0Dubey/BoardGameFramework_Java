package boardgame.core;

public class GameResult {
    private GameStatus status = GameStatus.IN_PROGRESS;
    private String winnerName;
    private String message = "";

    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) { this.status = status; }

    public String getWinnerName() { return winnerName; }
    public void setWinnerName(String winnerName) { this.winnerName = winnerName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
