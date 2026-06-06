package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.database.GameResultEntry;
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

import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class GameResultsView implements GameView {

    private final StackPane root;
    private final ScrollPane scrollPane;

    private final GameResultsController controller;
    private final StackPane content;
    private final VBox resultsPlaceholder;
    private final ObservableList<GameResultEntry> observableResults;

    private final ScrollPane tableScroll;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public GameResultsView(GameResultsController controller) {
        this.controller = controller;

        this.root = new StackPane();
        this.root.getStyleClass().add("root-pane");

        this.scrollPane = new ScrollPane();
        this.scrollPane.setFitToWidth(true);
        this.scrollPane.setFitToHeight(true);
        this.scrollPane.getStyleClass().add("root-scroll-pane");

        this.observableResults = controller.getScoringResults();

        loadStylesheet();

        VBox selectionBox = new VBox();
        selectionBox.getStyleClass().add("selection-box");
        selectionBox.setSpacing(25);
        selectionBox.setAlignment(Pos.TOP_CENTER);
        selectionBox.setPrefWidth(600);
        selectionBox.setMaxWidth(800);

        VBox labelBox = createLabelBox();

        this.tableScroll = createTableScrollPane();

        this.resultsPlaceholder = new VBox();
        this.resultsPlaceholder.setAlignment(Pos.CENTER);
        this.resultsPlaceholder.getChildren().add(this.tableScroll);

        VBox formBox = createForm();
        VBox backBtnBox = createBtnBackBox();

        selectionBox.getChildren().addAll(
                labelBox,
                formBox,
                resultsPlaceholder,
                backBtnBox
        );

        StackPane.setMargin(selectionBox, new Insets(30, 0, 60, 0));

        this.content = new StackPane(selectionBox);
        this.content.getStyleClass().add("content-pane");
        this.content.setAlignment(Pos.TOP_CENTER);
        this.content.setMinHeight(680);

        this.scrollPane.setContent(content);
        this.root.getChildren().add(scrollPane);

        setBackgroundImage();
        setupListListener();
    }

    private void loadStylesheet() {
        try {
            String cssPath = Objects.requireNonNull(
                    getClass().getResource("/it/polimi/ingsw/am38/styles/GameResultsStyle.css")
            ).toExternalForm();

            this.root.getStylesheets().add(cssPath);

        } catch (NullPointerException e) {
            System.err.println("[DEBUG - View] Errore: impossibile trovare GameResultsStyle.css. Controlla il percorso delle risorse.");
        }
    }

    private ScrollPane createTableScrollPane() {
        ScrollPane scrollPane = new ScrollPane();

        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(320);
        scrollPane.setMaxHeight(320);
        scrollPane.setMinHeight(0);

        scrollPane.getStyleClass().add("table-scroll");

        return scrollPane;
    }

    private void setupListListener() {
        observableResults.addListener((ListChangeListener<GameResultEntry>) change -> {
            Platform.runLater(() -> tableScroll.setContent(createResultsTable()));
        });
    }

    private VBox createBtnBackBox() {
        VBox backBtnBox = new VBox();
        backBtnBox.setAlignment(Pos.CENTER);

        VBox.setMargin(backBtnBox, new Insets(20, 0, 0, 0));

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-btn");
        backBtn.setOnAction(e -> controller.handleBack());

        backBtnBox.getChildren().add(backBtn);

        return backBtnBox;
    }

    private void setBackgroundImage() {
        try {
            Image bgImage = new Image(
                    Objects.requireNonNull(
                            getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoRisultati.png")
                    )
            );

            BackgroundSize backgroundSize = new BackgroundSize(
                    100,
                    100,
                    true,
                    true,
                    false,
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
        labelBox.setAlignment(Pos.CENTER);

        Label title = new Label("Results");
        title.getStyleClass().add("title-label");

        labelBox.getChildren().add(title);

        return labelBox;
    }

    private VBox createForm() {
        ObservableList<Integer> lobbies = FXCollections.observableArrayList(2, 3, 4);

        ComboBox<Integer> chooseLobby = new ComboBox<>(lobbies);
        chooseLobby.setPromptText("Seleziona giocatori");

        Label lblRisultato = new Label("Nessuna lobby selezionata");
        lblRisultato.getStyleClass().add("result-label");

        chooseLobby.setOnAction(e -> {
            Integer numPlayers = chooseLobby.getValue();

            if (numPlayers != null) {
                controller.handleChoice(numPlayers);

                lblRisultato.setText(
                        "Caricamento risultati per " + numPlayers + " giocatori..."
                );

                tableScroll.setContent(null);
            }
        });

        VBox form = new VBox(15, chooseLobby, lblRisultato);
        form.setAlignment(Pos.CENTER);

        return form;
    }

    private VBox createResultsTable() {
        VBox tableContainer = new VBox(5);
        tableContainer.getStyleClass().add("table-container");

        tableContainer.getChildren().add(
                createRow("Player", "Score", "Date", true, false)
        );

        int index = 0;

        for (GameResultEntry entry : observableResults) {
            tableContainer.getChildren().add(
                    createRow(
                            entry.getNickname(),
                            String.valueOf(entry.getScore()),
                            formatPlayedAt(entry),
                            false,
                            index % 2 == 0
                    )
            );

            index++;
        }

        return tableContainer;
    }

    private String formatPlayedAt(GameResultEntry entry) {
        if (entry.getPlayedAt() == null) {
            return "-";
        }

        return entry.getPlayedAt().format(DATE_FORMATTER);
    }

    private HBox createRow(
            String name,
            String score,
            String date,
            boolean isHeader,
            boolean evenRow
    ) {
        HBox row = new HBox();

        if (isHeader) {
            row.getStyleClass().add("table-header");
        } else {
            row.getStyleClass().add("table-row");

            if (evenRow) {
                row.getStyleClass().add("table-row-even");
            } else {
                row.getStyleClass().add("table-row-odd");
            }
        }

        Label nameLabel = new Label(name);
        Label scoreLabel = new Label(score);
        Label dateLabel = new Label(date);

        nameLabel.getStyleClass().addAll("table-cell", "col-name");
        scoreLabel.getStyleClass().addAll("table-cell", "col-score");
        dateLabel.getStyleClass().addAll("table-cell", "col-date");

        nameLabel.setAlignment(Pos.CENTER_LEFT);
        scoreLabel.setAlignment(Pos.CENTER);
        dateLabel.setAlignment(Pos.CENTER_RIGHT);

        nameLabel.setMaxWidth(Double.MAX_VALUE);
        scoreLabel.setMaxWidth(Double.MAX_VALUE);
        dateLabel.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(nameLabel, Priority.ALWAYS);
        HBox.setHgrow(scoreLabel, Priority.NEVER);
        HBox.setHgrow(dateLabel, Priority.ALWAYS);

        row.getChildren().addAll(nameLabel, scoreLabel, dateLabel);

        return row;
    }

    @Override
    public Parent getRoot() {
        return root;
    }

    @Override
    public void destroy() {
        this.scrollPane.setContent(null);
        this.root.getChildren().clear();
    }
}