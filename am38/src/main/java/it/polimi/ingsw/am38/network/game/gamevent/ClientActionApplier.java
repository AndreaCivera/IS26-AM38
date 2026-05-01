package it.polimi.ingsw.am38.network.game.gamevent;

import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.game.gamevent.event.GameEvent;
import it.polimi.ingsw.am38.network.game.gamevent.event.PlayerDisconnected;
import it.polimi.ingsw.am38.network.game.gamevent.event.SetPosition;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.IMessageReceiver;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.turnmachine.TurnMachine;
import it.polimi.ingsw.am38.utilities.CardCatalog;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.event.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientActionApplier implements IMessageReceiver{
    private final Map<Class<?>, IHandleRequestMethod<?>> handlers = new HashMap<>();

    private final IControllerToTurnMachine controller;

    private final SessionManager sessionManager;

    public ClientActionApplier(IVirtualView iVirtualView, SessionManager sessionManager) {
        this.controller = new TurnMachine(iVirtualView);
        this.sessionManager = sessionManager;
        handlers.put(
                ChooseCard.class,
                (IHandleRequestMethod<ChooseCard>) this::handle
        );

        handlers.put(
                SetPosition.class,
                (IHandleRequestMethod<SetPosition>) this::handle
        );

        handlers.put(
                PlayerDisconnected.class,
                (IHandleRequestMethod<PlayerDisconnected>) this::handle
        );
    }

    private void handle(ChooseCard message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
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

    private void handle(SetPosition message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
        controller.setPosition(message.getTotem(), message.getPosition());
    }


    private void handle(PlayerDisconnected event){
        controller.playerDisconnected(event.getTotem());
    }

    @SuppressWarnings("unchecked")
    public void handle(GameEvent message) throws GameException {
            IHandleRequestMethod<GameEvent> handler =
                    (IHandleRequestMethod<GameEvent>)
                            handlers.get(message.getClass());

            if (handler == null) {
                throw new IllegalArgumentException(
                        "No handler registered for message type: "
                                + message.getClass().getSimpleName()
                );
            }

            handler.handle(message);
    }

    @Override
    public void startGame(GameConfiguration gameConfiguration) {
        controller.startGame(gameConfiguration);
    }

}
