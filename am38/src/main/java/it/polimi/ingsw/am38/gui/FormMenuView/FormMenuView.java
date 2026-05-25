package it.polimi.ingsw.am38.gui.FormMenuView;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.Random;

public class FormMenuView implements GameView {

    private final StackPane root;

    public FormMenuView(FormMenuController controller) {

        root = new StackPane();

        // Sfondo
        ImageView background = new ImageView(new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/menu.jpg")
        ));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        // Overlay scuro (Stile spostato completamente nel CSS!)
        Region overlay = new Region();
        overlay.getStyleClass().add("dark-overlay");
        overlay.prefWidthProperty().bind(root.widthProperty());
        overlay.prefHeightProperty().bind(root.heightProperty());

        // Particelle (Totem)
        Pane particlesLayer = createFloatingTotems();

        // Box di Menu (Le dimensioni e i limiti ora sono gestiti nel CSS)
        VBox menuBox = new VBox(22); // Spaziatura leggermente aumentata per respirare
        menuBox.getStyleClass().add("menu-box");
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(40, 35, 40, 35));

        // Creazione Bottoni
        Button btnCreate = createButton("CREATE LOBBY");
        btnCreate.setOnAction(e -> controller.handleCreateLobby());

        Button btnJoin = createButton("JOIN LOBBY");
        btnJoin.setOnAction(e -> controller.handleJoinLobby());

        Button btnGet = createButton("GET GAMES");
        btnGet.setOnAction(e -> controller.handleGetGames());

        Button btnBack = createButton("BACK");
        btnBack.setOnAction(e -> controller.handleMenu());

        menuBox.getChildren().addAll(btnCreate, btnJoin, btnGet, btnBack);

        // Composizione Scena
        root.getChildren().addAll(background, overlay, particlesLayer, menuBox);

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/FormMenuStyle.css"
        ).toExternalForm());

        playIntro(menuBox);
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("button");
        button.setMaxWidth(Double.MAX_VALUE); // Permette al bottone di riempire la larghezza del menu-box

        // Bagliore extra all'hover (coerente con i colori dorati del CSS)
        DropShadow glow = new DropShadow(15, Color.web("#ffd79e"));

        // Animazione di zoom fluida
        ScaleTransition scale = new ScaleTransition(Duration.millis(120), button);

        button.setOnMouseEntered(e -> {
            button.setEffect(glow);
            scale.setFromX(button.getScaleX());
            scale.setFromY(button.getScaleY());
            scale.setToX(1.04);
            scale.setToY(1.04);
            scale.playFromStart();
        });

        button.setOnMouseExited(e -> {
            button.setEffect(null); // Ritorna all'effetto DropShadow di default del CSS
            scale.setFromX(button.getScaleX());
            scale.setFromY(button.getScaleY());
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.playFromStart();
        });

        return button;
    }

    private Pane createFloatingTotems() {

        Pane pane = new Pane();
        pane.setMouseTransparent(true);

        pane.prefWidthProperty().bind(root.widthProperty());
        pane.prefHeightProperty().bind(root.heightProperty());

        Random random = new Random();

        Platform.runLater(() -> {
            double screenWidth = pane.getWidth();
            double screenHeight = pane.getHeight();

            for (int i = 0; i < 12; i++) {

                Circle totem = new Circle(6 + random.nextInt(8));
                totem.setFill(Color.rgb(196, 154, 108, 0.20));

                totem.setLayoutX(random.nextDouble() * screenWidth);
                totem.setLayoutY(random.nextDouble() * screenHeight);

                pane.getChildren().add(totem);

                TranslateTransition move = new TranslateTransition(
                        Duration.seconds(6 + random.nextInt(6)), totem
                );
                move.setByY(-80 - random.nextInt(80));
                move.setAutoReverse(true);
                move.setCycleCount(Animation.INDEFINITE);
                move.play();

                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(10 + random.nextInt(10)), totem
                );
                rotate.setByAngle(360);
                rotate.setCycleCount(Animation.INDEFINITE);
                rotate.play();
            }
        });

        return pane;
    }

    private void playIntro(VBox box) {
        box.setOpacity(0);
        box.setTranslateY(40);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), box);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(0.8), box);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}