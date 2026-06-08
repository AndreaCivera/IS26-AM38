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
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.concurrent.ThreadLocalRandom;

public class MainMenuView implements GameView {

    private final StackPane root;
    private final StackPane overlay;

    private Runnable playBtnAction;
    private Runnable creditsBtnAction;


    private Runnable erroreAction;

    public MainMenuView() {

        root = new StackPane();
        root.getStyleClass().add("root");
        this.overlay = new StackPane();

        String primitiveFontFamily = loadPrimitiveFont();

        ImageView background = createBackground();
        Pane light = createFireLightLayer();
        Pane particles = createParticlesLayer();

        VBox btnBox = createMenu();

        Button playBtn = createImageButton("PLAY", primitiveFontFamily);
        playBtn.setOnAction(e-> playBtnAction.run());
        Button creditsBtn = createImageButton("CREDITS", primitiveFontFamily);
        creditsBtn.setOnAction(e-> creditsBtnAction.run());
        btnBox.getChildren().addAll(playBtn, creditsBtn);


        Button riceviErrore = createImageButton("ERROR", primitiveFontFamily);
        riceviErrore.setOnAction(e-> erroreAction.run());
        btnBox.getChildren().add(riceviErrore);


        setBackgroundImage();

        this.overlay.setVisible(false);
        root.getChildren().addAll(particles, btnBox, overlay);

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/MainMenuStyle.css"
        ).toExternalForm());

        Platform.runLater(() -> playIntro(btnBox));
    }

    private void setBackgroundImage() {
        Image bgImage = new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoMenu.png")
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
            titleOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.BOLD, 22));
            titleOverlay.setFill(Color.valueOf("#ff4d4d")); // Colore coordinato al bordo per risaltare subito

            // Testo del messaggio
            Text txtMessaggio = new javafx.scene.text.Text(message);
            txtMessaggio.setFill(Color.valueOf("#e0e0e0")); // Bianco sporco, molto più leggibile e meno stancante del bianco puro
            txtMessaggio.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16)); // Rimosso il bold per staccare dal titolo
            txtMessaggio.setWrappingWidth(390); // Ottimizzato per i margini interni
            txtMessaggio.setTextAlignment(TextAlignment.CENTER);

            // Testo del timestamp (visto come dato secondario)
            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 13));
            timeOverlay.setFill(Color.valueOf("#888888")); // Grigio neutro per non distrarre dal messaggio principale

            // 4. Bottone OK per chiudere
            Button okBtn = createImageButton("OK", loadPrimitiveFont());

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



    private Button createImageButton(String text, String fontFamily) {
        Button btn = new Button(text);

        btn.setFont(Font.font(fontFamily, FontWeight.BOLD, 18));
        btn.setTextFill(Color.WHITE);

        try {
            String buttonImagePath = "/it/polimi/ingsw/am38/images/button.png";
            Image img = new Image(getClass().getResourceAsStream(buttonImagePath));
            ImageView imgView = new ImageView(img);

            imgView.setPreserveRatio(true);
            imgView.setFitWidth(300);
            btn.setGraphic(imgView);
            btn.setContentDisplay(ContentDisplay.CENTER);

        } catch (Exception e) {
            System.err.println("Immagine del bottone non trovata.");
        }

        btn.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        btn.getStyleClass().add("image-button");

        return btn;
    }

    private ImageView createBackground() {
        ImageView bg = new ImageView(
                new Image(getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/backgrounds/sfondoMenu.png")
                )
        );
        bg.getStyleClass().add("bg");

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

    private VBox createMenu() {
        VBox box = new VBox(32);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        StackPane.setAlignment(box, Pos.BOTTOM_CENTER);
        StackPane.setMargin(box, new Insets(100, 0, 0, 0));

        return box;
    }

    private void playIntro(VBox menu) {
        menu.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.seconds(1), menu);
        f.setToValue(1);

        TranslateTransition t = new TranslateTransition(Duration.seconds(1), menu);
        t.setFromY(120);
        t.setToY(60);

        new ParallelTransition(f, t).play();
    }

    private String loadPrimitiveFont() {
        String fontPath = "/it/polimi/ingsw/am38/fonts/primitive.ttf";
        String fontFamily = "Georgia"; // Fallback di base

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

    public void setCreditsBtnAction(Runnable creditsBtnAction) {
        this.creditsBtnAction = creditsBtnAction;
    }

    public void setPlayBtnAction(Runnable playBtnAction) {
        this.playBtnAction = playBtnAction;
    }

    public void setErroreAction(Runnable erroreAction) {
        this.erroreAction = erroreAction;
    }

    @Override
    public void destroy() {
        System.out.println("Destroy MainMenuView");

        Object savedTimeline = root.getProperties().get("particlesTimeline");
        if (savedTimeline instanceof Timeline) {
            ((Timeline) savedTimeline).stop();
        }

        root.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}