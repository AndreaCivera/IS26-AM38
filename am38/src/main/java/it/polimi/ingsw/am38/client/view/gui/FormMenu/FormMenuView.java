package it.polimi.ingsw.am38.client.view.gui.FormMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FormMenuView implements GameView {

    private final List<Animation> runningAnimations = new ArrayList<>();
    private final List<Runnable> cleanupActions = new ArrayList<>();
    private boolean destroyed = false;
    private final StackPane root;

    private static final String FONT_PATH =
            "/it/polimi/ingsw/am38/fonts/primitive.ttf";

    // Percorso della tua immagine del bottone
    private static final String BUTTON_IMAGE_PATH =
            "/it/polimi/ingsw/am38/images/button.png";

    private String primitiveFontFamily = "Georgia";

    private Runnable btnJoinAction;
    private Runnable btnResultsAction;
    private Runnable btnBackAction;

    private final StackPane overlay;
    private Runnable erroreAction;

    public FormMenuView() {

        root = new StackPane();
        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        loadPrimitiveFont();

        // Sfondo
        ImageView background = new ImageView(new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoScelta1.jpeg")
        ));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        cleanupActions.add(() -> background.fitWidthProperty().unbind());
        cleanupActions.add(() -> background.fitHeightProperty().unbind());

        // Overlay scuro (Stile spostato completamente nel CSS!)
        Region darkBackgroundOverlay = new Region();
        darkBackgroundOverlay.getStyleClass().add("dark-overlay");
        darkBackgroundOverlay.prefWidthProperty().bind(root.widthProperty());
        darkBackgroundOverlay.prefHeightProperty().bind(root.heightProperty());
        cleanupActions.add(() -> darkBackgroundOverlay.prefWidthProperty().unbind());
        cleanupActions.add(() -> darkBackgroundOverlay.prefHeightProperty().unbind());

        // Particelle (Totem)
        Pane particlesLayer = createFloatingTotems();

        // Box di Menu (Le dimensioni e i limiti ora sono gestiti nel CSS)
        VBox menuBox = new VBox(22); // Spaziatura leggermente aumentata per respirare
        menuBox.getStyleClass().add("menu-box");
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(100, 35, 40, 35));

        // Creazione Bottoni

        Button btnJoin = createImageButton("JOIN LOBBY");
        btnJoin.setOnAction(e-> btnJoinAction.run());

        Button btnResults = createImageButton("RESULTS");
        btnResults.setOnAction(e-> btnResultsAction.run());

        Button btnBack = createImageButton("BACK");
        btnBack.setOnAction(e-> btnBackAction.run());

        Button errorButton = createImageButton("ERROR");
        errorButton.setOnAction(e-> erroreAction.run());

        menuBox.getChildren().addAll( btnJoin, btnResults, errorButton, btnBack);

        // Composizione Scena
        setBackgroundImage();
        root.getChildren().addAll(particlesLayer,/* darkBackgroundOverlay,*/ menuBox, this.overlay);

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/FormMenuStyle.css"
        ).toExternalForm());

        playIntro(menuBox);
    }


    public void showOverlay(String title, String message, long timestamp) {
        // Ci assicuriamo che l'interfaccia venga aggiornata sul thread di JavaFX
        Platform.runLater(() -> {
            // Puliamo l'overlay da eventuali residui precedenti
            overlay.getChildren().clear();

            // 1. Sfondo scuro semi-trasparente leggermente più morbido per un effetto cinema
            overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

            // 2. Box centrale che conterrà il messaggio e il bottone
            VBox dialogBox = new VBox(22); // Spaziatura interna leggermente ridotta per equilibrare i pesi visivi
            dialogBox.setAlignment(Pos.CENTER);
            dialogBox.setPadding(new Insets(30));
            dialogBox.setMaxSize(450, 260); // Adattato leggermente per accomodare i testi in sicurezza

            // Stile del box centrale: colore più profondo, bordo più sottile ed elegante + ombra morbida (dropshadow)
            dialogBox.setStyle(
                    "-fx-background-color: #212121; " + // Grigio scuro moderno e profondo
                            "-fx-background-radius: 16; " +
                            "-fx-border-color: #ff4d4d; " +    // Rosso vibrante ma non saturo per gli errori
                            "-fx-border-radius: 16; " +
                            "-fx-border-width: 1.5; " +         // Bordo più sottile per un look più "clean"
                            "-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.5), 15, 0, 0, 6);" // Effetto profondità
            );

            // 3. Creazione e stilizzazione dei testi (Gerarchia Visiva)
            Text titleOverlay = new Text(title);
            titleOverlay.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
            titleOverlay.setFill(Color.valueOf("#ff4d4d")); // Colore coordinato al bordo per risaltare subito

            // Testo del messaggio
            Text txtMessaggio = new javafx.scene.text.Text(message);
            txtMessaggio.setFill(Color.valueOf("#e0e0e0")); // Bianco sporco, molto più leggibile e meno stancante del bianco puro
            txtMessaggio.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16)); // Rimosso il bold per staccare dal titolo
            txtMessaggio.setWrappingWidth(390); // Ottimizzato per i margini interni
            txtMessaggio.setTextAlignment(TextAlignment.CENTER);

            // Testo del timestamp (visto come dato secondario)
            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
            timeOverlay.setFill(Color.valueOf("#888888")); // Grigio neutro per non distrarre dal messaggio principale

            // 4. Bottone OK per chiudere
            Button okBtn = new Button("OK");

            // L'azione del bottone nasconde l'overlay e libera la visuale della root
            okBtn.setOnAction(e -> {
                overlay.setVisible(false);
                overlay.getChildren().clear(); // Svuota per liberare memoria
            });

            // Assembliamo il tutto
            dialogBox.getChildren().addAll(titleOverlay, txtMessaggio, timeOverlay, okBtn);
            overlay.getChildren().add(dialogBox);

            // Rendiamo finalmente visibile l'overlay
            overlay.setVisible(true);
        });
    }

    public void setErroreAction(Runnable erroreAction) {
        this.erroreAction = erroreAction;
    }

    private void setBackgroundImage() {
        Image bgImage = new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoScelta2.png")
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

    private Button createImageButton(String text) {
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

        return btn;
    }

    private Pane createFloatingTotems() {

        Pane pane = new Pane();
        pane.setMouseTransparent(true);

        pane.prefWidthProperty().bind(root.widthProperty());
        pane.prefHeightProperty().bind(root.heightProperty());

        cleanupActions.add(() -> pane.prefWidthProperty().unbind());
        cleanupActions.add(() -> pane.prefHeightProperty().unbind());

        Random random = new Random();

        Platform.runLater(() -> {

            if (destroyed) {
                return;
            }

            double screenWidth = pane.getWidth();
            double screenHeight = pane.getHeight();

            for (int i = 0; i < 12; i++) {

                if (destroyed) {
                    return;
                }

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

                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(10 + random.nextInt(10)), totem
                );
                rotate.setByAngle(360);
                rotate.setCycleCount(Animation.INDEFINITE);

                runningAnimations.add(move);
                runningAnimations.add(rotate);

                move.play();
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

        ParallelTransition intro = new ParallelTransition(fade, slide);
        runningAnimations.add(intro);

        intro.setOnFinished(e -> runningAnimations.remove(intro));
        intro.play();
    }


    public void setBtnBackAction(Runnable btnBackAction) {
        this.btnBackAction = btnBackAction;
    }

    public void setBtnJoinAction(Runnable btnJoinAction) {
        this.btnJoinAction = btnJoinAction;
    }

    public void setBtnResultsAction(Runnable btnResultsAction) {
        this.btnResultsAction = btnResultsAction;
    }

    @Override
    public void destroy() {

        if (destroyed) {
            return;
        }

        System.out.println("Destroy FormMenuView");

        destroyed = true;

        List<Animation> animations = new ArrayList<>(runningAnimations);
        runningAnimations.clear();

        for (Animation animation : animations) {
            try {
                animation.stop();
            } catch (Exception e) {
                System.err.println("Errore stop animazione FormMenuView: " + e.getMessage());
            }
        }

        List<Runnable> cleanups = new ArrayList<>(cleanupActions);
        cleanupActions.clear();

        for (Runnable cleanup : cleanups) {
            try {
                cleanup.run();
            } catch (Exception e) {
                System.err.println("Errore cleanup FormMenuView: " + e.getMessage());
            }
        }

        root.getChildren().clear();
        root.setBackground(null);
        root.setStyle(null);
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}