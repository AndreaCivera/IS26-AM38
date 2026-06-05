package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LobbyDetailsView implements GameView {

    private final StackPane root;
    private final BorderPane content;
    private final VBox playersBox;
    private final LobbyDetailsController controller;
    private final BooleanProperty joinedProperty = new SimpleBooleanProperty(false);

    private final List<Runnable> cleanupActions = new ArrayList<>();
    private boolean destroyed = false;

    private StackPane loadingOverlay;

    // Cache per animazioni
    private Map<VirtualTotem, PlayerState> lastState = new HashMap<>();

    public LobbyDetailsView(LobbyDetailsController controller) {

        this.controller = controller;
        this.root = new StackPane();
        this.content = new BorderPane();

        content.getStyleClass().add("lobby-root");
        root.getChildren().add(content);

        // TITLE - top borderpane
        Label title = new Label("Lobby");
        title.getStyleClass().add("lobby-title");

        BorderPane.setAlignment(title, Pos.CENTER);
        content.setTop(title);

        // JOIN FORM
        VBox joinForm = createJoinForm();

        // PLAYERS LIST
        playersBox = new VBox(12);
        playersBox.setAlignment(Pos.TOP_CENTER);
        playersBox.setPadding(new Insets(20));

        ScrollPane scroll = new ScrollPane(playersBox);
        scroll.setFitToWidth(true);

        VBox center = new VBox(20, joinForm, scroll);
        center.setAlignment(Pos.TOP_CENTER);

        content.setCenter(center);

        // BUTTONS
        content.setBottom(createBottomButtons());

        // LISTENER LOBBY PLAYERS
        listenMap(
                controller.getContext().getLobbyPlayersState(),
                change -> {

                    if (destroyed) {
                        return;
                    }

                    if (change.wasAdded() && !change.wasRemoved()) {
                        VirtualTotem newPlayer = change.getKey();

                        if (!controller.isMe(newPlayer)) {
                            showJoinNotification(newPlayer);
                        }
                    }

                    updatePlayers(controller.getContext().getLobbyPlayersState());
                }
        );

        // Update iniziale
        updatePlayers(controller.getContext().getLobbyPlayersState());

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/LobbyDetails.css"
        ).toExternalForm());

        setBackgroundImage();

        controller.onPLayersInLobby();
    }



    private void setBackgroundImage() {
        Image bgImage = new Image(
                getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby.png")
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



    // JOIN FORM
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

        join.disableProperty().bind(
                joinedProperty.or(waitingForServerBinding())
        );

        addCleanup(() -> join.disableProperty().unbind());


        join.setOnAction(e -> {

            if (name.getText().isBlank() || color.getValue() == null) {
                error.setText("Fill all fields");
                return;
            }

            controller.onJoinLobby(name.getText(), color.getValue());
            joinedProperty.set(true);


            /*
             * Se vuoi disabilitare il Join anche dopo averlo premuto,
             * è meglio usare un altro binding/property.
             * Ma NON puoi fare join.setDisable(true) se disableProperty è già bindata.
             */
        });

        card.getChildren().addAll(title, name, color, error, join);

        return card;
    }

    // LOADING OVERLAY
    private void showLoadingOverlay(String message) {

        if (loadingOverlay != null) {
            return;
        }

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(80, 80);

        Label label = new Label(message);
        label.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        VBox box = new VBox(20, spinner, label);
        box.setAlignment(Pos.CENTER);

        loadingOverlay = new StackPane(box);
        loadingOverlay.setAlignment(Pos.CENTER);
        loadingOverlay.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.65);"
        );

        // Blocca i click sulla schermata sotto
        loadingOverlay.setPickOnBounds(true);
        loadingOverlay.setMouseTransparent(false);

        root.getChildren().add(loadingOverlay);

        FadeTransition fade = new FadeTransition(Duration.millis(200), loadingOverlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    // JOIN NOTIFICATION
    private void showJoinNotification(VirtualTotem vt) {
        if (destroyed) {
            return;
        }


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



    // BUTTONS
    private VBox createBottomButtons() {

        BooleanBinding waitingForServer = waitingForServerBinding();

        Button ready = new Button("Confirm Ready");

        ready.setOnAction(e -> controller.onPlayerReady());

        ready.disableProperty().bind(
                controller.getContext().readyProperty()
                        .or(waitingForServer)
        );

        addCleanup(() -> ready.disableProperty().unbind());

        listenProperty(
                controller.getContext().readyProperty(),
                (obs, oldVal, newVal) -> {
                    if (destroyed) {
                        return;
                    }

                    ready.setText(newVal ? "Ready ✅" : "Confirm Ready");
                }
        );

        Button leave = new Button("Leave Lobby");
        leave.disableProperty().bind(waitingForServer);

        addCleanup(() -> leave.disableProperty().unbind());

        leave.setOnAction(e -> {
            showLoadingOverlay("Leaving lobby...");
            controller.onQuitLobby();
        });

        Button refreshBtn = new Button("refresh");
        refreshBtn.setOnAction(e->{
            controller.handleRefresh();
        });

        VBox box = new VBox(10, ready, refreshBtn, leave);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        return box;
    }

    // UPDATE PLAYERS
    private void updatePlayers(Map<VirtualTotem, PlayerState> map) {

        if (destroyed) {
            return;
        }

        Platform.runLater(() -> {

            if (destroyed) {
                return;
            }

            if (map == null) {
                return;
            }

            playersBox.getChildren().clear();

            if (map.isEmpty()) {
                Label waitingForPlayers = new Label("Waiting for players...");
                waitingForPlayers.setStyle("-fx-text-fill: black;");
                playersBox.getChildren().add(waitingForPlayers);
                return;
            }

            map.entrySet().stream()
                    .sorted((a, b) ->
                            a.getKey()
                                    .getPlayerName()
                                    .compareToIgnoreCase(b.getKey().getPlayerName()))
                    .forEach(entry -> {

                        VirtualTotem vt = entry.getKey();
                        PlayerState state = entry.getValue();

                        HBox row = buildPlayerRow(vt, state);
                        playersBox.getChildren().add(row);

                        if (!lastState.containsKey(vt)) {
                            animateJoin(row);
                        }

                        if (lastState.containsKey(vt)
                                && lastState.get(vt) != state
                                && state == PlayerState.READY_TO_PLAY) {

                            animateReady(row);
                        }
                    });

            lastState = new HashMap<>(map);
        });
    }

    // BUILD PLAYER ROW
    private HBox buildPlayerRow(VirtualTotem vt, PlayerState state) {

        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.getStyleClass().add("lobby-row");

        Label name = new Label(vt.getPlayerName());

        if (controller.isMe(vt)) {
            name.setText(name.getText() + " (YOU)");
            row.setStyle("-fx-border-color: #d4a373; -fx-border-width: 3px;");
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

    // ANIMATIONS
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

    private BooleanBinding waitingForServerBinding() {
        return controller.getContext()
                .getGuiStateProperty()
                .isEqualTo(GuiState.WAITING_FOR_SERVER);
    }


    private <K, V> void listenMap(
            ObservableMap<K, V> map,
            MapChangeListener<? super K, ? super V> listener
    ) {
        map.addListener(listener);
        cleanupActions.add(() -> map.removeListener(listener));
    }

    private <T> void listenProperty(
            ObservableValue<T> property,
            ChangeListener<? super T> listener
    ) {
        property.addListener(listener);
        cleanupActions.add(() -> property.removeListener(listener));
    }

    private void addCleanup(Runnable cleanup) {
        cleanupActions.add(cleanup);
    }

    @Override
    public void destroy() {

        System.out.println("Destroy LobbyDetailsView");

        destroyed = true;

        // Copia difensiva: evita ConcurrentModificationException
        List<Runnable> cleanups = new ArrayList<>(cleanupActions);

        cleanupActions.clear();

        for (Runnable cleanup : cleanups) {
            try {
                cleanup.run();
            } catch (Exception e) {
                System.err.println("Errore durante cleanup LobbyDetailsView: " + e.getMessage());
            }
        }

        lastState.clear();

        loadingOverlay = null;

        root.getChildren().clear();
        root.setBackground(null);
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}