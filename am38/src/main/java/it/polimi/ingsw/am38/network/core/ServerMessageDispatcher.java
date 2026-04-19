package it.polimi.ingsw.am38.network.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.network.utility.JsonNetwork;
import it.polimi.ingsw.am38.network.wrapper.NetworkEnvelope;
import it.polimi.ingsw.am38.virtualserver.IConnectionHandler;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.ClientActionApplier;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.AddPlayerRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ChooseCardRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ReadyToPlayRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.SetPositionRequest;

public class ServerMessageDispatcher {
    private ClientActionApplier actionApplier;
    private ObjectMapper mapper;

    public void dispatch(String json) {
        try {
            NetworkEnvelope env = JsonNetwork.unwrap(json);
            switch (env.type()) {
                case "ADD_PLAYER_REQUEST" -> {
                    AddPlayerRequest req = JsonNetwork.payload(env, AddPlayerRequest.class);
                    actionApplier.handle(req);
                }
                case "SET_POSITION_REQUEST" -> {
                    SetPositionRequest req = JsonNetwork.payload(env, SetPositionRequest.class);
                    actionApplier.handle(req);
                }
                case "CHOOSE_CARD_REQUEST" -> {
                    ChooseCardRequest req = JsonNetwork.payload(env, ChooseCardRequest.class);
                    actionApplier.handle(req);
                }
                case "READY_TO_PLAY_REQUEST" -> {
                    ReadyToPlayRequest req = JsonNetwork.payload(env, ReadyToPlayRequest.class);
                    actionApplier.handle(req);
                }
                default -> {

                }
            }
        } catch (Exception e) {
            //TODO
        }
    }
}
