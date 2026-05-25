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

    private static final String FONT_PATH =
            "/it/polimi/ingsw/am38/fonts/primitive.ttf";


    private final StackPane root;
    private final Random random = new Random();

    private String primitiveFontFamily = "Georgia";

    public MainMenuView(MainMenuController controller) {

        root = new StackPane();
        root.getStyleClass().add("root");

        loadPrimitiveFont();

        ImageView background = createBackground();

        Pane light = createFireLightLayer();

        Pane particles = createParticlesLayer();


        // menu
        VBox btnBox = createMenu();

        Button playBtn = new Button("PLAY");
        playBtn.getStyleClass().add("button");
        playBtn.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));
        playBtn.setOnAction(e -> controller.handlePlay());

        Button settingsBtn = new Button("SETTINGS");
        settingsBtn.getStyleClass().add("button");
        settingsBtn.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));
        settingsBtn.setOnAction(e -> controller.handleSettings());

        Button creditsBtn = new Button("CREDITS");
        creditsBtn.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));
        creditsBtn.getStyleClass().add("button");
        creditsBtn.setOnAction(e -> controller.handleCredits());

        btnBox.getChildren().addAll(playBtn, settingsBtn, creditsBtn);

        root.getChildren().addAll(background, light, particles, btnBox);

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/MainMenuStyle.css"
        ).toExternalForm());


        //apply effect after Constructor has showed view
        Platform.runLater(() -> playIntro(btnBox));
    }

    private ImageView createBackground() {
        ImageView bg = new ImageView(
                new Image(getClass().getResourceAsStream(
                          "/it/polimi/ingsw/am38/backgrounds/menu.jpg")
                )
        );
        bg.setPreserveRatio(true);
        bg.fitWidthProperty().bind(root.widthProperty());
        bg.fitHeightProperty().bind(root.heightProperty());
        return bg;
    }

    private Pane createFireLightLayer() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        layer.prefWidthProperty().bind(root.widthProperty());
        layer.prefHeightProperty().bind(root.heightProperty());

        Ellipse glow = new Ellipse();

        // 1. Applichiamo lo stile CSS per colore e ombra
        glow.getStyleClass().add("fire-glow");

        // 2. I BINDING RESTANO IN JAVA (Il CSS non fa calcoli dinamici di layout)
        glow.radiusXProperty().bind(root.widthProperty().multiply(0.15));
        glow.radiusYProperty().bind(root.heightProperty().multiply(0.10));
        glow.centerXProperty().bind(root.widthProperty().multiply(0.5).subtract(25));
        glow.centerYProperty().bind(root.heightProperty().multiply(0.88).subtract(30));

        // 3. L'ANIMAZIONE RESTA IN JAVA (Il CSS di JavaFX non ha @keyframes)
        FadeTransition flicker = new FadeTransition(Duration.seconds(0.3), glow);
        flicker.setFromValue(0.7);
        flicker.setToValue(0.9);
        flicker.setCycleCount(Animation.INDEFINITE);
        flicker.setAutoReverse(true);

        flicker.play();

        layer.getChildren().add(glow);
        return layer;
    }

    // PARTICLES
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

        if (layer.getChildren().size() > 450) {
            layer.getChildren().remove(0);
        }

        double baseX = layer.getWidth() * 0.50;
        double baseY = layer.getHeight() * 0.88;

        Circle p = new Circle(2 + random.nextDouble() * 3);

        double type = random.nextDouble();
        Color color;

        DropShadow glow;

        // red
        if (type < 0.6) {
            color = Color.rgb(
                    240 + random.nextInt(15),
                    100 + random.nextInt(80),
                    20 + random.nextInt(30),
                    0.5 + random.nextDouble() * 0.4
            );
            glow = new DropShadow(10, Color.rgb(255, 120, 40, 0.4));

            // blue
        } else if (type < 0.85) {
            color = Color.rgb(
                    80 + random.nextInt(50),
                    150 + random.nextInt(80),
                    255,
                    0.6 + random.nextDouble() * 0.3
            );
            glow = new DropShadow(12, Color.rgb(80, 180, 255, 0.7));

            // violet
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

    private VBox createMenu() {

        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setTranslateY(60);

        return box;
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
