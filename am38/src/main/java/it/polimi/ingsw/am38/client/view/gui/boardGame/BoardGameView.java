package it.polimi.ingsw.am38.client.view.gui.boardGame;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStats;
import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStatsExtractor;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.StringProperty;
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
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.CardView;
import it.polimi.ingsw.am38.client.view.gui.GuiState;

public class BoardGameView implements GameView {

    private final List<Runnable> cleanupActions = new ArrayList<>();

    private final List<PlayerHandObservable> boundHands = new ArrayList<>();
    private final List<ScoringTableObservable> boundScoringTables = new ArrayList<>();

    private final StackPane root = new StackPane();

    private final HBox upperRow = new HBox(12);
    private final HBox biddingRow = new HBox(18);
    private final HBox biddingTrail = new HBox(18);
    private final HBox bottomRow = new HBox(12);

    private final ScrollPane upperRowScroll = createCardRowScroll(upperRow);
    private final ScrollPane bottomRowScroll = createCardRowScroll(bottomRow);

    private final VBox orderPathColumn = new VBox(10);
    private final StackPane overlay;

    private StackPane loadingOverlay;
    private StackPane helpOverlay;

    private final List<StackPane> biddingCellsUI = new ArrayList<>();

    private final GameStateObservable gameState;
    private final ObservableValue<GuiState> guiStateProperty;
    private final StringProperty gameNameProperty;
    private final IntegerProperty roundNumberProperty;

    private Runnable onConfirm;
    private Runnable onExitGame;
    private Runnable goScoringBtn;
    private IntConsumer onPositionSelected;
    private BiConsumer<Integer, Integer> onSelectionLimitsDetected;
    private BiConsumer<CardId, CardRow> onBuildingCardSelected;
    private BiConsumer<CardId, CardRow> onCharacterCardSelected;

    private Supplier<Boolean> hasSelectedCellSupplier = () -> false;
    private Supplier<List<CardId>> selectedCardsSupplier = List::of;
    private Supplier<Totem> myTotemSupplier = () -> null;
    private IntegerProperty selectedPositionProperty;


    private VBox playersPanel;
    private StackPane playersWrapper;


    private final Queue<List<String>> notificationQueue = new LinkedList<>();
    private boolean isNotificationShowing = false;


    private static final double CARD_MAX_WIDTH = 90;
    private static final double CARD_MEDIUM_WIDTH = 78;
    private static final double CARD_SMALL_WIDTH = 66;
    private static final double CARD_MIN_WIDTH = 56;

    private static final double CARD_GAP_LARGE = 12;
    private static final double CARD_GAP_MEDIUM = 8;
    private static final double CARD_GAP_SMALL = 5;


    private final Random random = new Random();

    public BoardGameView(
            GameStateObservable gameState,
            ObservableValue<GuiState> guiStateProperty,
            StringProperty gameName,
            IntegerProperty currentRound
    ) {
        this.gameState = gameState;
        this.guiStateProperty = guiStateProperty;
        this.gameNameProperty = gameName;
        this.roundNumberProperty = currentRound;

        helpOverlay = createHelpOverlay();
        loadingOverlay = createLoadingOverlay();
        overlay = new StackPane();
        this.overlay.setVisible(false);

        BorderPane layout = setupLayout();
        bindView();

        root.setStyle("-fx-background-color: #000000;");

        root.getChildren().addAll(
                layout,
                helpOverlay,
                loadingOverlay,
                overlay
        );

        layout.setPadding(new Insets(20));

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/BoardGameStyle.css"
        ).toExternalForm());
    }


    private BorderPane setupLayout() {

        BorderPane layout = new BorderPane();

        //-------------CENTER BORDERPANE-------------
        layout.setCenter(createCenterBorderPaneConteiner());   //lo metto al centro del BorderPane

        //-------------TOP BORDERPANE-------------
        layout.setTop(createTopBorderPane());  // Metto in alto del BorderPane round e nome gioco

        //-------------RIGHT BORDERPANE-------------
        layout.setRight(createRightBorderPane());    //la metto a destra del BorderPane

        return layout;
    }

    private VBox createConteinerRows() {

        upperRow.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);
        biddingTrail.setAlignment(Pos.CENTER);

        biddingRow.getChildren().clear();
        biddingRow.getChildren().addAll(orderPathColumn, biddingTrail);

        return new VBox(10, upperRowScroll, biddingRow, bottomRowScroll);
    }

    private void adaptCardRowLayout(HBox row) {
        int count = row.getChildren().size();

        double cardWidth;
        double gap;

        if (count <= 6) {
            cardWidth = CARD_MAX_WIDTH;
            gap = CARD_GAP_LARGE;
        } else if (count <= 8) {
            cardWidth = CARD_MEDIUM_WIDTH;
            gap = CARD_GAP_MEDIUM;
        } else if (count <= 10) {
            cardWidth = CARD_SMALL_WIDTH;
            gap = CARD_GAP_SMALL;
        } else {
            cardWidth = CARD_MIN_WIDTH;
            gap = CARD_GAP_SMALL;
        }

        row.setSpacing(gap);

        for (Node node : row.getChildren()) {
            if (node instanceof StackPane wrapper && !wrapper.getChildren().isEmpty()) {
                Node content = wrapper.getChildren().get(0);

                if (content instanceof CardView card) {
                    card.setPrefWidth(cardWidth);
                    card.setMinWidth(cardWidth);
                    card.setMaxWidth(cardWidth);

                    wrapper.setPadding(new Insets(3));
                }
            }
        }
    }

    private HBox createConfirmConteiner() {

        Button confirm = new Button("CONFERMA");

        confirm.setOnAction(event -> {
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        confirm.getStyleClass().add("confirmButton");


        HBox confirmConteiner = new HBox(confirm);
        confirmConteiner.getStyleClass().add("confirmConteiner");
        return confirmConteiner;
    }

    private static final double PLAYERS_PANEL_WIDTH = 420;

    private StackPane createRightBorderPane() {
        playersWrapper = new StackPane(createScrollConteiner());
        playersWrapper.getStyleClass().add("playersWrapper");

        playersWrapper.setPrefWidth(PLAYERS_PANEL_WIDTH);
        playersWrapper.setMinWidth(PLAYERS_PANEL_WIDTH);
        playersWrapper.setMaxWidth(PLAYERS_PANEL_WIDTH);

        BorderPane.setMargin(playersWrapper, new Insets(0, 30, 0, 0));
        return playersWrapper;
    }

    private ScrollPane createScrollConteiner() {
        playersPanel = createPlayersPanel();
        ScrollPane scroll = new ScrollPane(playersPanel);

        scroll.setFitToWidth(true);

        scroll.setPrefWidth(PLAYERS_PANEL_WIDTH);
        scroll.setMinWidth(PLAYERS_PANEL_WIDTH);
        scroll.setMaxWidth(PLAYERS_PANEL_WIDTH);

        scroll.setPrefViewportWidth(PLAYERS_PANEL_WIDTH);

        scroll.getStyleClass().add("scrollPaneConteiner");
        return scroll;
    }


    private HBox createLabelStateContainer() {
        Label labelState = new Label();

        labelState.getStyleClass().add("labelState");

        labelState.textProperty().bind(Bindings.createStringBinding(() -> {
            GuiState currentState = guiStateProperty.getValue();

            if (currentState == null) {
                return "Nessuno stato";
            }

            return switch (currentState) {
                case WAITING_FOR_SERVER -> "In attesa della risposta del server...";
                case WAITING_TURN -> "Attendi il tuo turno";
                case CHOOSING_POSITION -> "Scegli e conferma la posizione del totem";
                case CHOOSING_CARD -> "Scegli e conferma le carte";
                case EXTRA_CARD_TURN -> "Turno extra: scegli solo carte dalla riga superiore";
                default -> currentState.toString();
            };

        }, guiStateProperty));

        cleanupActions.add(() -> labelState.textProperty().unbind());

        HBox labelContainer = new HBox();
        labelContainer.getStyleClass().add("labelContainer");
        labelContainer.getChildren().addAll(labelState);

        return labelContainer;
    }


    private HBox createHeader() {

        Label title = new Label();
        title.getStyleClass().add("title");

        title.textProperty().bind(
                Bindings.concat("Game : ", gameNameProperty)
        );

        cleanupActions.add(() -> title.textProperty().unbind());

        Label round = new Label();
        round.getStyleClass().add("round");

        round.textProperty().bind(
                Bindings.createStringBinding(() -> {
                    int roundValue = roundNumberProperty.get();

                    if (roundValue <= 0) {
                        return "Round: -";
                    }

                    return "Round: " + roundValue;
                }, roundNumberProperty)
        );

        cleanupActions.add(() -> round.textProperty().unbind());

        VBox box = new VBox(3, title, round);
        HBox header = new HBox(box);
        header.setPadding(new Insets(10));

        return header;
    }

    private VBox createCenterBorderPaneConteiner() {
        VBox conteinerRows = createConteinerRows();
        conteinerRows.getStyleClass().add("conteinerRows");
        HBox confirmContainer = createConfirmConteiner();
        HBox labelStateConteiner = createLabelStateContainer();
        VBox centerBorderPane = new VBox(10, conteinerRows, confirmContainer, labelStateConteiner);
        centerBorderPane.getStyleClass().add("centerBorderPane");
        return centerBorderPane;
    }

    private HBox createTopButtons() {
        Button helpButton = createHelpButton();
        Button exitButton = createExitButton();
        HBox topButtons = new HBox(helpButton, exitButton);
        topButtons.setPickOnBounds(false);
        topButtons.getStyleClass().add("topButtons");
        return topButtons;
    }

    private HBox createTopBorderPane() {
        HBox header = createHeader();
        HBox topButtons = createTopButtons();
        HBox topBorderPane = new HBox(header, topButtons);
        HBox.setHgrow(topButtons, Priority.ALWAYS);
        return topBorderPane;
    }

    private VBox createPlayersPanel() {

        VBox panel = new VBox(10);
        panel.getStyleClass().add("panel");
        panel.setFillWidth(true);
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

    private ScrollPane createCardRowScroll(HBox row) {
        row.setAlignment(Pos.CENTER);
        row.setFillHeight(false);

        StackPane holder = new StackPane(row);
        holder.setAlignment(Pos.CENTER);

        ScrollPane scroll = new ScrollPane(holder);
        scroll.setFitToHeight(true);
        scroll.setFitToWidth(true);
        scroll.setPannable(true);

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scroll.setMinHeight(170);
        scroll.setPrefHeight(170);
        scroll.setMaxHeight(170);

        scroll.setStyle("""
        -fx-background-color: transparent;
        -fx-background: transparent;
    """);

        return scroll;
    }

    private void rebuildPlayers(VBox panel) {

        // ✅ evita crash
        if (panel.getChildren().size() > 1) {
            panel.getChildren().subList(1, panel.getChildren().size()).clear();
        }

        for (PlayerHandObservable p : gameState.getPlayerHands()) {

            VBox card = new VBox(8);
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

            if (p.hasExtraCard()) {
                Label extra = new Label("🎴 Extra card: available");
                extra.setStyle("-fx-text-fill: #ffcc80;");
                attributesBox.getChildren().add(extra);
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

            VBox inventionsBox = new VBox(2);

            if (stats.totalInventions > 0) {
                Label inventionsTitle = new Label("💡 Inventions: " + stats.totalInventions);
                inventionsTitle.setStyle("-fx-text-fill: #ffd54f; -fx-font-weight: bold;");
                inventionsBox.getChildren().add(inventionsTitle);

                stats.inventions.forEach((type, count) -> {
                    if (count != null && count > 0) {
                        Label l = new Label(formatInvention(type) + ": " + count);
                        l.setStyle("-fx-text-fill: #ffe082;");
                        inventionsBox.getChildren().add(l);
                    }
                });
            }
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

                tooltip.setShowDelay(Duration.millis(200));

                Tooltip.install(cv, tooltip);


                hand.getChildren().add(cv);
            }

            // ✅ opzionale: scroll orizzontale
            ScrollPane handScroll = new ScrollPane(hand);
            handScroll.setFitToHeight(true);
            handScroll.setFitToWidth(false);
            handScroll.setPannable(true);

            handScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            handScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

            handScroll.setMinWidth(0);
            handScroll.setMaxWidth(Double.MAX_VALUE);

// importante: il viewport segue la larghezza della card
            handScroll.prefViewportWidthProperty().bind(card.widthProperty().subtract(20));
            cleanupActions.add(() -> handScroll.prefViewportWidthProperty().unbind());

            handScroll.setStyle("""
                -fx-background: transparent;
                -fx-background-color: transparent;
                                """);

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


            if (!inventionsBox.getChildren().isEmpty()) {
                card.getChildren().add(inventionsBox);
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

    private String formatInvention(Invention invention) {
        String raw = invention.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(raw.charAt(0)) + raw.substring(1);
    }

    // ✅ CELLE
    private void rebuildBiddingTrail() {

        biddingTrail.getChildren().clear();
        biddingCellsUI.clear();

        for (BiddingCellObservable cell : gameState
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
            System.out.println("[VIEW] refreshTotem cell=" + cell.getPosition()
                    + ", currentTotem=" + (cell.getTotem() == null ? "null" : cell.getTotem().getPlayerName()));

            totemLayer.getChildren().clear();

            TotemObservable currentTotem = cell.getTotem();

            if (currentTotem == null) {
                System.out.println("[VIEW] cell " + cell.getPosition() + " senza totem");
                return;
            }

            ImageView totemView = createTotemImage(currentTotem);
            totemView.setTranslateY(-30);

            totemLayer.getChildren().add(totemView);

            System.out.println("[VIEW] Totem aggiunto graficamente alla cella " + cell.getPosition());

            Totem myTotem = myTotemSupplier.get();

            if (myTotem != null && currentTotem.compare(myTotem)) {
                if (onSelectionLimitsDetected != null) {
                    onSelectionLimitsDetected.accept(
                            cell.getNumOfCardsFromUpperRow(),
                            cell.getNumOfCardsFromBottomRow()
                    );
                }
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

            if (onPositionSelected != null) {
                onPositionSelected.accept(cell.getPosition());
            }

            if (onSelectionLimitsDetected != null) {
                onSelectionLimitsDetected.accept(
                        cell.getNumOfCardsFromUpperRow(),
                        cell.getNumOfCardsFromBottomRow()
                );
            }
        });

        s.disableProperty().bind(
                Bindings.createBooleanBinding(
                        () -> guiStateProperty.getValue() != GuiState.CHOOSING_POSITION,
                        guiStateProperty
                )
        );

        cleanupActions.add(() -> s.disableProperty().unbind());

        if (selectedPositionProperty != null) {

            s.styleProperty().bind(
                    Bindings.when(
                                    Bindings.createBooleanBinding(
                                            () -> selectedPositionProperty.getValue() != null
                                                    && selectedPositionProperty.getValue() == cell.getPosition(),
                                            selectedPositionProperty
                                    )
                            )
                            .then("-fx-effect: dropshadow(three-pass-box, rgba(0,255,0,0.8), 15, 0.5, 0, 0);")
                            .otherwise("")
            );

            cleanupActions.add(() -> s.styleProperty().unbind());
        }

        addHoverAnimation(s);

        return s;
    }


    private void rebuildUpperRow() {

        upperRow.getChildren().clear();

        var row = gameState
                .getCardOnBoard()
                .getUpperRow();

        if (row == null) return;

        row.getBuildings().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
                if (!hasSelectedCellSupplier.get()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }

                if (onBuildingCardSelected != null) {
                    onBuildingCardSelected.accept(c, CardRow.UPPER);
                }

                refreshSelectionUI();
            });

            cardNode.disableProperty().bind(
                    Bindings.createBooleanBinding(
                            () -> !canSelectUpperCards(),
                            guiStateProperty
                    )
            );

            cleanupActions.add(() -> cardNode.disableProperty().unbind());

            upperRow.getChildren().add(cardNode);
        });

        row.getCharacters().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
                if (!hasSelectedCellSupplier.get()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }

                if (onCharacterCardSelected != null) {
                    onCharacterCardSelected.accept(c, CardRow.UPPER);
                }

                refreshSelectionUI();
            });

            cardNode.disableProperty().bind(
                    Bindings.createBooleanBinding(
                            () -> !canSelectUpperCards(),
                            guiStateProperty
                    )
            );

            cleanupActions.add(() -> cardNode.disableProperty().unbind());

            upperRow.getChildren().add(cardNode);
        });

        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));
            cardNode.setOnMouseClicked(event -> event.consume());

            cardNode.setDisable(true);

            upperRow.getChildren().add(cardNode);
        });
    }

    private void rebuildBottomRow() {

        bottomRow.getChildren().clear();

        var row = gameState
                .getCardOnBoard()
                .getBottomRow();

        if (row == null) return;

        row.getBuildings().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
                if (!hasSelectedCellSupplier.get()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }

                if (onBuildingCardSelected != null) {
                    onBuildingCardSelected.accept(c, CardRow.LOWER);
                }

                refreshSelectionUI();
            });

            cardNode.disableProperty().bind(
                    Bindings.createBooleanBinding(
                            () -> !canSelectLowerCards(),
                            guiStateProperty
                    )
            );

            cleanupActions.add(() -> cardNode.disableProperty().unbind());

            bottomRow.getChildren().add(cardNode);
        });

        row.getCharacters().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
                if (!hasSelectedCellSupplier.get()) {
                    showWarning("Seleziona prima una cella");
                    return;
                }

                if (onCharacterCardSelected != null) {
                    onCharacterCardSelected.accept(c, CardRow.LOWER);
                }

                refreshSelectionUI();
            });

            cardNode.disableProperty().bind(
                    Bindings.createBooleanBinding(
                            () -> guiStateProperty.getValue() != GuiState.CHOOSING_CARD,
                            guiStateProperty
                    )
            );

            cleanupActions.add(() -> cardNode.disableProperty().unbind());

            bottomRow.getChildren().add(cardNode);
        });

        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setDisable(true);

            cleanupActions.add(() -> cardNode.disableProperty().unbind());

            bottomRow.getChildren().add(cardNode);
        });
    }

    public void showOverlay(List<String> notificationContent) {
        Platform.runLater(() -> {
            notificationQueue.add(notificationContent);

            if (!isNotificationShowing) {
                displayNextNotification();
            }
        });
    }

    private void displayNextNotification() {
        if (notificationQueue.isEmpty()) {
            isNotificationShowing = false;
            overlay.setVisible(false);
            overlay.getChildren().clear();
            return;
        }

        isNotificationShowing = true;

        List<String> currentNotification = notificationQueue.poll();
        String titolo = currentNotification.get(0);
        String messaggio = currentNotification.get(1);
        String timeStamp = "Timestamp: " + currentNotification.get(2);


        overlay.getChildren().clear();
        overlay.setStyle("-fx-background-color: rgba(12, 10, 10, 0.82);");

        VBox dialogBox = new VBox(22);
        dialogBox.setAlignment(Pos.CENTER);

        // MODIFICA 1: Ridotto il padding laterale a 35 per sfruttare meglio la larghezza
        dialogBox.setPadding(new Insets(30, 35, 30, 35));

        // MODIFICA 2: Allargato il box a 580px (prima era 500) per un look più cinematografico e disteso
        dialogBox.setMaxSize(580, 350);

        dialogBox.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #2d1f18, #140e0b); " +
                        "-fx-background-radius: 18; " +
                        "-fx-border-color: linear-gradient(to bottom, #d35400, #e67e22); " +
                        "-fx-border-radius: 18; " +
                        "-fx-border-width: 2.5;"
        );

        DropShadow boxGlow = new DropShadow();
        boxGlow.setColor(Color.rgb(211, 84, 0, 0.35));
        boxGlow.setRadius(25);
        boxGlow.setSpread(0.2);
        dialogBox.setEffect(boxGlow);

        // MODIFICA 3: Aumentato il wrapping width a 500 per permettere al testo di distendersi nel box
        int textWrappingWidth = 500;

        // 1. Elemento Grafico: TITOLO
        javafx.scene.text.Text txtTitolo = new javafx.scene.text.Text(titolo);
        txtTitolo.setFill(Color.web("#e67e22"));
        txtTitolo.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        txtTitolo.setWrappingWidth(textWrappingWidth);
        txtTitolo.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        txtTitolo.setEffect(new DropShadow(3, 2, 2, Color.BLACK));

        // 2. Elemento Grafico: MESSAGGIO
        javafx.scene.text.Text txtMessaggio = new javafx.scene.text.Text(messaggio);
        txtMessaggio.setFill(Color.web("#f5e6d3"));
        txtMessaggio.setFont(Font.font("Georgia", FontWeight.NORMAL, 16));
        txtMessaggio.setWrappingWidth(textWrappingWidth);
        txtMessaggio.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        txtMessaggio.setEffect(new DropShadow(3, 2, 2, Color.BLACK));

        // 3. Elemento Grafico: TIMESTAMP
        javafx.scene.text.Text txtTimestamp = new javafx.scene.text.Text(timeStamp);
        txtTimestamp.setFill(Color.web("#8c7a6b"));
        txtTimestamp.setFont(Font.font("Georgia", FontWeight.BOLD, 12));
        txtTimestamp.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // 4. Bottone OK
        Button okBtn = new Button("OK");
        okBtn.setFont(Font.font("Georgia", FontWeight.BOLD, 15));

        String normalBtnStyle =
                "-fx-background-color: linear-gradient(to bottom, #e67e22, #d35400); " +
                        "-fx-background-radius: 8; " +
                        "-fx-padding: 8 32 8 32; " +
                        "-fx-text-fill: #ffffff; " +
                        "-fx-cursor: hand;";

        String hoverBtnStyle =
                "-fx-background-color: linear-gradient(to bottom, #f39c12, #e67e22); " +
                        "-fx-background-radius: 8; " +
                        "-fx-padding: 8 32 8 32; " +
                        "-fx-text-fill: #ffffff; " +
                        "-fx-cursor: hand;";

        okBtn.setStyle(normalBtnStyle);

        okBtn.setOnMouseEntered(e -> {
            okBtn.setStyle(hoverBtnStyle);
            okBtn.setScaleX(1.05);
            okBtn.setScaleY(1.05);
        });
        okBtn.setOnMouseExited(e -> {
            okBtn.setStyle(normalBtnStyle);
            okBtn.setScaleX(1.0);
            okBtn.setScaleY(1.0);
        });

        if( titolo.equals("Fine Partita") ){
            okBtn.setText("Schermata punteggi");
            okBtn.setOnAction(e -> {
                goScoringBtn.run();
            });
        }
        else{
            okBtn.setOnAction(e -> {
                displayNextNotification();
            });
        }



        dialogBox.getChildren().addAll(txtTitolo, txtMessaggio, txtTimestamp, okBtn);
        overlay.getChildren().add(dialogBox);
        overlay.setVisible(true);

        // Animazioni finali
        dialogBox.setOpacity(0);
        dialogBox.setScaleX(0.85);
        dialogBox.setScaleY(0.85);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), dialogBox);
        fadeIn.setToValue(1.0);

        ScaleTransition scaleUp = new ScaleTransition(Duration.millis(200), dialogBox);
        scaleUp.setToX(1.0);
        scaleUp.setToY(1.0);

        new ParallelTransition(fadeIn, scaleUp).play();
    }

    private StackPane wrapCard(CardView card) {
        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(5));
        card.setPrefWidth(90);

        addHoverAnimation(wrapper);
        return wrapper;
    }

    public void setGoScoringBtn(Runnable goScoringBtn) {
        this.goScoringBtn = goScoringBtn;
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

        DropShadow glow = new DropShadow();
        glow.setRadius(20);
        glow.setSpread(0.45);

        Totem myTotem = myTotemSupplier.get();

        if (myTotem != null) {
            if (myTotem.getColor() == t.getColorType()) {
                glow.setColor(Color.GREEN);
            } else {
                glow.setColor(Color.DARKGREY);
            }
        }

        view.setEffect(glow);

        return view;
    }

    private String mapCell(int p) {
        return "ABCDEFG".substring(p, p + 1);
    }

    private void bindView() {

        GameStateObservable state = gameState;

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

        int playerCount = gameState
                .getPlayerHands()
                .size();

        playerCount = Math.clamp(playerCount, 2, 5);

        ImageView cellImg = createOrderCellImage();
        double width = cellImg.getFitWidth();
        double height = getDisplayedHeight(cellImg);

        StackPane cell = new StackPane();
        cell.setPrefSize(width, height);
        cell.setMinSize(width, height);
        cell.setMaxSize(width, height);

        Pane totemLayer = new Pane();
        totemLayer.setPickOnBounds(false);
        totemLayer.setMouseTransparent(true);
        totemLayer.setPrefSize(width, height);
        totemLayer.setMinSize(width, height);
        totemLayer.setMaxSize(width, height);

        cell.getChildren().addAll(cellImg, totemLayer);

        List<TotemObservable> order = gameState
                .getOrderPath()
                .getOrder();

        List<RelativePoint> points = getOrderPathPoints(playerCount);

        int count = Math.min(order.size(), points.size());

        for (int i = 0; i < count; i++) {
            TotemObservable t = order.get(i);
            RelativePoint p = points.get(i);

            ImageView totem = createTotemImage(t);
            totem.setFitWidth(40);
            totem.setPreserveRatio(true);

            double totemWidth = totem.getFitWidth();
            double totemHeight = totemWidth; // abbastanza ok se preserve ratio e immagine simile

            double x = width * p.xRatio - (totemWidth / 2.0);
            double y = height * p.yRatio - (totemHeight / 2.0);

            totem.setLayoutX(x);
            totem.setLayoutY(y);

            totemLayer.getChildren().add(totem);
        }

        orderPathColumn.setPrefWidth(width);
        orderPathColumn.setAlignment(Pos.CENTER);

        addHoverAnimation(cell);

        orderPathColumn.getChildren().add(cell);
    }

    private ImageView createOrderCellImage() {

        int playerCount = gameState
                .getPlayerHands()
                .size();

        playerCount = Math.clamp(playerCount, 2, 5);

        String path = "/it/polimi/ingsw/am38/tokens/path_"
                + playerCount + "player.png";

        var stream = getClass().getResourceAsStream(path);

        Image img = new Image(stream);

        ImageView view = new ImageView(img);
        view.setFitWidth(115);
        view.setPreserveRatio(true);

        return view;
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

        yes.setOnAction(e -> {
            root.getChildren().remove(overlay);
            exitGame();
        });

        no.setOnAction(e -> root.getChildren().remove(overlay));

        root.getChildren().add(overlay);
    }


    private void exitGame() {
        loadingOverlay.setVisible(true);
        loadingOverlay.setMouseTransparent(false);

        if (onExitGame != null) {
            onExitGame.run();
        }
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

        List<CardId> selected = selectedCardsSupplier.get();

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

    private static final class RelativePoint {
        private final double xRatio;
        private final double yRatio;

        private RelativePoint(double xRatio, double yRatio) {
            this.xRatio = xRatio;
            this.yRatio = yRatio;
        }
    }

    private List<RelativePoint> getOrderPathPoints(int playerCount) {
        return switch (playerCount) {
            case 2 -> List.of(
                    new RelativePoint(0.18, 0.17),
                    new RelativePoint(0.85, 0.37)
            );

            case 3 -> List.of(
                    new RelativePoint(0.18, 0.13),
                    new RelativePoint(0.85, 0.30),
                    new RelativePoint(0.18, 0.47)
            );

            case 4 -> List.of(
                    new RelativePoint(0.18, 0.10),
                    new RelativePoint(0.85, 0.26),
                    new RelativePoint(0.18, 0.43),
                    new RelativePoint(0.85, 0.63)
            );

            case 5 -> List.of(
                    new RelativePoint(0.18, 0.03),
                    new RelativePoint(0.85, 0.20),
                    new RelativePoint(0.18, 0.37),
                    new RelativePoint(0.85, 0.55),
                    new RelativePoint(0.18, 0.71)
            );

            default -> List.of();
        };
    }


    private double getDisplayedHeight(ImageView view) {
        Image img = view.getImage();

        if (img == null || img.getWidth() <= 0) {
            return 0;
        }

        return view.getFitWidth() * (img.getHeight() / img.getWidth());
    }
    @Override
    public Parent getRoot() {
        return root;
    }


    public void setOnConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
    }

    public void setOnExitGame(Runnable onExitGame) {
        this.onExitGame = onExitGame;
    }

    public void setOnPositionSelected(IntConsumer onPositionSelected) {
        this.onPositionSelected = onPositionSelected;
    }

    public void setOnBuildingCardSelected(BiConsumer<CardId, CardRow> onBuildingCardSelected) {
        this.onBuildingCardSelected = onBuildingCardSelected;
    }

    public void setOnSelectionLimitsDetected(BiConsumer<Integer, Integer> onSelectionLimitsDetected) {
        this.onSelectionLimitsDetected = onSelectionLimitsDetected;
    }

    public void setOnCharacterCardSelected(BiConsumer<CardId, CardRow> onCharacterCardSelected) {
        this.onCharacterCardSelected = onCharacterCardSelected;
    }

    public void setHasSelectedCellSupplier(Supplier<Boolean> hasSelectedCellSupplier) {
        this.hasSelectedCellSupplier = hasSelectedCellSupplier;
    }

    public void setSelectedCardsSupplier(Supplier<List<CardId>> selectedCardsSupplier) {
        this.selectedCardsSupplier = selectedCardsSupplier;
    }

    public void setMyTotemSupplier(Supplier<Totem> myTotemSupplier) {
        this.myTotemSupplier = myTotemSupplier;
    }

    public void setSelectedPositionProperty(IntegerProperty selectedPositionProperty) {
        this.selectedPositionProperty = selectedPositionProperty;
        rebuildBiddingTrail();
    }

    private boolean isNormalCardTurn() {
        return guiStateProperty.getValue() == GuiState.CHOOSING_CARD;
    }

    private boolean isExtraCardTurn() {
        return guiStateProperty.getValue() == GuiState.EXTRA_CARD_TURN;
    }

    private boolean canSelectUpperCards() {
        return isNormalCardTurn() || isExtraCardTurn();
    }

    private boolean canSelectLowerCards() {
        return isNormalCardTurn();
    }
}