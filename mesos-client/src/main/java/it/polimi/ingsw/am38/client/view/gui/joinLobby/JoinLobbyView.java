package it.polimi.ingsw.am38.client.view.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.network.GameParameters;
import javafx.application.Platform;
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
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * View for the join lobby screen.
 * <p>
 * This view displays available games, allows the user to create a new lobby,
 * reconnect to a saved session, refresh the lobby list, and navigate back to
 * the main menu.
 * </p>
 */
public class JoinLobbyView implements GameView {

    /**
     * The root container of the view.
     */
    private final StackPane root;

    /**
     * The container displaying available lobbies.
     */
    private final VBox listBox;

    /**
     * Indicates whether this view has already been destroyed.
     */
    private boolean destroyed = false;

    /**
     * The action executed when this view is destroyed.
     */
    private Runnable onDestroyAction;

    /**
     * The action executed when the refresh button is pressed.
     */
    private Runnable refreshBtnAction;

    /**
     * The action executed when the back button is pressed.
     */
    private Runnable backBtnAction;

    /**
     * The action executed when the create button is pressed.
     */
    private BiConsumer<String, String> createBtnAction;

    /**
     * The action executed when the reconnect button is pressed.
     */
    private BiConsumer<String, String> reconnectBtnAction;

    /**
     * The action executed when a lobby is selected.
     */
    private Consumer<GameParameters> joinLobbyAction;

    /**
     * The input field for the number of players.
     */
    private final TextField tfPlayers;

    /**
     * The input field for the game name.
     */
    private final TextField tfName;

    /**
     * The label used to display lobby creation errors.
     */
    private final Label createErrorLabel;

    /**
     * The input field for the game name used during reconnection.
     */
    private final TextField tfGameId;

    /**
     * The input field for the player name used during reconnection.
     */
    private final TextField tfPlayerName;

    /**
     * The label used to display reconnection errors.
     */
    private final Label reconnectErrorLabel;

    /**
     * The overlay container used to display notifications.
     */
    private final StackPane overlay;

    /**
     * Creates a new join lobby view.
     */
    public JoinLobbyView() {

        this.root = new StackPane();

        loadPrimitiveFont();

        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        BorderPane borderPane = new BorderPane();

        String cssPath = Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/am38/styles/JoinLobbyStyle.css")).toExternalForm();
        this.root.getStylesheets().add(cssPath);

        this.tfPlayers = createStyledField("Players (2-5)");
        this.tfName = createStyledField("Game name");
        this.createErrorLabel = new Label();
        this.createErrorLabel.setStyle("-fx-text-fill: red;");

        Button createBtn = createImageButton("Create", loadPrimitiveFont());
        createBtn.setOnAction(event -> {
            if (createBtnAction != null) {
                createBtnAction.accept(tfPlayers.getText(), tfName.getText());
            }
        });
        createBtn.setPrefWidth(160);
        createBtn.setMinHeight(42);
        createBtn.getStyleClass().add("btn-create");

        this.tfGameId = createStyledField("Game name");
        this.tfPlayerName = createStyledField("Player name");
        this.reconnectErrorLabel = new Label();
        this.reconnectErrorLabel.setWrapText(true);
        this.reconnectErrorLabel.setMaxWidth(250);
        this.reconnectErrorLabel.setMaxHeight(40);
        this.reconnectErrorLabel.getStyleClass().add("reconnect-error-label");

        Button reconnectBtn = createImageButton("Reconnect", loadPrimitiveFont());
        reconnectBtn.setOnAction(event -> {
            if (reconnectBtnAction != null) {
                reconnectBtnAction.accept(tfGameId.getText(), tfPlayerName.getText());
            }
        });
        reconnectBtn.setPrefWidth(160);
        reconnectBtn.setMinHeight(42);
        reconnectBtn.getStyleClass().add("btn-create");

        Button refreshBtn = new Button("Refresh List");
        refreshBtn.setOnAction(event -> {
            if (refreshBtnAction != null) {
                refreshBtnAction.run();
            }
        });
        refreshBtn.setPrefWidth(180);
        refreshBtn.setMinHeight(42);
        refreshBtn.getStyleClass().add("btn-system");

        Button backBtn = new Button("Back to Menu");
        backBtn.setOnAction(event -> {
            if (backBtnAction != null) {
                backBtnAction.run();
            }
        });
        backBtn.setPrefWidth(180);
        backBtn.setMinHeight(42);
        backBtn.getStyleClass().add("btn-system");

        Label title = new Label("Available Games");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);

        VBox createForm = buildLobbyForm(createBtn);
        VBox reconnectForm = buildReconnectForm(reconnectBtn);

        HBox formsBox = new HBox(30, createForm, reconnectForm);
        formsBox.setAlignment(Pos.CENTER);
        formsBox.setPadding(new Insets(0, 0, 10, 0));

        listBox = new VBox(15);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setPadding(new Insets(20, 0, 20, 0));

        ScrollPane scrollPane = new ScrollPane(listBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("lobby-scroll-pane");

        VBox centerContent = new VBox(25, title, formsBox, scrollPane);
        centerContent.setAlignment(Pos.TOP_CENTER);
        VBox.setMargin(title, new Insets(10, 0, 20, 0));

        borderPane.setCenter(centerContent);

        VBox bottom = new VBox(12, refreshBtn, backBtn);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(20, 0, 0, 0));
        borderPane.setBottom(bottom);

        setBackgroundImage();
        root.getChildren().addAll(borderPane, this.overlay);

    }

    /**
     * Loads the primitive font used by the join lobby view.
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
     * Creates a button using an image background.
     *
     * @param text the button text
     * @param fontFamily the font family used by the button
     * @return the created button
     */
    private Button createImageButton(String text, String fontFamily) {
        Button btn = new Button(text);

        btn.setFont(Font.font(fontFamily, FontWeight.BOLD, 18));
        btn.setTextFill(Color.WHITE);

        try {
            String buttonImagePath = "/it/polimi/ingsw/am38/images/button.png";
            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream(buttonImagePath)));
            ImageView imgView = new ImageView(img);

            imgView.setPreserveRatio(true);
            imgView.setFitWidth(200);
            btn.setGraphic(imgView);
            btn.setContentDisplay(ContentDisplay.CENTER);

        } catch (Exception e) {
            System.err.println("Immagine del bottone non trovata.");
        }

        btn.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        btn.getStyleClass().add("image-button");

        return btn;
    }

    /**
     * Shows a notification overlay.
     *
     * @param title the notification title
     * @param message the notification message
     * @param timestamp the notification timestamp
     */
    public void showOverlay(String title, String message, long timestamp) {
        if (destroyed) return;
        Platform.runLater(() -> {
            overlay.getChildren().clear();

            overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

            VBox dialogBox = new VBox(22);
            dialogBox.setAlignment(Pos.CENTER);
            dialogBox.setPadding(new Insets(30));
            dialogBox.setMaxSize(450, 260);

            dialogBox.setStyle(
                    "-fx-background-color: #212121; " +
                            "-fx-background-radius: 16; " +
                            "-fx-border-color: #ff4d4d; " +
                            "-fx-border-radius: 16; " +
                            "-fx-border-width: 1.5; " +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.5), 15, 0, 0, 6);"
            );

            Text titleOverlay = new Text(title);
            titleOverlay.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
            titleOverlay.setFill(Color.valueOf("#ff4d4d"));

            Text txtMessaggio = new javafx.scene.text.Text(message);
            txtMessaggio.setFill(Color.valueOf("#e0e0e0"));
            txtMessaggio.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16));
            txtMessaggio.setWrappingWidth(390);
            txtMessaggio.setTextAlignment(TextAlignment.CENTER);

            Text timeOverlay = new Text("Timestamp: " + timestamp);
            timeOverlay.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
            timeOverlay.setFill(Color.valueOf("#888888"));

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
     * Sets the action executed when the create button is pressed.
     *
     * @param createBtnAction the create action
     */
    public void setCreateBtnAction(BiConsumer<String, String> createBtnAction) {
        this.createBtnAction = createBtnAction;
    }

    /**
     * Sets the action executed when the reconnect button is pressed.
     *
     * @param reconnectBtnAction the reconnect action
     */
    public void setReconnectBtnAction(BiConsumer<String, String> reconnectBtnAction) {
        this.reconnectBtnAction = reconnectBtnAction;
    }

    /**
     * Sets the action executed when a lobby is selected.
     *
     * @param joinLobbyAction the lobby selection action
     */
    public void setJoinLobbyAction(Consumer<GameParameters> joinLobbyAction) {
        this.joinLobbyAction = joinLobbyAction;
    }

    /**
     * Sets the action executed when the back button is pressed.
     *
     * @param backBtnAction the back action
     */
    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    /**
     * Sets the action executed when the refresh button is pressed.
     *
     * @param refreshBtnAction the refresh action
     */
    public void setRefreshBtnAction(Runnable refreshBtnAction) {
        this.refreshBtnAction = refreshBtnAction;
    }

    /**
     * Sets the action executed when this view is destroyed.
     *
     * @param action the destroy action
     */
    public void setOnDestroyAction(Runnable action) {
        this.onDestroyAction = action;
    }

    /**
     * Sets the reconnection error text.
     *
     * @param message the error message
     */
    public void setReconnectErrorLabel(String message) {
        this.reconnectErrorLabel.setText(message);
    }

    /**
     * Clears the reconnection error text.
     */
    public void clearReconnectErrorLabel() {
        this.reconnectErrorLabel.setText("");
    }

    /**
     * Updates the list of available lobbies.
     *
     * @param games the available game lobbies
     */
    public void updateLobbyList(List<GameParameters> games) {
        if (destroyed) return;

        listBox.getChildren().clear();

        if (games == null || games.isEmpty()) {
            Label noGamesLabel = new Label("No ritual circles active. Create your own lobby!");
            noGamesLabel.getStyleClass().add("no-games-label");
            listBox.getChildren().add(noGamesLabel);
            return;
        }

        for (GameParameters game : games) {
            HBox lobbyRow = new HBox(30);
            lobbyRow.setAlignment(Pos.CENTER_LEFT);
            lobbyRow.setPadding(new Insets(15, 25, 15, 25));
            lobbyRow.getStyleClass().add("lobby-row");

            VBox infoBox = new VBox(5);
            Label nameLabel = new Label("Room: " + game.gameName());
            nameLabel.getStyleClass().add("lobby-name-label");
            Label playersLabel = new Label("NumPlayers: " + game.numberOfPlayers());
            playersLabel.getStyleClass().add("lobby-players-label");
            infoBox.getChildren().addAll(nameLabel, playersLabel);

            Button joinButton = createImageButton("Enter", loadPrimitiveFont());
            joinButton.setPrefWidth(110);
            joinButton.setMinHeight(38);
            joinButton.getStyleClass().add("btn-join");

            joinButton.setOnAction(event -> {
                if (joinLobbyAction != null) {
                    joinLobbyAction.accept(game);
                }
            });

            HBox.setHgrow(infoBox, Priority.ALWAYS);
            lobbyRow.getChildren().addAll(infoBox, joinButton);
            listBox.getChildren().add(lobbyRow);
        }
    }

    /**
     * Builds the lobby creation form.
     *
     * @param createBtn the create button
     * @return the created lobby form
     */
    private VBox buildLobbyForm(Button createBtn) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(320);
        card.setMaxWidth(320);
        card.getStyleClass().add("lobby-card");

        Label title = new Label("Create Lobby");
        title.getStyleClass().add("lobby-form-title");

        card.getChildren().addAll(title, tfPlayers, tfName, createErrorLabel, createBtn);
        return card;
    }

    /**
     * Builds the reconnection form.
     *
     * @param reconnectBtn the reconnect button
     * @return the created reconnection form
     */
    private VBox buildReconnectForm(Button reconnectBtn) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(320);
        card.setMinWidth(320);
        card.setMaxWidth(320);
        card.setPrefHeight(260);
        card.setMaxHeight(260);
        card.getStyleClass().add("lobby-card");

        Label title = new Label("Reconnect");
        title.getStyleClass().add("lobby-form-title");

        Label infoLabel = new Label(
                "Fill in game name, player name and color to reconnect a specific session.\n" +
                        "Or leave all fields empty and click Reconnect to use the last saved session."
        );
        infoLabel.setWrapText(true);
        infoLabel.setMaxWidth(250
        );
        infoLabel.setMinHeight(Region.USE_PREF_SIZE);
        infoLabel.setMaxHeight(45);
        infoLabel.getStyleClass().add("reconnect-info-label");

        card.getChildren().addAll(title, tfGameId, tfPlayerName, infoLabel, reconnectErrorLabel, reconnectBtn);
        return card;
    }

    /**
     * Creates a styled text field.
     *
     * @param placeholder the placeholder text
     * @return the created text field
     */
    private TextField createStyledField(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefWidth(250);
        tf.getStyleClass().add("lobby-textfield");
        return tf;
    }

    /**
     * Sets the background image of the join lobby screen.
     */
    private void setBackgroundImage() {
        try {
            Image bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby2.png")));
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
            BackgroundImage backgroundImage = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
            root.setBackground(new Background(backgroundImage));
        } catch (Exception e) {
            System.err.println("[DEBUG - View] Impossibile caricare lo sfondo: " + e.getMessage());
        }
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
        if (destroyed) return;
        destroyed = true;

        if (onDestroyAction != null) {
            onDestroyAction.run();
            onDestroyAction = null;
        }

        refreshBtnAction = null;
        backBtnAction = null;
        createBtnAction = null;
        reconnectBtnAction = null;
        joinLobbyAction = null;

        overlay.getChildren().clear();
        overlay.setVisible(false);

        listBox.getChildren().clear();

        root.getChildren().clear();
        root.setBackground(null);
    }
}