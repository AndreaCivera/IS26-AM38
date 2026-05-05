package it.polimi.ingsw.am38.guiTom.Menu;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;


public class MainMenuView {

    public static Scene getScene() {

        MainMenuController controller = new MainMenuController();

        Button playButton = new Button("PlayGame");
        playButton.getStyleClass().add("button");

        Button settingsBotton = new Button("Settings");
        settingsBotton.getStyleClass().add("button");
        settingsBotton.setOnAction(event -> controller.handleSettings());

        Button creditsButton = new Button("Credits");
        creditsButton.getStyleClass().add("button");

        VBox leftMenu = new VBox(playButton, settingsBotton, creditsButton);
        leftMenu.setAlignment(Pos.CENTER_LEFT);
        leftMenu.setSpacing(40);

        playButton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));
        settingsBotton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));
        creditsButton.prefWidthProperty().bind(leftMenu.widthProperty().multiply(0.3));

        Image image = new Image(MainMenuView.class.getResourceAsStream("/it/polimi/ingsw/am38/images/passatoFuturo.jpeg"));
        ImageView imageView = new ImageView(image);

        StackPane background = new StackPane(imageView, leftMenu);
        background.getStyleClass().add("background");

        Scene scene = new Scene(background, 500, 500);


        scene.getStylesheets().add(
                MainMenuView.class.getResource("/it/polimi/ingsw/am38/styles/MainMenuStyle.css").toExternalForm()
        );
        return scene;
    }




}
