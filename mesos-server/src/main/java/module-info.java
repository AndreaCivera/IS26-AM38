module it.polimi.ingsw.am38.server {

    requires it.polimi.ingsw.am38.common;
    requires it.polimi.ingsw.am38.persistence;
    requires java.logging;

    exports it.polimi.ingsw.am38.network.server;
    exports it.polimi.ingsw.am38.network.server.rmi;
    exports it.polimi.ingsw.am38.network.connection;
    exports it.polimi.ingsw.am38.network.gamevent;
    exports it.polimi.ingsw.am38.network.gamevent.event;
    exports it.polimi.ingsw.am38.network.request;
    exports it.polimi.ingsw.am38.network.update;

    opens it.polimi.ingsw.am38.network.server to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.am38.network.connection to com.fasterxml.jackson.databind;
}
