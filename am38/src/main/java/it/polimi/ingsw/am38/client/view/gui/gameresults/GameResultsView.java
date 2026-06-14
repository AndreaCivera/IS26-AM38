package it.polimi.ingsw.am38.client.view.gui.gameresults;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.database.GameResultEntry;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;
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

    public GameResultsView() {

        this.root = new ScrollPane();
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

        VBox labelBox = createLabelBox();

        ObservableList<Integer> lobbies = FXCollections.observableArrayList(2, 3, 4, 5);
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

        this.lblRisultato = new Label("Nessuna lobby selezionata");
        this.lblRisultato.getStyleClass().add("result-label");

        VBox form = new VBox(18, chooseLobby, lblRisultato);
        form.getStyleClass().add("form-box");

        this.resultsPlaceholder = new VBox();
        this.resultsPlaceholder.getStyleClass().add("results-placeholder");

        this.resultsScroll = new ScrollPane(resultsPlaceholder);
        this.resultsScroll.getStyleClass().add("results-scroll-pane");

        VBox resultsBox = new VBox(resultsScroll);
        resultsBox.setAlignment(Pos.CENTER);
        resultsBox.setFillWidth(true);
        VBox.setVgrow(resultsScroll, Priority.ALWAYS);

        this.backBtn = createImageButton("Back", loadPrimitiveFont());
        this.backBtn.setOnAction(event -> {
            if (backBtnAction != null) {
                backBtnAction.run();
            }
        });

        VBox backBtnBox = new VBox(backBtn);
        backBtnBox.getStyleClass().add("back-button-container");

        selectionBox.getChildren().addAll(labelBox, form, resultsBox, backBtnBox);

        content = new StackPane(selectionBox);
        content.getStyleClass().add("content-pane");

        StackPane.setMargin(selectionBox, new Insets(40, 0, 40, 0));

        content.getChildren().add(this.overlay);

        root.setContent(content);
        setBackgroundImage();

    }

    public void showOverlay(String title, String message, long timestamp) {
        Platform.runLater(() -> {

            overlay.getChildren().clear();
            overlay.getStyleClass().add("overlay-pane");

            VBox dialogBox = new VBox();
            dialogBox.getStyleClass().add("dialog-box");

            Text titleOverlay = new Text(title);
            titleOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.BOLD, 22));
            titleOverlay.getStyleClass().add("dialog-title");


            Text txtMessaggio = new javafx.scene.text.Text(message);
            txtMessaggio.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16));
            txtMessaggio.getStyleClass().add("dialog-message");

            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 13));
            timeOverlay.getStyleClass().add("dialog-timestamp");

            Button okBtn = createImageButton("OK", loadPrimitiveFont());

            okBtn.setOnAction(e -> {
                overlay.setVisible(false);
                overlay.getChildren().clear();
            });

            dialogBox.getChildren().addAll(titleOverlay, txtMessaggio, timeOverlay, okBtn);
            overlay.getChildren().add(dialogBox);

            overlay.setVisible(true);
        });
    }





    private Button createImageButton(String text, String fontFamily) {
        Button btn = new Button(text);

        btn.setStyle("-fx-font-family: '" + fontFamily + "';");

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

        btn.getStyleClass().add("image-button");

        return btn;
    }




    private String loadPrimitiveFont() {
        String fontPath = "/it/polimi/ingsw/am38/fonts/primitive.ttf";
        String fontFamily = "Georgia";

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




    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    public void setLobbySelectionAction(Consumer<Integer> lobbySelectionAction) {
        this.lobbySelectionAction = lobbySelectionAction;
    }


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


    public void populateResultsTable(List<GameResultEntry> results) {
        Platform.runLater(() -> {
            int size = (results == null) ? 0 : results.size();
            System.out.println("[DEBUG - View] Generando i nodi della tabella. Righe da processare: " + size);

            VBox tableContainer = new VBox();
            tableContainer.getStyleClass().add("table-container");
            tableContainer.setFillWidth(true);
            tableContainer.setMaxWidth(Double.MAX_VALUE);

            HBox headerRow = new HBox();
            headerRow.getStyleClass().add("table-header");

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
