package it.polimi.ingsw.am38.gui.FormMenuView;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.animation.*;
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

        // 🖼️ BACKGROUND
        Image bg = new Image(
                getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/backgrounds/menu.jpg"
                )
        );

        ImageView background = new ImageView(bg);
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());

        // 🌑 OVERLAY
        Region overlay = new Region();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
        overlay.prefWidthProperty().bind(root.widthProperty());
        overlay.prefHeightProperty().bind(root.heightProperty());

        // ✨ PARTICELLE / PEDINE
        Pane particlesLayer = createFloatingTotems();

        // 📜 MENU BOX
        VBox menuBox = new VBox(20);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(30));
        menuBox.setMaxWidth(320);

        menuBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.08);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: #c49a6c;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-width: 2;"
        );

        // 🎮 BOTTONI
        Button btnCreate = createButton("CREATE LOBBY");
        btnCreate.setOnAction(e -> controller.handleCreateLobby());

        Button btnJoin = createButton("JOIN LOBBY");
        btnJoin.setOnAction(e -> controller.handleJoinLobby());

        Button btnGet = createButton("GET GAMES");
        btnGet.setOnAction(e -> controller.handleGetGames());

        Button btnBack = createButton("BACK");
        btnBack.setOnAction(e -> controller.handleMenu());

        menuBox.getChildren().addAll(btnCreate, btnJoin, btnGet, btnBack);

        root.getChildren().addAll(background, overlay, particlesLayer, menuBox);

        playIntro(menuBox);
    }

    // 🎯 BOTTONI
    private Button createButton(String text) {

        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);

        button.setStyle(
                "-fx-background-color: linear-gradient(#a97142, #5a3e2b);" +
                        "-fx-text-fill: #fff8dc;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 12;"
        );

        DropShadow glow = new DropShadow(12, Color.web("#c49a6c"));

        ScaleTransition scale = new ScaleTransition(Duration.millis(150), button);
        scale.setToX(1.08);
        scale.setToY(1.08);

        button.setOnMouseEntered(e -> {
            button.setEffect(glow);
            scale.playFromStart();
        });

        button.setOnMouseExited(e -> {
            button.setEffect(null);
            button.setScaleX(1);
            button.setScaleY(1);
        });

        return button;
    }

    // ✨ PEDINE FLOATING
    private Pane createFloatingTotems() {

        Pane pane = new Pane();
        Random random = new Random();

        for (int i = 0; i < 10; i++) {

            Circle totem = new Circle(6 + random.nextInt(8));
            totem.setFill(Color.rgb(200, 160, 100, 0.25));

            totem.setLayoutX(random.nextDouble() * 800);
            totem.setLayoutY(random.nextDouble() * 600);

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

        return pane;
    }

    // 🎬 ANIMAZIONE ENTRATA
    private void playIntro(VBox box) {

        box.setOpacity(0);
        box.setTranslateY(40);

        FadeTransition fade = new FadeTransition(Duration.seconds(1), box);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(1), box);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}