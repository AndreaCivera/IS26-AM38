package it.polimi.ingsw.am38.guiTom.Menu;

import it.polimi.ingsw.am38.guiTom.GameView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainMenuView implements GameView {

    private final StackPane root;

    public MainMenuView(MainMenuController controller) {

        root = new StackPane();

        Button playButton = new Button("Play");
        playButton.getStyleClass().add("button");
        playButton.setId("play-button");
        playButton.setOnAction(e-> controller.handlePlay());

        Button settingsButton = new Button("Settings");
        settingsButton.getStyleClass().add("button");
        settingsButton.setId("settings-button");
        settingsButton.setOnAction(e -> controller.handleSettings());

        Button shamanButton = new Button("Shaman's Delirium");
        shamanButton.getStyleClass().add("button");
        shamanButton.setId("delirium-button");
        shamanButton.setOnAction(e -> controller.handleShamanDelirium());

        Button creditsButton = new Button("Credits");
        creditsButton.getStyleClass().add("button");
        creditsButton.setId("credits-button");
        creditsButton.setOnAction(e -> controller.handleCredits());

        VBox buttons = new VBox(
                playButton,
                settingsButton,
                shamanButton,
                creditsButton
        );

        buttons.setAlignment(Pos.CENTER);
        buttons.setSpacing(40);

        StackPane buttonBox = new StackPane(buttons);

        buttonBox.setPrefSize(500, 500);
        buttonBox.setMinSize(500, 500);
        buttonBox.setMaxSize(500, 500);

        buttonBox.getStyleClass().add("buttonBox");


        Image img = new Image(
                getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/images/sfondoMenu.jpeg"
                )
        );

        ImageView background = new ImageView(img);
        background.setPreserveRatio(true);

        // immagine adattata alla finestra
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        StackPane imageContainer = new StackPane();

        imageContainer.getChildren().addAll(
                background,
                buttonBox
        );


        root.getChildren().add(imageContainer);

        root.getStylesheets().add(
                getClass()
                        .getResource(
                                "/it/polimi/ingsw/am38/styles/MainMenuStyle.css"
                        )
                        .toExternalForm()
        );
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}