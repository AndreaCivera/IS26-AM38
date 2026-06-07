package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.client.view.gui.GameView;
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

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class GameResultsView implements GameView {

    private final ScrollPane root;
    private final StackPane content;
    private final VBox resultsPlaceholder;

    private final ComboBox<Integer> chooseLobby;
    private final Label lblRisultato;

    private Runnable backBtnAction;
    private Consumer<Integer> lobbySelectionAction;

    public GameResultsView() {
        System.out.println("[DEBUG - View] Costruttore GameResultsView avviato");

        this.root = new ScrollPane();
        this.root.setFitToWidth(true);
        this.root.getStyleClass().add("root-scroll-pane");

        try {
            String cssPath = Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/am38/styles/GameResultsStyle.css")).toExternalForm();
            this.root.getStylesheets().add(cssPath);
        } catch (NullPointerException e) {
            System.err.println("[DEBUG - View] Errore: Impossibile trovare il file style.css.");
        }

        VBox selectionBox = new VBox();
        selectionBox.getStyleClass().add("selection-box");

        VBox labelBox = createLabelBox();

        // Inizializzazione controlli del Form
        ObservableList<Integer> lobbies = FXCollections.observableArrayList(2, 3, 4);
        this.chooseLobby = new ComboBox<>(lobbies);
        this.chooseLobby.setPromptText("Seleziona giocatori");

        // Gestione interna dell'evento: quando cambia il valore, avvisa il Controller tramite il Consumer
        this.chooseLobby.setOnAction(e -> {
            Integer value = chooseLobby.getValue();
            if (value != null && lobbySelectionAction != null) {
                lobbySelectionAction.accept(value);
            }
        });

        this.lblRisultato = new Label("Nessuna lobby selezionata");
        lblRisultato.getStyleClass().add("result-label");

        VBox form = new VBox(15, chooseLobby, lblRisultato);
        form.setAlignment(Pos.CENTER);

        // Contenitore dinamico per la tabella
        this.resultsPlaceholder = new VBox();
        this.resultsPlaceholder.setAlignment(Pos.CENTER);

        // Inizializzazione Bottone Back
        VBox backBtnBox = new VBox();
        VBox.setMargin(backBtnBox, new Insets(20, 0, 0, 0));
        Button backBtn = new Button("Back");
        backBtn.setOnAction(event -> {
            if (backBtnAction != null) {
                backBtnAction.run();
            }
        });
        backBtn.getStyleClass().add("back-btn");
        backBtnBox.getChildren().addAll(backBtn);
        backBtnBox.setAlignment(Pos.CENTER);

        // Assemblaggio della struttura
        selectionBox.getChildren().addAll(labelBox, form, resultsPlaceholder, backBtnBox);
        selectionBox.setSpacing(10);

        selectionBox.setMinWidth(700);
        selectionBox.setPrefWidth(700);
        selectionBox.setMaxWidth(700);
        selectionBox.setMinHeight(500);
        selectionBox.setPrefHeight(500);
        selectionBox.setMaxHeight(500);
        selectionBox.setAlignment(Pos.TOP_CENTER);
        StackPane.setMargin(selectionBox, new Insets(60, 0, 0, 0));

        content = new StackPane(selectionBox);
        content.getStyleClass().add("content-pane");
        content.setAlignment(Pos.TOP_CENTER);

        root.setContent(content);
        setBackgroundImage();
    }

    // --- AZIONI INIETTATE DAL CONTROLLER ---

    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    public void setLobbySelectionAction(Consumer<Integer> lobbySelectionAction) {
        this.lobbySelectionAction = lobbySelectionAction;
    }

    // --- METODI DI AGGIORNAMENTO GRAFICO DELLO STATO ---

    public void showLoadingMessage(int numPlayers) {
        this.lblRisultato.setText("Caricamento risultati per " + numPlayers + " giocatori...");
        this.resultsPlaceholder.getChildren().clear();
    }

    public void showResultsMessage(int numPlayers) {
        this.lblRisultato.setText("Risultati per " + numPlayers + " giocatori");
    }

    // --- METODO DI AGGIORNAMENTO GRAFICO DELLA TABELLA ---

    public void populateResultsTable(List<GameResultEntry> results) {
        System.out.println("[DEBUG - View] Generando i nodi della tabella. Righe da processare: " + results.size());

        VBox tableContainer = new VBox();
        tableContainer.getStyleClass().add("table-container");

        // Intestazione
        HBox headerRow = new HBox();
        headerRow.getStyleClass().add("table-header");
        Label h1 = new Label("Player"); h1.getStyleClass().addAll("table-cell", "col-name");
        Label h2 = new Label("Score"); h2.getStyleClass().addAll("table-cell", "col-score");
        Label h4 = new Label("Data"); h4.getStyleClass().addAll("table-cell", "col-lobby");
        headerRow.getChildren().addAll(h1, h2, h4);
        tableContainer.getChildren().add(headerRow);

        // Righe Dati
        for (GameResultEntry entry : results) {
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

        resultsPlaceholder.getChildren().setAll(tableContainer);
    }

    private void setBackgroundImage() {
        try {
            Image bgImage = new Image(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoRisultati.png"));
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
            BackgroundImage backgroundImage = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
            root.setBackground(new Background(backgroundImage));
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

    @Override
    public Parent getRoot() { return root; }

    @Override
    public void destroy() {
        System.out.println("[DEBUG - View] Metodo destroy chiamato per GameResultsView");
        this.root.setContent(null);
    }
}