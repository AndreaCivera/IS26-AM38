package it.polimi.ingsw.am38.guiTom.Settings;

import it.polimi.ingsw.am38.guiTom.GameView;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SettingsView implements GameView {

    private final StackPane root;

    public SettingsView(SettingsController controller) {

        // =========================
        // ROOT
        // =========================
        root = new StackPane();

        // =========================
        // BACKGROUND IMAGE
        // =========================
        Image img = new Image(
                getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/images/sfondoSettings.jpg"
                )
        );

        ImageView background = new ImageView(img);

        background.setPreserveRatio(true);

        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        // =========================
        // CONTENT
        // =========================
        Label title = new Label("Impostazioni");
        title.getStyleClass().add("settings-title");

        Label volLabel = new Label("Volume Audio");
        volLabel.getStyleClass().add("settings-label");

        Slider volumeSlider = new Slider(0, 100, 50);
        volumeSlider.setMaxWidth(300);

        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            controller.changeVolume(newVal.doubleValue());
        });

        Button backButton = new Button("Torna al Menu");
        backButton.setId("back-button");
        backButton.setOnAction(e -> controller.backToMenu());

        VBox content = new VBox(
                25,
                title,
                volLabel,
                volumeSlider,
                backButton
        );

        content.setAlignment(Pos.CENTER);

        // =========================
        // CENTER BOX
        // =========================
        StackPane settingsBox = new StackPane(content);

        settingsBox.setPrefSize(500, 500);
        settingsBox.setMaxSize(500, 500);

        settingsBox.setAlignment(Pos.CENTER);
        settingsBox.getStyleClass().add("settings-panel");

        // =========================
        // STACK ORDER
        // =========================
        root.getChildren().addAll(
                background,
                settingsBox
        );

        StackPane.setAlignment(settingsBox, Pos.CENTER);

        // =========================
        // CSS
        // =========================
        root.getStylesheets().add(
                getClass()
                        .getResource("/it/polimi/ingsw/am38/styles/SettingsStyle.css")
                        .toExternalForm()
        );
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}