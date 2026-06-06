package it.polimi.ingsw.am38.client.view.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public class JoinLobbyView implements GameView {

    private final StackPane root;
    private final VBox listBox;
    private boolean destroyed = false;
    private Runnable onDestroyAction;

    // Componenti di Sistema
    private final Button refreshBtn;
    private final Button backBtn;

    // Form Creazione
    private final TextField tfPlayers;
    private final TextField tfName;
    private final Label createErrorLabel;
    private final Button createBtn;

    // Form Riconnessione
    private final TextField tfGameId;
    private final TextField tfPlayerName;
    private final Label reconnectErrorLabel;
    private final Button reconnectBtn;

    // Lista per i bottoni generati dinamicamente
    private final List<Button> joinButtons = new ArrayList<>();

    public JoinLobbyView() {
        this.root = new StackPane();
        BorderPane borderPane = new BorderPane();

        String cssPath = getClass().getResource("/it/polimi/ingsw/am38/styles/JoinLobbyStyle.css").toExternalForm();
        this.root.getStylesheets().add(cssPath);

        // Inizializzazione controlli Form Creazione
        this.tfPlayers = createStyledField("Players (2-4)");
        this.tfName = createStyledField("Game name");
        this.createErrorLabel = new Label();
        this.createErrorLabel.setStyle("-fx-text-fill: red;");
        this.createBtn = new Button("Create");
        this.createBtn.setPrefWidth(160);
        this.createBtn.setMinHeight(42);
        this.createBtn.getStyleClass().add("btn-create");

        // Inizializzazione controlli Form Riconnessione
        this.tfGameId = createStyledField("Game name");
        this.tfPlayerName = createStyledField("Player name");
        this.reconnectErrorLabel = new Label();
        this.reconnectErrorLabel.setWrapText(true);
        this.reconnectErrorLabel.setMaxWidth(250);
        this.reconnectErrorLabel.setMaxHeight(40);
        this.reconnectErrorLabel.getStyleClass().add("reconnect-error-label");
        this.reconnectBtn = new Button("Reconnect");
        this.reconnectBtn.setPrefWidth(160);
        this.reconnectBtn.setMinHeight(42);
        this.reconnectBtn.getStyleClass().add("btn-create");

        // Inizializzazione bottoni di sistema
        this.refreshBtn = new Button("Refresh List");
        this.refreshBtn.setPrefWidth(180);
        this.refreshBtn.setMinHeight(42);
        this.refreshBtn.getStyleClass().add("btn-system");

        this.backBtn = new Button("Back to Menu");
        this.backBtn.setPrefWidth(180);
        this.backBtn.setMinHeight(42);
        this.backBtn.getStyleClass().add("btn-system");

        // Layout
        Label title = new Label("Available Games");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);

        VBox createForm = buildLobbyForm();
        VBox reconnectForm = buildReconnectForm();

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
        root.getChildren().add(borderPane);
    }

    // --- GETTERS PER IL CONTROLLER ---
    public Button getBackBtn() { return backBtn; }
    public Button getRefreshBtn() { return refreshBtn; }
    public Button getCreateBtn() { return createBtn; }
    public Button getReconnectBtn() { return reconnectBtn; }
    public TextField getTfPlayers() { return tfPlayers; }
    public TextField getTfName() { return tfName; }
    public TextField getTfGameId() { return tfGameId; }
    public TextField getTfPlayerName() { return tfPlayerName; }
    public Label getCreateErrorLabel() { return createErrorLabel; }
    public Label getReconnectErrorLabel() { return reconnectErrorLabel; }
    public List<Button> getJoinButtons() { return joinButtons; }

    // --- CALLBACK PER LA PULIZIA DEL CONTROLLER ---
    public void setOnDestroyAction(Runnable action) {
        this.onDestroyAction = action;
    }

    // --- METODI GRAFICI ---
    private VBox buildLobbyForm() {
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

    private VBox buildReconnectForm() {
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
        infoLabel.setMaxWidth(250);
        infoLabel.setMinHeight(Region.USE_PREF_SIZE);
        infoLabel.setMaxHeight(45);
        infoLabel.getStyleClass().add("reconnect-info-label");

        card.getChildren().addAll(title, tfGameId, tfPlayerName, infoLabel, reconnectErrorLabel, reconnectBtn);
        return card;
    }

    private TextField createStyledField(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefWidth(250);
        tf.getStyleClass().add("lobby-textfield");
        return tf;
    }

    private void setBackgroundImage() {
        Image bgImage = new Image(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby2.png"));
        BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage backgroundImage = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
        root.setBackground(new Background(backgroundImage));
    }

    public void updateLobbyList(List<GameParameters> games) {
        if (destroyed) return;

        listBox.getChildren().clear();
        joinButtons.clear();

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

            Button joinButton = new Button("Enter");
            joinButton.setPrefWidth(110);
            joinButton.setMinHeight(38);
            joinButton.getStyleClass().add("btn-join");

            // Salviamo il riferimento al gioco nel bottone
            joinButton.setUserData(game);
            joinButtons.add(joinButton);

            HBox.setHgrow(infoBox, Priority.ALWAYS);
            lobbyRow.getChildren().addAll(infoBox, joinButton);
            listBox.getChildren().add(lobbyRow);
        }
    }

    @Override
    public Parent getRoot() {
        return root;
    }

    @Override
    public void destroy() {
        if (destroyed) return;
        destroyed = true;

        // Notifica il controller che la view sta per essere distrutta (per annullare le sottoscrizioni)
        if (onDestroyAction != null) {
            onDestroyAction.run();
        }

        joinButtons.clear();
        listBox.getChildren().clear();
        root.getChildren().clear();
        root.setBackground(null);
    }
}