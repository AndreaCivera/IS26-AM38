package it.polimi.ingsw.am38.client.view.gui.lobbydetails;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.message.PlayerState;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class LobbyDetailsView implements GameView {

    private final StackPane root;
    private final VBox playersBox;

    private final TextField nameInput;
    private final ComboBox<ColorType> colorInput;
    private final Label errorLabel;
    private final Button joinBtn;
    private final Button readyBtn;
    private final Button leaveBtn;

    private StackPane loadingOverlay;
    private Map<VirtualTotem, PlayerState> lastState = new HashMap<>();
    private boolean destroyed = false;
    private Runnable onDestroyHook;

    private BiConsumer<String, ColorType> joinAction;
    private Runnable readyAction;
    private Runnable leaveAction;
    private Runnable refreshAction;

    private final BooleanProperty joined = new SimpleBooleanProperty(false);


    private final StackPane overlay;


    public LobbyDetailsView() {

        this.root = new StackPane();

        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        BorderPane content = new BorderPane();
        content.getStyleClass().add("lobby-root");

        root.getChildren().addAll(content, this.overlay);

        Label title = new Label("Lobby");
        title.getStyleClass().add("lobby-title");
        BorderPane.setAlignment(title, Pos.CENTER);
        content.setTop(title);

        VBox joinForm = new VBox();
        joinForm.getStyleClass().add("lobby-card");

        Label formTitle = new Label("Join Lobby");
        this.nameInput = new TextField();
        this.nameInput.setPromptText("Player name");
        this.colorInput = new ComboBox<>();
        this.colorInput.getItems().addAll(ColorType.values());
        this.colorInput.setPromptText("Choose color");
        this.errorLabel = new Label();

        this.joinBtn = new Button("Join");
        this.joinBtn.setOnAction(e -> {
            if (joinAction != null) {
                joinAction.accept(nameInput.getText(), colorInput.getValue());
            }
        });

        joinForm.getChildren().addAll(formTitle, nameInput, colorInput, errorLabel, joinBtn);

        playersBox = new VBox();
        playersBox.getStyleClass().add("players-box");

        ScrollPane scroll = new ScrollPane(playersBox);
        scroll.setFitToWidth(true);

        VBox center = new VBox(joinForm, scroll);
        center.getStyleClass().add("center-container");

        content.setCenter(center);

        this.readyBtn = new Button("Confirm Ready");
        this.readyBtn.setOnAction(e -> {
            if (readyAction != null) {
                readyAction.run();
            }
        });

        Button refreshBtn = new Button("Refresh Players");
        refreshBtn.setOnAction(e -> {
            if (refreshAction != null) {
                refreshAction.run();
            }
        });

        this.leaveBtn = new Button("Leave Lobby");
        this.leaveBtn.setOnAction(e -> {
            if (leaveAction != null) {
                leaveAction.run();
            }
        });


        VBox bottomBox = new VBox(readyBtn, refreshBtn, leaveBtn);
        bottomBox.getStyleClass().add("bottom-box");
        content.setBottom(bottomBox);

        try {
            root.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/am38/styles/LobbyDetails.css")).toExternalForm());
        } catch (NullPointerException e) {
            System.err.println("[DEBUG - View] Impossibile trovare LobbyDetails.css");
        }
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


            Text txtMessageUI = new javafx.scene.text.Text(message);
            txtMessageUI.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16));
            txtMessageUI.getStyleClass().add("dialog-message");

            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 13));
            timeOverlay.getStyleClass().add("dialog-timestamp");

            Button okBtn = createImageButton("OK", loadPrimitiveFont());
            okBtn.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");


            okBtn.setOnAction(e -> {
                overlay.setVisible(false);
                overlay.getChildren().clear();
            });

            dialogBox.getChildren().addAll(titleOverlay, txtMessageUI, timeOverlay, okBtn);
            overlay.getChildren().add(dialogBox);

            overlay.setVisible(true);
        });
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


    private Button createImageButton(String text, String fontFamily) {
        Button btn = new Button(text);

        btn.setStyle("-fx-font-family: '" + fontFamily + "';");

        try {
            String buttonImagePath = "/it/polimi/ingsw/am38/images/button.png";
            Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream(buttonImagePath)));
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




    public void setJoinAction(BiConsumer<String, ColorType> joinAction) {
        this.joinAction = joinAction;
    }

    public void setReadyAction(Runnable readyAction) {
        this.readyAction = readyAction;
    }

    public void setLeaveAction(Runnable leaveAction) {
        this.leaveAction = leaveAction;
    }

    public void setRefreshAction(Runnable refreshAction) {
        this.refreshAction = refreshAction;
    }

    public void setOnDestroyHook(Runnable hook) {
        this.onDestroyHook = hook;
    }



    public void setJoined(boolean isJoined) {
        this.joined.set(isJoined);
    }

    public void setErrorText(String text) {
        this.errorLabel.setText(text);
    }

    public void clearErrorText() {
        this.errorLabel.setText("");
    }

    public void setReadyButtonText(boolean isReady) {
        this.readyBtn.setText(isReady ? "Ready" : "Confirm Ready");
    }


    public void setupButtonBindings(ObservableBooleanValue waitingForServer, ObservableBooleanValue readyToPlay) {
        this.joinBtn.disableProperty().bind(Bindings.or(this.joined, waitingForServer));
        this.readyBtn.disableProperty().bind(Bindings.or(readyToPlay, waitingForServer));
        this.leaveBtn.disableProperty().bind(waitingForServer);
    }

    public void unbindButtons() {
        this.joinBtn.disableProperty().unbind();
        this.readyBtn.disableProperty().unbind();
        this.leaveBtn.disableProperty().unbind();
    }


    private void setBackgroundImage() {
        try {
            Image bgImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoLobby.png")));
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
            BackgroundImage backgroundImage = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
            root.setBackground(new Background(backgroundImage));
        } catch (Exception e) {
            System.err.println("Impossibile caricare sfondo: " + e.getMessage());
        }
    }

    public void showLoadingOverlay(String message) {
        if (loadingOverlay != null) return;

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(80, 80);

        Label label = new Label(message);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        VBox box = new VBox(20, spinner, label);
        box.setAlignment(Pos.CENTER);

        loadingOverlay = new StackPane(box);
        loadingOverlay.setAlignment(Pos.CENTER);
        loadingOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.65);");
        loadingOverlay.setPickOnBounds(true);
        loadingOverlay.setMouseTransparent(false);

        root.getChildren().add(loadingOverlay);

        FadeTransition fade = new FadeTransition(Duration.millis(200), loadingOverlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    public void showJoinNotification(String playerName) {
        if (destroyed) return;

        Label toast = new Label(playerName + " joined the lobby");
        toast.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 10;");

        root.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.TOP_RIGHT);
        StackPane.setMargin(toast, new Insets(20));

        FadeTransition ft = new FadeTransition(Duration.seconds(3), toast);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> root.getChildren().remove(toast));
        ft.play();
    }
    
    public void updatePlayers(Map<VirtualTotem, PlayerState> map, Predicate<VirtualTotem> isMePredicate) {
        if (destroyed) return;

        Platform.runLater(() -> {
            if (destroyed || map == null) return;

            playersBox.getChildren().clear();

            if (map.isEmpty()) {
                Label waitingForPlayers = new Label("Waiting for players...");
                waitingForPlayers.setStyle("-fx-text-fill: black;");
                playersBox.getChildren().add(waitingForPlayers);
                return;
            }

            map.entrySet().stream()
                    .sorted((a, b) -> a.getKey().getPlayerName().compareToIgnoreCase(b.getKey().getPlayerName()))
                    .forEach(entry -> {
                        VirtualTotem vt = entry.getKey();
                        PlayerState state = entry.getValue();

                        HBox row = buildPlayerRow(vt, state, isMePredicate.test(vt));
                        playersBox.getChildren().add(row);

                        if (!lastState.containsKey(vt)) {
                            animateJoin(row);
                        }

                        if (lastState.containsKey(vt) && lastState.get(vt) != state && state == PlayerState.READY_TO_PLAY) {
                            animateReady(row);
                        }
                    });

            lastState = new HashMap<>(map);
        });
    }

    private HBox buildPlayerRow(VirtualTotem vt, PlayerState state, boolean isMe) {
        HBox row = new HBox(20);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.getStyleClass().add("lobby-row");

        Label name = new Label(vt.getPlayerName());

        if (isMe) {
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
    public Parent getRoot() { return root; }

    @Override
    public void destroy() {
        if (destroyed) return;

        System.out.println("Destroy LobbyDetailsView");
        destroyed = true;

        if (onDestroyHook != null) {
            onDestroyHook.run();
            onDestroyHook = null;
        }

        joinAction = null;
        readyAction = null;
        leaveAction = null;
        refreshAction = null;

        overlay.getChildren().clear();
        overlay.setVisible(false);

        playersBox.getChildren().clear();
        lastState.clear();

        loadingOverlay = null;

        root.getChildren().clear();
        root.setBackground(null);
    }
}