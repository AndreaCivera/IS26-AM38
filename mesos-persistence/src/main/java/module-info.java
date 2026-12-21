module it.polimi.ingsw.am38.persistence {

    requires transitive it.polimi.ingsw.am38.common;
    requires transitive java.sql;

    exports it.polimi.ingsw.am38.database;

    opens it.polimi.ingsw.am38.database to com.fasterxml.jackson.databind;

    provides it.polimi.ingsw.am38.model.API.IGameResultSaver
            with it.polimi.ingsw.am38.database.DatabaseGameResultSaver;
}
