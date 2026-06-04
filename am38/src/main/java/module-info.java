module it.polimi.ingsw.am38 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.datatype.jsr310;

    requires java.xml;
    requires java.sql;
    requires java.rmi;
    requires java.desktop;

    exports it.polimi.ingsw.am38;
    exports it.polimi.ingsw.am38.client.view.gui;
    exports it.polimi.ingsw.am38.client.view.gui.lobbydetails;
    exports it.polimi.ingsw.am38.client.view.gui.boardGame.testing;

    exports it.polimi.ingsw.am38.network.api;
    exports it.polimi.ingsw.am38.network.message;
    exports it.polimi.ingsw.am38.network.servermessage;
    exports it.polimi.ingsw.am38.network.servermessage.messsageutils;
    exports it.polimi.ingsw.am38.network.game;
    exports it.polimi.ingsw.am38.model.card.characters;

    exports it.polimi.ingsw.am38.DTO;
    exports it.polimi.ingsw.am38.exceptions;

    exports it.polimi.ingsw.am38.client.network.virtualmodel;

    exports it.polimi.ingsw.am38.model.card;
    exports it.polimi.ingsw.am38.model.turnmachine;
    exports it.polimi.ingsw.am38.model.board.playerHand;
    exports it.polimi.ingsw.am38.database;

    opens it.polimi.ingsw.am38.client.view.gui to javafx.fxml;
    opens it.polimi.ingsw.am38.client.view.gui.lobbydetails to javafx.fxml;

    opens it.polimi.ingsw.am38.network.servermessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage.messsageutils to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.message to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.game to com.fasterxml.jackson.databind;

    opens it.polimi.ingsw.am38.DTO to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.exceptions to com.fasterxml.jackson.databind;

    opens it.polimi.ingsw.am38.model.card to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.turnmachine to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.board.playerHand to com.fasterxml.jackson.databind;

    opens it.polimi.ingsw.am38.client.network.virtualmodel to com.fasterxml.jackson.databind;

    opens it.polimi.ingsw.am38.client.network.rmi to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.socket to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.handlemessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.reconnection to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.ping to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.database to com.fasterxml.jackson.databind;
}