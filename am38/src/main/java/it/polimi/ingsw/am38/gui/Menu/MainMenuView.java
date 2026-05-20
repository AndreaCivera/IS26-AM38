package it.polimi.ingsw.am38.gui.Menu;
import it.polimi.ingsw.am38.gui.GameView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;


import java.io.InputStream;
import java.util.Random;

public class MainMenuView implements GameView {

    private static final String BACKGROUND_PATH =
            "/it/polimi/ingsw/am38/backgrounds/menu.jpg";

    // Prova prima primitive.ttf, poi (se nel tuo progetto si chiama così) primitice.ttf
    private static final String FONT_PATH_1 =
            "/it/polimi/ingsw/am38/fonts/primitive.ttf";
    private static final String FONT_PATH_2 =
            "/it/polimi/ingsw/am38/fonts/primitice.ttf";

    private static final double BUTTON_WIDTH = 245;

    // --- TUNING FUOCO / PARTICELLE ---
    private static final double BOTTOM_CLIP_START = 0.62;     // da qui in giù esistono luci/particelle (62% altezza)
    private static final int SPARKS_PER_TICK = 10;            // più scintille
    private static final int EMBERS_PER_TICK = 4;             // più braci
    private static final int GLOWS_PER_TICK  = 1;             // glow “morbidi”
    private static final int MAX_PARTICLES_ON_SCREEN = 750;   // cap per evitare lag
    private static final int PURGE_COUNT = 140;               // quante rimuovere se superi il cap
    private static final int SPAWN_MS = 28;                   // più veloce = più particelle

    private final StackPane root;
    private final Random random = new Random();
    private String primitiveFontFamily = "Georgia";

    public MainMenuView(MainMenuController controller) {

        root = new StackPane();
        root.setStyle("-fx-background-color: black;");

<<<<<<< Updated upstream
        Button playButton = new Button("Play");
        playButton.getStyleClass().add("button");
        playButton.setId("play-button");
        playButton.setOnAction(e -> controller.handlePlay());
=======
        loadPrimitiveFont();
>>>>>>> Stashed changes

        ImageView background = createBackground();

        // Luci e particelle CLIPPATE in basso => la banda sopra non può più esistere
        Pane fireLightLayer = createFireLightLayerClipped();
        Pane fireParticlesLayer = createFireParticlesLayerClipped();

        VBox menu = createMenuBox();

        Button playButton = createPrimitiveButton("PLAY");
        Button settingsButton = createPrimitiveButton("SETTINGS");
        Button shamanButton = createPrimitiveButton("SHAMAN'S DELIRIUM");
        Button creditsButton = createPrimitiveButton("CREDITS");

        playButton.setOnAction(e -> controller.handlePlay());
        settingsButton.setOnAction(e -> controller.handleSettings());
        shamanButton.setOnAction(e -> controller.handleShamanDelirium());
        creditsButton.setOnAction(e -> controller.handleCredits());

        menu.getChildren().addAll(playButton, settingsButton, shamanButton, creditsButton);

<<<<<<< Updated upstream
        buttons.setAlignment(Pos.CENTER);
        buttons.setSpacing(20);
=======
        root.getChildren().addAll(background, fireLightLayer, fireParticlesLayer, menu);
>>>>>>> Stashed changes

        playMenuIntro(menu);
    }

<<<<<<< Updated upstream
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

        background.fitWidthProperty().bind(root.widthProperty());
=======
    // ---------------- BACKGROUND ----------------
    private ImageView createBackground() {
        Image image = new Image(getClass().getResourceAsStream(BACKGROUND_PATH));
        ImageView background = new ImageView(image);
        background.setPreserveRatio(true);
>>>>>>> Stashed changes
        background.fitHeightProperty().bind(root.heightProperty());
        StackPane.setAlignment(background, Pos.CENTER);
        return background;
    }

<<<<<<< Updated upstream
        StackPane imageContainer = new StackPane();
        imageContainer.getChildren().addAll(background, buttonBox);
=======
    // ---------------- FIRE LIGHT (CLIPPED) ----------------
    private Pane createFireLightLayerClipped() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        // CLIP: taglia tutto sopra BOTTOM_CLIP_START -> banda sopra risolta
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(root.widthProperty());
        clip.yProperty().bind(root.heightProperty().multiply(BOTTOM_CLIP_START));
        clip.heightProperty().bind(root.heightProperty().multiply(1.0 - BOTTOM_CLIP_START));
        layer.setClip(clip);

        // Luce più bassa e più compatta => meno “fuoco dietro ai pulsanti”
        Ellipse coreGlow = new Ellipse();
        coreGlow.centerXProperty().bind(root.widthProperty().multiply(0.50));
        coreGlow.centerYProperty().bind(root.heightProperty().multiply(0.86));
        coreGlow.radiusXProperty().bind(root.widthProperty().multiply(0.10));
        coreGlow.radiusYProperty().bind(root.heightProperty().multiply(0.09));
        coreGlow.setFill(Color.rgb(255, 150, 55, 0.30));
        coreGlow.setEffect(new DropShadow(55, Color.rgb(255, 120, 35, 0.55)));

        Ellipse baseGlow = new Ellipse();
        baseGlow.centerXProperty().bind(root.widthProperty().multiply(0.50));
        baseGlow.centerYProperty().bind(root.heightProperty().multiply(0.92));
        baseGlow.radiusXProperty().bind(root.widthProperty().multiply(0.16));
        baseGlow.radiusYProperty().bind(root.heightProperty().multiply(0.08));
        baseGlow.setFill(Color.rgb(255, 95, 25, 0.18));
        baseGlow.setEffect(new DropShadow(65, Color.rgb(255, 80, 20, 0.40)));

        Ellipse smallHot = new Ellipse();
        smallHot.centerXProperty().bind(root.widthProperty().multiply(0.50));
        smallHot.centerYProperty().bind(root.heightProperty().multiply(0.80));
        smallHot.radiusXProperty().bind(root.widthProperty().multiply(0.06));
        smallHot.radiusYProperty().bind(root.heightProperty().multiply(0.06));
        smallHot.setFill(Color.rgb(255, 190, 70, 0.18));
        smallHot.setEffect(new DropShadow(40, Color.rgb(255, 155, 60, 0.40)));

        layer.getChildren().addAll(smallHot, coreGlow, baseGlow);

        // flicker più lento e meno “invadente”
        flicker(smallHot, 0.80, 0.98, 1.20);
        flicker(coreGlow, 0.78, 0.92, 1.45);
        flicker(baseGlow, 0.70, 0.85, 1.70);

        return layer;
    }

    private void flicker(Ellipse node, double from, double to, double seconds) {
        FadeTransition ft = new FadeTransition(Duration.seconds(seconds), node);
        ft.setFromValue(from);
        ft.setToValue(to);
        ft.setAutoReverse(true);
        ft.setCycleCount(Animation.INDEFINITE);
        ft.play();
    }

    // ---------------- FIRE PARTICLES (CLIPPED) ----------------
    private Pane createFireParticlesLayerClipped() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        // stesso clip -> particelle solo in basso
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(root.widthProperty());
        clip.yProperty().bind(root.heightProperty().multiply(BOTTOM_CLIP_START));
        clip.heightProperty().bind(root.heightProperty().multiply(1.0 - BOTTOM_CLIP_START));
        layer.setClip(clip);

        Timeline spawner = new Timeline(
                new KeyFrame(Duration.millis(SPAWN_MS), e -> spawnParticles(layer))
        );
        spawner.setCycleCount(Animation.INDEFINITE);
        spawner.play();

        return layer;
    }

    private void spawnParticles(Pane layer) {

        if (layer.getWidth() <= 0 || layer.getHeight() <= 0) return;

        // più fuoco
        spawnSparks(layer, SPARKS_PER_TICK);
        spawnEmbers(layer, EMBERS_PER_TICK);
        spawnSoftGlows(layer, GLOWS_PER_TICK);

        // anti-lag
        if (layer.getChildren().size() > MAX_PARTICLES_ON_SCREEN) {
            layer.getChildren().remove(0, Math.min(PURGE_COUNT, layer.getChildren().size()));
        }
    }

    private void spawnSparks(Pane layer, int amount) {
        for (int i = 0; i < amount; i++) {

            double size = 0.55 + random.nextDouble() * 1.8;
            Circle p = new Circle(size);

            p.setFill(Color.rgb(
                    255,
                    130 + random.nextInt(110),
                    25 + random.nextInt(45),
                    0.92
            ));

            double cx = layer.getWidth() / 2;
            double cy = layer.getHeight() * 0.80;

            p.setLayoutX(cx + random.nextGaussian() * 110);
            p.setLayoutY(cy + random.nextGaussian() * 35);

            layer.getChildren().add(p);

            double dur = 0.9 + random.nextDouble() * 0.75;

            TranslateTransition move = new TranslateTransition(Duration.seconds(dur), p);
            move.setByY(-260 - random.nextDouble() * 120);
            move.setByX(random.nextGaussian() * 70);

            FadeTransition fade = new FadeTransition(Duration.seconds(dur), p);
            fade.setFromValue(0.98);
            fade.setToValue(0);

            ScaleTransition scale = new ScaleTransition(Duration.seconds(dur), p);
            scale.setToX(0.14);
            scale.setToY(0.14);

            move.setOnFinished(e -> layer.getChildren().remove(p));

            new ParallelTransition(move, fade, scale).play();
        }
    }

    private void spawnEmbers(Pane layer, int amount) {
        for (int i = 0; i < amount; i++) {

            double size = 2.0 + random.nextDouble() * 3.6;
            Circle p = new Circle(size);

            p.setFill(Color.rgb(
                    220 + random.nextInt(35),
                    70 + random.nextInt(80),
                    20 + random.nextInt(45),
                    0.52
            ));

            double cx = layer.getWidth() / 2;
            double cy = layer.getHeight() * 0.83;

            p.setLayoutX(cx + random.nextGaussian() * 140);
            p.setLayoutY(cy + random.nextGaussian() * 45);

            layer.getChildren().add(p);

            double dur = 1.6 + random.nextDouble() * 1.25;

            TranslateTransition move = new TranslateTransition(Duration.seconds(dur), p);
            move.setByY(-190 - random.nextDouble() * 90);
            move.setByX(random.nextGaussian() * 55);

            FadeTransition fade = new FadeTransition(Duration.seconds(dur), p);
            fade.setFromValue(0.60);
            fade.setToValue(0);

            ScaleTransition scale = new ScaleTransition(Duration.seconds(dur), p);
            scale.setToX(0.24);
            scale.setToY(0.24);

            move.setOnFinished(e -> layer.getChildren().remove(p));

            new ParallelTransition(move, fade, scale).play();
        }
    }

    private void spawnSoftGlows(Pane layer, int amount) {
        for (int i = 0; i < amount; i++) {

            double size = 4.0 + random.nextDouble() * 5.0;
            Circle p = new Circle(size);

            p.setFill(Color.rgb(
                    255,
                    120 + random.nextInt(90),
                    25 + random.nextInt(40),
                    0.14
            ));
            p.setEffect(new DropShadow(18, Color.rgb(255, 115, 35, 0.40)));

            double cx = layer.getWidth() / 2;
            double cy = layer.getHeight() * 0.84;

            p.setLayoutX(cx + random.nextGaussian() * 110);
            p.setLayoutY(cy + random.nextGaussian() * 40);

            layer.getChildren().add(p);

            double dur = 1.4 + random.nextDouble() * 1.1;

            TranslateTransition move = new TranslateTransition(Duration.seconds(dur), p);
            move.setByY(-145 - random.nextDouble() * 70);
            move.setByX(random.nextGaussian() * 40);

            FadeTransition fade = new FadeTransition(Duration.seconds(dur), p);
            fade.setFromValue(0.28);
            fade.setToValue(0);

            ScaleTransition scale = new ScaleTransition(Duration.seconds(dur), p);
            scale.setToX(0.33);
            scale.setToY(0.33);

            move.setOnFinished(e -> layer.getChildren().remove(p));

            new ParallelTransition(move, fade, scale).play();
        }
    }

    // ---------------- MENU + BUTTONS ----------------
    private VBox createMenuBox() {

        VBox menu = new VBox(15);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20, 28, 20, 28));
        menu.setTranslateY(82);

        // Ridotto il “fuoco dietro i pulsanti” => pannello più neutro e poca glow
        menu.setStyle(
                "-fx-background-color: rgba(18, 7, 4, 0.18);" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-color: rgba(140, 55, 25, 0.20);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 30;"
        );

        DropShadow soft = new DropShadow();
        soft.setColor(Color.rgb(255, 95, 35, 0.08)); // MOLTO ridotto
        soft.setRadius(10);
        menu.setEffect(soft);
>>>>>>> Stashed changes

        return menu;
    }

    private Button createPrimitiveButton(String text) {

        Button button = new Button(text);
        button.setPrefWidth(BUTTON_WIDTH);
        button.setMinHeight(56);

        button.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));

        applyNormalButtonStyle(button);

        DropShadow normalShadow = new DropShadow();
        normalShadow.setColor(Color.rgb(0, 0, 0, 0.76));
        normalShadow.setRadius(15);
        normalShadow.setOffsetY(5);

        button.setEffect(normalShadow);

        button.setOnMouseEntered(e -> {
            applyHoverButtonStyle(button);
            button.setScaleX(1.04);
            button.setScaleY(1.04);

            DropShadow hoverGlow = new DropShadow();
            hoverGlow.setColor(Color.rgb(255, 125, 50, 0.60)); // glow più controllato
            hoverGlow.setRadius(22);
            hoverGlow.setSpread(0.12);
            button.setEffect(hoverGlow);
        });

        button.setOnMouseExited(e -> {
            applyNormalButtonStyle(button);
            button.setScaleX(1);
            button.setScaleY(1);
            button.setEffect(normalShadow);
        });

        return button;
    }

    private void applyNormalButtonStyle(Button button) {
        button.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " +
                        "#6a2b18 0%, " +
                        "#42160c 55%, " +
                        "#1d0703 100%);" +
                        "-fx-text-fill: #e8bf82;" +
                        "-fx-background-radius: 22;" +
                        "-fx-border-radius: 22;" +
                        "-fx-border-color: rgba(215,105,50,0.45);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 12 28 12 28;"
        );
    }

    private void applyHoverButtonStyle(Button button) {
        button.setStyle(
                "-fx-background-color: linear-gradient(to bottom, " +
                        "#8c3a20 0%, " +
                        "#551f10 55%, " +
                        "#240804 100%);" +
                        "-fx-text-fill: #ffe2a8;" +
                        "-fx-background-radius: 22;" +
                        "-fx-border-radius: 22;" +
                        "-fx-border-color: rgba(255,145,65,0.70);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 12 28 12 28;"
        );
    }

    private void playMenuIntro(VBox menu) {

        menu.setOpacity(0);
        menu.setTranslateY(104);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.9), menu);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(0.9), menu);
        slide.setToY(82);

        new ParallelTransition(fade, slide).play();
    }

    private void loadPrimitiveFont() {

        // prova due nomi, così non ti si rompe se il file è chiamato diversamente
        if (tryLoadFont(FONT_PATH_1)) return;
        tryLoadFont(FONT_PATH_2);
    }

    private boolean tryLoadFont(String path) {
        try (InputStream stream = getClass().getResourceAsStream(path)) {
            if (stream == null) return false;
            Font loaded = Font.loadFont(stream, 18);
            if (loaded != null) {
                primitiveFontFamily = loaded.getFamily();
                return true;
            }
        } catch (Exception ignored) { }
        return false;
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}
