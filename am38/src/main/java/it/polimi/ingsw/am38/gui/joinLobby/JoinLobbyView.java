package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.util.Subscription;

import java.util.ArrayList;
import java.util.List;

public class JoinLobbyView implements GameView {

    private final StackPane root;
    private final VBox listBox;
    private final JoinLobbyController controller;

    private Subscription availableGamesSubscription;
    private boolean destroyed = false;

    public JoinLobbyView(JoinLobbyController controller) {

        this.controller = controller;
        this.root = new StackPane();

        BorderPane borderPane = new BorderPane();

        String cssPath = getClass()
                .getResource("/it/polimi/ingsw/am38/styles/JoinLobbyStyle.css")
                .toExternalForm();

        this.root.getStylesheets().add(cssPath);

        // --- TITOLO ---
        Label title = new Label("Available Games");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);

        // --- FORM CREAZIONE LOBBY ---
        VBox createForm = createLobbyForm();

        // --- FORM RICONNESSIONE ---
        VBox reconnectForm = createReconnectForm();

        System.out.println("CREO JoinLobbyView " + this);

        /*
         * Le due form sono affiancate.
         */
        HBox formsBox = new HBox(30, createForm, reconnectForm);
        formsBox.setAlignment(Pos.CENTER);
        formsBox.setPadding(new Insets(0, 0, 10, 0));

        // --- LISTA LOBBY SCROLLABILE ---
        listBox = new VBox(15);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setPadding(new Insets(20, 0, 20, 0));

        ScrollPane scrollPane = new ScrollPane(listBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("lobby-scroll-pane");

        // --- LAYOUT CENTRALE ---
        VBox centerContent = new VBox(25, title, formsBox, scrollPane);
        centerContent.setAlignment(Pos.TOP_CENTER);
        VBox.setMargin(title, new Insets(10, 0, 20, 0));

        borderPane.setCenter(centerContent);

        // --- BOTTONI DI SISTEMA ---
        Button refresh = new Button("Refresh List");
        refresh.setPrefWidth(180);
        refresh.setMinHeight(42);
        refresh.getStyleClass().add("btn-system");
        refresh.setOnAction(e -> controller.refreshLobbyGame());

        Button back = new Button("Back to Menu");
        back.setPrefWidth(180);
        back.setMinHeight(42);
        back.getStyleClass().add("btn-system");
        back.setOnAction(e -> controller.handleBack());

        VBox bottom = new VBox(12, refresh, back);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(20, 0, 0, 0));
        borderPane.setBottom(bottom);

        availableGamesSubscription =
                controller.availableGamesObservable().subscribe(this::updateLobbyList);

        setBackgroundImage();
        root.getChildren().add(borderPane);
        controller.refreshLobbyGame();
    }

    private void setBackgroundImage() {
        Image bgImage = new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby2.png")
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

    // =========================
    // FORM CREAZIONE LOBBY
    // =========================

    private VBox createLobbyForm() {

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(320);
        card.setMaxWidth(320);
        card.getStyleClass().add("lobby-card");

        Label title = new Label("Create Lobby");
        title.getStyleClass().add("lobby-form-title");

        TextField tfPlayers = createStyledField("Players (2-4)");
        TextField tfName = createStyledField("Game name");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        Button createButton = new Button("Create");
        createButton.setPrefWidth(160);
        createButton.setMinHeight(42);
        createButton.getStyleClass().add("btn-create");

        createButton.setOnAction(e ->
                controller.handleCreateGame(tfPlayers.getText(), tfName.getText())
        );

        card.getChildren().addAll(title, tfPlayers, tfName, errorLabel, createButton);

        return card;
    }

    // =========================
    // FORM RICONNESSIONE
    // =========================

    private VBox createReconnectForm() {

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

        TextField tfGameId = createStyledField("Game name");
        TextField tfPlayerName = createStyledField("Player name");

        Label infoLabel = new Label(
                "Fill in game name, player name and color to reconnect a specific session.\n" +
                        "Or leave all fields empty and click Reconnect to use the last saved session."
        );

        infoLabel.setWrapText(true);
        infoLabel.setMaxWidth(250);
        infoLabel.setMinHeight(Region.USE_PREF_SIZE);
        infoLabel.setMaxHeight(45);
        infoLabel.getStyleClass().add("reconnect-info-label");

        Label errorLabel = new Label();
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(250);
        errorLabel.setMaxHeight(40);
        errorLabel.getStyleClass().add("reconnect-error-label");

        Button reconnectButton = new Button("Reconnect");
        reconnectButton.setPrefWidth(160);
        reconnectButton.setMinHeight(42);
        reconnectButton.getStyleClass().add("btn-create");

        reconnectButton.setOnAction(e -> {
            String gameId = tfGameId.getText();
            String playerName = tfPlayerName.getText();

            if (isBlank(gameId) || isBlank(playerName)) {
                errorLabel.setText("Insert game name, player name and color.");
                return;
            }

            errorLabel.setText("");
            controller.handleReconnect(gameId.trim(), playerName.trim());
        });

        card.getChildren().addAll(
                title,
                tfGameId,
                tfPlayerName,
                infoLabel,
                errorLabel,
                reconnectButton
        );

        return card;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private TextField createStyledField(String placeholder) {

        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setPrefWidth(250);
        tf.getStyleClass().add("lobby-textfield");

        return tf;
    }

    private void updateLobbyList(List<GameParameters> games) {

        if (destroyed) {
            return;
        }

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

            Button joinButton = new Button("Enter");
            joinButton.setPrefWidth(110);
            joinButton.setMinHeight(38);
            joinButton.getStyleClass().add("btn-join");

            joinButton.setOnAction(e -> controller.handleSelectGame(game));

            HBox.setHgrow(infoBox, Priority.ALWAYS);

            lobbyRow.getChildren().addAll(infoBox, joinButton);
            listBox.getChildren().add(lobbyRow);
        }
    }

    @Override
    public void destroy() {
        if (destroyed) {
            return;
        }

        System.out.println("Destroy JoinLobbyView " + this);

        destroyed = true;

        if (availableGamesSubscription != null) {
            availableGamesSubscription.unsubscribe();
            availableGamesSubscription = null;
        }

        listBox.getChildren().clear();
        root.getChildren().clear();
        root.setBackground(null);
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}