module it.polimi.ingsw.am38.common {

    /* External & Standard Dependencies */
    requires transitive com.fasterxml.jackson.core;
    requires transitive com.fasterxml.jackson.databind;
    requires transitive com.fasterxml.jackson.datatype.jsr310;
    requires transitive java.rmi;

    /* Domain Service SPI */
    uses it.polimi.ingsw.am38.model.API.IGameResultSaver;

    /* Shared Protocol & DTOs */
    exports it.polimi.ingsw.am38.DTO;
    exports it.polimi.ingsw.am38.exceptions;
    exports it.polimi.ingsw.am38.utlis;
    exports it.polimi.ingsw.am38.network;
    exports it.polimi.ingsw.am38.network.api;
    exports it.polimi.ingsw.am38.network.message;
    exports it.polimi.ingsw.am38.network.servermessage;
    exports it.polimi.ingsw.am38.network.servermessage.messsageutils;

    /* Domain Model */
    exports it.polimi.ingsw.am38.model.API;
    exports it.polimi.ingsw.am38.model.gamestate;
    exports it.polimi.ingsw.am38.model.turnmachine;
    exports it.polimi.ingsw.am38.model.card;
    exports it.polimi.ingsw.am38.model.card.characters;
    exports it.polimi.ingsw.am38.model.card.events;
    exports it.polimi.ingsw.am38.model.card.buildings;
    exports it.polimi.ingsw.am38.model.card.buildings.ondraw;
    exports it.polimi.ingsw.am38.model.card.buildings.onendgame;
    exports it.polimi.ingsw.am38.model.card.buildings.onevent;
    exports it.polimi.ingsw.am38.model.card.buildings.utlis;
    exports it.polimi.ingsw.am38.model.board.biddingTrail;
    exports it.polimi.ingsw.am38.model.board.cardOnBoard;
    exports it.polimi.ingsw.am38.model.board.deck;
    exports it.polimi.ingsw.am38.model.board.playerHand;
    exports it.polimi.ingsw.am38.model.observers.endgame;
    exports it.polimi.ingsw.am38.model.observers.endgame.scoringresults;
    exports it.polimi.ingsw.am38.model.observers.event;
    exports it.polimi.ingsw.am38.model.observers.nextround;
    exports it.polimi.ingsw.am38.model.observers.playerturn;

    /* Jackson Reflection */
    opens it.polimi.ingsw.am38.DTO to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.exceptions to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.message to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage.messsageutils to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.gamestate to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.card to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.turnmachine to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.board.playerHand to com.fasterxml.jackson.databind;
}
