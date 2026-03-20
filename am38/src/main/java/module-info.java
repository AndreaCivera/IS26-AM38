module it.polimi.ingsw.am38 {
    requires javafx.controls;
    requires javafx.fxml;
    requires it.polimi.ingsw.am38;


    opens it.polimi.ingsw.am38 to javafx.fxml;
    exports it.polimi.ingsw.am38;
    exports it.polimi.ingsw.am38.card.charactercard;
    opens it.polimi.ingsw.am38.card.charactercard to javafx.fxml;
    exports it.polimi.ingsw.am38.card;
    opens it.polimi.ingsw.am38.card to javafx.fxml;
}