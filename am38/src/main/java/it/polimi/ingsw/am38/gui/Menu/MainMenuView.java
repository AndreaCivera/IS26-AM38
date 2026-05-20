package it.polimi.ingsw.am38.gui.Menu;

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
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Random;

public class MainMenuView implements GameView {

    private static final String BACKGROUND_PATH =
            "/it/polimi/ingsw/am38/backgrounds/menu.jpg";

    private static final String FONT_PATH =
            "/it/polimi/ingsw/am38/fonts/primitive.ttf";

    private static final double BUTTON_WIDTH = 245;

    private final StackPane root;
    private final Random random = new Random();
    private String primitiveFontFamily = "Georgia";

    public MainMenuView(MainMenuController controller) {

        root = new StackPane();
        root.setStyle("-fx-background-color: black;");

        loadPrimitiveFont();

        ImageView background = createBackground();
        Pane fireLightLayer = createFireLightLayer();
        Pane fireParticlesLayer = createFireParticlesLayer();

        VBox menu = createMenuBox();

        Button playButton = createPrimitiveButton("PLAY");
        Button settingsButton = createPrimitiveButton("SETTINGS");
        Button shamanButton = createPrimitiveButton("SHAMAN");
        Button creditsButton = createPrimitiveButton("CREDITS");

        playButton.setOnAction(e -> controller.handlePlay());
        settingsButton.setOnAction(e -> controller.handleSettings());
        shamanButton.setOnAction(e -> controller.handleShamanDelirium());
        creditsButton.setOnAction(e -> controller.handleCredits());

        menu.getChildren().addAll(playButton, settingsButton, shamanButton, creditsButton);

        root.getChildren().addAll(background, fireLightLayer, fireParticlesLayer, menu);

        playMenuIntro(menu);
    }

    // ---------------- BACKGROUND ----------------
    private ImageView createBackground() {
        Image image = new Image(getClass().getResourceAsStream(BACKGROUND_PATH));
        ImageView background = new ImageView(image);
        background.setPreserveRatio(true);
        background.fitHeightProperty().bind(root.heightProperty());
        return background;
    }

    // ---------------- FIRE LIGHT ----------------
    private Pane createFireLightLayer() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        Ellipse glow = new Ellipse(300, 120);
        glow.setFill(Color.rgb(255, 120, 40, 0.25));
        glow.setEffect(new DropShadow(60, Color.ORANGE));
        glow.setTranslateY(300);

        layer.getChildren().add(glow);

        FadeTransition flicker = new FadeTransition(Duration.seconds(1.5), glow);
        flicker.setFromValue(0.7);
        flicker.setToValue(1);
        flicker.setCycleCount(Animation.INDEFINITE);
        flicker.setAutoReverse(true);
        flicker.play();

        return layer;
    }

    // ---------------- PARTICLES ----------------
    private Pane createFireParticlesLayer() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        Timeline spawner = new Timeline(
                new KeyFrame(Duration.millis(40), e -> spawnParticle(layer))
        );
        spawner.setCycleCount(Animation.INDEFINITE);
        spawner.play();

        return layer;
    }

    private void spawnParticle(Pane layer) {

        Circle p = new Circle(2 + random.nextDouble() * 3);
        p.setFill(Color.rgb(255, 140, 40, 0.8));

        p.setLayoutX(layer.getWidth() / 2 + random.nextGaussian() * 100);
        p.setLayoutY(layer.getHeight());

        layer.getChildren().add(p);

        TranslateTransition move = new TranslateTransition(Duration.seconds(1.2), p);
        move.setByY(-250);

        FadeTransition fade = new FadeTransition(Duration.seconds(1.2), p);
        fade.setToValue(0);

        move.setOnFinished(e -> layer.getChildren().remove(p));

        new ParallelTransition(move, fade).play();
    }

    // ---------------- MENU ----------------
    private VBox createMenuBox() {

        VBox menu = new VBox(15);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20));
        menu.setTranslateY(80);

        return menu;
    }

    private Button createPrimitiveButton(String text) {

        Button button = new Button(text);
        button.setPrefWidth(BUTTON_WIDTH);
        button.setMinHeight(55);

        button.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));

        applyNormalButtonStyle(button);

        button.setOnMouseEntered(e -> {
            applyHoverButtonStyle(button);
            button.setScaleX(1.05);
            button.setScaleY(1.05);
        });

        button.setOnMouseExited(e -> {
            applyNormalButtonStyle(button);
            button.setScaleX(1);
            button.setScaleY(1);
        });

        return button;
    }

    private void applyNormalButtonStyle(Button button) {
        button.setStyle(
                "-fx-background-color: linear-gradient(#6a2b18, #1d0703);" +
                        "-fx-text-fill: #e8bf82;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #a65a2b;"
        );
    }

    private void applyHoverButtonStyle(Button button) {
        button.setStyle(
                "-fx-background-color: linear-gradient(#8c3a20, #240804);" +
                        "-fx-text-fill: #ffe2a8;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #ff914d;"
        );
    }

    // ---------------- ANIMATION ----------------
    private void playMenuIntro(VBox menu) {

        menu.setOpacity(0);

        FadeTransition fade = new FadeTransition(Duration.seconds(1), menu);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(1), menu);
        slide.setFromY(120);
        slide.setToY(80);

        new ParallelTransition(fade, slide).play();
    }

    // ---------------- FONT ----------------
    private void loadPrimitiveFont() {
        try (InputStream stream = getClass().getResourceAsStream(FONT_PATH)) {
            if (stream != null) {
                Font font = Font.loadFont(stream, 18);
                if (font != null) {
                    primitiveFontFamily = font.getFamily();
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}