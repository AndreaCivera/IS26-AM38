package it.polimi.ingsw.am38.board;

public class Totem {
    private String color;
    private final int id;

    public Totem(int id) {
        this.id = id;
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
