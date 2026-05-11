package it.polimi.ingsw.am38.guiAurorus.view;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LobbyView {
    private final VBox root;
    private final VBox playersBox;
    private final Label statusLabel;

    public LobbyView(){
        root = new VBox(24);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("""
                -fx-background-color: linear-gradient(tobottom, #2b140f, #5f2417);
                """);

        Label title = new Label("Lobby");
        title.setFont(Font.font ("Arial", FontWeight.BOLD,42));
        title.setTextFill(Color.web("#d94b2b"));
        title.setStyle("""
               -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5),6, 0.3,2,2);
                """);

        statusLabel = new Label("Waiting for players...");
        statusLabel.setFont(Font.font("Arial", 18));
        statusLabel.setTextFill(Color.web("#f2b36d"));
        statusLabel.setStyle("-fx-font-weight: bold");

        playersBox = new VBox(12);
        playersBox.setAlignment(Pos.CENTER);
        playersBox.setMaxWidth(420);
        playersBox.setPadding(new Insets(20));
        playersBox.setStyle("""
                -fx-background-color: rgba(255,239,201,0.16); 
                -fx-background-radius: 18; 
                -fx-border-color:#f7d27a; 
                -fx-border-radius:18; 
                -fx-border-width: 2;
                """);
        root.getChildren().addAll(title,statusLabel,playersBox);
    }

    public Parent getRoot(){
        return root;
    }
    public void addPlayer(VirtualTotem player){
        Label playerLabel = new Label(player.getPlayerName() + " - " + player.getColorType());

        playerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        playerLabel.setTextFill(Color.web("#3b1f14"));
        playerLabel.setMaxWidth(Double.MAX_VALUE);
        playerLabel.setAlignment(Pos.CENTER);
        playerLabel.setPadding(new Insets(12));

        playerLabel.setStyle("""
               -fx-background-color: #f5e6c8;
               -fx-background-radius:12;
               -fx-border-color:#3b1f14;
               -fx-border-radius:12;
               -fx-border-width:1;
                """);
        playersBox.getChildren().add(playerLabel);
        statusLabel.setText("Players connected: " + playersBox.getChildren().size());
    }
    public void clearPlayers(){
        playersBox.getChildren().clear();
        statusLabel.setText("Waiting for players...");
    }
}
