package it.polimi.ingsw.am38.board.playerHand;

public class Totem {
    private String color;   //ha senso il colore? terrei solo id oppure solo colore
    private final int id;

    public Totem(int id) {
        this.id = id;
        this.color = "magenta";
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
