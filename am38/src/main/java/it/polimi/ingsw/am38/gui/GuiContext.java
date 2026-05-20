package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GuiContext extends ClientSessionContext {

    //eredito
    /*
    private final AtomicReference<VirtualGameState> virtualGameState = new AtomicReference<>();
    private final AtomicReference<Totem> totem = new AtomicReference<>();
    private final AtomicReference<String> gameName = new AtomicReference<>();
    private final AtomicBoolean running = new AtomicBoolean(true);
     */

    public GuiContext() { // concettualmente super, nota che GameContext inizializza le variabili ereditate
        super();
    }



}