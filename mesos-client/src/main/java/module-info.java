module it.polimi.ingsw.am38.client {

    requires it.polimi.ingsw.am38.common;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.logging;

    exports it.polimi.ingsw.am38.client;
    exports it.polimi.ingsw.am38.client.exceptions;
    exports it.polimi.ingsw.am38.client.view;
    exports it.polimi.ingsw.am38.client.view.gui;
    exports it.polimi.ingsw.am38.client.view.gui.lobbydetails;
    exports it.polimi.ingsw.am38.client.view.gui.boardGame.testing;
    exports it.polimi.ingsw.am38.client.view.gui.observablemodel;
    exports it.polimi.ingsw.am38.client.view.gui.observableNotification;
    exports it.polimi.ingsw.am38.client.view.cli.input;
    exports it.polimi.ingsw.am38.client.network.api;
    exports it.polimi.ingsw.am38.client.network.virtualmodel;
    exports it.polimi.ingsw.am38.client.network.connection;

    /* JavaFX Reflection */
    opens it.polimi.ingsw.am38.client.view.gui to javafx.fxml, javafx.graphics;
    opens it.polimi.ingsw.am38.client.view.gui.lobbydetails to javafx.fxml;

    /* Jackson Reflection */
    opens it.polimi.ingsw.am38.client.network.virtualmodel to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.rmi to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.socket to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.handlemessage to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.reconnection to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.client.network.ping to com.fasterxml.jackson.databind;
}
