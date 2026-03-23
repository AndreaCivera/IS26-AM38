package it.polimi.ingsw.am38.board.playerHand;

public class Totem {
    private String color;
    private final int id;

    final PlayerHand playerHand;

    public Totem(int id, PlayerHand playerHand) {
        this.id = id;
        this.playerHand = playerHand;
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
