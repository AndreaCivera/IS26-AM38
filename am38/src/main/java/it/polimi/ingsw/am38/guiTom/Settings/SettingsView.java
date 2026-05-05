package it.polimi.ingsw.am38.guiTom.Settings;

import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import javafx.scene.Scene;
import it.polimi.ingsw.am38.guiTom.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;

public class SettingsView {


    public static Scene getScene() {

        // Titolo
        Label title = new Label("SETTINGS");
        title.getStyleClass().add("settings-title");

        // --- Riga Volume ---
        Label volLabel = new Label("Volume");
        volLabel.getStyleClass().add("settings-label");
        Slider volSlider = new Slider(0, 100, 50); // min, max, default
        volSlider.setPrefWidth(200);

        HBox volRow = new HBox(20, volLabel, volSlider);
        volRow.setAlignment(Pos.CENTER);

        // --- Riga Fullscreen ---
        Label screenLabel = new Label("Fullscreen");
        screenLabel.getStyleClass().add("settings-label");
        Button screenBtn = new Button("OFF"); // Poi gestirai il toggle ON/OFF
        screenBtn.setPrefWidth(80);

        HBox screenRow = new HBox(20, screenLabel, screenBtn);
        screenRow.setAlignment(Pos.CENTER);

        // --- Tasto Back ---
        Button backBtn = new Button("BACK");
        backBtn.getStyleClass().add("button");
        backBtn.setOnAction(e -> SceneManager.getInstance().switchScene(MainMenuView.getScene()));

        // Layout Principale (Colonna)
        VBox centerMenu = new VBox(30, title, volRow, screenRow, backBtn);
        centerMenu.setAlignment(Pos.CENTER);
        centerMenu.setMaxHeight(100);
        centerMenu.setMaxWidth(400); // Limita la larghezza della colonna centrale
        centerMenu.getStyleClass().add("settings-container");

        // StackPane per lo sfondo (come nel MainMenu)
        StackPane root = new StackPane(centerMenu);
        root.getStyleClass().add("background"); // Usa lo stesso sfondo del menu

        Scene scene = new Scene(root, 500, 500);
        scene.getStylesheets().add(SettingsView.class.getResource("/it/polimi/ingsw/am38/styles/SettingsStyle.css").toExternalForm());

        return scene;
    }


}