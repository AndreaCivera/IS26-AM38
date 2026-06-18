module it.polimi.ingsw.am38 {

    /*
     * =========================
     * External Dependencies
     * =========================
     */
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    /*
     * =========================
     * Java Standard Modules
     * =========================
     */
    requires java.desktop;
    requires java.rmi;
    requires java.sql;
    requires java.xml;

    /*
     * =========================
     * Core Package
     * =========================
     */
    exports it.polimi.ingsw.am38;

    /*
     * =========================
     * Client & GUI
     * =========================
     */
    exports it.polimi.ingsw.am38.client;
    exports it.polimi.ingsw.am38.client.view;
    exports it.polimi.ingsw.am38.client.view.gui;
    exports it.polimi.ingsw.am38.client.view.gui.lobbydetails;
    exports it.polimi.ingsw.am38.client.view.gui.boardGame.testing;
    exports it.polimi.ingsw.am38.client.view.gui.observablemodel;
    exports it.polimi.ingsw.am38.client.view.gui.observableNotification;
    exports it.polimi.ingsw.am38.client.view.cli.input;

    /*
     * =========================
     * Networking
     * =========================
     */
    exports it.polimi.ingsw.am38.network;
    exports it.polimi.ingsw.am38.network.api;
    exports it.polimi.ingsw.am38.network.message;
    exports it.polimi.ingsw.am38.network.servermessage;
    exports it.polimi.ingsw.am38.network.servermessage.messsageutils;
    exports it.polimi.ingsw.am38.network.server;
    exports it.polimi.ingsw.am38.network.server.rmi;
    exports it.polimi.ingsw.am38.network.gamevent.event;
    exports it.polimi.ingsw.am38.network.update;

    exports it.polimi.ingsw.am38.client.network.api;
    exports it.polimi.ingsw.am38.client.network.virtualmodel;
    exports it.polimi.ingsw.am38.client.network.connection;

    /*
     * =========================
     * Model
     * =========================
     */
    exports it.polimi.ingsw.am38.model.API;
    exports it.polimi.ingsw.am38.model.gamestate;
    exports it.polimi.ingsw.am38.model.turnmachine;

    exports it.polimi.ingsw.am38.model.card;
    exports it.polimi.ingsw.am38.model.card.characters;
    exports it.polimi.ingsw.am38.model.card.buildings;
    exports it.polimi.ingsw.am38.model.card.buildings.ondraw;
    exports it.polimi.ingsw.am38.model.card.buildings.onendgame;
    exports it.polimi.ingsw.am38.model.card.buildings.onevent;

    exports it.polimi.ingsw.am38.model.board.cardOnBoard;
    exports it.polimi.ingsw.am38.model.board.playerHand;
    exports it.polimi.ingsw.am38.model.board.biddingTrail;

    exports it.polimi.ingsw.am38.model.observers.event;
    exports it.polimi.ingsw.am38.model.observers.playerturn;
    exports it.polimi.ingsw.am38.model.observers.endgame.scoringresults;
    exports it.polimi.ingsw.am38.model.card.events;

    /*
     * =========================
     * DTO & Exceptions
     * =========================
     */
    exports it.polimi.ingsw.am38.DTO;
    exports it.polimi.ingsw.am38.exceptions;

    /*
     * =========================
     * Database & Utils
     * =========================
     */
    exports it.polimi.ingsw.am38.database;
    exports it.polimi.ingsw.am38.utlis;

    /*
     * =========================
     * JavaFX Reflection (FXML)
     * =========================
     */
    opens it.polimi.ingsw.am38.client.view.gui to javafx.fxml;
    opens it.polimi.ingsw.am38.client.view.gui.lobbydetails to javafx.fxml;

    /*
     * =========================
     * Jackson Reflection - Network
     * =========================
     */
    opens it.polimi.ingsw.am38.network to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.message to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.servermessage.messsageutils to com.fasterxml.jackson.databind;

    /*
     * =========================
     * Jackson Reflection - Model
     * =========================
     */
    opens it.polimi.ingsw.am38.model.gamestate to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.card to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.turnmachine to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.model.board.playerHand to com.fasterxml.jackson.databind;

    /*
     * =========================
     * Jackson Reflection - Client Network
     * =========================
     */
    opens it.polimi.ingsw.am38.client.network.virtualmodel to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.rmi to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.socket to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.handlemessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.reconnection to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.ping to com.fasterxml.jackson.databind;

    /*
     * =========================
     * Jackson Reflection - DTO / Exceptions / DB
     * =========================
     */
    opens it.polimi.ingsw.am38.DTO to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.exceptions to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.database to com.fasterxml.jackson.databind;
}