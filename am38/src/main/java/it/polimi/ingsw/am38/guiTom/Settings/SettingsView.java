package it.polimi.ingsw.am38.guiTom.Settings;

import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SettingsView {

    public static Parent getLayout() {

        SettingsController settingsController = new SettingsController();

        Image image = new Image(SettingsView.class.getResourceAsStream("/it/polimi/ingsw/am38/images/mani.png"));
        ImageView imageView = new ImageView(image);
        imageView.getStyleClass().add("background");

        Label titleLabel = new Label("SETTINGS");
        titleLabel.getStyleClass().add("settings-title");

        Slider musicSlider = new Slider(0, 100, 50);
        musicSlider.setMaxWidth(200);

        Slider sfxSlider = new Slider(0, 100, 70);
        sfxSlider.setMaxWidth(200);

        Button backButton = new Button("Back to Menu");
        backButton.getStyleClass().add("button");
        backButton.setId("back-button");
        backButton.setOnAction(event -> settingsController.handleBack());

        VBox settingsPanel = new VBox(20);
        settingsPanel.setAlignment(Pos.CENTER);
        settingsPanel.setMaxWidth(400);
        settingsPanel.setMaxHeight(400);
        settingsPanel.setPadding(new Insets(30));
        settingsPanel.getStyleClass().add("settings-panel");

        Label musicLabel = new Label("Music Volume");
        musicLabel.getStyleClass().add("settings-label");

        Label sfxLabel = new Label("SFX Volume");
        sfxLabel.getStyleClass().add("settings-label");

        settingsPanel.getChildren().addAll(titleLabel, musicLabel, musicSlider, sfxLabel, sfxSlider, backButton);
        StackPane root = new StackPane(imageView, settingsPanel);

        root.getStylesheets().add(
                MainMenuView.class.getResource("/it/polimi/ingsw/am38/styles/SettingsStyle.css").toExternalForm()
        );

        return root;

    }
}