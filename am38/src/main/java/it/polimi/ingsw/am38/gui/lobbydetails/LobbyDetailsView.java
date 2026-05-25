package it.polimi.ingsw.am38.gui.lobbydetails;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import javafx.collections.MapChangeListener;

import java.util.HashMap;
import java.util.Map;

public class LobbyDetailsView implements GameView {

    private final BorderPane root;
    private final VBox playersBox;
    private final LobbyDetailsController controller;

    // ✅ cache per animazioni
    private Map<VirtualTotem, PlayerState> lastState = new HashMap<>();

    public LobbyDetailsView(LobbyDetailsController controller) {
        this.controller = controller;
        this.root = new BorderPane();

        root.getStyleClass().add("lobby-root");

        // =========================
        // ✅ TITLE
        // =========================
        Label title = new Label("Lobby");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);
        root.setTop(title);

        // =========================
        // ✅ JOIN FORM
        // =========================
        VBox joinForm = createJoinForm();

        // =========================
        // ✅ PLAYERS LIST
        // =========================
        playersBox = new VBox(12);
        playersBox.setAlignment(Pos.TOP_CENTER);
        playersBox.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(playersBox);
        scroll.setFitToWidth(true);

        VBox center = new VBox(20, joinForm, scroll);
        center.setAlignment(Pos.TOP_CENTER);
        root.setCenter(center);

        // =========================
        // ✅ BUTTONS
        // =========================
        root.setBottom(createBottomButtons());

        // ✅ LISTENER ObservableMap (CORRETTO ✅)
        controller.getContext().getLobbyPlayersState()
                .addListener((MapChangeListener<VirtualTotem, PlayerState>) change ->
                        updatePlayers(controller.getContext().getLobbyPlayersState())
                );

        // ✅ iniziale
        updatePlayers(controller.getContext().getLobbyPlayersState());

        controller.getContext().getLobbyPlayersState()
                .addListener((javafx.collections.MapChangeListener<VirtualTotem, PlayerState>) change -> {

                    if (change.wasAdded() && !change.wasRemoved()) {

                        VirtualTotem newPlayer = change.getKey();

                        // ✅ evita notifica per te stesso
                        if (!controller.isMe(newPlayer)) {

                            showJoinNotification(newPlayer);
                        }
                    }

                    updatePlayers(controller.getContext().getLobbyPlayersState());
                });
    }

    // =========================
    // ✅ JOIN FORM
    // =========================
    private VBox createJoinForm() {

        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setMaxWidth(320);
        card.getStyleClass().add("lobby-card");

        Label title = new Label("Join Lobby");

        TextField name = new TextField();
        name.setPromptText("Player name");

        ComboBox<ColorType> color = new ComboBox<>();
        color.getItems().addAll(ColorType.values());
        color.setPromptText("Choose color");

        Label error = new Label();

        Button join = new Button("Join");

        join.setOnAction(e -> {

            if (name.getText().isBlank() || color.getValue() == null) {
                error.setText("Fill all fields");
                return;
            }

            controller.onJoinLobby(name.getText(), color.getValue());
            join.setDisable(true);
        });

        card.getChildren().addAll(title, name, color, error, join);
        return card;
    }

    private void showJoinNotification(VirtualTotem vt) {

        Label toast = new Label(vt.getPlayerName() + " joined the lobby");
        toast.setStyle(
                "-fx-background-color: #2ecc71;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 10;"
        );

        root.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.TOP_RIGHT);
        StackPane.setMargin(toast, new Insets(20));

        FadeTransition ft = new FadeTransition(Duration.seconds(3), toast);
        ft.setFromValue(1);
        ft.setToValue(0);

        ft.setOnFinished(e -> root.getChildren().remove(toast));
        ft.play();
    }

    // =========================
    // ✅ BUTTONS
    // =========================
    private VBox createBottomButtons() {

        Button ready = new Button("Confirm Ready");

        ready.setOnAction(e -> controller.onPlayerReady());

        // ✅ disable quando server conferma
        ready.disableProperty().bind(controller.getContext().readyProperty());

        controller.getContext().readyProperty().addListener((obs, oldVal, newVal) -> {
            ready.setText(newVal ? "Ready ✅" : "Confirm Ready");
        });

        Button leave = new Button("Leave Lobby");
        leave.setOnAction(e -> controller.onQuitLobby());

        VBox box = new VBox(10, ready, leave);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        return box;
    }

    // =========================
    // ✅ UPDATE PLAYERS (CORE)
    // =========================
    private void updatePlayers(Map<VirtualTotem, PlayerState> map) {

        Platform.runLater(() -> {

            if (map == null) return;

            playersBox.getChildren().clear();

            if (map.isEmpty()) {
                playersBox.getChildren().add(new Label("Waiting for players..."));
                return;
            }

            map.entrySet().stream()
                    .sorted((a, b) ->
                            a.getKey().getPlayerName()
                                    .compareToIgnoreCase(b.getKey().getPlayerName()))
                    .forEach(entry -> {

                        VirtualTotem vt = entry.getKey();
                        PlayerState state = entry.getValue();

                        HBox row = buildPlayerRow(vt, state);
                        playersBox.getChildren().add(row);

                        // ✅ JOIN animation
                        if (!lastState.containsKey(vt)) {
                            animateJoin(row);
                        }

                        // ✅ READY animation
                        if (lastState.containsKey(vt)
                                && lastState.get(vt) != state
                                && state == PlayerState.READY_TO_PLAY) {

                            animateReady(row);
                        }
                    });

            // ✅ aggiorna cache
            lastState = new HashMap<>(map);
        });
    }

    // =========================
    // ✅ BUILD ROW
    // =========================
    private HBox buildPlayerRow(VirtualTotem vt, PlayerState state) {

        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.getStyleClass().add("lobby-row");

        Label name = new Label(vt.getPlayerName());

        if (controller.isMe(vt)) {
            name.setText(name.getText() + " (YOU)");
        }

        Label color = new Label("Color: " + vt.getColorType());

        Label status = new Label(state.toString());

        switch (state) {
            case READY_TO_PLAY -> status.getStyleClass().add("player-ready");
            case WAITING_FOR_PLAY -> status.getStyleClass().add("player-not-ready");
            case DISCONNECTED -> status.getStyleClass().add("player-disconnected");
        }

        VBox info = new VBox(5, name, color, status);
        row.getChildren().add(info);

        return row;
    }

    // =========================
    // ✅ ANIMAZIONI
    // =========================

    private void animateJoin(Node node) {

        node.setOpacity(0);
        node.setTranslateY(20);

        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(300), node);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    private void animateReady(Node node) {

        ScaleTransition pulse = new ScaleTransition(Duration.millis(250), node);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.play();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}