package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.network.request.IMessageReceiver;
import it.polimi.ingsw.am38.utilities.CardCatalog;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.IConnectionHandler;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientActionApplier implements IMessageReceiver{

    private final Map<Class<?>, IHandleRequestMethod<?>> handlers = new HashMap<>();

    private final IControllerToTurnMachine controller;
    private final IConnectionHandler connectionHandler;

    public ClientActionApplier(IControllerToTurnMachine controller, IConnectionHandler connectionHandler) {

        this.controller = controller;
        this.connectionHandler = connectionHandler;

        handlers.put(
                AddPlayerRequest.class,
                (IHandleRequestMethod<AddPlayerRequest>) this::handle
        );

        handlers.put(
                ChooseCardRequest.class,
                (IHandleRequestMethod<ChooseCardRequest>) this::handle
        );


        handlers.put(
                ReadyToPlayRequest.class,
                (IHandleRequestMethod<ReadyToPlayRequest>) this::handle
        );

        handlers.put(
                SetPositionRequest.class,
                (IHandleRequestMethod<SetPositionRequest>) this::handle
        );
    }
    private void handle(AddPlayerRequest message) {

        controller.addPlayer(message.getColor(), message.getPlayerName());
    };

    private void handle(ChooseCardRequest message) {
        List<CardId> cardIds = message.getCardIds();
        List<Characters> selectedCharacters = new ArrayList<>();
        List<Building>  selectedBuildings = new ArrayList<>();

        for (CardId cardId : cardIds) {
            Card card = CardCatalog.get(cardId);
            if(card instanceof Building){
                selectedBuildings.add((Building) card);
            }
            else if (card instanceof Characters){
                selectedCharacters.add((Characters) card);
            }
        }
        controller.chooseCard(selectedCharacters, selectedBuildings, message.getTotem());
    }

    private void handle(ReadyToPlayRequest message){
        connectionHandler.acceptPlayer(message.getTotem());
    }

    private void handle(SetPositionRequest message) {
        controller.setPosition(message.getTotem(), message.getPosition());
    }


    @SuppressWarnings("unchecked")
    public void handle(ClientGameMessage message) {

        IHandleRequestMethod<ClientGameMessage> handler =
                (IHandleRequestMethod<ClientGameMessage>)
                        handlers.get(message.getClass());

        if (handler == null) {
            throw new IllegalArgumentException(
                    "No handler registered for message type: "
                            + message.getClass().getSimpleName()
            );
        }

        handler.handle(message);
    }

}
