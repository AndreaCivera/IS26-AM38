module it.polimi.ingsw.am38 {
    requires javafx.controls;
    requires javafx.fxml;


    opens it.polimi.ingsw.am38 to javafx.fxml;
    exports it.polimi.ingsw.am38;
}