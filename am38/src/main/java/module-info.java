module it.polimi.ingsw.am38 {

    /*
     * JavaFX
     */
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    /*
     * Jackson
     */
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    /*
     * Java standard modules
     */
    requires java.desktop;
    requires java.rmi;
    requires java.sql;
    requires java.xml;


    /*
     * Main package
     */
    exports it.polimi.ingsw.am38;


    /*
     * GUI
     */
    exports it.polimi.ingsw.am38.client;
    exports it.polimi.ingsw.am38.client.view.gui;
    exports it.polimi.ingsw.am38.client.view.gui.lobbydetails;
    exports it.polimi.ingsw.am38.client.view.gui.boardGame.testing;
    exports it.polimi.ingsw.am38.client.view.gui.observablemodel;
    exports it.polimi.ingsw.am38.client.view.gui.observableNotification;


    /*
     * Network API and messages
     */
    exports it.polimi.ingsw.am38.network;
    exports it.polimi.ingsw.am38.network.api;
    exports it.polimi.ingsw.am38.network.message;
    exports it.polimi.ingsw.am38.network.servermessage;
    exports it.polimi.ingsw.am38.network.servermessage.messsageutils;
    exports it.polimi.ingsw.am38.client.network.api;

    /*
     * RMI
     */
    exports it.polimi.ingsw.am38.network.server.rmi;


    /*
     * DTO and exceptions
     */
    exports it.polimi.ingsw.am38.DTO;
    exports it.polimi.ingsw.am38.exceptions;


    /*
     * Client virtual model
     */
    exports it.polimi.ingsw.am38.client.network.virtualmodel;


    /*
     * Model
     */
    exports it.polimi.ingsw.am38.model.card;
    exports it.polimi.ingsw.am38.model.card.characters;
    exports it.polimi.ingsw.am38.model.turnmachine;
    exports it.polimi.ingsw.am38.model.board.playerHand;

    /*
     * Utils
     */
    exports it.polimi.ingsw.am38.utlis;


    /*
     * Database
     */
    exports it.polimi.ingsw.am38.database;


    /*
     * JavaFX FXML reflection
     */
    opens it.polimi.ingsw.am38.client.view.gui to javafx.fxml;
    opens it.polimi.ingsw.am38.client.view.gui.lobbydetails to javafx.fxml;


    /*
     * Jackson reflection - network
     */
    opens it.polimi.ingsw.am38.network to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.message to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage.messsageutils to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.gamestate to com.fasterxml.jackson.databind;



    /*
     * Jackson reflection - DTO and exceptions
     */
    opens it.polimi.ingsw.am38.DTO to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.exceptions to com.fasterxml.jackson.databind;


    /*
     * Jackson reflection - model
     */
    opens it.polimi.ingsw.am38.model.card to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.turnmachine to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.board.playerHand to com.fasterxml.jackson.databind;


    /*
     * Jackson reflection - client network
     */
    opens it.polimi.ingsw.am38.client.network.virtualmodel to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.rmi to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.socket to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.handlemessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.reconnection to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.ping to com.fasterxml.jackson.databind;


    /*
     * Jackson reflection - database
     */
    opens it.polimi.ingsw.am38.database to com.fasterxml.jackson.databind;
}