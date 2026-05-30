package boardgame.persistence;

import boardgame.core.GameState;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** Manages save/load using the configured Strategy. */
public class SaveManager {

    private final Map<String, ISaveStrategy> strategies = new HashMap<>();

    public SaveManager() {
        strategies.put(".json", new JsonSaveStrategy());
        strategies.put(".txt", new TxtSaveStrategy());
    }

    public boolean trySave(GameState state, String filePath, String[] error) {
        try {
            String ext = getExtension(filePath).toLowerCase();
            ISaveStrategy strategy = strategies.get(ext);
            if (strategy == null) {
                error[0] = "Unsupported format '" + ext + "'. Use: .json or .txt";
                return false;
            }
            File file = new File(filePath);
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            strategy.save(state, filePath);
            error[0] = "";
            return true;
        } catch (Exception ex) {
            error[0] = ex.getMessage();
            return false;
        }
    }

    public boolean tryLoad(String filePath, GameState[] stateOut, String[] error) {
        stateOut[0] = null;
        try {
            File file = new File(filePath);
            if (!file.exists()) { error[0] = "File not found: " + filePath; return false; }
            String ext = getExtension(filePath).toLowerCase();
            ISaveStrategy strategy = strategies.get(ext);
            if (strategy == null) { error[0] = "Unsupported format '" + ext + "'."; return false; }
            stateOut[0] = strategy.load(filePath);
            error[0] = "";
            return true;
        } catch (Exception ex) {
            error[0] = ex.getMessage();
            return false;
        }
    }

    private static String getExtension(String filePath) {
        int dot = filePath.lastIndexOf('.');
        return dot >= 0 ? filePath.substring(dot) : "";
    }
}
