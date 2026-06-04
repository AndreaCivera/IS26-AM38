package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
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

import java.util.Objects;

public class GameResultsView implements GameView {

    private final ScrollPane root;
    private final GameResultsController controller;
    private final StackPane content;
    private final VBox resultsPlaceholder;
    private final ObservableList<GameResultEntry> observableResults;

    public GameResultsView(GameResultsController controller) {
        System.out.println("[DEBUG - View] Costruttore GameResultsView avviato");
        this.controller = controller;

        this.root = new ScrollPane();
        this.root.setFitToWidth(true);
        this.root.getStyleClass().add("root-scroll-pane");

        // Recuperiamo il riferimento alla lista osservabile dal controller
        this.observableResults = controller.getScoringResults();
        System.out.println("[DEBUG - View] Agganciata ObservableList. Elementi attuali al boot: " + observableResults.size());

        try {
            String cssPath = Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/am38/styles/GameResultsStyle.css")).toExternalForm();
            this.root.getStylesheets().add(cssPath);
            System.out.println("[DEBUG - View] CSS caricato correttamente da: " + cssPath);
        } catch (NullPointerException e) {
            System.err.println("[DEBUG - View] Erreore: Impossibile trovare il file style.css. Controlla il percorso delle risorse.");
        }

        VBox selectionBox = new VBox();
        selectionBox.getStyleClass().add("selection-box");

        VBox labelBox = createLabelBox();
        VBox formBox = createForm();

        // Inizializziamo il contenitore vuoto che conterrà la tabella
        this.resultsPlaceholder = new VBox();
        this.resultsPlaceholder.setAlignment(Pos.CENTER);

        VBox backBtnBox = createBtnBackBox();

        // Assembliamo la struttura verticale dentro il box semitrasparente
        selectionBox.getChildren().addAll(labelBox, formBox, resultsPlaceholder, backBtnBox);
        selectionBox.setSpacing(10);

        selectionBox.setMinWidth(700);
        selectionBox.setPrefWidth(700);
        selectionBox.setMaxWidth(700);

        selectionBox.setMinHeight(800);
        selectionBox.setPrefHeight(800);
        selectionBox.setMaxHeight(800);

        selectionBox.setAlignment(Pos.TOP_CENTER);
        StackPane.setMargin(selectionBox, new Insets(60, 0, 0, 0));

        content = new StackPane(selectionBox);
        content.getStyleClass().add("content-pane");
        content.setAlignment(Pos.TOP_CENTER);

        root.setContent(content);
        setBackgroundImage();

        // Attiviamo il listener per i futuri aggiornamenti di rete
        setupListListener();
    }

    /**
     * Configura il ChangeListener sulla lista dei punteggi
     */
    private void setupListListener() {
        System.out.println("[DEBUG - View] Configurazione del ListChangeListener sulla classifica...");

        observableResults.addListener((ListChangeListener<GameResultEntry>) change -> {
            System.out.println("[DEBUG - View] EVENTO: L'ObservableList è cambiata! Elementi totali ora: " + observableResults.size());

            // Forziamo l'aggiornamento sul thread grafico di JavaFX
            Platform.runLater(() -> {
                System.out.println("[DEBUG - View] Svuoto il placeholder e rigenero la tabella dei risultati...");
                resultsPlaceholder.getChildren().setAll(createResultsTable());
                System.out.println("[DEBUG - View] Tabella aggiornata a schermo con successo.");
            });
        });
    }

    private VBox createBtnBackBox(){
        VBox backBtnBox = new VBox();
        VBox.setMargin(backBtnBox, new Insets(20, 0, 0, 0));

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-btn");
        backBtn.setOnAction(e -> controller.handleBack());
        backBtnBox.getChildren().addAll(backBtn);

        backBtnBox.setAlignment(Pos.CENTER);
        return backBtnBox;
    }

    private void setBackgroundImage() {
        try {
            Image bgImage = new Image(
                    getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoRisultati.png")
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
            System.out.println("[DEBUG - View] Sfondo impostato correttamente.");
        } catch (Exception e) {
            System.err.println("[DEBUG - View] Impossibile caricare l'immagine di sfondo: " + e.getMessage());
        }
    }

    private VBox createLabelBox() {
        VBox labelBox = new VBox();
        Label title = new Label("Results");
        title.getStyleClass().add("title-label");
        labelBox.getChildren().add(title);
        labelBox.setAlignment(Pos.CENTER);
        return labelBox;
    }

    private VBox createForm() {
        // Popoliamo la ComboBox con numeri interi (Integer) coerenti con handleChoice
        ObservableList<Integer> lobbies = FXCollections.observableArrayList(2, 3, 4);

        ComboBox<Integer> chooseLobby = new ComboBox<>(lobbies);
        chooseLobby.setPromptText("Seleziona giocatori");

        Label lblRisultato = new Label("Nessuna lobby selezionata");
        lblRisultato.getStyleClass().add("result-label");

        chooseLobby.setOnAction(e -> {
            Integer numPlayers = chooseLobby.getValue();
            if (numPlayers != null) {
                System.out.println("[DEBUG - View] Interazione: ComboBox selezionata -> Opzione scelta: " + numPlayers);

                // Richiesta di rete asincrona passata al controller
                controller.handleChoice(numPlayers);

                lblRisultato.setText("Caricamento risultati per " + numPlayers + " giocatori...");

                // Puliamo la vecchia tabella per feedback visivo immediato dell'attesa
                resultsPlaceholder.getChildren().clear();
            }
        });

        VBox form = new VBox(15, chooseLobby, lblRisultato);
        form.setAlignment(Pos.CENTER);
        return form;
    }

    /**
     * Genera dinamicamente la struttura dei nodi per la tabella basandosi sulla lista attuale
     */
    private VBox createResultsTable() {
        System.out.println("[DEBUG - View] Generando i nodi della tabella. Righe da processare: " + observableResults.size());

        VBox tableContainer = new VBox();
        tableContainer.getStyleClass().add("table-container");

        // Creazione Riga Intestazione
        HBox headerRow = new HBox();
        headerRow.getStyleClass().add("table-header");

        Label h1 = new Label("Player");
        h1.getStyleClass().addAll("table-cell", "col-name");

        Label h2 = new Label("Score");
        h2.getStyleClass().addAll("table-cell", "col-score");

        Label h4 = new Label("Data");
        h4.getStyleClass().addAll("table-cell", "col-lobby");

        headerRow.getChildren().addAll(h1, h2, h4);
        tableContainer.getChildren().add(headerRow);

        // Creazione Righe Dati dei Giocatori
        for (GameResultEntry entry : observableResults) {
            HBox row = new HBox();
            row.getStyleClass().add("table-row");

            Label nameLabel = new Label(entry.getNickname());
            nameLabel.getStyleClass().addAll("table-cell", "col-name");

            Label scoreLabel = new Label(String.valueOf(entry.getScore()));
            scoreLabel.getStyleClass().addAll("table-cell", "col-score");

            Label dataLabel = new Label(String.valueOf(entry.getPlayedAt()));
            dataLabel.getStyleClass().addAll("table-cell", "col-lobby");

            row.getChildren().addAll(nameLabel, scoreLabel, dataLabel);
            tableContainer.getChildren().add(row);
        }

        System.out.println("[DEBUG - View] Struttura nodi tabella completata.");
        return tableContainer;
    }

    @Override
    public Parent getRoot() {
        return root;
    }

    @Override
    public void destroy() {
        System.out.println("[DEBUG - View] Metodo destroy chiamato per GameResultsView");
        this.root.setContent(null);
    }
}