module it.polimi.ingsw.am38 {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires junit;


    opens it.polimi.ingsw.am38 to javafx.fxml;
    exports it.polimi.ingsw.am38;
    exports it.polimi.ingsw.am38.card.charactercard;
    opens it.polimi.ingsw.am38.card.charactercard to javafx.fxml;
    exports it.polimi.ingsw.am38.card;
    opens it.polimi.ingsw.am38.card to javafx.fxml;
}