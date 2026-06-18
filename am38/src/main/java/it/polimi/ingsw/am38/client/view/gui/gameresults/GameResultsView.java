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
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * View for the game results screen.
 * <p>
 * This view allows the user to select a leaderboard by number of players,
 * displays the retrieved results, and shows notification overlays.
 * </p>
 */
public class GameResultsView implements GameView {

    /**
     * The root scroll pane of the view.
     */
    private final ScrollPane root;

    /**
     * The container used to display result rows.
     */
    private final VBox resultsPlaceholder;

    /**
     * The combo box used to choose the leaderboard by number of players.
     */
    private final ComboBox<Integer> chooseLobby;

    /**
     * The label used to display the current results status.
     */
    private final Label lblRisultato;

    /**
     * The button used to navigate back.
     */
    private final Button backBtn;

    /**
     * The cached image used for image-based buttons.
     */
    private Image buttonImage;

    /**
     * The action executed when the back button is pressed.
     */
    private Runnable backBtnAction;

    /**
     * The action executed when a leaderboard option is selected.
     */
    private Consumer<Integer> lobbySelectionAction;

    /**
     * The overlay container used to display notifications.
     */
    private final StackPane overlay;

    /**
     * The action executed when this view is destroyed.
     */
    private Runnable onDestroyAction;

    /**
     * Indicates whether this view has already been destroyed.
     */
    private boolean destroyed = false;

    /**
     * Creates a new game results view.
     */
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

        ScrollPane resultsScroll = new ScrollPane(resultsPlaceholder);
        resultsScroll.getStyleClass().add("results-scroll-pane");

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

        StackPane content = new StackPane(selectionBox);
        content.getStyleClass().add("content-pane");

        StackPane.setMargin(selectionBox, new Insets(40, 0, 40, 0));

        content.getChildren().add(this.overlay);

        root.setContent(content);
        setBackgroundImage();

    }

    /**
     * Shows a notification overlay.
     *
     * @param title the notification title
     * @param message the notification message
     * @param timestamp the notification timestamp
     */
    public void showOverlay(String title, String message, long timestamp) {
        runFx(() -> {
            overlay.getChildren().clear();

            if (!overlay.getStyleClass().contains("overlay-pane")) {
                overlay.getStyleClass().add("overlay-pane");
            }

            VBox dialogBox = new VBox();
            dialogBox.getStyleClass().add("dialog-box");

            Text titleOverlay = new Text(title != null ? title : "");
            titleOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.BOLD, 22));
            titleOverlay.getStyleClass().add("dialog-title");

            Text txtMessaggio = new Text(message != null ? message : "");
            txtMessaggio.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16));
            txtMessaggio.getStyleClass().add("dialog-message");

            Text timeOverlay = new Text("Timestamp: " + timestamp);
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

    /**
     * Creates a button using an image background.
     *
     * @param text the button text
     * @param fontFamily the font family used by the button
     * @return the created button
     */
    private Button createImageButton(String text, String fontFamily) {
        Button btn = new Button(text);

        btn.setStyle("-fx-font-family: '" + fontFamily + "';");

        try {
            if (buttonImage == null) {
                String buttonImagePath = "/it/polimi/ingsw/am38/images/button.png";
                buttonImage = new Image(
                        Objects.requireNonNull(getClass().getResource(buttonImagePath)).toExternalForm(),
                        300,
                        0,
                        true,
                        true
                );
            }

            ImageView imgView = new ImageView(buttonImage);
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

    /**
     * Loads the primitive font used by the game results view.
     *
     * @return the loaded font family, or the fallback font family if loading fails
     */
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

    /**
     * Sets the action executed when the back button is pressed.
     *
     * @param backBtnAction the back button action
     */
    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    /**
     * Sets the action executed when a leaderboard option is selected.
     *
     * @param lobbySelectionAction the leaderboard selection action
     */
    public void setLobbySelectionAction(Consumer<Integer> lobbySelectionAction) {
        this.lobbySelectionAction = lobbySelectionAction;
    }

    /**
     * Shows a loading message for the selected leaderboard.
     *
     * @param numPlayers the selected number of players
     */
    public void showLoadingMessage(int numPlayers) {
        runFx(() -> {
            lblRisultato.setText("Caricamento risultati per " + numPlayers + " giocatori...");
            resultsPlaceholder.getChildren().clear();
        });
    }

    /**
     * Shows a results message for the selected leaderboard.
     *
     * @param numPlayers the selected number of players
     */
    public void showResultsMessage(int numPlayers) {
        runFx(() ->
                lblRisultato.setText("Risultati per " + numPlayers + " giocatori")
        );
    }

    /**
     * Populates the results table with the specified entries.
     *
     * @param results the result entries to display
     */
    public void populateResultsTable(List<GameResultEntry> results) {
        runFx(() -> {
            int size = results == null ? 0 : results.size();
            System.out.println("[DEBUG - View] Generando i nodi della tabella. Righe da processare: " + size);

            VBox tableContainer = new VBox();
            tableContainer.getStyleClass().add("table-container");
            tableContainer.setFillWidth(true);
            tableContainer.setMaxWidth(Double.MAX_VALUE);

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
                    if (entry == null) {
                        continue;
                    }

                    HBox row = new HBox();
                    row.getStyleClass().add("table-row");
                    row.setAlignment(Pos.CENTER_LEFT);

                    String nickname = entry.getNickname() != null
                            ? entry.getNickname()
                            : "-";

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

    /**
     * Creates a header cell for the results table.
     *
     * @param text the cell text
     * @param width the cell width
     * @return the created header cell
     */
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

    /**
     * Creates a data cell for the results table.
     *
     * @param text the cell text
     * @param width the cell width
     * @return the created data cell
     */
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

    /**
     * Formats a played-at value for display.
     *
     * @param playedAt the played-at value to format
     * @return the formatted played-at value
     */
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

    /**
     * Sets the background image of the results screen.
     */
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

    /**
     * Creates the title label container.
     *
     * @return the created label container
     */
    private VBox createLabelBox() {
        VBox labelBox = new VBox();
        labelBox.setAlignment(Pos.CENTER);

        Label title = new Label("Results");
        title.getStyleClass().add("title-label");

        labelBox.getChildren().add(title);
        return labelBox;
    }

    /**
     * Returns the root node of this view.
     *
     * @return the root node of this view
     */
    @Override
    public Parent getRoot() {
        return root;
    }

    /**
     * Destroys this view and releases its resources.
     */
    @Override
    public void destroy() {
        if (destroyed) {
            return;
        }

        System.out.println("[DEBUG - View] Metodo destroy chiamato per GameResultsView");

        destroyed = true;

        if (onDestroyAction != null) {
            try {
                onDestroyAction.run();
            } catch (Exception ignored) {
            }
            onDestroyAction = null;
        }

        backBtnAction = null;
        lobbySelectionAction = null;

        if (chooseLobby != null) {
            chooseLobby.setOnAction(null);
            chooseLobby.getItems().clear();
            chooseLobby.setValue(null);
        }

        if (backBtn != null) {
            backBtn.setOnAction(null);
            backBtn.setGraphic(null);
        }

        if (overlay != null) {
            overlay.getChildren().clear();
            overlay.getStyleClass().clear();
            overlay.setVisible(false);
        }

        if (resultsPlaceholder != null) {
            resultsPlaceholder.getChildren().clear();
        }

        if (lblRisultato != null) {
            lblRisultato.setText("");
        }

        buttonImage = null;

        root.setContent(null);
        root.setBackground(null);
        root.getStylesheets().clear();
        root.getStyleClass().clear();
    }

    /**
     * Sets the action executed when this view is destroyed.
     *
     * @param onDestroyAction the destroy action
     */
    public void setOnDestroyAction(Runnable onDestroyAction) {
        this.onDestroyAction = onDestroyAction;
    }

    /**
     * Runs an action on the JavaFX application thread if this view is still active.
     *
     * @param action the action to run
     */
    private void runFx(Runnable action) {
        if (destroyed || action == null) {
            return;
        }

        Runnable safeAction = () -> {
            if (!destroyed) {
                action.run();
            }
        };

        if (Platform.isFxApplicationThread()) {
            safeAction.run();
        } else {
            Platform.runLater(safeAction);
        }
    }
}