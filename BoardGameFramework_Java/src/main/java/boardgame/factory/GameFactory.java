package boardgame.factory;

import boardgame.core.IGame;
import boardgame.games.*;

/** Factory Method pattern: creates game instances by type name. */
public class GameFactory {

    public static IGame createGame(String gameType, int boardSize) {
        switch (gameType.toLowerCase()) {
            case "tictactoe": case "1": {
                TicTacToeGame g = new TicTacToeGame();
                g.setBoardSize(boardSize);
                return g;
            }
            case "numericaltictactoe": case "2": {
                NumericalTicTacToeGame g = new NumericalTicTacToeGame();
                g.setBoardSize(boardSize);
                return g;
            }
            case "notakto": case "3":
                return new NotaktoGame();
            case "gomoku": case "4": {
                GomokuGame g = new GomokuGame();
                g.setBoardSize(boardSize);
                return g;
            }
            case "connectfour": case "5":
                return new ConnectFourGame();
            default:
                throw new IllegalArgumentException("Unknown game type: " + gameType);
        }
    }

    public static IGame createGame(String gameType) {
        return createGame(gameType, 3);
    }

    public static String[] getGameNames() {
        return new String[]{
            "TicTacToe",
            "NumericalTicTacToe",
            "Notakto",
            "Gomoku",
            "ConnectFour"
        };
    }
}
