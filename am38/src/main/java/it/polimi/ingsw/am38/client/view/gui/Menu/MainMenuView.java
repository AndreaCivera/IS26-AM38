package it.polimi.ingsw.am38.client.view.gui.Menu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import javafx.util.Duration;

import java.io.InputStream;
import java.util.Random;

public class MainMenuView implements GameView {

    private static final String FONT_PATH =
            "/it/polimi/ingsw/am38/fonts/primitive.ttf";

    private Timeline particlesTimeline;

    // Percorso della tua immagine del bottone
    private static final String BUTTON_IMAGE_PATH =
            "/it/polimi/ingsw/am38/images/button.png";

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

        // Menu
        VBox btnBox = createMenu();

        // Usiamo il nuovo metodo d'appoggio per creare i bottoni con l'immagine
        Button playBtn = createImageButton("PLAY", () -> controller.handlePlay());
        Button creditsBtn = createImageButton("CREDITS", () -> controller.handleCredits());

        btnBox.getChildren().addAll(playBtn, creditsBtn);

        setBackgroundImage();
        root.getChildren().addAll(/* background,light,*/ particles, btnBox);

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/MainMenuStyle.css"
        ).toExternalForm());

        // Applica l'effetto dopo che il Costruttore ha mostrato la view
        Platform.runLater(() -> playIntro(btnBox));
    }

    private void setBackgroundImage() {
        Image bgImage = new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoMenu.png")
        );

        // Imposta le dimensioni in modo che l'immagine copra tutto lo spazio
        // mantenendo le proporzioni (tagliando le parti eccedenti se necessario)
        BackgroundSize backgroundSize = new BackgroundSize(
                BackgroundSize.AUTO,
                BackgroundSize.AUTO,
                false,
                false,
                true,  // contain = true se vuoi che l'immagine stia tutta dentro
                true   // cover = true se vuoi che l'immagine riempia tutto lo spazio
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
     * Metodo d'appoggio per creare un bottone con immagine di sfondo fissa.
     */
    private Button createImageButton(String text, Runnable action) {
        Button btn = new Button(text);

        // Impostazioni Testo
        btn.setFont(Font.font(primitiveFontFamily, FontWeight.BOLD, 18));
        btn.setTextFill(Color.WHITE); // Mettiamo il testo bianco per farlo risaltare

        try {
            // Carica l'immagine
            Image img = new Image(getClass().getResourceAsStream(BUTTON_IMAGE_PATH));
            ImageView imgView = new ImageView(img);

            imgView.setPreserveRatio(true);

            imgView.setFitWidth(300);
            // Inserisce l'immagine nel bottone
            btn.setGraphic(imgView);

            // Forza il testo ad apparire SOPRA l'immagine (e non di lato)
            btn.setContentDisplay(ContentDisplay.CENTER);

        } catch (Exception e) {
            System.err.println("Immagine del bottone non trovata: " + BUTTON_IMAGE_PATH);
        }

        // Togliamo lo sfondo grigio di default di JavaFX via codice e azzeriamo il padding interno
        btn.setStyle("-fx-background-color: transparent; -fx-padding: 0;");

        // Aggiungiamo la classe CSS per gestire gli effetti hover
        btn.getStyleClass().add("image-button");

        // Imposta l'azione al click
        btn.setOnAction(e -> action.run());

        return btn;
    }

    private ImageView createBackground() {
        ImageView bg = new ImageView(
                new Image(getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/backgrounds/sfondoMenu.png")
                )
        );
        bg.setStyle("""
           background-size: contain;
           background-position: center;
        """);
        return bg;
    }

    private Pane createFireLightLayer() {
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
        return layer;
    }

    // PARTICLES
    private Pane createParticlesLayer() {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);
        layer.prefWidthProperty().bind(root.widthProperty());
        layer.prefHeightProperty().bind(root.heightProperty());

        particlesTimeline = new Timeline(
                new KeyFrame(Duration.millis(25), e -> spawnParticle(layer))
        );
        particlesTimeline.setCycleCount(Animation.INDEFINITE);
        particlesTimeline.play();

        return layer;
    }

    private void spawnParticle(Pane layer) {
        if (layer.getWidth() < 1) return;
        if (layer.getChildren().size() > 450) {
            layer.getChildren().remove(0);
        }

        double baseX = layer.getWidth() * 0.712;
        double baseY = layer.getHeight() * 0.9;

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

    private VBox createMenu() {
        // Mantieni o aumenta la spaziatura tra i bottoni (es. 32)
        VBox box = new VBox(32);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        // 1. Diciamo allo StackPane di posizionare il VBox in basso al centro
        StackPane.setAlignment(box, Pos.BOTTOM_CENTER);

        // 2. Usiamo il margine inferiore (Bottom) per sollevarlo quanto basta dal bordo dello schermo
        // Insets(Top, Right, Bottom, Left) -> impostiamo ad esempio 100 pixel dal fondo
        StackPane.setMargin(box, new Insets(100, 0, 0, 0));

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
    public void destroy() {

        System.out.println("Destroy MainMenuView");

        if (particlesTimeline != null) {
            particlesTimeline.stop();
        }

        root.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}