package boardgame.persistence;

import boardgame.core.GameState;
import boardgame.core.SnapshotRecord;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JSON save strategy using manual serialization (no external deps).
 * Writes a clean JSON file compatible with the .NET version's format.
 */
public class JsonSaveStrategy implements ISaveStrategy {

    @Override
    public String getFileExtension() { return ".json"; }

    @Override
    public void save(GameState state, String filePath) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"GameType\": ").append(jsonStr(state.getGameType())).append(",\n");
        sb.append("  \"BoardRows\": ").append(state.getBoardRows()).append(",\n");
        sb.append("  \"BoardCols\": ").append(state.getBoardCols()).append(",\n");
        sb.append("  \"Player1Name\": ").append(jsonStr(state.getPlayer1Name())).append(",\n");
        sb.append("  \"Player2Name\": ").append(jsonStr(state.getPlayer2Name())).append(",\n");
        sb.append("  \"Player1IsHuman\": ").append(state.isPlayer1IsHuman()).append(",\n");
        sb.append("  \"Player2IsHuman\": ").append(state.isPlayer2IsHuman()).append(",\n");
        sb.append("  \"CurrentPlayerIndex\": ").append(state.getCurrentPlayerIndex()).append(",\n");
        sb.append("  \"BoardCells\": ").append(jsonNullableList(state.getBoardCells())).append(",\n");
        sb.append("  \"UndoStack\": ").append(jsonSnapshotList(state.getUndoStack())).append(",\n");
        sb.append("  \"RedoStack\": ").append(jsonSnapshotList(state.getRedoStack())).append(",\n");
        sb.append("  \"ExtraData\": ").append(state.getExtraData() == null ? "null" : jsonStr(state.getExtraData())).append("\n");
        sb.append("}");
        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.print(sb);
        }
    }

    @Override
    public GameState load(String filePath) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
        }
        return parseGameState(sb.toString());
    }

    // --- Minimal JSON writer helpers ---

    private String jsonStr(String s) {
        if (s == null) return "null";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private String jsonNullableList(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i) == null ? "null" : jsonStr(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    private String jsonSnapshotList(List<SnapshotRecord> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            SnapshotRecord r = list.get(i);
            sb.append("{\"Cells\": ").append(jsonNullableList(r.getCells()))
              .append(", \"PlayerIndex\": ").append(r.getPlayerIndex()).append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    // --- Minimal JSON parser ---

    private GameState parseGameState(String json) {
        GameState state = new GameState();
        state.setGameType(extractString(json, "GameType"));
        state.setBoardRows(extractInt(json, "BoardRows"));
        state.setBoardCols(extractInt(json, "BoardCols"));
        state.setPlayer1Name(extractString(json, "Player1Name"));
        state.setPlayer2Name(extractString(json, "Player2Name"));
        state.setPlayer1IsHuman(extractBool(json, "Player1IsHuman"));
        state.setPlayer2IsHuman(extractBool(json, "Player2IsHuman"));
        state.setCurrentPlayerIndex(extractInt(json, "CurrentPlayerIndex"));
        state.setBoardCells(extractNullableList(json, "BoardCells"));
        state.setUndoStack(extractSnapshotList(json, "UndoStack"));
        state.setRedoStack(extractSnapshotList(json, "RedoStack"));
        String extra = extractString(json, "ExtraData");
        state.setExtraData(extra);
        return state;
    }

    private String extractString(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return null;
        int colon = json.indexOf(":", idx + pattern.length());
        int start = json.indexOf("\"", colon + 1);
        if (start == -1) return null;
        int end = start + 1;
        while (end < json.length()) {
            if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') break;
            end++;
        }
        return json.substring(start + 1, end);
    }

    private int extractInt(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return 0;
        int colon = json.indexOf(":", idx + pattern.length());
        int start = colon + 1;
        while (start < json.length() && !Character.isDigit(json.charAt(start)) && json.charAt(start) != '-') start++;
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) end++;
        try { return Integer.parseInt(json.substring(start, end).trim()); } catch (Exception e) { return 0; }
    }

    private boolean extractBool(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return false;
        int colon = json.indexOf(":", idx + pattern.length());
        String rest = json.substring(colon + 1).trim();
        return rest.startsWith("true");
    }

    private List<String> extractNullableList(String json, String key) {
        List<String> result = new ArrayList<>();
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return result;
        int arrStart = json.indexOf("[", idx);
        int arrEnd = findMatchingBracket(json, arrStart, '[', ']');
        if (arrStart == -1 || arrEnd == -1) return result;
        String content = json.substring(arrStart + 1, arrEnd).trim();
        if (content.isEmpty()) return result;
        parseNullableArray(content, result);
        return result;
    }

    private void parseNullableArray(String content, List<String> result) {
        int i = 0;
        while (i < content.length()) {
            while (i < content.length() && Character.isWhitespace(content.charAt(i))) i++;
            if (i >= content.length()) break;
            if (content.charAt(i) == '"') {
                int end = i + 1;
                while (end < content.length() && !(content.charAt(end) == '"' && content.charAt(end-1) != '\\')) end++;
                result.add(content.substring(i + 1, end));
                i = end + 1;
            } else if (content.startsWith("null", i)) {
                result.add(null);
                i += 4;
            } else {
                i++;
            }
            while (i < content.length() && content.charAt(i) != '"' && content.charAt(i) != 'n' && content.charAt(i) != ',') i++;
            if (i < content.length() && content.charAt(i) == ',') i++;
        }
    }

    private List<SnapshotRecord> extractSnapshotList(String json, String key) {
        List<SnapshotRecord> result = new ArrayList<>();
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return result;
        int arrStart = json.indexOf("[", idx);
        int arrEnd = findMatchingBracket(json, arrStart, '[', ']');
        if (arrStart == -1 || arrEnd == -1) return result;
        String content = json.substring(arrStart + 1, arrEnd).trim();
        if (content.isEmpty()) return result;
        int i = 0;
        while (i < content.length()) {
            int objStart = content.indexOf("{", i);
            if (objStart == -1) break;
            int objEnd = findMatchingBracket(content, objStart, '{', '}');
            if (objEnd == -1) break;
            String obj = content.substring(objStart + 1, objEnd);
            SnapshotRecord rec = new SnapshotRecord();
            rec.setCells(extractNullableList("{" + obj + "}", "Cells"));
            rec.setPlayerIndex(extractInt("{" + obj + "}", "PlayerIndex"));
            result.add(rec);
            i = objEnd + 1;
        }
        return result;
    }

    private int findMatchingBracket(String s, int start, char open, char close) {
        if (start < 0 || start >= s.length()) return -1;
        int depth = 0;
        for (int i = start; i < s.length(); i++) {
            if (s.charAt(i) == open) depth++;
            else if (s.charAt(i) == close) { depth--; if (depth == 0) return i; }
        }
        return -1;
    }
}
