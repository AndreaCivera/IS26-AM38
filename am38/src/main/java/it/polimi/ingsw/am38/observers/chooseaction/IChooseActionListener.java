package it.polimi.ingsw.am38.observers.chooseaction;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.List;

public interface IChooseActionListener {
    List<Totem> getTotemsOrder();
    void placeTotem(Totem totem, int position);
}
