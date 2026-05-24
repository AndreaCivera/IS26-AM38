module it.polimi.ingsw.am38 {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires java.xml;
    requires java.sql;
    requires java.rmi;
    exports it.polimi.ingsw.am38.network.api;
    exports it.polimi.ingsw.am38.gui;
    requires jdk.compiler;
    requires com.fasterxml.jackson.datatype.jsr310;

    opens it.polimi.ingsw.am38 to javafx.fxml;
    exports it.polimi.ingsw.am38;
    exports it.polimi.ingsw.am38.card.characters;
    opens it.polimi.ingsw.am38.card.characters to javafx.fxml;
    exports it.polimi.ingsw.am38.card;
    opens it.polimi.ingsw.am38.card to javafx.fxml;
    exports it.polimi.ingsw.am38.turnmachine;
    opens it.polimi.ingsw.am38.turnmachine to javafx.fxml;
    exports it.polimi.ingsw.am38.network.servermessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.game to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.message to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.DTO to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.board.playerHand to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.exceptions to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.utilities to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage.messsageutils to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.rmi to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.ping to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.socket to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.handlemessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.reconnection to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.gui to javafx.graphics;

}