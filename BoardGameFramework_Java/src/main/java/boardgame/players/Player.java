package boardgame.players;

public abstract class Player {
    private final String name;
    private String symbol;
    private final boolean isHuman;

    protected Player(String name, String symbol, boolean isHuman) {
        this.name = name;
        this.symbol = symbol;
        this.isHuman = isHuman;
    }

    public String getName() { return name; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public boolean isHuman() { return isHuman; }
}
