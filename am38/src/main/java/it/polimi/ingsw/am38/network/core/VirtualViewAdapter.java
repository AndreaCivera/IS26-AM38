package it.polimi.ingsw.am38.network.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.network.api.IVirtualView;
import it.polimi.ingsw.am38.network.socket.client.LocalClientVirtualView;
import it.polimi.ingsw.am38.network.utility.JsonNetwork;
import it.polimi.ingsw.am38.network.wrapper.NetworkEnvelope;

public class VirtualViewAdapter implements IVirtualView {
    private LocalClientVirtualView localView;
    private ObjectMapper mapper;

    @Override
    public void updateView(String json) {
        try {
            NetworkEnvelope env = JsonNetwork.unwrap(json);
            switch (env.type()) {
                case "ALL_GAME_UPDATE" -> localView.updateView(env.payload());
                case "ROUND_ENDED_UPDATE" -> localView.updateView(env.payload());
                case "ERROR" -> localView.updateView(env.payload());
                default -> localView.updateView(json);
            }
        } catch (Exception e) {
            localView.updateView("{\"type\":\"ERROR\",\"payload\":\"Malformed message\"}");
        }
    }
}
