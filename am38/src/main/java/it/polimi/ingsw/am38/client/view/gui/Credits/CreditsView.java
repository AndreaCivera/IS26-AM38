package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;

public class CreditsView implements GameView {

    private final StackPane root;

    private Runnable backBtnAction;

    private final StackPane overlay;

    public CreditsView() {

        root = new StackPane();
        String primitiveFontFamily = loadPrimitiveFont();


        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        root.getStyleClass().add("credits-screen");

        // Pannello centrale "Effetto Pergamena/Pietra"
        VBox glassPane = new VBox(25);
        glassPane.setAlignment(Pos.CENTER);
        glassPane.setMaxSize(700, 600);
        glassPane.getStyleClass().add("glass-container");

        // Titolo con ombra portata
        Label title = new Label("CREDITS");
        title.getStyleClass().add("main-title");

        // Separatore stilizzato
        Line sep1 = new Line(0, 0, 300, 0);
        sep1.setStroke(Color.web("#e67e22"));
        sep1.setStrokeWidth(2);

        // Contenitore Nomi
        VBox namesBox = new VBox(12);
        namesBox.setAlignment(Pos.CENTER);
        String[] members = {"Bramunti Aurora", "Cannella Marco",
                            "Civera Andrea", "Danese Tommaso"};

        for (String name : members) {
            Label n = new Label(name);
            n.getStyleClass().add("team-member");
            namesBox.getChildren().add(n);
        }

        // Sezione Gioco Originale
        VBox bottomInfo = new VBox(5);
        bottomInfo.setAlignment(Pos.CENTER);
        Label inspiredBy = new Label("Inspired by the board game by");
        inspiredBy.getStyleClass().add("inspired-text");
        Label authors = new Label("Yaniv Kahana & Simone Luciani");
        authors.getStyleClass().add("author-names");
        bottomInfo.getChildren().addAll(inspiredBy, authors);

        // Bottone Back
        Button backBtn = createImageButton("RETURN TO CAMPFIRE", loadPrimitiveFont());
        backBtn.setOnAction(event -> backBtnAction.run());
        backBtn.getStyleClass().add("custom-button");

        glassPane.getChildren().addAll(title, sep1, namesBox, bottomInfo, backBtn);
        root.getChildren().addAll(glassPane, this.overlay);

        root.getStylesheets().add(getClass().getResource("/it/polimi/ingsw/am38/styles/CreditsStyle.css").toExternalForm());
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

    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    @Override
    public void destroy() {
        root.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}