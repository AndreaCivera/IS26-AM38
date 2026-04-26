module it.polimi.ingsw.am38 {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires junit;
    requires java.xml;
    requires java.sql;
    requires com.fasterxml.jackson.annotation;
    requires java.rmi;
    requires it.polimi.ingsw.am38;

    opens it.polimi.ingsw.am38 to javafx.fxml;
    exports it.polimi.ingsw.am38;
    exports it.polimi.ingsw.am38.card.characters;
    opens it.polimi.ingsw.am38.card.characters to javafx.fxml;
    exports it.polimi.ingsw.am38.card;
    opens it.polimi.ingsw.am38.card to javafx.fxml;
    exports it.polimi.ingsw.am38.turnmachine;
    opens it.polimi.ingsw.am38.turnmachine to javafx.fxml;
    exports it.polimi.ingsw.am38.network.api;
    exports it.polimi.ingsw.am38.network.request.rmi;
    exports it.polimi.ingsw.am38.network.client;
    exports it.polimi.ingsw.am38.network.server;
}