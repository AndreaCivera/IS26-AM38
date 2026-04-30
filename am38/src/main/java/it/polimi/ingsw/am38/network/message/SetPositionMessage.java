package it.polimi.ingsw.am38.network.message;

public class SetPositionMessage extends ClientMessage{
    private final Integer position;

    public SetPositionMessage( Integer position) {
        this.position = position;
    }

    public Integer getPosition() {
        return position;
    }
}
