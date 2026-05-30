package boardgame.persistence;

import boardgame.core.GameState;
import boardgame.core.SnapshotRecord;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/** Plain-text save/load. Human-readable key=value format. */
public class TxtSaveStrategy implements ISaveStrategy {

    @Override
    public String getFileExtension() { return ".txt"; }

    @Override
    public void save(GameState state, String filePath) throws Exception {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("GameType=" + state.getGameType());
            pw.println("BoardRows=" + state.getBoardRows());
            pw.println("BoardCols=" + state.getBoardCols());
            pw.println("Player1Name=" + state.getPlayer1Name());
            pw.println("Player2Name=" + state.getPlayer2Name());
            pw.println("Player1IsHuman=" + state.isPlayer1IsHuman());
            pw.println("Player2IsHuman=" + state.isPlayer2IsHuman());
            pw.println("CurrentPlayerIndex=" + state.getCurrentPlayerIndex());
            pw.println("BoardCells=" + cellsToString(state.getBoardCells()));
            pw.println("UndoCount=" + state.getUndoStack().size());
            for (int i = 0; i < state.getUndoStack().size(); i++) {
                SnapshotRecord r = state.getUndoStack().get(i);
                pw.println("Undo" + i + "PI=" + r.getPlayerIndex());
                pw.println("Undo" + i + "Cells=" + cellsToString(r.getCells()));
            }
            pw.println("RedoCount=" + state.getRedoStack().size());
            for (int i = 0; i < state.getRedoStack().size(); i++) {
                SnapshotRecord r = state.getRedoStack().get(i);
                pw.println("Redo" + i + "PI=" + r.getPlayerIndex());
                pw.println("Redo" + i + "Cells=" + cellsToString(r.getCells()));
            }
            if (state.getExtraData() != null) pw.println("ExtraData=" + state.getExtraData());
        }
    }

    @Override
    public GameState load(String filePath) throws Exception {
        Map<String, String> dict = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                int eq = line.indexOf('=');
                if (eq > 0) dict.put(line.substring(0, eq).toLowerCase(), line.substring(eq + 1));
            }
        }
        GameState state = new GameState();
        state.setGameType(get(dict, "gametype"));
        state.setBoardRows(Integer.parseInt(get(dict, "boardrows", "3")));
        state.setBoardCols(Integer.parseInt(get(dict, "boardcols", "3")));
        state.setPlayer1Name(get(dict, "player1name"));
        state.setPlayer2Name(get(dict, "player2name"));
        state.setPlayer1IsHuman(Boolean.parseBoolean(get(dict, "player1ishuman", "true")));
        state.setPlayer2IsHuman(Boolean.parseBoolean(get(dict, "player2ishuman", "true")));
        state.setCurrentPlayerIndex(Integer.parseInt(get(dict, "currentplayerindex", "0")));
        state.setBoardCells(stringToCells(get(dict, "boardcells", "")));

        int undoCount = Integer.parseInt(get(dict, "undocount", "0"));
        for (int i = 0; i < undoCount; i++) {
            SnapshotRecord rec = new SnapshotRecord();
            rec.setPlayerIndex(Integer.parseInt(get(dict, "undo" + i + "pi", "0")));
            rec.setCells(stringToCells(get(dict, "undo" + i + "cells", "")));
            state.getUndoStack().add(rec);
        }
        int redoCount = Integer.parseInt(get(dict, "redocount", "0"));
        for (int i = 0; i < redoCount; i++) {
            SnapshotRecord rec = new SnapshotRecord();
            rec.setPlayerIndex(Integer.parseInt(get(dict, "redo" + i + "pi", "0")));
            rec.setCells(stringToCells(get(dict, "redo" + i + "cells", "")));
            state.getRedoStack().add(rec);
        }
        String extraData = dict.get("extradata");
        state.setExtraData(extraData);
        return state;
    }

    private static String get(Map<String, String> d, String key) { return get(d, key, ""); }
    private static String get(Map<String, String> d, String key, String def) {
        return d.getOrDefault(key.toLowerCase(), def);
    }

    private static String cellsToString(List<String> cells) {
        return cells.stream().map(c -> c == null ? "~" : c).collect(Collectors.joining("|"));
    }

    private static List<String> stringToCells(String s) {
        if (s == null || s.isEmpty()) return new ArrayList<>();
        return Arrays.stream(s.split("\\|", -1))
                .map(c -> "~".equals(c) ? null : c)
                .collect(Collectors.toList());
    }
}
