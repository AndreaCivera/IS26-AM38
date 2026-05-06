package it.polimi.ingsw.am38.guiTom.Menu;

import javafx.geometry.Insets; // Aggiungi questo import se usi il padding
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainMenuView {

    public static Parent getLayout() {

        MainMenuController controller = new MainMenuController();

        Button playButton = new Button("PlayGame");
        playButton.getStyleClass().add("button");
        playButton.setId("play-button");

        Button settingsBotton = new Button("Settings");
        settingsBotton.getStyleClass().add("button");
        settingsBotton.setOnAction(event -> controller.handleSettings());
        settingsBotton.setId("settings-button");

        Button shamanButton = new Button("I sogni dello sciamano");
        shamanButton.getStyleClass().add("button");
        shamanButton.setId("delirium-button");
        shamanButton.setOnAction(event -> controller.handleShamanDelirium());


        Button creditsButton = new Button("Credits");
        creditsButton.getStyleClass().add("button");
        creditsButton.setId("credits-button");

        VBox leftMenu = new VBox(playButton, settingsBotton, shamanButton, creditsButton);
        leftMenu.setAlignment(Pos.CENTER_LEFT);
        leftMenu.setSpacing(40);

        leftMenu.setPadding(new Insets(0, 0, 0, 30));

        playButton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));
        settingsBotton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));
        shamanButton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));
        creditsButton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));

        Image image = new Image(MainMenuView.class.getResourceAsStream("/it/polimi/ingsw/am38/images/passatoFuturo.png"));
        ImageView imageView = new ImageView(image);

        leftMenu.setMaxWidth(image.getWidth());
        leftMenu.setMaxHeight(image.getHeight());

        StackPane background = new StackPane(imageView, leftMenu);
        background.getStyleClass().add("background");

        background.getStylesheets().add(
                MainMenuView.class.getResource("/it/polimi/ingsw/am38/styles/MainMenuStyle.css").toExternalForm()
        );

        return background;
    }
}