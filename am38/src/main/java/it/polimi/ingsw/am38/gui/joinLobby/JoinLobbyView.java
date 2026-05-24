package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiState;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.Map;
import java.util.Optional;

public class JoinLobbyView {

    private final VBox root;
    private final VBox playersBox;
    private final Label statusLabel;
    private final GuiContext guiContext;

    public JoinLobbyView(JoinLobbyController controller, GuiContext guiContext) {

        this.guiContext = guiContext;

        root = new VBox(24);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("""
                -fx-background-color: linear-gradient(to bottom, #2b140f, #5f2417);
                """);

        // Titolo
        Label title = new Label("Lobby");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 42));
        title.setTextFill(Color.web("#d94b2b"));

        // Status
        statusLabel = new Label();
        statusLabel.setFont(Font.font("Arial", 18));
        statusLabel.setTextFill(Color.web("#f2b36d"));

        // Box giocatori
        playersBox = new VBox(12);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.setMaxWidth(420);
        playersBox.setPadding(new Insets(20));
        playersBox.setStyle("""
                -fx-background-color: rgba(255,239,201,0.16);
                -fx-background-radius: 18;
                -fx-border-color: #f7d27a;
                -fx-border-radius: 18;
                -fx-border-width: 2;
                """);

        // Bottone READY
        Button readyButton = new Button("READY");
        readyButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        readyButton.setStyle("""
                -fx-background-color: #4CAF50;
                -fx-text-fill: white;
                -fx-background-radius: 10;
                -fx-padding: 8 20 8 20;
                """);

        readyButton.setOnAction(e -> controller.onPlayerReady());

        root.getChildren().addAll(title, statusLabel, playersBox, readyButton);

        // inizializzazione view
        updateView();
    }

    public Parent getRoot() {
        return root;
    }

    private void updateView() {

        playersBox.getChildren().clear();

        if (guiContext.getState() != GuiState.LOBBY) {

            Label notInLobby = new Label("Non sei in lobby");
            notInLobby.setFont(Font.font("Arial", FontWeight.BOLD, 24));
            notInLobby.setTextFill(Color.web("#f2b36d"));

            playersBox.getChildren().add(notInLobby);
            statusLabel.setText("");

            return;
        }

        updatePlayersFromMap(guiContext.getPlayersInLobby());
    }


    public void updatePlayersFromMap(Map<VirtualTotem, PlayerState> playersMap) {

        playersBox.getChildren().clear();

        if (playersMap == null || playersMap.isEmpty()) {
            statusLabel.setText("Waiting for players...");
            return;
        }

        playersMap.entrySet().stream()
                .sorted((a, b) -> Boolean.compare(
                        !isMyTotem(a.getKey()),
                        !isMyTotem(b.getKey())
                ))
                .forEach(entry -> {

                    VirtualTotem totem = entry.getKey();
                    PlayerState state = entry.getValue();

                    boolean isMe = isMyTotem(totem);

                    String text = totem.getPlayerName()
                            + " - " + totem.getColorType()
                            + " (" + state + ")";

                    if (isMe) {
                        text = "👑 " + text + " [YOU]";
                    }

                    Label label = new Label(text);

                    label.setFont(Font.font("Arial", FontWeight.BOLD, isMe ? 20 : 18));
                    label.setMaxWidth(Double.MAX_VALUE);
                    label.setAlignment(Pos.CENTER);
                    label.setPadding(new Insets(12));


                    if (isMe) {
                        label.setStyle("""
                            -fx-background-color: linear-gradient(to right, #64b5f6, #bbdefb);
                            -fx-border-color: #0d47a1;
                            -fx-border-width: 3;
                            -fx-background-radius:16;
                            -fx-border-radius:16;
                        """);
                        label.setTextFill(Color.web("#0d47a1"));

                    } else if (state == PlayerState.READY_TO_PLAY) {
                        label.setStyle("""
                            -fx-background-color: #b9f6ca;
                            -fx-border-color: #2e7d32;
                            -fx-border-width: 2;
                            -fx-background-radius:12;
                            -fx-border-radius:12;
                        """);
                        label.setTextFill(Color.web("#1b5e20"));

                    } else {
                        label.setStyle("""
                            -fx-background-color: #f5e6c8;
                            -fx-border-color: #3b1f14;
                            -fx-border-width: 1;
                            -fx-background-radius:12;
                            -fx-border-radius:12;
                        """);
                        label.setTextFill(Color.web("#3b1f14"));
                    }

                    playersBox.getChildren().add(label);

                    animateNewPlayer(label);

                    if (state == PlayerState.READY_TO_PLAY) {
                        animateReady(label);
                    }
                });

        statusLabel.setText("Players connected: " + playersMap.size());
    }

    
    private boolean isMyTotem(VirtualTotem vTotem) {
        Optional<VirtualTotem> myTotem = guiContext.getPlayersInLobby().keySet().stream().filter(v -> v.compare(guiContext.getTotem())).findFirst();

        return myTotem.isPresent();
    }

    private void animateNewPlayer(Label label) {

        FadeTransition fade = new FadeTransition(Duration.millis(500), label);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(500), label);
        slide.setFromY(-20);
        slide.setToY(0);

        fade.play();
        slide.play();
    }

    private void animateReady(Label label) {

        ScaleTransition scale = new ScaleTransition(Duration.millis(300), label);
        scale.setFromX(1);
        scale.setFromY(1);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setCycleCount(2);
        scale.setAutoReverse(true);

        scale.play();
    }
}