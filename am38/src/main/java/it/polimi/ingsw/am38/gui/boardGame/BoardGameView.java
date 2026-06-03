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
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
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
/*

public class BoardGameView implements GameView {

    private final List<Runnable> cleanupActions = new ArrayList<>();

    private final List<PlayerHandObservable> boundHands = new ArrayList<>();
    private final List<ScoringTableObservable> boundScoringTables = new ArrayList<>();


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

        helpOverlay = createHelpOverlay();
        loadingOverlay = createLoadingOverlay();

        BorderPane layout = setupLayout();
        bindView();


        root.setStyle("-fx-background-color: #000000;");


        root.getChildren().addAll(
                //createParticles(),
                layout,
                helpOverlay,
                loadingOverlay
        );


        layout.setPadding(new Insets(20));


        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/BoardGameStyle.css"
        ).toExternalForm());



    }


    private BorderPane setupLayout() {

        BorderPane layout = new BorderPane();

        //-------------CENTER BORDERPANE-------------
        layout.setCenter(createCenterBorderPaneConteiner());   //lo metto al centro del BorderPane, la parte a sinistra non c'è in questa architettura

        //-------------TOP BORDERPANE-------------
        layout.setTop(createTopBorderPane());  // Metto in alto del BorderPane round e nome gioco

        //-------------RIGHT BORDERPANE-------------
        layout.setRight(createRightBorderPane());    //la metto a destra del BorderPane

        return layout;
    }



    private VBox createConteinerRows(){

        upperRow.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);
        biddingTrail.setAlignment(Pos.CENTER);
        biddingRow.getChildren().addAll(orderPathColumn, biddingTrail);

         return new VBox(10, upperRow, biddingRow, bottomRow);
    }

    private HBox createConfirmConteiner(){

        Button confirm = new Button("CONFERMA");
        confirm.setOnAction(
                event ->  controller.handleConfirm()
        );
        confirm.getStyleClass().add("confirmButton");


        HBox confirmConteiner = new HBox(confirm);
        confirmConteiner.getStyleClass().add("confirmConteiner");
        return confirmConteiner;
    }
    private StackPane createRightBorderPane(){
        playersWrapper = new StackPane(createScrollConteiner());
        playersWrapper.getStyleClass().add("playersWrapper");
        BorderPane.setMargin(playersWrapper, new Insets(0, 30, 0, 0));
        return playersWrapper;
    }

    private ScrollPane createScrollConteiner(){
        playersPanel = createPlayersPanel();
        ScrollPane scroll = new ScrollPane(playersPanel);

        scroll.setFitToWidth(true);

        scroll.getStyleClass().add("scrollPaneConteiner");
        return scroll;
    }


    private HBox createLabelStateConteiner(){
        Label labelState = new Label();

        labelState.getStyleClass().add("labelState");
        labelState.textProperty().bind(Bindings.createStringBinding(() -> {
            GuiState currentState = controller.getGuiPropertyState().get();

            if (currentState == null) {
                return "Nessuno stato";
            }

            return switch (currentState) {
                case WAITING_FOR_SERVER -> "In attesa della risposta del server...";
                case WAITING_TURN -> "Attendi il tuo turno";
                case CHOOSING_POSITION ->"Scegli e conferma la posizione del totem";
                case CHOOSING_CARD -> "Scegli e conferma le carte";
                default -> currentState.toString();
            };
        }, controller.getGuiPropertyState()));

        HBox labelContainer = new HBox();
        labelContainer.getStyleClass().add("labelContainer");
        labelContainer.getChildren().addAll(labelState);

        return labelContainer;
    }


    private HBox createHeader() {

        Label title = new Label("Game : "+ controller.getGameState().getGameName());
        title.getStyleClass().add("title");
        Label round = new Label("Round: " + controller.getCurrentRound());
        round.getStyleClass().add("round");

        VBox box = new VBox(3, title, round);
        HBox header = new HBox(box);
        header.setPadding(new Insets(10));

        return header;
    }

    private VBox createCenterBorderPaneConteiner(){
        VBox conteinerRows = createConteinerRows();
        conteinerRows.getStyleClass().add("conteinerRows");
        HBox confirmContainer = createConfirmConteiner();
        HBox labelStateConteiner = createLabelStateConteiner();
        VBox centerBorderPane = new VBox(10, conteinerRows, confirmContainer, labelStateConteiner);
        centerBorderPane.getStyleClass().add("centerBorderPane");
        return centerBorderPane;
    }

    private HBox createTopButtons(){
        Button helpButton = createHelpButton();
        Button exitButton = createExitButton();
        HBox topButtons  = new HBox(helpButton, exitButton);
        topButtons.setPickOnBounds(false);
        topButtons.getStyleClass().add("topButtons");
        return topButtons;
    }

    private HBox createTopBorderPane(){
        HBox header = createHeader();
        HBox topButtons  = createTopButtons();
        HBox topBorderPane = new HBox(header, topButtons);
        HBox.setHgrow(topButtons, Priority.ALWAYS);
        return topBorderPane;
    }

    private VBox createPlayersPanel() {

        VBox panel = new VBox(10);
        panel.getStyleClass().add("panel");
        panel.getChildren().add(new Label("PLAYERS"));
        rebuildPlayers(panel);

        return panel;
    }

    private Button createHelpButton() {

        Button help = new Button("?");
        help.getStyleClass().add("helpButton");
        help.setOnAction(e -> helpOverlay.setVisible(true));

        return help;
    }

    private void rebuildPlayers(VBox panel) {

        // ✅ evita crash
        if (panel.getChildren().size() > 1) {
            panel.getChildren().subList(1, panel.getChildren().size()).clear();
        }

        for (PlayerHandObservable p : controller.getGameState().getPlayerHands()) {

            VBox card = new VBox();
            card.setMaxWidth(Double.MAX_VALUE);
            card.getStyleClass().add("card");

            // ✅ TOTEM
            ImageView totem = createTotemImage(p.getTotem());

            Label name = new Label(p.getTotem().getPlayerName());
            name.setStyle("-fx-text-fill: #e8bf82; -fx-font-weight: bold;");

            // ✅ STATS
            PlayerStats stats = PlayerStatsExtractor.extract(p);

            Label food = createStatLabel("🍖", "Food", stats.food, "#ffb74d");
            Label score = createStatLabel("⭐", "Prestige", stats.prestige, "#f5d98b");
            Label chars = createStatLabel("👥", "Characters", stats.totalCharacters, "#80cbc4");

            HBox header = new HBox(8, totem, name);
            header.setAlignment(Pos.CENTER_LEFT);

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

            // ✅ PERSONAGGI
            VBox characterBox = new VBox(2);

            stats.characters.forEach((type, count) -> {
                if (count != null && count > 0) {
                    Label l = new Label(formatCharacter(type) + ": " + count);
                    l.setStyle("-fx-text-fill: #e8bf82;");
                    characterBox.getChildren().add(l);
                }
            });

            // ✅ CARTE IN MANO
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

    // ✅ CELLE
    private void rebuildBiddingTrail() {

        biddingTrail.getChildren().clear();
        biddingCellsUI.clear();

        for (BiddingCellObservable cell : controller.getGameState()
                .getBiddingTrail()
                .getBiddingCells()) {

            StackPane cellNode = createBiddingCell(cell);

            biddingTrail.getChildren().add(cellNode);
            biddingCellsUI.add(cellNode);
        }
    }

    private StackPane createBiddingCell(BiddingCellObservable cell) {
        StackPane s = new StackPane();

        ImageView front = createCellImage(mapCell(cell.getPosition()));

        ImageView back = new ImageView(
                new Image(getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/tokens/cell_"
                                + mapCell(cell.getPosition()) + "_back.png"
                ))
        );

        back.setFitWidth(115);
        back.setPreserveRatio(true);
        back.setVisible(false);

        StackPane totemLayer = new StackPane();
        totemLayer.setMouseTransparent(true);

        s.getChildren().addAll(back, front, totemLayer);

        Runnable refreshTotem = () -> {

            totemLayer.getChildren().clear();

            TotemObservable currentTotem = cell.getTotem();

            if (currentTotem == null) {
                return;
            }

            ImageView totemView = createTotemImage(currentTotem);
            totemView.setTranslateY(-30);

            totemLayer.getChildren().add(totemView);

            if (currentTotem.compare(controller.getMyTotem())) {
                controller.setMaxLowerCards(cell.getNumOfCardsFromBottomRow());
                controller.setMaxUpperCards(cell.getNumOfCardsFromUpperRow());
            }
        };

        refreshTotem.run();


        listenProperty(
                cell.totemProperty(),
                (obs, oldTotem, newTotem) -> refreshTotem.run()
        );

        s.setOnMouseClicked(e -> {

            if (cell.getTotem() != null) {
                showWarning("Questa posizione è già occupata");
                return;
            }

            controller.setSelectedPosition(cell.getPosition());
            controller.setMaxLowerCards(cell.getNumOfCardsFromBottomRow());
            controller.setMaxUpperCards(cell.getNumOfCardsFromUpperRow());
        });

        s.disableProperty().bind(
                controller.getGuiPropertyState()
                        .isNotEqualTo(GuiState.CHOOSING_POSITION)
        );

        cleanupActions.add(() -> s.disableProperty().unbind());

        s.styleProperty().bind(
                Bindings.when(
                                controller.selectedPositionProperty()
                                        .isEqualTo(cell.getPosition())
                        )
                        .then("-fx-effect: dropshadow(three-pass-box, rgba(0,255,0,0.8), 15, 0.5, 0, 0);")
                        .otherwise("")
        );

        cleanupActions.add(() -> s.styleProperty().unbind());

        addHoverAnimation(s);

        return s;
    }

    StackPane s = new StackPane();



    // ✅ ROWS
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

                refreshSelectionUI();
            });
            cardNode.disableProperty().bind(
                    controller.getGuiPropertyState()
                            .isNotEqualTo(GuiState.CHOOSING_CARD)
            );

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
            cardNode.disableProperty().bind(
                    controller.getGuiPropertyState()
                            .isNotEqualTo(GuiState.CHOOSING_CARD)
            );
            upperRow.getChildren().add(cardNode);
        });

        // Aggiunta carte Event con evento click
        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            upperRow.getChildren().add(cardNode);
            cardNode.disableProperty().bind(
                    controller.getGuiPropertyState()
                            .isNotEqualTo(GuiState.CHOOSING_CARD)
            );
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
            cardNode.disableProperty().bind(
                    controller.getGuiPropertyState()
                            .isNotEqualTo(GuiState.CHOOSING_CARD)
            );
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
            cardNode.disableProperty().bind(
                    controller.getGuiPropertyState()
                            .isNotEqualTo(GuiState.CHOOSING_CARD)
            );
            bottomRow.getChildren().add(cardNode);
        });

        // Aggiunta carte Event con evento click
        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            bottomRow.getChildren().add(cardNode);
            cardNode.disableProperty().bind(
                    controller.getGuiPropertyState()
                            .isNotEqualTo(GuiState.CHOOSING_CARD)
            );
        });
    }

    private StackPane wrapCard(CardView card) {
        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(5));
        card.setPrefWidth(90);

        addHoverAnimation(wrapper);
        return wrapper;
    }

    // ✅ UTILS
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

        GameStateObservable state = controller.getGameState();

        listenList(state.getPlayerHands(), change -> {
            rebuildPlayers(playersPanel);

            while (change.next()) {
                if (change.wasAdded()) {
                    for (PlayerHandObservable hand : change.getAddedSubList()) {
                        bindSinglePlayerListeners(hand);
                    }
                }
            }
        });

        listenProperty(
                state.getCardOnBoard().upperRowProperty(),
                (obs, oldValue, newValue) -> {
                    bindCardRowsListeners(state);
                    rebuildUpperRow();
                }
        );

        listenProperty(
                state.getCardOnBoard().bottomRowProperty(),
                (obs, oldValue, newValue) -> {
                    bindCardRowsListeners(state);
                    rebuildBottomRow();
                }
        );

        listenList(state.getBiddingTrail().getBiddingCells(), change -> {
            boolean shouldRebuild = false;

            while (change.next()) {
                if (change.wasAdded()
                        || change.wasRemoved()
                        || change.wasReplaced()
                        || change.wasUpdated()
                        || change.wasPermutated()) {
                    shouldRebuild = true;
                }
            }

            if (shouldRebuild) {
                rebuildBiddingTrail();
            }
        });

        listenList(
                state.getOrderPath().getOrder(),
                change -> rebuildOrderPath()
        );

        bindCardRowsListeners(state);
        bindPlayersListeners(state);

        rebuildUpperRow();
        rebuildBottomRow();
        rebuildBiddingTrail();
        rebuildOrderPath();
    }

    private void bindCardRowsListeners(GameStateObservable state) {

        if (state == null || state.getCardOnBoard() == null) {
            return;
        }

        if (state.getCardOnBoard().getUpperRow() != null) {

            listenList(
                    state.getCardOnBoard().getUpperRow().getBuildings(),
                    change -> rebuildUpperRow()
            );

            listenList(
                    state.getCardOnBoard().getUpperRow().getCharacters(),
                    change -> rebuildUpperRow()
            );

            listenList(
                    state.getCardOnBoard().getUpperRow().getEvents(),
                    change -> rebuildUpperRow()
            );
        }

        if (state.getCardOnBoard().getBottomRow() != null) {

            listenList(
                    state.getCardOnBoard().getBottomRow().getBuildings(),
                    change -> rebuildBottomRow()
            );

            listenList(
                    state.getCardOnBoard().getBottomRow().getCharacters(),
                    change -> rebuildBottomRow()
            );

            listenList(
                    state.getCardOnBoard().getBottomRow().getEvents(),
                    change -> rebuildBottomRow()
            );
        }
    }

    private void bindScoringTableListener(ScoringTableObservable scoringTable) {

        if (scoringTable == null) {
            return;
        }

        if (boundScoringTables.contains(scoringTable)) {
            return;
        }

        boundScoringTables.add(scoringTable);

        listenProperty(
                scoringTable.foodPointsProperty(),
                (obs, oldValue, newValue) -> rebuildPlayers(playersPanel)
        );

        listenProperty(
                scoringTable.prestigePointsProperty(),
                (obs, oldValue, newValue) -> rebuildPlayers(playersPanel)
        );
    }

    private void bindPlayersListeners(GameStateObservable state) {

        if (state == null || state.getPlayerHands() == null) {
            return;
        }

        for (PlayerHandObservable hand : state.getPlayerHands()) {
            bindSinglePlayerListeners(hand);
        }
    }

    private void bindSinglePlayerListeners(PlayerHandObservable hand) {

        if (hand == null) {
            return;
        }

        if (boundHands.contains(hand)) {
            return;
        }

        boundHands.add(hand);

        listenList(
                hand.getPlayerCards(),
                change -> rebuildPlayers(playersPanel)
        );

        listenProperty(
                hand.scoringTableProperty(),
                (obs, oldValue, newValue) -> {
                    rebuildPlayers(playersPanel);

                    if (newValue != null) {
                        bindScoringTableListener(newValue);
                    }
                }
        );

        listenProperty(
                hand.totemProperty(),
                (obs, oldValue, newValue) -> rebuildPlayers(playersPanel)
        );

        if (hand.getScoringTable() != null) {
            bindScoringTableListener(hand.getScoringTable());
        }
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

        StackPane cell = new StackPane();

        ImageView cellImg = createOrderCellImage();
        cell.getChildren().add(cellImg);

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
        exit.getStyleClass().add("exitButton");
        exit.setOnAction(e -> onExitClicked());

        return exit;
    }

    private void onExitClicked() {

        // Overlay scuro come il resto della UI
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.75);");

        // Box centrale
        VBox dialog = new VBox();
        dialog.getStyleClass().add("exitDialog");
        dialog.setMaxWidth(300);

        // Testo
        Label title = new Label("CONFERMA USCITA");
        title.setStyle("-fx-text-fill: #e8bf82; -fx-font-size:16; -fx-font-weight:bold;");

        Label text = new Label("Vuoi uscire dalla partita?");
        text.setStyle("-fx-text-fill: #e8bf82;");

        Label warning = new Label("Perderai i progressi attuali.");
        warning.setStyle("-fx-text-fill: #ffb74d;");

        // Bottoni stile gioco
        Button yes = new Button("SÌ");
        yes.getStyleClass().add("yesButton");
        Button no = new Button("NO");
        no.getStyleClass().add("noButton");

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

        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("overlay");

        VBox dialog = new VBox(15);
        dialog.getStyleClass().add("warningDialog");
        dialog.setMaxWidth(320);

        Label title = new Label("ATTENZIONE");
        title.getStyleClass().add("warningTitle");

        Label text = new Label(msg);
        text.getStyleClass().add("warningText");
        text.setWrapText(true);

        Button ok = new Button("OK");
        ok.getStyleClass().add("confirmButton");

        ok.setOnAction(e -> root.getChildren().remove(overlay));

        dialog.setAlignment(Pos.CENTER);
        dialog.getChildren().addAll(title, text, ok);

        overlay.getChildren().add(dialog);
        overlay.setMouseTransparent(false);

        root.getChildren().add(overlay);

        // animazione (opzionale ma consigliata)
        dialog.setScaleX(0.8);
        dialog.setScaleY(0.8);

        ScaleTransition anim = new ScaleTransition(Duration.millis(150), dialog);
        anim.setToX(1);
        anim.setToY(1);
        anim.play();
    }

    private void refreshSelectionUI() {


        List<CardId> selected = controller.getSelectedCards();

        upperRow.getChildren().forEach(node -> {
            CardView card = (CardView) ((StackPane) node).getChildren().get(0);

            if (selected.contains(card.getCardId())) {
                node.setStyle("-fx-border-color: gold; -fx-border-width: 2;");
            } else {
                node.setStyle("");
            }
        });

        bottomRow.getChildren().forEach(node -> {
            CardView card = (CardView) ((StackPane) node).getChildren().get(0);

            if (selected.contains(card.getCardId())) {
                node.setStyle("-fx-border-color: gold; -fx-border-width: 2;");
            } else {
                node.setStyle("");
            }
        });

    }

    private <T> void listenList(
            ObservableList<T> list,
            ListChangeListener<? super T> listener
    ) {
        list.addListener(listener);
        cleanupActions.add(() -> list.removeListener(listener));
    }

    private <T> void listenProperty(
            ObservableValue<T> property,
            ChangeListener<? super T> listener
    ) {
        property.addListener(listener);
        cleanupActions.add(() -> property.removeListener(listener));
    }

    @Override
    public void destroy() {

        System.out.println("Destroy BoardGameView");

        for (Runnable cleanup : cleanupActions) {
            try {
                cleanup.run();
            } catch (Exception ignored) {
            }
        }

        cleanupActions.clear();
        boundHands.clear();
        boundScoringTables.clear();

        root.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}*/