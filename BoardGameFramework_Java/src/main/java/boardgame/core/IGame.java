package boardgame.core;

import boardgame.players.Player;

/** Interface for all board games. */
public interface IGame {
    String getGameType();
    GameResult getResult();
    boolean isGameOver();

    void initialize(Player[] players);
    boolean tryMakeMove(String input, String[] errorMessage);
    boolean tryUndo(String[] errorMessage);
    boolean tryRedo(String[] errorMessage);
    void displayBoard();
    void displayHelp();
    GameState getState();
    void loadState(GameState state, Player[] players);
    Player getCurrentPlayer();
    String getComputerMoveInput();
}
