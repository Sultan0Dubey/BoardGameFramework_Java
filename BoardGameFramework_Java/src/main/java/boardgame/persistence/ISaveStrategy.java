package boardgame.persistence;

import boardgame.core.GameState;

/** Strategy pattern: interchangeable save/load formats. */
public interface ISaveStrategy {
    String getFileExtension();
    void save(GameState state, String filePath) throws Exception;
    GameState load(String filePath) throws Exception;
}
