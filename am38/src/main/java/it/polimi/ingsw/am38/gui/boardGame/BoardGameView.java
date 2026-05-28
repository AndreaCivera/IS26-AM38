package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.view.cli.input.CardRow;
import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStats;
import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStatsExtractor;
import it.polimi.ingsw.am38.gui.CardView;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.observablemodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BoardGameView implements GameView {

    private final StackPane root = new StackPane();

    private final HBox upperRow = new HBox(12);
    private final HBox biddingRow = new HBox(18);
    private final HBox biddingTrail = new HBox(18);
    private final HBox bottomRow = new HBox(12);
    private final VBox orderPathColumn = new VBox(10);

    private StackPane loadingOverlay;
    private StackPane helpOverlay;

    private final List<StackPane> biddingCellsUI = new ArrayList<>();

    private final BoardGameController controller;

    private VBox playersPanel;
    private StackPane playersWrapper;
    private boolean playersOpen = true;

    private final Random random = new Random();

    public BoardGameView(BoardGameController controller) {

        this.controller = controller;



        // Overlay
        helpOverlay = createHelpOverlay();
        loadingOverlay = createLoadingOverlay();

        // Setup layout principale
        BorderPane layout = setupLayout();
        bindView();

        // ✅ Ordine di aggiunta al root
        root.getChildren().addAll(
                //createParticles(),
                layout,
                helpOverlay,
                loadingOverlay
        );

        // Background
        root.setStyle("-fx-background-color: black;");

        layout.setPadding(new Insets(20));

        /*
        root.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {

            Node target = (Node) e.getTarget();

            // ✅ ignora click sui controlli UI
            if (isInteractive(target)) {
                return;
            }

            resetAllCells();
        });

        */
    }

    private boolean isInteractive(Node node) {

        System.out.println("hello1 " + node);
        while (node != null) {

            if (node instanceof Button ||
                    node instanceof ScrollPane ||
                    node instanceof Label) {
                System.out.println("hello");
                return true;
            }

            if (node == playersWrapper) {
                return true;
            }

            node = node.getParent();
        }

        return false;
    }

    private BorderPane setupLayout() {


        BorderPane layout = new BorderPane();
        //---parte a sinistra, ma concettualmente al centro del BorderPane in questa architettura---

        // righe dentro il boardConteiner
        upperRow.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);

        biddingTrail.setAlignment(Pos.CENTER);
        biddingRow.getChildren().addAll(orderPathColumn, biddingTrail);


        VBox conteinerRows = new VBox(10, upperRow, biddingRow, bottomRow);
        conteinerRows.setAlignment(Pos.CENTER);

        conteinerRows.setMaxWidth(850);
        conteinerRows.setPrefWidth(850);
        conteinerRows.setMaxHeight(500);
        conteinerRows.setPrefHeight(500);

        conteinerRows.setStyle("""
            -fx-background-color: rgba(255,255,255,0.05);
            -fx-background-radius: 18;
            -fx-border-color: rgba(255,200,120,0.6);
            -fx-border-width: 2;
            -fx-border-radius: 18;
        """);

        Button confirm = new Button("CONFERMA");
        confirm.setStyle("""
        -fx-background-color: linear-gradient(#6a2b18, #1d0703);
        -fx-text-fill: #e8bf82;
        -fx-background-radius: 15;
        """);
        confirm.setOnAction(
                event ->  controller.handleConfirm()

        );


        HBox confirmContainer = new HBox(confirm);
        confirmContainer.setAlignment(Pos.CENTER);

        VBox leftBorderPane = new VBox(10, conteinerRows, confirmContainer);
        leftBorderPane.setAlignment(Pos.CENTER);

        layout.setCenter(leftBorderPane);   //lo metto al centro del BorderPane, la parte a sinistra non c'è in questa architettura





        //--------TOP BORDERPANE-------------
        HBox header = createHeader();

        Button helpButton = createHelpButton();
        Button exitButton = createExitButton();
        HBox topButtons  = new HBox(10, helpButton, exitButton);

        topButtons.setMaxWidth(Double.MAX_VALUE);
        topButtons.setAlignment(Pos.TOP_RIGHT);
        topButtons.setPickOnBounds(false);

        HBox topBorderPane = new HBox();
        topBorderPane.getChildren().addAll(header, topButtons);
        HBox.setHgrow(topButtons, Priority.ALWAYS);

        layout.setTop(topBorderPane);  // Metto in alto del BorderPane round e nome gioco




        // parte a destra
        playersPanel = createPlayersPanel();

        ScrollPane scroll = new ScrollPane(playersPanel);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);

        scroll.setStyle("""
            -fx-background: transparent;
            -fx-background-color: transparent;
        """);

        playersWrapper = new StackPane(scroll);

        BorderPane.setMargin(playersWrapper, new Insets(0, 30, 0, 0));

        layout.setRight(playersWrapper);    //la metto a destra del BorderPane

        return layout;
    }


    private HBox createHeader() {

        Label title = new Label("Game : "+ controller.getGameState().getGameName());
        Label round = new Label("Round: " + controller.getCurrentRound());

        title.setStyle("-fx-text-fill:#e8bf82; -fx-font-size:20; -fx-font-weight:bold;");
        round.setStyle("-fx-text-fill:#e8bf82; -fx-font-size:14;");

        VBox box = new VBox(3, title, round);

        HBox header = new HBox(box);
        header.setPadding(new Insets(10));


        return header;
    }

    // =========================
    // ✅ PLAYER PANEL
    // =========================
    private VBox createPlayersPanel() {

        VBox panel = new VBox(10);
        panel.setPadding(new Insets(12));

        panel.setStyle("""
            -fx-background-color: rgba(0,0,0,0.75);
            -fx-border-color: gold;
            -fx-text-fill: #e8bf82; 
        """);


        panel.getChildren().add(new Label("PLAYERS"));

        rebuildPlayers(panel);

        return panel;
    }

    private Button createHelpButton() {

        Button help = new Button("?");

        help.setStyle("""
        -fx-background-color: gold;
        -fx-text-fill: black;
        -fx-font-weight: bold;
        -fx-background-radius: 20;
        -fx-pref-width: 35;
        -fx-pref-height: 35;
    """);

        // ✅ CLICK → mostra overlay
        help.setOnAction(e -> helpOverlay.setVisible(true));

        return help;
    }

    private void rebuildPlayers(VBox panel) {

        // ✅ evita crash
        if (panel.getChildren().size() > 1) {
            panel.getChildren().subList(1, panel.getChildren().size()).clear();
        }

        for (PlayerHandObservable p : controller.getGameState().getPlayerHands()) {

            VBox card = new VBox(6);
            card.setPadding(new Insets(8));
            card.setMaxWidth(Double.MAX_VALUE);

            card.setStyle("""
            -fx-background-color: rgba(255,255,255,0.05);
            -fx-background-radius: 10;
            -fx-border-color: rgba(255,200,120,0.3);
            -fx-border-radius: 10;
        """);

            // ✅ TOTEM
            ImageView totem = createTotemImage(p.getTotem());

            Label name = new Label(p.getTotem().getPlayerName());
            name.setStyle("-fx-text-fill: #e8bf82; -fx-font-weight: bold;");

            // ✅ STATS
            PlayerStats stats = PlayerStatsExtractor.extract(p);

            Label food = createStatLabel("🍖", "Food", stats.food, "#ffb74d");
            Label score = createStatLabel("⭐", "Prestige", stats.prestige, "#f5d98b");
            Label chars = createStatLabel("👥", "Characters", stats.totalCharacters, "#80cbc4");

            // ✅ HEADER
            HBox header = new HBox(8, totem, name);
            header.setAlignment(Pos.CENTER_LEFT);

            // =========================
            // ✅ ATTRIBUTI
            // =========================
            VBox attributesBox = new VBox(2);

            if (stats.shamanStars > 0) {
                Label s = new Label("✨ Shaman stars: " + stats.shamanStars);
                s.setStyle("-fx-text-fill: #cfaefc;");
                attributesBox.getChildren().add(s);
            }

            if (stats.builderDiscount > 0) {
                Label b = new Label("🏗 Builder discount: " + stats.builderDiscount);
                b.setStyle("-fx-text-fill: #a5d6a7;");
                attributesBox.getChildren().add(b);
            }

            // =========================
            // ✅ PERSONAGGI
            // =========================
            VBox characterBox = new VBox(2);

            stats.characters.forEach((type, count) -> {
                if (count != null && count > 0) {
                    Label l = new Label(formatCharacter(type) + ": " + count);
                    l.setStyle("-fx-text-fill: #e8bf82;");
                    characterBox.getChildren().add(l);
                }
            });

            // =========================
            // ✅ CARTE IN MANO
            // =========================
            HBox hand = new HBox(5);
            hand.setAlignment(Pos.CENTER_LEFT);

            for (CardId cardId : p.getPlayerCards()) {

                CardView cv = new CardView(cardId);

                // ✅ FIX LAYOUT
                cv.setPrefWidth(50);
                cv.setScaleX(0.8);
                cv.setScaleY(0.8);


                String description = CardDescriptionCatalog.getDescription(cardId);

                Tooltip tooltip = new Tooltip(description);

                tooltip.setWrapText(true);
                tooltip.setMaxWidth(250);

                // delay (molto utile!)
                tooltip.setShowDelay(Duration.millis(200));

                Tooltip.install(cv, tooltip);


                hand.getChildren().add(cv);
            }

            // ✅ opzionale: scroll orizzontale
            ScrollPane handScroll = new ScrollPane(hand);
            handScroll.setFitToHeight(true);
            handScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            handScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

            handScroll.setStyle("""
            -fx-background: transparent;
            -fx-background-color: transparent;
        """);

            // ✅ BUILD CARD
            card.getChildren().addAll(
                    header,
                    score,
                    food,
                    chars
            );

            if (!attributesBox.getChildren().isEmpty()) {
                card.getChildren().add(attributesBox);
            }

            if (!characterBox.getChildren().isEmpty()) {
                card.getChildren().add(characterBox);
            }

            card.getChildren().add(handScroll);

            panel.getChildren().add(card);
        }
    }


    private String formatCharacter(CharacterType type) {
        return switch (type) {
            case SHAMAN -> "Shamans";
            case BUILDER -> "Builders";
            case HUNTER -> "Hunters";
            case ARTIST -> "Artists";
            case PICKER -> "Pickers";
            case INVENTOR -> "Inventors";
        };
    }


    // =========================
    // ✅ CELLE
    // =========================
    private void rebuildBiddingTrail() {

        biddingTrail.getChildren().clear();
        biddingCellsUI.clear();

        for (var cell : controller.getGameState()
                .getBiddingTrail()
                .getBiddingCells()) {

            StackPane s = new StackPane();

            // =========================
            // ✅ FRONT
            // =========================
            ImageView front = createCellImage(mapCell(cell.getPosition()));

            // =========================
            // ✅ BACK
            // =========================
            ImageView back = new ImageView(
                    new Image(getClass().getResourceAsStream(
                            "/it/polimi/ingsw/am38/tokens/cell_"
                                    + mapCell(cell.getPosition()) + "_back.png"
                    )));

            back.setFitWidth(115);
            back.setPreserveRatio(true);
            back.setVisible(false);

            // =========================
            // ✅ STACK
            // =========================
            s.getChildren().addAll(back, front);

            // =========================
            // ✅ TOTEM (se presente)
            // =========================
            if (cell.getTotem() != null) {
                ImageView t = createTotemImage(cell.getTotem());
                t.setTranslateY(-30);
                s.getChildren().add(t);

                if(cell.getTotem().compare(controller.getMyTotem())){
                    controller.setMaxLowerCards(cell.getNumOfCardsFromBottomRow());
                    controller.setMaxUpperCards(cell.getNumOfCardsFromUpperRow());
                }
            }

            s.setOnMouseClicked(e -> {

                controller.setSelectedPosition(cell.getPosition());
                controller.setMaxLowerCards(cell.getNumOfCardsFromBottomRow());
                controller.setMaxUpperCards(cell.getNumOfCardsFromUpperRow());

                updateSelectedCellStyle();
            });

            // 1. Creiamo un binding booleano: true se questa cella è quella selezionata nel controller
            var isSelected = controller.selectedPositionProperty().isEqualTo(cell.getPosition());

            // 2. Legiamo (bind) lo stile dello StackPane al risultato del binding booleano
            s.styleProperty().bind(
                    Bindings.when(isSelected)
                            .then("-fx-effect: dropshadow(three-pass-box, rgba(0,255,0,0.8), 15, 0.5, 0, 0);")
                            .otherwise("")
            );



            addHoverAnimation(s);

            biddingTrail.getChildren().add(s);
            biddingCellsUI.add(s);
        }
    }

    private void flipCell(StackPane cell) {

        ImageView back = (ImageView) cell.getChildren().get(0);
        ImageView front = (ImageView) cell.getChildren().get(1);

        ScaleTransition shrink = new ScaleTransition(Duration.millis(120), cell);
        shrink.setToX(0);

        ScaleTransition expand = new ScaleTransition(Duration.millis(120), cell);
        expand.setToX(1);

        shrink.setOnFinished(e -> {

            boolean showFront = front.isVisible();

            front.setVisible(!showFront);
            back.setVisible(showFront);

            expand.play();
        });

        shrink.play();
    }

    private void resetAllCells() {

        for (StackPane cell : biddingCellsUI) {

            if (cell.getChildren().size() < 2) continue;

            ImageView back = (ImageView) cell.getChildren().get(0);
            ImageView front = (ImageView) cell.getChildren().get(1);

            if (!front.isVisible()) {
                flipBack(cell);
            }
        }
    }


    // =========================
    // ✅ ROWS
    // =========================
    private void rebuildUpperRow() {

        upperRow.getChildren().clear();

        var row = controller.getGameState()
                .getCardOnBoard()
                .getUpperRow();

        if (row == null) return;

        row.getBuildings().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            cardNode.setOnMouseClicked(event -> {

                if (!controller.hasSelectedCell()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }

                controller.addChosenBuildingCard(c, CardRow.UPPER);

                refreshSelectionUI(); // 🔥 importantissimo
            });

            upperRow.getChildren().add(cardNode);
        });

        // Aggiunta carte Character con evento click
        row.getCharacters().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            cardNode.setOnMouseClicked(event -> {
                if (!controller.hasSelectedCell()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }

                controller.addChosenCharacterCard(c, CardRow.UPPER);

                refreshSelectionUI();
            });
            upperRow.getChildren().add(cardNode);
        });

        // Aggiunta carte Event con evento click
        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            upperRow.getChildren().add(cardNode);
        });

    }


    private void rebuildBottomRow() {

        bottomRow.getChildren().clear();

        var row = controller.getGameState()
                .getCardOnBoard()
                .getBottomRow();

        if (row == null) return;

        row.getBuildings().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            cardNode.setOnMouseClicked(event -> {
                if (!controller.hasSelectedCell()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }
                controller.addChosenBuildingCard(c, CardRow.LOWER);

                refreshSelectionUI();
            });
            bottomRow.getChildren().add(cardNode);
        });

        // Aggiunta carte Character con evento click
        row.getCharacters().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            cardNode.setOnMouseClicked(event -> {
                // Inserisci qui la logica da eseguire al click
                if (!controller.hasSelectedCell()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }
                controller.addChosenCharacterCard(c, CardRow.LOWER);

                refreshSelectionUI();
            });
            bottomRow.getChildren().add(cardNode);
        });

        // Aggiunta carte Event con evento click
        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            bottomRow.getChildren().add(cardNode);
        });

        /*
        row.getBuildings()
                .forEach(c -> bottomRow.getChildren().add(wrapCard(new CardView(c))));

        row.getCharacters()
                .forEach(c -> bottomRow.getChildren().add(wrapCard(new CardView(c))));

        row.getEvents()
                .forEach(c -> bottomRow.getChildren().add(wrapCard(new CardView(c))));


        */
    }

    private StackPane wrapCard(CardView card) {
        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(5));
        card.setPrefWidth(90);

        addHoverAnimation(wrapper);
        return wrapper;
    }

    // =========================
    // ✅ TOGGLE
    // =========================
    private Button createToggleButton() {

        Button t = new Button("◀");
        StackPane.setAlignment(t, Pos.CENTER_RIGHT);

        t.setOnAction(e -> {
            double x = playersOpen ? 210 : 0;

            TranslateTransition tt = new TranslateTransition(Duration.millis(200), playersWrapper);

            tt.setToX(x);
            tt.play();

            playersOpen = !playersOpen;
            t.setText(playersOpen ? "◀" : "▶");
        });

        return t;
    }

    // =========================
    // ✅ PARTICLES
    // =========================
    private Pane createParticles() {

        Pane layer = new Pane();
        layer.setMouseTransparent(true);

        Timeline t = new Timeline(
                new KeyFrame(Duration.millis(60), e -> spawnParticle(layer))
        );

        t.setCycleCount(Animation.INDEFINITE);
        t.play();

        return layer;
    }

    private void spawnParticle(Pane layer) {

        Circle p = new Circle(2, Color.ORANGE);
        p.setLayoutX(random.nextDouble() * 1000);
        p.setLayoutY(600);

        layer.getChildren().add(p);

        TranslateTransition move = new TranslateTransition(Duration.seconds(2), p);
        move.setByY(-180);

        FadeTransition fade = new FadeTransition(Duration.seconds(2), p);
        fade.setToValue(0);

        move.setOnFinished(e -> layer.getChildren().remove(p));

        new ParallelTransition(move, fade).play();
    }

    // =========================
    // ✅ UTILS
    // =========================
    private ImageView createCellImage(String c) {

        Image img = new Image(getClass().getResourceAsStream(
                "/it/polimi/ingsw/am38/tokens/cell_" + c + "_front.png"));

        ImageView view = new ImageView(img);
        view.setFitWidth(115);
        view.setPreserveRatio(true);

        return view;
    }

    private ImageView createTotemImage(TotemObservable t) {

        Image img = new Image(getClass().getResourceAsStream(
                "/it/polimi/ingsw/am38/tokens/totem_" +
                        t.getColorType().name().toLowerCase() + "_side.png"));

        ImageView view = new ImageView(img);
        view.setFitWidth(65);
        view.setPreserveRatio(true);

        return view;
    }

    private String mapCell(int p) {
        return "ABCDEFG".substring(p, p + 1);
    }

    private void bindView() {

        var state = controller.getGameState();

        state.getPlayerHands().addListener((ListChangeListener<PlayerHandObservable>) c ->
                rebuildPlayers(playersPanel)
        );

        state.getCardOnBoard().upperRowProperty().addListener((obs, o, n) -> rebuildUpperRow());
        state.getCardOnBoard().bottomRowProperty().addListener((obs, o, n) -> rebuildBottomRow());

        state.getBiddingTrail().getBiddingCells().addListener(
                (ListChangeListener<BiddingCellObservable>) c -> rebuildBiddingTrail()
        );

        controller.getGameState()
                .getOrderPath()
                .getOrder()
                .addListener((ListChangeListener<TotemObservable>) c ->
                        rebuildOrderPath()
                );

        rebuildUpperRow();
        rebuildBottomRow();
        rebuildBiddingTrail();
        rebuildOrderPath();
    }

    // TODO
    private void addHoverAnimation(Node node) {

        ScaleTransition enter = new ScaleTransition(Duration.millis(120), node);
        enter.setToX(1.1);
        enter.setToY(1.1);

        ScaleTransition exit = new ScaleTransition(Duration.millis(120), node);
        exit.setToX(1);
        exit.setToY(1);

        node.setOnMouseEntered(e -> enter.playFromStart());
        node.setOnMouseExited(e -> exit.playFromStart());
    }


    // carte help, all'inizio setVisible(false)
    private StackPane createHelpOverlay() {

        StackPane overlay = new StackPane();
        overlay.setVisible(false);

        overlay.setStyle("""
        -fx-background-color: rgba(0,0,0,0.7);
    """);

        overlay.setPickOnBounds(true);

        ImageView img1 = new ImageView(
                new Image(getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/imagesCard/help/HELP_CARD_FRONT.jpg"))
        );

        ImageView img2 = new ImageView(
                new Image(getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/imagesCard/help/HELP_CARD_BACK.jpg"))
        );

        double size = 450;

        img1.setFitWidth(size);
        img1.setFitHeight(size);
        img1.setPreserveRatio(true);

        img2.setFitWidth(size);
        img2.setFitHeight(size);
        img2.setPreserveRatio(true);


        HBox container = new HBox(20, img1, img2);
        container.setAlignment(Pos.CENTER);

        overlay.getChildren().add(container);

        // ✅ chiusura robusta
        overlay.setOnMouseClicked(e -> overlay.setVisible(false));
        overlay.setVisible(false);
        overlay.setMouseTransparent(false); // ✅ AGGIUNGI QUESTO

        return overlay;


    }


    private Label createStatLabel(String icon, String text, int value, String color) {

        Label label = new Label(icon + " " + text + ": " + value);

        label.setStyle(
                "-fx-text-fill: " + color + ";" +
                        "-fx-font-size: 13;" +
                        "-fx-font-weight: bold;"
        );

        return label;
    }

    private void rebuildOrderPath() {

        orderPathColumn.getChildren().clear();

        // ✅ wrapper cella (UGUALE alle altre)
        StackPane cell = new StackPane();

        // ✅ immagine
        ImageView cellImg = createOrderCellImage();
        cell.getChildren().add(cellImg);

        // ✅ contenuto (totem)
        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER);

        for (TotemObservable t : controller.getGameState()
                .getOrderPath()
                .getOrder()) {

            ImageView totem = createTotemImage(t);

            // leggermente più piccoli per stare dentro
            totem.setFitWidth(40);

            content.getChildren().add(totem);
        }

        cell.getChildren().add(content);

        orderPathColumn.setPrefWidth(115);
        orderPathColumn.setAlignment(Pos.CENTER);

        // ✅ effetto hover come le altre celle
        addHoverAnimation(cell);

        orderPathColumn.getChildren().add(cell);
    }

    private ImageView createOrderCellImage() {

        int playerCount = controller.getGameState()
                .getPlayerHands()
                .size();

        playerCount = Math.max(2, Math.min(playerCount, 5));

        String path = "/it/polimi/ingsw/am38/tokens/path_"
                + playerCount + "player.png";

        var stream = getClass().getResourceAsStream(path);

        Image img = new Image(stream);

        ImageView view = new ImageView(img);
        view.setFitWidth(115);
        view.setPreserveRatio(true);

        return view;
    }

    private void flipBack(StackPane cell) {

        ImageView back = (ImageView) cell.getChildren().get(0);
        ImageView front = (ImageView) cell.getChildren().get(1);

        ScaleTransition shrink = new ScaleTransition(Duration.millis(120), cell);
        shrink.setToX(0);

        ScaleTransition expand = new ScaleTransition(Duration.millis(120), cell);
        expand.setToX(1);

        shrink.setOnFinished(e -> {
            front.setVisible(true);
            back.setVisible(false);

            expand.play();
        });

        shrink.play();
    }

    private Button createExitButton() {

        Button exit = new Button("✖");

        exit.setStyle("""
            -fx-background-color: linear-gradient(#8b2e1a, #2d0b05);
            -fx-text-fill: #f5d98b;
            -fx-font-weight: bold;
            -fx-background-radius: 20;
            -fx-border-color: rgba(255,200,120,0.6);
            -fx-border-radius: 20;
            -fx-pref-width: 35;
            -fx-pref-height: 35;
        """);

        exit.setOnAction(e -> onExitClicked());

        return exit;
    }

    private void onExitClicked() {

        // Overlay scuro come il resto della UI
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.75);");

        // Box centrale
        VBox dialog = new VBox(15);
        dialog.setAlignment(Pos.CENTER);
        dialog.setPadding(new Insets(25));

        dialog.setMaxWidth(300);

        dialog.setStyle("""
        -fx-background-color: #1a0d07;
        -fx-background-radius: 15;
        -fx-border-color: rgba(255,200,120,0.6);
        -fx-border-radius: 15;
    """);

        // Testo
        Label title = new Label("CONFERMA USCITA");
        title.setStyle("-fx-text-fill: #e8bf82; -fx-font-size:16; -fx-font-weight:bold;");

        Label text = new Label("Vuoi uscire dalla partita?");
        text.setStyle("-fx-text-fill: #e8bf82;");

        Label warning = new Label("Perderai i progressi attuali.");
        warning.setStyle("-fx-text-fill: #ffb74d;");

        // Bottoni stile gioco
        Button yes = new Button("SÌ");
        Button no = new Button("NO");

        yes.setStyle("""
        -fx-background-color: linear-gradient(#6a2b18, #1d0703);
        -fx-text-fill: #e8bf82;
        -fx-background-radius: 10;
        -fx-padding: 6 15;
    """);

        no.setStyle("""
        -fx-background-color: rgba(255,255,255,0.1);
        -fx-text-fill: #e8bf82;
        -fx-background-radius: 10;
        -fx-padding: 6 15;
    """);

        HBox buttons = new HBox(10, yes, no);
        buttons.setAlignment(Pos.CENTER);

        dialog.getChildren().addAll(title, text, warning, buttons);
        overlay.getChildren().add(dialog);

        overlay.setMouseTransparent(false);

        // ✅ Azioni
        yes.setOnAction(e -> {
            root.getChildren().remove(overlay);
            exitGame();
        });

        no.setOnAction(e -> root.getChildren().remove(overlay));

        // ✅ aggiungi sopra tutto
        root.getChildren().add(overlay);
    }


    private void exitGame() {
        loadingOverlay.setVisible(true);
        loadingOverlay.setMouseTransparent(false);
        controller.handleExitGame();
    }


    // closing overlay label, all'inizio setVisible(false)
    private StackPane createLoadingOverlay() {

        StackPane overlay = new StackPane();

        overlay.setVisible(false);
        overlay.setMouseTransparent(true); // ✅ sempre trasparente quando nascosto

        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");

        Label l = new Label("Uscita dalla partita...");
        l.setStyle("-fx-text-fill: white; -fx-font-size: 18;");

        overlay.getChildren().add(l);

        return overlay;
    }


    private void showWarning(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }

    private void refreshSelectionUI() {


        List<CardId> selected = controller.getSelectedCards();

        upperRow.getChildren().forEach(node -> {
            CardView card = (CardView) ((StackPane)node).getChildren().get(0);

            if (selected.contains(card.getCardId())) {
                node.setStyle("-fx-border-color: gold; -fx-border-width: 2;");
            } else {
                node.setStyle("");
            }
        });

        bottomRow.getChildren().forEach(node -> {
            CardView card = (CardView) ((StackPane)node).getChildren().get(0);

            if (selected.contains(card.getCardId())) {
                node.setStyle("-fx-border-color: gold; -fx-border-width: 2;");
            } else {
                node.setStyle("");
            }
        });
    }

    private void updateSelectedCellStyle() {

        int selected = controller.getSelectedPosition();

        for (StackPane cell : biddingCellsUI) {

            int pos = (int) cell.getUserData();

            if (pos == selected) {
                cell.setStyle(
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,255,0,0.9), 20, 0.6, 0, 0);"
                );
            } else {
                cell.setStyle("");
            }
        }
    }


    @Override
    public Parent getRoot() {
        return root;
    }
}