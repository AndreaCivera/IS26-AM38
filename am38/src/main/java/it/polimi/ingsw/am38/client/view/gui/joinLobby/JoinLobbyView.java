package it.polimi.ingsw.am38.client.view.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.network.GameParameters;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class JoinLobbyView implements GameView {

    private final StackPane root;
    private final VBox listBox;
    private boolean destroyed = false;
    private Runnable onDestroyAction;

    // Callback per il Controller
    private Runnable refreshBtnAction;
    private Runnable backBtnAction;
    private BiConsumer<String, String> createBtnAction;
    private BiConsumer<String, String> reconnectBtnAction;
    private Consumer<GameParameters> joinLobbyAction;

    // Form Creazione
    private final TextField tfPlayers;
    private final TextField tfName;
    private final Label createErrorLabel;

    // Form Riconnessione
    private final TextField tfGameId;
    private final TextField tfPlayerName;
    private final Label reconnectErrorLabel;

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

        Button createBtn = new Button("Create");
        createBtn.setOnAction(event -> {
            if (createBtnAction != null) {
                createBtnAction.accept(tfPlayers.getText(), tfName.getText());
            }
        });
        createBtn.setPrefWidth(160);
        createBtn.setMinHeight(42);
        createBtn.getStyleClass().add("btn-create");

        // Inizializzazione controlli Form Riconnessione
        this.tfGameId = createStyledField("Game name");
        this.tfPlayerName = createStyledField("Player name");
        this.reconnectErrorLabel = new Label();
        this.reconnectErrorLabel.setWrapText(true);
        this.reconnectErrorLabel.setMaxWidth(250);
        this.reconnectErrorLabel.setMaxHeight(40);
        this.reconnectErrorLabel.getStyleClass().add("reconnect-error-label");

        Button reconnectBtn = new Button("Reconnect");
        reconnectBtn.setOnAction(event -> {
            if (reconnectBtnAction != null) {
                reconnectBtnAction.accept(tfGameId.getText(), tfPlayerName.getText());
            }
        });
        reconnectBtn.setPrefWidth(160);
        reconnectBtn.setMinHeight(42);
        reconnectBtn.getStyleClass().add("btn-create");

        // Inizializzazione bottoni di sistema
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

        // Layout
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
        root.getChildren().add(borderPane);
    }

    // --- SETTERS PER SETTARE LE AZIONI DAL CONTROLLER ---

    public void setCreateBtnAction(BiConsumer<String, String> createBtnAction) {
        this.createBtnAction = createBtnAction;
    }

    public void setReconnectBtnAction(BiConsumer<String, String> reconnectBtnAction) {
        this.reconnectBtnAction = reconnectBtnAction;
    }

    public void setJoinLobbyAction(Consumer<GameParameters> joinLobbyAction) {
        this.joinLobbyAction = joinLobbyAction;
    }

    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    public void setRefreshBtnAction(Runnable refreshBtnAction) {
        this.refreshBtnAction = refreshBtnAction;
    }

    public void setOnDestroyAction(Runnable action) {
        this.onDestroyAction = action;
    }

    // --- METODI DI AGGIORNAMENTO GRAFICO DELLA LOBBY ---

    public void setReconnectErrorLabel(String message) {
        this.reconnectErrorLabel.setText(message);
    }

    public void clearReconnectErrorLabel() {
        this.reconnectErrorLabel.setText("");
    }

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

            Button joinButton = new Button("Enter");
            joinButton.setPrefWidth(110);
            joinButton.setMinHeight(38);
            joinButton.getStyleClass().add("btn-join");

            // Quando il bottone dinamico viene cliccato, notifica direttamente il consumer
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

    // --- METODI AUSILIARI DI COSTRUZIONE LAYOUT ---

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
        try {
            Image bgImage = new Image(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby2.png"));
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
            BackgroundImage backgroundImage = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
            root.setBackground(new Background(backgroundImage));
        } catch (Exception e) {
            System.err.println("[DEBUG - View] Impossibile caricare lo sfondo: " + e.getMessage());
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

        if (onDestroyAction != null) {
            onDestroyAction.run();
        }

        listBox.getChildren().clear();
        root.getChildren().clear();
        root.setBackground(null);
    }
}