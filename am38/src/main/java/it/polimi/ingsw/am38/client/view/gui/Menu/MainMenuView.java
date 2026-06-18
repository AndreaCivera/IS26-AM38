package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Main menu view of the GUI.
 * <p>
 * This view displays the play and credits buttons, animated background effects,
 * and notification overlays.
 * </p>
 */
public class MainMenuView implements GameView {

    /**
     * The root container of the view.
     */
    private final StackPane root;

    /**
     * The overlay container used to display notifications.
     */
    private final StackPane overlay;

    /**
     * The action executed when the play button is pressed.
     */
    private Runnable playBtnAction;

    /**
     * The action executed when the credits button is pressed.
     */
    private Runnable creditsBtnAction;

    /**
     * The action executed when the view is destroyed.
     */
    private Runnable onDestroyAction;

    /**
     * Indicates whether this view has already been destroyed.
     */
    private boolean destroyed = false;

    /**
     * Creates a new main menu view.
     */
    public MainMenuView() {

        root = new StackPane();
        root.getStyleClass().add("root");
        this.overlay = new StackPane();

        String primitiveFontFamily = loadPrimitiveFont();

        createFireLightLayer();
        Pane particles = createParticlesLayer();

        VBox btnBox = createMenu();

        Button playBtn = createImageButton("PLAY", primitiveFontFamily);
        playBtn.setOnAction(e-> playBtnAction.run());
        Button creditsBtn = createImageButton("CREDITS", primitiveFontFamily);
        creditsBtn.setOnAction(e-> creditsBtnAction.run());
        btnBox.getChildren().addAll(playBtn, creditsBtn);

        setBackgroundImage();

        this.overlay.setVisible(false);
        root.getChildren().addAll(particles, btnBox, overlay);

        root.getStylesheets().add(Objects.requireNonNull(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/MainMenuStyle.css"
        )).toExternalForm());

        Platform.runLater(() -> playIntro(btnBox));
    }

    /**
     * Sets the background image of the main menu.
     */
    private void setBackgroundImage() {
        Image bgImage = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoMenu.png"))
        );

        BackgroundSize backgroundSize = new BackgroundSize(
                BackgroundSize.AUTO,
                BackgroundSize.AUTO,
                false,
                false,
                true,
                true
        );

        BackgroundImage backgroundImage = new BackgroundImage(
                bgImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                backgroundSize
        );

        root.setBackground(new Background(backgroundImage));
    }

    /**
     * Shows a notification overlay.
     *
     * @param title the notification title
     * @param message the notification message
     * @param timestamp the notification timestamp
     */
    public void showOverlay(String title, String message, long timestamp) {
        Platform.runLater(() -> {

            overlay.getChildren().clear();
            overlay.getStyleClass().add("overlay-pane");

            VBox dialogBox = new VBox();
            dialogBox.getStyleClass().add("dialog-box");

            Text titleOverlay = new Text(title);
            titleOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.BOLD, 22));
            titleOverlay.getStyleClass().add("dialog-title");

            Text txtMessageUI = new javafx.scene.text.Text(message);
            txtMessageUI.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16));
            txtMessageUI.getStyleClass().add("dialog-message");

            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 13));
            timeOverlay.getStyleClass().add("dialog-timestamp");

            Button okBtn = createImageButton("OK", loadPrimitiveFont());

            okBtn.setOnAction(e -> {
                overlay.setVisible(false);
                overlay.getChildren().clear();
            });

            dialogBox.getChildren().addAll(titleOverlay, txtMessageUI, timeOverlay, okBtn);
            overlay.getChildren().add(dialogBox);

            overlay.setVisible(true);
        });
    }

    /**
     * Creates a button using an image background.
     *
     * @param text the button text
     * @param fontFamily the font family used by the button
     * @return the created button
     */
    private Button createImageButton(String text, String fontFamily) {
        Button btn = new Button(text);

        btn.setStyle("-fx-font-family: '" + fontFamily + "';");

        try {
            String buttonImagePath = "/it/polimi/ingsw/am38/images/button.png";
            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream(buttonImagePath)));
            ImageView imgView = new ImageView(img);

            imgView.setPreserveRatio(true);
            imgView.setFitWidth(300);
            btn.setGraphic(imgView);
            btn.setContentDisplay(ContentDisplay.CENTER);

        } catch (Exception e) {
            System.err.println("Immagine del bottone non trovata.");
        }

        btn.getStyleClass().add("image-button");

        return btn;
    }

    /**
     * Creates the animated fire light layer.
     */
    private void createFireLightLayer() {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);
        layer.prefWidthProperty().bind(root.widthProperty());
        layer.prefHeightProperty().bind(root.heightProperty());

        Ellipse glow = new Ellipse();
        glow.getStyleClass().add("fire-glow");
        glow.radiusXProperty().bind(root.widthProperty().multiply(0.15));
        glow.radiusYProperty().bind(root.heightProperty().multiply(0.10));
        glow.centerXProperty().bind(root.widthProperty().multiply(0.5).subtract(25));
        glow.centerYProperty().bind(root.heightProperty().multiply(0.88).subtract(30));

        FadeTransition flicker = new FadeTransition(Duration.seconds(0.3), glow);
        flicker.setFromValue(0.7);
        flicker.setToValue(0.9);
        flicker.setCycleCount(Animation.INDEFINITE);
        flicker.setAutoReverse(true);
        flicker.play();

        layer.getChildren().add(glow);
    }

    /**
     * Creates the animated particles layer.
     *
     * @return the particles layer
     */
    private Pane createParticlesLayer() {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);
        layer.prefWidthProperty().bind(root.widthProperty());
        layer.prefHeightProperty().bind(root.heightProperty());

        Timeline particlesTimeline = new Timeline(
                new KeyFrame(Duration.millis(25), e -> spawnParticle(layer))
        );
        particlesTimeline.setCycleCount(Animation.INDEFINITE);
        particlesTimeline.play();

        root.getProperties().put("particlesTimeline", particlesTimeline);

        return layer;
    }

    /**
     * Spawns a single animated particle.
     *
     * @param layer the layer where the particle is added
     */
    private void spawnParticle(Pane layer) {
        if (layer.getWidth() < 1) return;
        if (layer.getChildren().size() > 450) {
            layer.getChildren().remove(0);
        }

        double baseX = layer.getWidth() * 0.712;
        double baseY = layer.getHeight() * 0.9;

        ThreadLocalRandom random = ThreadLocalRandom.current();

        Circle p = new Circle(2 + random.nextDouble() * 3);

        double type = random.nextDouble();
        Color color;
        DropShadow glow;

        if (type < 0.6) {
            color = Color.rgb(240 + random.nextInt(15), 100 + random.nextInt(80), 20 + random.nextInt(30), 0.5 + random.nextDouble() * 0.4);
            glow = new DropShadow(10, Color.rgb(255, 120, 40, 0.4));
        } else if (type < 0.85) {
            color = Color.rgb(80 + random.nextInt(50), 150 + random.nextInt(80), 255, 0.6 + random.nextDouble() * 0.3);
            glow = new DropShadow(12, Color.rgb(80, 180, 255, 0.7));
        } else {
            color = Color.rgb(180 + random.nextInt(40), 60 + random.nextInt(60), 230 + random.nextInt(20), 0.7);
            glow = new DropShadow(12, Color.rgb(200, 100, 255, 0.7));
        }

        p.setFill(color);
        p.setEffect(glow);
        p.setLayoutX(baseX + random.nextGaussian() * 20);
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

    /**
     * Creates the main menu button container.
     *
     * @return the menu container
     */
    private VBox createMenu() {
        VBox box = new VBox();
        box.getStyleClass().add("main-box");
        return box;
    }

    /**
     * Plays the initial menu animation.
     *
     * @param menu the menu container to animate
     */
    private void playIntro(VBox menu) {
        menu.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.seconds(1), menu);
        f.setToValue(1);

        TranslateTransition t = new TranslateTransition(Duration.seconds(1), menu);
        t.setFromY(120);
        t.setToY(60);

        new ParallelTransition(f, t).play();
    }

    /**
     * Loads the primitive font used by the main menu.
     *
     * @return the loaded font family, or the fallback font family if loading fails
     */
    private String loadPrimitiveFont() {
        String fontPath = "/it/polimi/ingsw/am38/fonts/primitive.ttf";
        String fontFamily = "Georgia";

        try (InputStream stream = getClass().getResourceAsStream(fontPath)) {
            if (stream != null) {
                Font font = Font.loadFont(stream, 18);
                if (font != null) {
                    fontFamily = font.getFamily();
                }
            }
        } catch (Exception ignored) {}

        return fontFamily;
    }

    /**
     * Sets the action executed when the credits button is pressed.
     *
     * @param creditsBtnAction the credits button action
     */
    public void setCreditsBtnAction(Runnable creditsBtnAction) {
        this.creditsBtnAction = creditsBtnAction;
    }

    /**
     * Sets the action executed when the play button is pressed.
     *
     * @param playBtnAction the play button action
     */
    public void setPlayBtnAction(Runnable playBtnAction) {
        this.playBtnAction = playBtnAction;
    }

    /**
     * Destroys this view and releases its resources.
     */
    @Override
    public void destroy() {
        if (destroyed) {
            return;
        }

        destroyed = true;

        if (onDestroyAction != null) {
            onDestroyAction.run();
            onDestroyAction = null;
        }

        playBtnAction = null;
        creditsBtnAction = null;

        overlay.getChildren().clear();
        overlay.setVisible(false);

        root.getChildren().clear();
        root.setBackground(null);
    }

    /**
     * Returns the root node of this view.
     *
     * @return the root node of this view
     */
    @Override
    public Parent getRoot() {
        return root;
    }

    /**
     * Sets the action executed when this view is destroyed.
     *
     * @param onDestroyAction the destroy action
     */
    public void setOnDestroyAction(Runnable onDestroyAction) {
        this.onDestroyAction = onDestroyAction;
    }
}