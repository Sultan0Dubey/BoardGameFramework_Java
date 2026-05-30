Board Game Framework - Java Edition
=====================================
Converted from .NET 10 / C# to Java 21

GAMES INCLUDED:
  1. TicTacToe
  2. Numerical TicTacToe
  3. Notakto
  4. Gomoku
  5. Connect Four

HOW TO RUN:
  java -jar BoardGameFramework.jar

COMPILE FROM SOURCE:
  find src -name "*.java" > sources.txt
  mkdir -p out
  javac -d out -sourcepath src/main/java @sources.txt
  java -cp out Main

FEATURES (same as .NET version):
  - Human vs Human and Human vs Computer modes
  - Save/Load games (.json and .txt formats)
  - Undo / Redo
  - Computer AI for all 5 games
  - Customizable board sizes (TicTacToe, NumericalTicTacToe, Gomoku)

STRUCTURE:
  src/main/java/
    Main.java                         -- Entry point
    boardgame/core/                   -- Core engine (Board, AbstractGame, etc.)
    boardgame/games/                  -- 5 game implementations
    boardgame/factory/GameFactory.java
    boardgame/players/                -- HumanPlayer, ComputerPlayer
    boardgame/persistence/            -- Save/Load (JSON + TXT strategies)
    boardgame/ui/ConsoleUI.java       -- All console interaction
