package it.polimi.ingsw.am38.client.view.gui.joinLobby;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.network.GameParameters;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;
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


    private final StackPane overlay;


    public JoinLobbyView() {

        this.root = new StackPane();

        String primitiveFontFamily = loadPrimitiveFont();


        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        BorderPane borderPane = new BorderPane();

        String cssPath = getClass().getResource("/it/polimi/ingsw/am38/styles/JoinLobbyStyle.css").toExternalForm();
        this.root.getStylesheets().add(cssPath);

        // Inizializzazione controlli Form Creazione
        this.tfPlayers = createStyledField("Players (2-5)");
        this.tfName = createStyledField("Game name");
        this.createErrorLabel = new Label();
        this.createErrorLabel.setStyle("-fx-text-fill: red;");

        Button createBtn = createImageButton("Create", loadPrimitiveFont());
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

        Button reconnectBtn = createImageButton("Reconnect", loadPrimitiveFont());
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
        root.getChildren().addAll(borderPane, this.overlay);

    }


    private String loadPrimitiveFont() {
        String fontPath = "/it/polimi/ingsw/am38/fonts/primitive.ttf";
        String fontFamily = "Georgia"; // Fallback di base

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

        btn.setFont(Font.font(fontFamily, FontWeight.BOLD, 18));
        btn.setTextFill(Color.WHITE);

        try {
            String buttonImagePath = "/it/polimi/ingsw/am38/images/button.png";
            Image img = new Image(getClass().getResourceAsStream(buttonImagePath));
            ImageView imgView = new ImageView(img);

            imgView.setPreserveRatio(true);
            imgView.setFitWidth(200);
            btn.setGraphic(imgView);
            btn.setContentDisplay(ContentDisplay.CENTER);

        } catch (Exception e) {
            System.err.println("Immagine del bottone non trovata.");
        }

        btn.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        btn.getStyleClass().add("image-button");

        return btn;
    }





    public void showOverlay(String title, String message, long timestamp) {
        // Ci assicuriamo che l'interfaccia venga aggiornata sul thread di JavaFX
        Platform.runLater(() -> {
            // Puliamo l'overlay da eventuali residui precedenti
            overlay.getChildren().clear();

            // 1. Sfondo scuro semi-trasparente leggermente più morbido per un effetto cinema
            overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

            // 2. Box centrale che conterrà il messaggio e il bottone
            VBox dialogBox = new VBox(22); // Spaziatura interna leggermente ridotta per equilibrare i pesi visivi
            dialogBox.setAlignment(Pos.CENTER);
            dialogBox.setPadding(new Insets(30));
            dialogBox.setMaxSize(450, 260); // Adattato leggermente per accomodare i testi in sicurezza

            // Stile del box centrale: colore più profondo, bordo più sottile ed elegante + ombra morbida (dropshadow)
            dialogBox.setStyle(
                    "-fx-background-color: #212121; " + // Grigio scuro moderno e profondo
                            "-fx-background-radius: 16; " +
                            "-fx-border-color: #ff4d4d; " +    // Rosso vibrante ma non saturo per gli errori
                            "-fx-border-radius: 16; " +
                            "-fx-border-width: 1.5; " +         // Bordo più sottile per un look più "clean"
                            "-fx-effect: dropshadow(three-pass-box, rgba(0, 0, 0, 0.5), 15, 0, 0, 6);" // Effetto profondità
            );

            // 3. Creazione e stilizzazione dei testi (Gerarchia Visiva)
            Text titleOverlay = new Text(title);
            titleOverlay.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
            titleOverlay.setFill(Color.valueOf("#ff4d4d")); // Colore coordinato al bordo per risaltare subito

            // Testo del messaggio
            Text txtMessaggio = new javafx.scene.text.Text(message);
            txtMessaggio.setFill(Color.valueOf("#e0e0e0")); // Bianco sporco, molto più leggibile e meno stancante del bianco puro
            txtMessaggio.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16)); // Rimosso il bold per staccare dal titolo
            txtMessaggio.setWrappingWidth(390); // Ottimizzato per i margini interni
            txtMessaggio.setTextAlignment(TextAlignment.CENTER);

            // Testo del timestamp (visto come dato secondario)
            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
            timeOverlay.setFill(Color.valueOf("#888888")); // Grigio neutro per non distrarre dal messaggio principale

            // 4. Bottone OK per chiudere
            Button okBtn = createImageButton("OK", loadPrimitiveFont());

            // L'azione del bottone nasconde l'overlay e libera la visuale della root
            okBtn.setOnAction(e -> {
                overlay.setVisible(false);
                overlay.getChildren().clear(); // Svuota per liberare memoria
            });

            // Assembliamo il tutto
            dialogBox.getChildren().addAll(titleOverlay, txtMessaggio, timeOverlay, okBtn);
            overlay.getChildren().add(dialogBox);

            // Rendiamo finalmente visibile l'overlay
            overlay.setVisible(true);
        });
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

            Button joinButton = createImageButton("Enter", loadPrimitiveFont());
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