package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.List;

public class JoinLobbyView implements GameView {

    private final StackPane root;
    private final VBox listBox;
    private final JoinLobbyController controller;

    public JoinLobbyView(JoinLobbyController controller) {

        this.controller = controller;
        this.root = new StackPane();
        BorderPane borderPane = new BorderPane();

        // Caricamento del file CSS esterno
        String cssPath = getClass().getResource("/it/polimi/ingsw/am38/styles/JoinLobbyStyle.css").toExternalForm();
        this.root.getStylesheets().add(cssPath);

        // --- TITOLO ---
        Label title = new Label("Available Games");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);
        borderPane.setTop(title);

        // ✅ FORM CREAZIONE LOBBY
        VBox createForm = createLobbyForm();

        // --- LISTA LOBBY SCROLLABILE ---
        listBox = new VBox(15);
        listBox.setAlignment(Pos.TOP_CENTER);
        listBox.setPadding(new Insets(20, 0, 20, 0));

        ScrollPane scrollPane = new ScrollPane(listBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("lobby-scroll-pane");

        // ✅ layout centrale: form + lista
        VBox centerContent = new VBox(25, title, createForm, scrollPane);
        centerContent.setAlignment(Pos.TOP_CENTER);
        VBox.setMargin(title, new Insets(10, 0, 35, 0)); // 35px di spazio trasparente sotto al titolo

        borderPane.setCenter(centerContent);

        // --- BOTTONI DI SISTEMA (Bottom) ---
        Button refresh = new Button("Refresh List");
        refresh.setPrefWidth(180);
        refresh.setMinHeight(42);
        refresh.getStyleClass().add("btn-system");
        refresh.setOnAction(e -> controller.refreshLobby());

        Button back = new Button("Back to Menu");
        back.setPrefWidth(180);
        back.setMinHeight(42);
        back.getStyleClass().add("btn-system");
        back.setOnAction(e -> controller.handleBack());

        VBox bottom = new VBox(12, refresh, back);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(20, 0, 0, 0));
        borderPane.setBottom(bottom);

        // Collegamento reattivo al Model tramite il controller
        controller.availableGamesObservable().subscribe(this::updateLobbyList);

        setBackgroundImage();
        root.getChildren().add(borderPane);

    }

    private void setBackgroundImage() {
        Image bgImage = new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby2.png")
        );

        // Imposta le dimensioni in modo che l'immagine copra tutto lo spazio
        // mantenendo le proporzioni (tagliando le parti eccedenti se necessario)
        BackgroundSize backgroundSize = new BackgroundSize(
                BackgroundSize.AUTO,
                BackgroundSize.AUTO,
                false,
                false,
                true,  // contain = true se vuoi che l'immagine stia tutta dentro
                true   // cover = true se vuoi che l'immagine riempia tutto lo spazio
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

    // ✅ FORM CREAZIONE LOBBY
    private VBox createLobbyForm() {

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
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
    
    private TextField createStyledField(String placeholder) {

        TextField tf = new TextField();
        tf.setPromptText(placeholder);

        tf.getStyleClass().add("lobby-textfield");

        return tf;
    }

    private void updateLobbyList(List<GameParameters> games) {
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

            // Informazioni testuali
            VBox infoBox = new VBox(5);
            Label nameLabel = new Label("Room: " + game.gameName());
            nameLabel.getStyleClass().add("lobby-name-label");

            Label playersLabel = new Label("NumPlayers: " + game.numberOfPlayers());
            playersLabel.getStyleClass().add("lobby-players-label");

            infoBox.getChildren().addAll(nameLabel, playersLabel);

            // Bottone d'ingresso
            Button joinButton = new Button("Enter");
            joinButton.setPrefWidth(110);
            joinButton.setMinHeight(38);
            joinButton.getStyleClass().add("btn-join");

            joinButton.setOnAction(e -> controller.handleSelectGame(game));

            HBox.setHgrow(infoBox, javafx.scene.layout.Priority.ALWAYS);
            lobbyRow.getChildren().addAll(infoBox, joinButton);
            listBox.getChildren().add(lobbyRow);
        }
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}