package it.polimi.ingsw.am38.gui.Menu;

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
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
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

    // POSIZIONE FUOCO
    private static final double FIRE_X_RATIO = 0.50;
    private static final double FIRE_Y_RATIO = 0.88;

    // GLOW RIDOTTO
    private static final double GLOW_W_RATIO = 0.28;
    private static final double GLOW_H_RATIO = 0.10;

    // PARTICELLE
    private static final int MAX_PARTICLES = 450;

    private final StackPane root;
    private final Random random = new Random();

    private String primitiveFontFamily = "Georgia";

    public MainMenuView(MainMenuController controller) {

        root = new StackPane();
        root.setStyle("-fx-background-color: black;");

        loadPrimitiveFont();

        ImageView background = createBackground();
        Pane light = createFireLightLayer();
        Pane particles = createParticlesLayer();

        VBox menu = createMenu();

        Button play = createButton("PLAY");
        Button settings = createButton("SETTINGS");
        Button shaman = createButton("SHAMAN");
        Button credits = createButton("CREDITS");

        play.setOnAction(e -> controller.handlePlay());
        settings.setOnAction(e -> controller.handleSettings());
        shaman.setOnAction(e -> controller.handleShamanDelirium());
        credits.setOnAction(e -> controller.handleCredits());

        menu.getChildren().addAll(play, settings, shaman, credits);

        root.getChildren().addAll(background, light, particles, menu);

        Platform.runLater(() -> playIntro(menu));
    }

    // ---------------- BACKGROUND ----------------
    private ImageView createBackground() {
        ImageView bg = new ImageView(new Image(getClass().getResourceAsStream(BACKGROUND_PATH)));
        bg.setPreserveRatio(true);
        bg.fitWidthProperty().bind(root.widthProperty());
        bg.fitHeightProperty().bind(root.heightProperty());
        return bg;
    }

    // ---------------- GLOW ----------------
    private Pane createFireLightLayer() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        layer.prefWidthProperty().bind(root.widthProperty());
        layer.prefHeightProperty().bind(root.heightProperty());

        Ellipse glow = new Ellipse();

        glow.radiusXProperty().bind(root.widthProperty().multiply(GLOW_W_RATIO));
        glow.radiusYProperty().bind(root.heightProperty().multiply(GLOW_H_RATIO));

        glow.centerXProperty().bind(root.widthProperty().multiply(FIRE_X_RATIO));
        glow.centerYProperty().bind(root.heightProperty().multiply(FIRE_Y_RATIO).subtract(30));

        glow.setFill(Color.rgb(255, 140, 50, 0.15));

        DropShadow ds = new DropShadow();
        ds.setColor(Color.rgb(255, 120, 40, 0.6));
        ds.setRadius(40);
        ds.setSpread(0.12);
        glow.setEffect(ds);

        // animazione fuoco
        FadeTransition flicker = new FadeTransition(Duration.seconds(1.3), glow);
        flicker.setFromValue(0.6);
        flicker.setToValue(0.9);
        flicker.setCycleCount(Animation.INDEFINITE);
        flicker.setAutoReverse(true);

        flicker.play();

        layer.getChildren().add(glow);
        return layer;
    }

    // ---------------- PARTICELLE ----------------
    private Pane createParticlesLayer() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        layer.prefWidthProperty().bind(root.widthProperty());
        layer.prefHeightProperty().bind(root.heightProperty());

        Timeline t = new Timeline(
                new KeyFrame(Duration.millis(25), e -> spawnParticle(layer))
        );
        t.setCycleCount(Animation.INDEFINITE);
        t.play();

        return layer;
    }

    private void spawnParticle(Pane layer) {

        if (layer.getWidth() < 1) return;

        if (layer.getChildren().size() > MAX_PARTICLES) {
            layer.getChildren().remove(0);
        }

        double baseX = layer.getWidth() * FIRE_X_RATIO;
        double baseY = layer.getHeight() * FIRE_Y_RATIO;

        Circle p = new Circle(2 + random.nextDouble() * 3);

        double type = random.nextDouble();
        Color color;

        DropShadow glow;

        // 🔥 FUOCO STANDARD
        if (type < 0.6) {
            color = Color.rgb(
                    240 + random.nextInt(15),
                    100 + random.nextInt(80),
                    20 + random.nextInt(30),
                    0.5 + random.nextDouble() * 0.4
            );
            glow = new DropShadow(10, Color.rgb(255, 120, 40, 0.4));

            // 🔵 MAGIA BLU
        } else if (type < 0.85) {
            color = Color.rgb(
                    80 + random.nextInt(50),
                    150 + random.nextInt(80),
                    255,
                    0.6 + random.nextDouble() * 0.3
            );
            glow = new DropShadow(12, Color.rgb(80, 180, 255, 0.7));

            // 🟣 MAGIA VIOLA
        } else {
            color = Color.rgb(
                    180 + random.nextInt(40),
                    60 + random.nextInt(60),
                    230 + random.nextInt(20),
                    0.7
            );
            glow = new DropShadow(12, Color.rgb(200, 100, 255, 0.7));
        }

        p.setFill(color);
        p.setEffect(glow);

        p.setLayoutX(baseX + random.nextGaussian() * 90);
        p.setLayoutY(baseY + random.nextGaussian() * 10);

        layer.getChildren().add(p);

        double up = 200 + random.nextDouble() * 150;
        double driftX = random.nextGaussian() * 25;

        Duration d = Duration.seconds(0.8 + random.nextDouble());

        TranslateTransition move = new TranslateTransition(d, p);
        move.setByY(-up);
        move.setByX(driftX);

        FadeTransition fade = new FadeTransition(d, p);
        fade.setToValue(0);

        ScaleTransition scale = new ScaleTransition(d, p);
        scale.setToX(0.2);
        scale.setToY(0.2);

        ParallelTransition pt = new ParallelTransition(move, fade, scale);
        pt.setOnFinished(e -> layer.getChildren().remove(p));
        pt.play();
    }

    // ---------------- MENU ----------------
    private VBox createMenu() {

        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setTranslateY(60);

        return box;
    }

    private Button createButton(String text) {

        Button b = new Button(text);
        b.setPrefWidth(BUTTON_WIDTH);
        b.setMinHeight(58);

        b.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));

        DropShadow shadow = new DropShadow(15, Color.BLACK);
        shadow.setOffsetY(3);
        b.setEffect(shadow);

        applyStyle(b);

        b.setOnMouseEntered(e -> {
            b.setScaleX(1.05);
            b.setScaleY(1.05);
        });

        b.setOnMouseExited(e -> {
            b.setScaleX(1);
            b.setScaleY(1);
        });

        return b;
    }

    private void applyStyle(Button b) {
        b.setStyle(
                "-fx-background-color: linear-gradient(#6a2b18, #1d0703);" +
                        "-fx-text-fill: #e8bf82;" +
                        "-fx-background-radius: 20;"
        );
    }

    // ---------------- INTRO ----------------
    private void playIntro(VBox menu) {

        menu.setOpacity(0);

        FadeTransition f = new FadeTransition(Duration.seconds(1), menu);
        f.setToValue(1);

        TranslateTransition t = new TranslateTransition(Duration.seconds(1), menu);
        t.setFromY(120);
        t.setToY(60);

        new ParallelTransition(f, t).play();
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
        } catch (Exception ignored) {}
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}
