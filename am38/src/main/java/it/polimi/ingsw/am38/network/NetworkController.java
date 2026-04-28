package it.polimi.ingsw.am38.network;

import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.network.core.ConnectionRegistry;

public class NetworkController {

    private final ConnectionRegistry registry;
    private final IControllerToTurnMachine gameService; // adapter verso model/app logic

    public NetworkController(ConnectionRegistry registry, IControllerToTurnMachine gameService) {
        this.registry = registry;
        this.gameService = gameService;
    }

    // chiamata da TCP/RMI transport
    public void onClientOperation(ConnectionId connectionId, ClientOperation op) {
        try {
            switch (op.type()) {
                case JOIN_GAME -> {
                    JoinResult result = gameService.join(op); // include Totem assegnato
                    registry.bindTotem(connectionId, result.totem());
                    sendAck(connectionId, result);
                }
                default -> {
                    Totem totem = registry.getByConnection(connectionId)
                            .map(ClientSession::getTotem)
                            .orElseThrow(() -> new IllegalStateException("Unbound connection"));
                    gameService.applyOperation(totem, op);
                }
            }
        } catch (Exception e) {
            sendError(connectionId, e.getMessage());
        }
    }

    // chiamata da listener del model/event bus
    public void onModelUpdate(GameUpdate update) {
        if (update.isBroadcast()) {
            // invio a tutti
            // ...
        } else {
            Totem target = update.targetTotem();
            registry.getByTotem(target).ifPresent(session -> {
                try {
                    session.getChannel().sendUpdate(update.toServerMessage());
                } catch (Exception e) {
                    registry.remove(session.getConnectionId());
                }
            });
        }
    }

    private void sendAck(ConnectionId connectionId, JoinResult result) { /* ... */ }
    private void sendError(ConnectionId connectionId, String error) { /* ... */ }
}
