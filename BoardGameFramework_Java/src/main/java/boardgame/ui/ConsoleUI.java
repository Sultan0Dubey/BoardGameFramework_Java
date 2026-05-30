package boardgame.ui;

import boardgame.core.GameResult;
import boardgame.core.GameState;
import boardgame.core.IGame;
import boardgame.factory.GameFactory;
import boardgame.games.NotaktoGame;
import boardgame.persistence.SaveManager;
import boardgame.players.ComputerPlayer;
import boardgame.players.HumanPlayer;
import boardgame.players.Player;

import java.io.File;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Handles all console interaction: menus, game loop, prompts. */
public class ConsoleUI {

    private final SaveManager saveManager = new SaveManager();
    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        printBanner();
        while (true) {
            showMainMenu();
            String choice = readLine().trim();
            switch (choice) {
                case "1": startNewGame(); break;
                case "2": loadAndPlay(); break;
                case "3": System.out.println("Goodbye!"); return;
                default: printError("Invalid choice. Enter 1, 2, or 3."); break;
            }
        }
    }

    // -- Main Menu -------------------------------------------------------

    private void showMainMenu() {
        System.out.println();
        System.out.println("+=================================+");
        System.out.println("|      Board Game Framework       |");
        System.out.println("+=================================+");
        System.out.println("|  1. New Game                    |");
        System.out.println("|  2. Load Game                   |");
        System.out.println("|  3. Exit                        |");
        System.out.println("+=================================+");
        System.out.print("Choice: ");
    }

    // -- New Game Setup --------------------------------------------------

    private void startNewGame() {
        System.out.println("\n=== Select Game ===");
        String[] names = GameFactory.getGameNames();
        for (int i = 0; i < names.length; i++)
            System.out.println("  " + (i + 1) + ". " + names[i]);
        System.out.print("Choice: ");

        int idx;
        try { idx = Integer.parseInt(readLine().trim()); }
        catch (NumberFormatException e) { printError("Invalid game choice."); return; }
        if (idx < 1 || idx > 5) { printError("Invalid game choice."); return; }

        int boardSize = 3;
        if (idx == 1 || idx == 2) {
            System.out.print("Board size (e.g. 3 for 3x3, default=3): ");
            String szStr = readLine().trim();
            try {
                int sz = Integer.parseInt(szStr);
                boardSize = (sz < 2 || sz > 10) ? 3 : sz;
            } catch (NumberFormatException e) { boardSize = 3; }
        }
        if (idx == 4) {
            System.out.print("Board size for Gomoku (9-19, default=15): ");
            String szStr = readLine().trim();
            try {
                int sz = Integer.parseInt(szStr);
                boardSize = (sz < 9 || sz > 19) ? 15 : sz;
            } catch (NumberFormatException e) { boardSize = 15; }
        }

        IGame game = GameFactory.createGame(String.valueOf(idx), boardSize);

        System.out.println("\n=== Player Setup ===");
        System.out.println("  1. Human vs Human");
        System.out.println("  2. Human vs Computer");
        System.out.print("Mode: ");
        String mode = readLine().trim();

        Player p1, p2;
        if (game instanceof NotaktoGame) {
            System.out.print("Player 1 name (default=Player1): ");
            String n1 = readLine().trim(); if (n1.isEmpty()) n1 = "Player1";
            p1 = new HumanPlayer(n1, "X");
            if ("2".equals(mode)) p2 = new ComputerPlayer("X");
            else {
                System.out.print("Player 2 name (default=Player2): ");
                String n2 = readLine().trim(); if (n2.isEmpty()) n2 = "Player2";
                p2 = new HumanPlayer(n2, "X");
            }
        } else {
            System.out.print("Player 1 name (default=Player1): ");
            String n1 = readLine().trim(); if (n1.isEmpty()) n1 = "Player1";
            p1 = new HumanPlayer(n1, "X");
            if ("2".equals(mode)) p2 = new ComputerPlayer("O");
            else {
                System.out.print("Player 2 name (default=Player2): ");
                String n2 = readLine().trim(); if (n2.isEmpty()) n2 = "Player2";
                p2 = new HumanPlayer(n2, "O");
            }
        }

        game.initialize(new Player[]{p1, p2});
        playGame(game);
    }

    // -- Load Game -------------------------------------------------------

    private void loadAndPlay() {
        System.out.println("\n  Save files are stored in: " + Paths.get("").toAbsolutePath());
        listSaveFiles();
        System.out.print("  Enter save file name (e.g. save.json or save.txt): ");
        String path = readLine().trim();
        if (path.isEmpty()) { printError("No filename entered."); return; }

        GameState[] stateOut = new GameState[1];
        String[] error = {""};
        if (!saveManager.tryLoad(path, stateOut, error) || stateOut[0] == null) {
            printError("Could not load: " + error[0]);
            System.out.println("  Tip: Start a new game and type 'save' during play to create a save file.");
            return;
        }
        GameState state = stateOut[0];
        IGame game = GameFactory.createGame(state.getGameType());
        Player p1, p2;
        if ("Notakto".equals(state.getGameType())) {
            p1 = state.isPlayer1IsHuman() ? new HumanPlayer(state.getPlayer1Name(), "X") : new ComputerPlayer("X");
            p2 = state.isPlayer2IsHuman() ? new HumanPlayer(state.getPlayer2Name(), "X") : new ComputerPlayer("X");
        } else {
            p1 = state.isPlayer1IsHuman() ? new HumanPlayer(state.getPlayer1Name(), "X") : new ComputerPlayer("X");
            p2 = state.isPlayer2IsHuman() ? new HumanPlayer(state.getPlayer2Name(), "O") : new ComputerPlayer("O");
        }
        game.loadState(state, new Player[]{p1, p2});
        System.out.println("\n  Game loaded! Resuming " + state.getGameType() + "...");
        playGame(game);
    }

    // -- Game Loop -------------------------------------------------------

    private void playGame(IGame game) {
        System.out.println();
        while (!game.isGameOver()) {
            game.displayBoard();
            Player current = game.getCurrentPlayer();

            if (!current.isHuman()) {
                System.out.println("  " + current.getName() + "'s turn (thinking...)");
                String moveInput = game.getComputerMoveInput();
                if (moveInput == null) { System.out.println("Computer has no valid moves."); break; }
                System.out.println("  Computer plays: " + moveInput);
                game.tryMakeMove(moveInput, new String[]{""});
                try { Thread.sleep(600); } catch (InterruptedException ignored) {}
                continue;
            }

            System.out.println("  " + current.getName() + "'s turn [" + current.getSymbol() + "]");
            System.out.print("  > ");
            String input = readLine().trim().toLowerCase();

            String[] errMsg = {""};
            switch (input) {
                case "help": case "h": case "?":
                    game.displayHelp(); break;

                case "save":
                    doSave(game); break;

                case "load": {
                    IGame[] loaded = {null};
                    if (doLoad(loaded) && loaded[0] != null) {
                        game = loaded[0];
                        System.out.println("Game loaded successfully.");
                    }
                    break;
                }

                case "undo":
                    if (game.tryUndo(errMsg)) System.out.println("  Undo successful.");
                    else printError(errMsg[0]);
                    break;

                case "redo":
                    if (game.tryRedo(errMsg)) System.out.println("  Redo successful.");
                    else printError(errMsg[0]);
                    break;

                case "quit": case "exit": case "q":
                    System.out.println("Quitting game. Returning to main menu.");
                    return;

                default:
                    if (!game.tryMakeMove(input, errMsg)) printError(errMsg[0]);
                    break;
            }
        }

        if (game.isGameOver()) {
            game.displayBoard();
            GameResult result = game.getResult();
            System.out.println();
            System.out.println("==============================");
            System.out.println("  GAME OVER: " + result.getMessage());
            System.out.println("==============================");
            System.out.println("\n  Would you like to save the final result?");
            System.out.println("  Type a filename (e.g. result.json or result.txt) or press Enter to skip.");
            System.out.print("  > ");
            String saveInput = readLine().trim();
            if (!saveInput.isEmpty()) {
                String[] saveErr = {""};
                if (saveManager.trySave(game.getState(), saveInput, saveErr))
                    System.out.println("  Saved to: " + Paths.get(saveInput).toAbsolutePath());
                else
                    printError("Save failed: " + saveErr[0]);
            }
            System.out.println("\nPress Enter to return to main menu.");
            readLine();
        }
    }

    // -- Save Helper -----------------------------------------------------

    private void doSave(IGame game) {
        System.out.println("  Files will be saved to: " + Paths.get("").toAbsolutePath());
        System.out.print("  File name (e.g. mygame.json or mygame.txt): ");
        String path = readLine().trim();
        if (path.isEmpty()) { printError("No filename entered."); return; }
        String[] err = {""};
        if (saveManager.trySave(game.getState(), path, err))
            System.out.println("  Saved to: " + Paths.get(path).toAbsolutePath());
        else
            printError("Save failed: " + err[0]);
    }

    private boolean doLoad(IGame[] gameOut) {
        gameOut[0] = null;
        System.out.println("  Files are in: " + Paths.get("").toAbsolutePath());
        listSaveFiles();
        System.out.print("  File name to load: ");
        String path = readLine().trim();
        GameState[] stateOut = {null};
        String[] err = {""};
        if (!saveManager.tryLoad(path, stateOut, err) || stateOut[0] == null) {
            printError("Load failed: " + err[0]); return false;
        }
        GameState state = stateOut[0];
        IGame game = GameFactory.createGame(state.getGameType());
        Player p1, p2;
        if ("Notakto".equals(state.getGameType())) {
            p1 = state.isPlayer1IsHuman() ? new HumanPlayer(state.getPlayer1Name(), "X") : new ComputerPlayer("X");
            p2 = state.isPlayer2IsHuman() ? new HumanPlayer(state.getPlayer2Name(), "X") : new ComputerPlayer("X");
        } else {
            p1 = state.isPlayer1IsHuman() ? new HumanPlayer(state.getPlayer1Name(), "X") : new ComputerPlayer("X");
            p2 = state.isPlayer2IsHuman() ? new HumanPlayer(state.getPlayer2Name(), "O") : new ComputerPlayer("O");
        }
        game.loadState(state, new Player[]{p1, p2});
        gameOut[0] = game;
        return true;
    }

    private static void listSaveFiles() {
        File dir = new File(".");
        File[] saves = dir.listFiles(f -> f.isFile() && (f.getName().endsWith(".json") || f.getName().endsWith(".txt")));
        if (saves == null || saves.length == 0) {
            System.out.println("  (No save files found — start a new game and type 'save' to create one)");
        } else {
            System.out.println("  Available save files:");
            Arrays.stream(saves).map(File::getName).sorted().forEach(f -> System.out.println("    - " + f));
        }
    }

    // -- Utilities -------------------------------------------------------

    private static void printBanner() {
        System.out.println("+================================================+");
        System.out.println("|        Board Game Framework  v1.0              |");
        System.out.println("|  Tic-Tac-Toe | Numerical TTT | Notakto         |");
        System.out.println("|  Gomoku      | Connect Four                    |");
        System.out.println("+================================================+");
    }

    private static void printError(String msg) { System.out.println("  [!] " + msg); }

    private String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }
}
