package it.polimi.ingsw.am38.board.playerHand;

public class Totem {
    private String color;
    private final int id;
    private final String playerName;

    public Totem(int id, String playerName) {
        this.id = id;
        this.playerName = playerName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getId() {
        return id;
    }
}
