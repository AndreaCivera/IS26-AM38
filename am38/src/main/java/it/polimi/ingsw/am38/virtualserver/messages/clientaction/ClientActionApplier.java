package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.utilities.CardCatalog;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.IConnectionHandler;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class ClientActionApplier implements Consumer<ClientMessage> {

    private final Map<Class<?>, IHandleRequestMethod<?>> handlers = new HashMap<>();

    private final IControllerToTurnMachine controller;
    private final IConnectionHandler connectionHandler;

    public ClientActionApplier(IControllerToTurnMachine controller, IConnectionHandler connectionHandler) {

        this.controller = controller;
        this.connectionHandler = connectionHandler;

        handlers.put(
                AddPlayerRequest.class,
                (IHandleRequestMethod<AddPlayerRequest>) this::accept
        );

        handlers.put(
                ChooseCardRequest.class,
                (IHandleRequestMethod<ChooseCardRequest>) this::accept
        );


        handlers.put(
                ReadyToPlayRequest.class,
                (IHandleRequestMethod<ReadyToPlayRequest>) this::accept
        );

        handlers.put(
                SetPositionRequest.class,
                (IHandleRequestMethod<SetPositionRequest>) this::accept
        );
    }
    private void accept(AddPlayerRequest message) {

        controller.addPlayer(message.getColor(), message.getPlayerName());
    };

    private void accept(ChooseCardRequest message) {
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

    private void accept(ReadyToPlayRequest message){
        connectionHandler.acceptPlayer(message.getTotem());
    }

    private void accept(SetPositionRequest message) {
        controller.setPosition(message.getTotem(), message.getPosition());
    }


    @SuppressWarnings("unchecked")
    @Override
    public void accept(ClientMessage message) {

        IHandleRequestMethod<ClientMessage> handler =
                (IHandleRequestMethod<ClientMessage>)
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
