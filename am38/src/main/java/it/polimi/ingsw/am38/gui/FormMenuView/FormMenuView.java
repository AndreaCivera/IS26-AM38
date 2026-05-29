package it.polimi.ingsw.am38.gui.FormMenuView;

import it.polimi.ingsw.am38.gui.GameView;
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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Random;

public class FormMenuView implements GameView {

    private final StackPane root;

    private static final String FONT_PATH =
            "/it/polimi/ingsw/am38/fonts/primitive.ttf";

    // Percorso della tua immagine del bottone
    private static final String BUTTON_IMAGE_PATH =
            "/it/polimi/ingsw/am38/images/button.png";

    private String primitiveFontFamily = "Georgia";


    public FormMenuView(FormMenuController controller) {

        root = new StackPane();

        loadPrimitiveFont();

        // Sfondo
        ImageView background = new ImageView(new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoScelta1.jpeg")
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
        Button btnCreate = createImageButton("CREATE LOBBY", () -> controller.handleCreateLobby() );

        Button btnJoin = createImageButton("JOIN LOBBY", () -> controller.handleJoinLobby());

        Button btnGet = createImageButton("GET GAMES", () -> controller.handleGetGames());

        Button btnBack = createImageButton("BACK", () -> controller.handleMenu());

        menuBox.getChildren().addAll(btnCreate, btnJoin, btnGet, btnBack);

        // Composizione Scena
        root.getChildren().addAll(background,/* overlay,*/ particlesLayer, menuBox);

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/FormMenuStyle.css"
        ).toExternalForm());

        playIntro(menuBox);
    }

    // ---------------- FONT ----------------
    private void loadPrimitiveFont() {
        try (java.io.InputStream stream = getClass().getResourceAsStream(FONT_PATH)) {
            if (stream != null) {
                Font font = Font.loadFont(stream, 18);
                if (font != null) {
                    primitiveFontFamily = font.getFamily();
                }
            }
        } catch (Exception ignored) {}
    }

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
                totem.setFill(Color.rgb(160, 32, 240, 0.2));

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