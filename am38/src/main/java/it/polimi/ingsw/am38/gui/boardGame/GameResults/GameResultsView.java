package it.polimi.ingsw.am38.gui.boardGame.GameResults;

import it.polimi.ingsw.am38.gui.GameView;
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

public class GameResultsView implements GameView {

    private final ScrollPane root;
    private final GameResultsController controller;
    private final StackPane content;

    // NUOVO: Contenitore fisso che ospiterà la tabella dei risultati sotto il form
    private final VBox resultsPlaceholder;

    public GameResultsView(GameResultsController controller) {

        this.controller = controller;
        this.root = new ScrollPane();
        this.root.setFitToWidth(true);
        this.root.getStyleClass().add("root-scroll-pane");

        try {
            String cssPath = Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/am38/styles/GameResultsStyle.css")).toExternalForm();
            this.root.getStylesheets().add(cssPath);
        } catch (NullPointerException e) {
            System.err.println("Errore: Impossibile trovare il file style.css. Controlla il percorso delle risorse.");
        }

        VBox selectionBox = new VBox();
        selectionBox.getStyleClass().add("selection-box");

        VBox labelBox = createLabelBox();
        VBox formBox = createForm();

        // Inizializziamo il placeholder vuoto
        this.resultsPlaceholder = new VBox();
        this.resultsPlaceholder.setAlignment(Pos.CENTER);

        VBox backBtnBox = createBtnBackBox();

        // MODIFICATO: Inseriamo il placeholder nella VBox principale tra il form e il pulsante back
        selectionBox.getChildren().addAll(labelBox, formBox, resultsPlaceholder, backBtnBox);
        selectionBox.setSpacing(10);
        selectionBox.setAlignment(Pos.TOP_CENTER);
        StackPane.setMargin(selectionBox, new Insets(60, 0, 0, 0));

        content = new StackPane(selectionBox);
        content.getStyleClass().add("content-pane");
        content.setAlignment(Pos.TOP_CENTER);

        root.setContent(content);
        setBackgroundImage();
    }

    private VBox createBtnBackBox(){
        VBox backBtnBox = new VBox();
        VBox.setMargin(backBtnBox,  new Insets(20, 0, 0, 0));

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("back-btn");
        backBtn.setOnAction( e -> controller.handleBack());
        backBtnBox.getChildren().addAll(backBtn);

        backBtnBox.setAlignment(Pos.CENTER);
        return backBtnBox;
    }

    private void setBackgroundImage() {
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
        ObservableList<String> lobbies = FXCollections.observableArrayList(
                "Gioco1",
                "Gioco2",
                "Gioco3",
                "M"
        );

        ComboBox<String> chooseLobby = new ComboBox<>(lobbies);
        chooseLobby.setPromptText("Seleziona la lobby");

        Label lblRisultato = new Label("Nessuna lobby selezionata");
        lblRisultato.getStyleClass().add("result-label");

        // MODIFICATO: Ora aggiorniamo il contenuto del placeholder dedicato dentro la VBox
        chooseLobby.setOnAction(e -> {
            controller.handleChoice(chooseLobby.getValue());
            lblRisultato.setText("Hai selezionato: " + chooseLobby.getValue());

            // Svuota i risultati precedenti (se presenti) e inserisce la nuova tabella
            resultsPlaceholder.getChildren().setAll(createResults());
        });

        VBox form = new VBox(15, chooseLobby, lblRisultato);
        form.setAlignment(Pos.CENTER);
        return form;
    }

    private VBox createResults() {
        List<List<String>> parameters = controller.getParameters();

        VBox tableContainer = new VBox();
        tableContainer.getStyleClass().add("table-container");

        HBox headerRow = new HBox();
        headerRow.getStyleClass().add("table-header");

        Label h1 = new Label("Player");
        h1.getStyleClass().addAll("table-cell", "col-name");

        Label h2 = new Label("Score");
        h2.getStyleClass().addAll("table-cell", "col-score");

        Label h3 = new Label("Lobby");
        h3.getStyleClass().addAll("table-cell", "col-lobby");

        headerRow.getChildren().addAll(h1, h2, h3);
        tableContainer.getChildren().add(headerRow);

        for (List<String> rowData : parameters) {
            if (rowData.size() >= 3) {
                HBox row = new HBox();
                row.getStyleClass().add("table-row");

                Label nameLabel = new Label(rowData.get(0));
                nameLabel.getStyleClass().addAll("table-cell", "col-name");

                Label scoreLabel = new Label(rowData.get(1));
                scoreLabel.getStyleClass().addAll("table-cell", "col-score");

                Label lobbyLabel = new Label(rowData.get(2));
                lobbyLabel.getStyleClass().addAll("table-cell", "col-lobby");

                row.getChildren().addAll(nameLabel, scoreLabel, lobbyLabel);
                tableContainer.getChildren().add(row);
            }
        }
        return tableContainer;
    }

    @Override
    public Parent getRoot() {
        return root;
    }

    @Override
    public void destroy() {
        System.out.println("Destroy GameResultsView");
        this.root.setContent(null);
    }
}