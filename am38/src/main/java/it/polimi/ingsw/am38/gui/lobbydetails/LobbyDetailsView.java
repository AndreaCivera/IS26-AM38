package it.polimi.ingsw.am38.gui.lobbydetails;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.Map;

public class LobbyDetailsView implements GameView {

    private final BorderPane root;
    private final VBox playersBox;
    private final LobbyDetailsController controller;

    public LobbyDetailsView(LobbyDetailsController controller) {
        this.controller = controller;
        this.root = new BorderPane();

        String cssPath = getClass()
                .getResource("/it/polimi/ingsw/am38/styles/Lobby.css")
                .toExternalForm();
        this.root.getStylesheets().add(cssPath);

        root.getStyleClass().add("lobby-root");

        Label title = new Label("Lobby");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // ✅ FORM JOIN
        VBox joinForm = createJoinForm();

        // ✅ LISTA PLAYER
        playersBox = new VBox(15);
        playersBox.setAlignment(Pos.TOP_CENTER);
        playersBox.setPadding(new Insets(20, 0, 20, 0));

        ScrollPane scrollPane = new ScrollPane(playersBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("lobby-scroll-pane");

        VBox centerContent = new VBox(20, joinForm, scrollPane);
        centerContent.setAlignment(Pos.TOP_CENTER);

        root.setCenter(centerContent);

        // ✅ BOTTONI BOTTOM
        VBox bottom = createBottomButtons();
        root.setBottom(bottom);

        // ✅ binding reattivo
        controller.lobbyStateObservable().subscribe(this::updatePlayers);
    }

    // ✅ FORM JOIN (stile JoinLobbyView)
    private VBox createJoinForm() {

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setMaxWidth(320);

        card.getStyleClass().add("lobby-card");

        Label title = new Label("Join Lobby");
        title.getStyleClass().add("lobby-title");

        TextField tfName = new TextField();
        tfName.setPromptText("Player name");

        ComboBox<ColorType> colorBox = new ComboBox<>();
        colorBox.getItems().addAll(ColorType.values());
        colorBox.setPromptText("Select color");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");

        Button joinButton = new Button("Join");
        joinButton.setPrefWidth(160);
        joinButton.setMinHeight(42);
        joinButton.getStyleClass().add("btn-join");

        joinButton.setOnAction(e -> {
            String name = tfName.getText();
            ColorType color = colorBox.getValue();

            if (name == null || name.isBlank() || color == null) {
                errorLabel.setText("Fill all fields");
                return;
            }

            controller.onJoinLobby(name, color);
            joinButton.setDisable(true);
        });

        card.getChildren().addAll(title, tfName, colorBox, errorLabel, joinButton);
        return card;
    }

    // ✅ BOTTONI IN BASSO
    private VBox createBottomButtons() {

        Button readyButton = new Button("Ready");
        readyButton.setPrefWidth(180);
        readyButton.setMinHeight(42);
        readyButton.getStyleClass().add("btn-create");

        readyButton.setOnAction(e -> controller.onPlayerReady());

        // ✅ disabilitato solo dopo conferma server
        readyButton.disableProperty().bind(controller.getContext().readyProperty());

        controller.getContext().readyProperty().addListener((obs, oldVal, newVal) -> {
            readyButton.setText(newVal ? "Ready ✅" : "Ready");
        });

        Button refreshButton = new Button("Refresh Players");
        refreshButton.setPrefWidth(180);
        refreshButton.setMinHeight(42);
        refreshButton.getStyleClass().add("btn-system");

        refreshButton.setOnAction(e -> controller.onPlayerLobbyListRequest());

        Button leaveButton = new Button("Leave Lobby");
        leaveButton.setPrefWidth(180);
        leaveButton.setMinHeight(42);
        leaveButton.getStyleClass().add("btn-system");

        VBox bottom = new VBox(12, readyButton, refreshButton, leaveButton);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(20, 0, 0, 0));

        return bottom;
    }

    private void updatePlayers(Map<VirtualTotem, PlayerState> map) {

        playersBox.getChildren().clear();

        if (map == null || map.isEmpty()) {
            Label empty = new Label("Waiting for players...");
            empty.getStyleClass().add("no-games-label");
            playersBox.getChildren().add(empty);
            return;
        }

        for (Map.Entry<VirtualTotem, PlayerState> entry : map.entrySet()) {

            VirtualTotem vt = entry.getKey();
            PlayerState state = entry.getValue();

            HBox row = new HBox(30);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(15, 25, 15, 25));
            row.getStyleClass().add("lobby-row");

            VBox info = new VBox(5);

            Label name = new Label(vt.getPlayerName());
            name.getStyleClass().add("lobby-name-label");

            if (controller.isMe(vt)) {
                name.setText(name.getText() + " (YOU)");
            }

            Label color = new Label("Color: " + vt.getColorType());
            color.getStyleClass().add("lobby-players-label");

            Label status = new Label(state.toString());

            switch (state) {
                case READY_TO_PLAY -> status.getStyleClass().add("player-ready");
                case WAITING_FOR_PLAY -> status.getStyleClass().add("player-not-ready");
                case DISCONNECTED -> status.getStyleClass().add("player-disconnected");
            }

            info.getChildren().addAll(name, color, status);

            HBox.setHgrow(info, Priority.ALWAYS);
            row.getChildren().add(info);

            playersBox.getChildren().add(row);

            // =========================
            // ✅ ANIMAZIONE JOIN (fade + slide)
            // =========================
            row.setOpacity(0);
            row.setTranslateY(20);

            FadeTransition fade = new FadeTransition(Duration.millis(400), row);
            fade.setFromValue(0);
            fade.setToValue(1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(400), row);
            slide.setFromY(20);
            slide.setToY(0);

            fade.play();
            slide.play();

            // =========================
            // ✅ ANIMAZIONE READY (pulse)
            // =========================
            if (state == PlayerState.READY_TO_PLAY) {

                ScaleTransition pulse = new ScaleTransition(Duration.millis(300), row);
                pulse.setFromX(1);
                pulse.setFromY(1);
                pulse.setToX(1.1);
                pulse.setToY(1.1);
                pulse.setCycleCount(2);
                pulse.setAutoReverse(true);

                pulse.play();
            }
        }
    }

    private void listClear() {
        playersBox.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}