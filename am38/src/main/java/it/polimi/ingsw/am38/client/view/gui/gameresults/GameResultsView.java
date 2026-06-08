package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.database.GameResultEntry;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class GameResultsView implements GameView {

    private final ScrollPane root;
    private final StackPane content;

    private final VBox resultsPlaceholder;
    private final ScrollPane resultsScroll;

    private final ComboBox<Integer> chooseLobby;
    private final Label lblRisultato;
    private final Button backBtn;

    private Runnable backBtnAction;
    private Consumer<Integer> lobbySelectionAction;



    private final StackPane overlay;
    private Runnable errorAction;



    public GameResultsView() {
        System.out.println("[DEBUG - View] Costruttore GameResultsView avviato");

        this.root = new ScrollPane();
        this.root.setFitToWidth(true);
        this.root.setFitToHeight(true);
        this.root.setPannable(true);
        this.root.getStyleClass().add("root-scroll-pane");

        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        try {
            String cssPath = Objects.requireNonNull(
                    getClass().getResource("/it/polimi/ingsw/am38/styles/GameResultsStyle.css")
            ).toExternalForm();
            this.root.getStylesheets().add(cssPath);
        } catch (NullPointerException e) {
            System.err.println("[DEBUG - View] Errore: Impossibile trovare il file GameResultsStyle.css.");
        }

        VBox selectionBox = new VBox(20);
        selectionBox.getStyleClass().add("selection-box");
        selectionBox.setAlignment(Pos.TOP_CENTER);
        selectionBox.setPadding(new Insets(35));

        // BOX CENTRALE PIÙ GRANDE
        selectionBox.setMinWidth(900);
        selectionBox.setPrefWidth(900);
        selectionBox.setMaxWidth(900);

        VBox labelBox = createLabelBox();

        // Combo lobby
        ObservableList<Integer> lobbies = FXCollections.observableArrayList(2, 3, 4);
        this.chooseLobby = new ComboBox<>(lobbies);
        this.chooseLobby.setPromptText("Seleziona giocatori");
        this.chooseLobby.setMaxWidth(Double.MAX_VALUE);
        this.chooseLobby.setPrefWidth(520);

        this.chooseLobby.setOnAction(e -> {
            Integer value = chooseLobby.getValue();
            if (value != null && lobbySelectionAction != null) {
                lobbySelectionAction.accept(value);
            }
        });

        // Label stato
        this.lblRisultato = new Label("Nessuna lobby selezionata");
        this.lblRisultato.getStyleClass().add("result-label");

        VBox form = new VBox(18, chooseLobby, lblRisultato);
        form.setAlignment(Pos.CENTER);
        form.setFillWidth(true);
        form.setMaxWidth(520);

        // Placeholder tabella
        this.resultsPlaceholder = new VBox();
        this.resultsPlaceholder.setAlignment(Pos.TOP_CENTER);
        this.resultsPlaceholder.setFillWidth(true);
        this.resultsPlaceholder.setMaxWidth(Double.MAX_VALUE);

        // Scroll dei risultati più grande
        this.resultsScroll = new ScrollPane(resultsPlaceholder);
        this.resultsScroll.setFitToWidth(true);
        this.resultsScroll.setPannable(true);
        this.resultsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        this.resultsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        this.resultsScroll.setPrefViewportHeight(420);
        this.resultsScroll.setMinHeight(300);
        this.resultsScroll.setPrefHeight(420);
        this.resultsScroll.setMaxHeight(420);
        this.resultsScroll.getStyleClass().add("results-scroll-pane");

        VBox resultsBox = new VBox(resultsScroll);
        resultsBox.setAlignment(Pos.CENTER);
        resultsBox.setFillWidth(true);
        VBox.setVgrow(resultsScroll, Priority.ALWAYS);

        // Bottone back
        this.backBtn = new Button("Back");
        this.backBtn.getStyleClass().add("back-btn");
        this.backBtn.setOnAction(event -> {
            if (backBtnAction != null) {
                backBtnAction.run();
            }
        });

        VBox backBtnBox = new VBox(backBtn);
        backBtnBox.setAlignment(Pos.CENTER);
        backBtnBox.setPadding(new Insets(10, 0, 0, 0));


        Button errorBtn = new Button("Errore");
        errorBtn.setOnAction(event -> errorAction.run());



        // Assemblaggio
        selectionBox.getChildren().addAll(labelBox, form, resultsBox, backBtnBox, errorBtn);

        content = new StackPane(selectionBox);
        content.getStyleClass().add("content-pane");
        content.setAlignment(Pos.TOP_CENTER);

        // Margine superiore leggermente ridotto per dare più spazio visivo
        StackPane.setMargin(selectionBox, new Insets(40, 0, 40, 0));

        content.getChildren().add(this.overlay);

        root.setContent(content);
        setBackgroundImage();
    }

    public void setErrorAction(Runnable errorAction) {
        this.errorAction = errorAction;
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





    // --- GETTER UTILI ---

    public ComboBox<Integer> getChooseLobby() {
        return chooseLobby;
    }

    public Label getLblRisultato() {
        return lblRisultato;
    }

    public Button getBackBtn() {
        return backBtn;
    }

    public VBox getResultsPlaceholder() {
        return resultsPlaceholder;
    }

    // --- AZIONI INIETTATE DAL CONTROLLER ---

    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    public void setLobbySelectionAction(Consumer<Integer> lobbySelectionAction) {
        this.lobbySelectionAction = lobbySelectionAction;
    }

    // --- METODI DI AGGIORNAMENTO DELLO STATO ---

    public void showLoadingMessage(int numPlayers) {
        Platform.runLater(() -> {
            lblRisultato.setText("Caricamento risultati per " + numPlayers + " giocatori...");
            resultsPlaceholder.getChildren().clear();
        });
    }

    public void showResultsMessage(int numPlayers) {
        Platform.runLater(() ->
                lblRisultato.setText("Risultati per " + numPlayers + " giocatori")
        );
    }

    // --- POPOLAMENTO TABELLA ---

    public void populateResultsTable(List<GameResultEntry> results) {
        Platform.runLater(() -> {
            int size = (results == null) ? 0 : results.size();
            System.out.println("[DEBUG - View] Generando i nodi della tabella. Righe da processare: " + size);

            VBox tableContainer = new VBox();
            tableContainer.getStyleClass().add("table-container");
            tableContainer.setFillWidth(true);
            tableContainer.setMaxWidth(Double.MAX_VALUE);

            // Header
            HBox headerRow = new HBox();
            headerRow.getStyleClass().add("table-header");
            headerRow.setAlignment(Pos.CENTER_LEFT);

            Label h1 = createHeaderCell("Player", 300);
            Label h2 = createHeaderCell("Score", 120);
            Label h3 = createHeaderCell("Data", 260);

            headerRow.getChildren().addAll(h1, h2, h3);
            tableContainer.getChildren().add(headerRow);

            if (results == null || results.isEmpty()) {
                Label emptyLabel = new Label("Nessun risultato disponibile");
                emptyLabel.getStyleClass().add("result-label");
                emptyLabel.setPadding(new Insets(20));
                tableContainer.getChildren().add(emptyLabel);
            } else {
                for (GameResultEntry entry : results) {
                    HBox row = new HBox();
                    row.getStyleClass().add("table-row");
                    row.setAlignment(Pos.CENTER_LEFT);

                    String nickname = entry.getNickname() != null ? entry.getNickname() : "-";
                    String score = String.valueOf(entry.getScore());
                    String playedAt = formatPlayedAt(entry.getPlayedAt());

                    Label nameLabel = createDataCell(nickname, 300);
                    Label scoreLabel = createDataCell(score, 120);
                    Label dateLabel = createDataCell(playedAt, 260);

                    row.getChildren().addAll(nameLabel, scoreLabel, dateLabel);
                    tableContainer.getChildren().add(row);
                }
            }

            resultsPlaceholder.getChildren().setAll(tableContainer);
        });
    }

    private Label createHeaderCell(String text, double width) {
        Label label = new Label(text);
        label.getStyleClass().add("table-cell");
        label.setMinWidth(width);
        label.setPrefWidth(width);
        label.setMaxWidth(width);
        label.setWrapText(false);
        HBox.setHgrow(label, Priority.NEVER);
        return label;
    }

    private Label createDataCell(String text, double width) {
        Label label = new Label(text);
        label.getStyleClass().add("table-cell");
        label.setMinWidth(width);
        label.setPrefWidth(width);
        label.setMaxWidth(width);
        label.setWrapText(false);
        HBox.setHgrow(label, Priority.NEVER);
        return label;
    }

    private String formatPlayedAt(Object playedAt) {
        if (playedAt == null) {
            return "-";
        }

        String raw = String.valueOf(playedAt);

        int dotIndex = raw.indexOf('.');
        if (dotIndex > 0) {
            raw = raw.substring(0, dotIndex);
        }

        return raw.replace('T', ' ');
    }

    private void setBackgroundImage() {
        try {
            Image bgImage = new Image(
                    Objects.requireNonNull(
                            getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoRisultati.png")
                    )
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
        } catch (Exception e) {
            System.err.println("[DEBUG - View] Impossibile caricare l'immagine di sfondo: " + e.getMessage());
        }
    }

    private VBox createLabelBox() {
        VBox labelBox = new VBox();
        labelBox.setAlignment(Pos.CENTER);

        Label title = new Label("Results");
        title.getStyleClass().add("title-label");

        labelBox.getChildren().add(title);
        return labelBox;
    }

    @Override
    public Parent getRoot() {
        return root;
    }

    @Override
    public void destroy() {
        System.out.println("[DEBUG - View] Metodo destroy chiamato per GameResultsView");
        root.setContent(null);
        resultsPlaceholder.getChildren().clear();
    }
}
