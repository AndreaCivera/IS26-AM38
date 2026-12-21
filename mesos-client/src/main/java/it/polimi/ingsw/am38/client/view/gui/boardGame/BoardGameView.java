package it.polimi.ingsw.am38.client.view.gui.boardGame;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.view.cli.CardRow;
import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStats;
import it.polimi.ingsw.am38.client.view.cli.rendering.PlayerStatsExtractor;
import it.polimi.ingsw.am38.client.view.gui.CardImageMapper;
import it.polimi.ingsw.am38.client.view.gui.CardView;
import it.polimi.ingsw.am38.client.view.gui.GameView;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.client.view.gui.observableNotification.Notification;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import javafx.util.Subscription;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/**
 * JavaFX view representing the main board-game screen.
 *
 * <p>This view displays the game board, including the upper card row, bottom card row,
 * bidding trail, order path, player panel, notification overlay, help overlay and
 * exit confirmation dialog.</p>
 *
 * <p>The view observes a {@link GameStateObservable} and GUI state properties in order
 * to rebuild its visual components when the game state changes. User interactions are
 * exposed through callbacks registered by the corresponding controller.</p>
 *
 * <p>The view owns several JavaFX listeners, bindings, cached images and temporary UI
 * nodes. The {@link #destroy()} method must be called when the view is no longer used
 * so that resources are released correctly.</p>
 */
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

    private final StackPane loadingOverlay;
    private final StackPane helpOverlay;

    private final StackPane playersOverlay;
    private ScrollPane playersScroll;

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

    private Supplier<List<CardId>> selectedCardsSupplier = List::of;
    private Supplier<Totem> myTotemSupplier = () -> null;
    private IntegerProperty selectedPositionProperty;

    private VBox playersPanel;

    private final Queue<List<String>> notificationQueue = new LinkedList<>();
    private boolean isNotificationShowing = false;

    private final Map<String, Image> imageCache = new HashMap<>();

    private final List<Runnable> upperRowCleanup = new ArrayList<>();
    private final List<Runnable> bottomRowCleanup = new ArrayList<>();
    private final List<Runnable> biddingTrailCleanup = new ArrayList<>();
    private final List<Runnable> playersCleanup = new ArrayList<>();
    private final List<Runnable> orderPathCleanup = new ArrayList<>();

    private Object boundUpperRow = null;
    private Object boundBottomRow = null;

    private final List<Runnable> upperRowListenersCleanup = new ArrayList<>();
    private final List<Runnable> bottomRowListenersCleanup = new ArrayList<>();

    private boolean destroyed = false;

    private static final double PLAYERS_PANEL_MAX_WIDTH = 420;
    private static final double PLAYERS_PANEL_MIN_WIDTH = 300;

    private static final double CARD_ROW_MIN_HEIGHT = 145;
    private static final double CARD_ROW_MAX_HEIGHT = 215;

    /**
     * Creates a new board-game view.
     *
     * <p>The constructor initializes the layout, overlays, observable bindings,
     * CSS stylesheet and responsive relayout listeners.</p>
     *
     * @param gameState the observable game state displayed by this view
     * @param guiStateProperty the observable GUI state controlling available actions
     * @param gameName the observable game name displayed in the header
     * @param currentRound the observable round number displayed in the header
     */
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
        overlay.setVisible(false);

        playersOverlay = createPlayersOverlay();

        BorderPane layout = setupLayout();
        layout.setPadding(new Insets(20));

        bindView();

        root.setStyle("-fx-background-color: #000000;");

        root.getChildren().addAll(
                layout,
                playersOverlay,
                helpOverlay,
                loadingOverlay,
                overlay
        );

        root.getStylesheets().add(Objects.requireNonNull(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/BoardGameStyle.css"
        )).toExternalForm());

        installGlobalResponsiveRelayoutFix();
    }

    /**
     * Executes and clears the specified cleanup actions.
     *
     * @param actions the cleanup actions to execute and clear
     */
    private void runCleanup(List<Runnable> actions) {
        for (Runnable cleanup : actions) {
            try {
                cleanup.run();
            } catch (Exception ignored) {
            }
        }
        actions.clear();
    }

    /**
     * Adds a temporary listener to an observable list and stores its removal action.
     *
     * @param list the observable list
     * @param listener the listener to register
     * @param cleanupList the cleanup list where the removal action is stored
     * @param <T> the list element type
     */
    private <T> void listenListTemp(
            ObservableList<T> list,
            ListChangeListener<? super T> listener,
            List<Runnable> cleanupList
    ) {
        list.addListener(listener);
        cleanupList.add(() -> list.removeListener(listener));
    }

    /**
     * Adds a temporary listener to an observable property and stores its removal action.
     *
     * @param property the observable property
     * @param listener the listener to register
     * @param cleanupList the cleanup list where the removal action is stored
     * @param <T> the observed value type
     */
    private <T> void listenPropertyTemp(
            ObservableValue<T> property,
            ChangeListener<? super T> listener,
            List<Runnable> cleanupList
    ) {
        property.addListener(listener);
        cleanupList.add(() -> property.removeListener(listener));
    }

    /**
     * Returns a cached image for the specified resource path.
     *
     * @param path the image resource path
     * @return the cached or newly loaded image
     */
    private Image getCachedImage(String path) {
        return imageCache.computeIfAbsent(path, p -> {
            var url = Objects.requireNonNull(getClass().getResource(p), "Resource not found: " + p);
            return new Image(url.toExternalForm());
        });
    }

    /**
     * Creates the main board layout.
     *
     * @return the configured border pane
     */
    private BorderPane setupLayout() {
        BorderPane layout = new BorderPane();

        layout.setCenter(createCenterBorderPaneContainer());
        layout.setTop(createTopBorderPane());

        BorderPane.setAlignment(layout.getCenter(), Pos.CENTER);

        return layout;
    }

    /**
     * Creates the overlay used to display the player information panel.
     *
     * @return the players overlay
     */
    private StackPane createPlayersOverlay() {
        StackPane overlay = new StackPane();

        overlay.setVisible(false);
        overlay.setMouseTransparent(true);
        overlay.setPickOnBounds(true);
        overlay.getStyleClass().add("playersOverlay");

        playersScroll = createScrollContainer();

        StackPane clippedContent = new StackPane(playersScroll);
        clippedContent.getStyleClass().add("playersOverlayContent");

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(clippedContent.widthProperty());
        clip.heightProperty().bind(clippedContent.heightProperty());
        clip.arcWidthProperty().set(28);
        clip.arcHeightProperty().set(28);
        clippedContent.setClip(clip);

        StackPane wrapper = new StackPane(clippedContent);
        wrapper.getStyleClass().add("playersOverlayWrapper");

        double topMargin = 75;
        double rightMargin = 20;
        double bottomMargin = 20;

        StackPane.setAlignment(wrapper, Pos.TOP_RIGHT);
        StackPane.setMargin(wrapper, new Insets(topMargin, rightMargin, bottomMargin, 0));

        var availableHeight = Bindings.createDoubleBinding(
                () -> Math.max(260, root.getHeight() - topMargin - bottomMargin),
                root.heightProperty()
        );

        var responsiveWidth = Bindings.createDoubleBinding(
                () -> clamp(
                        root.getWidth() * 0.38,
                        PLAYERS_PANEL_MIN_WIDTH,
                        PLAYERS_PANEL_MAX_WIDTH
                ),
                root.widthProperty()
        );

        wrapper.prefHeightProperty().bind(availableHeight);
        wrapper.maxHeightProperty().bind(availableHeight);
        wrapper.setMinHeight(220);

        wrapper.prefWidthProperty().bind(responsiveWidth);
        wrapper.maxWidthProperty().bind(responsiveWidth);
        wrapper.setMinWidth(PLAYERS_PANEL_MIN_WIDTH);

        playersScroll.prefHeightProperty().bind(availableHeight);
        playersScroll.maxHeightProperty().bind(availableHeight);
        playersScroll.setMinHeight(220);

        playersScroll.prefWidthProperty().bind(responsiveWidth);
        playersScroll.maxWidthProperty().bind(responsiveWidth);
        playersScroll.setMinWidth(PLAYERS_PANEL_MIN_WIDTH);
        playersScroll.prefViewportWidthProperty().bind(responsiveWidth);

        overlay.getChildren().add(wrapper);

        overlay.setOnMouseClicked(e -> hidePlayersOverlay());
        wrapper.setOnMouseClicked(Event::consume);

        return overlay;
    }

    /**
     * Shows the player information overlay.
     */
    private void showPlayersOverlay() {
        playersOverlay.setVisible(true);
        playersOverlay.setMouseTransparent(false);
        playersOverlay.toFront();

        if (playersPanel != null) {
            rebuildPlayers(playersPanel);
        }
    }

    /**
     * Hides the player information overlay.
     */
    private void hidePlayersOverlay() {
        playersOverlay.setVisible(false);
        playersOverlay.setMouseTransparent(true);
    }

    /**
     * Creates the central board rows container.
     *
     * @return the board rows container
     */
    private VBox createContainerRows() {
        upperRow.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);
        biddingTrail.setAlignment(Pos.CENTER);
        orderPathColumn.setAlignment(Pos.CENTER);

        biddingRow.getChildren().clear();
        biddingRow.setAlignment(Pos.CENTER);
        biddingRow.setFillHeight(false);

        Region rightSpacer = new Region();

        rightSpacer.setMinWidth(0);
        rightSpacer.setMaxWidth(115);

        rightSpacer.prefWidthProperty().bind(
                Bindings.createDoubleBinding(
                        () -> clamp(root.getWidth() * 0.06, 0, 115),
                        root.widthProperty()
                )
        );

        biddingRow.getChildren().addAll(
                orderPathColumn,
                biddingTrail,
                rightSpacer
        );

        StackPane biddingHolder = new StackPane();
        biddingHolder.setAlignment(Pos.CENTER);
        biddingHolder.setMaxWidth(Double.MAX_VALUE);
        biddingHolder.setMaxHeight(Double.MAX_VALUE);
        biddingHolder.getChildren().add(biddingRow);

        VBox container = new VBox(10);

        container.setAlignment(Pos.CENTER);
        container.setFillWidth(true);
        container.setMaxHeight(Double.MAX_VALUE);

        VBox.setVgrow(upperRowScroll, Priority.SOMETIMES);
        VBox.setVgrow(biddingHolder, Priority.ALWAYS);
        VBox.setVgrow(bottomRowScroll, Priority.SOMETIMES);

        container.getChildren().addAll(
                upperRowScroll,
                biddingHolder,
                bottomRowScroll
        );

        return container;
    }

    /**
     * Creates the confirm-button container.
     *
     * @return the confirm-button container
     */
    private HBox createConfirmContainer() {
        Button confirm = new Button("CONFERMA");

        confirm.setOnAction(event -> {
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        confirm.disableProperty().bind(
                Bindings.createBooleanBinding(() -> {
                    GuiState currentState = guiStateProperty.getValue();
                    return currentState != GuiState.CHOOSING_CARD
                            && currentState != GuiState.CHOOSING_POSITION;
                }, guiStateProperty)
        );

        confirm.getStyleClass().add("confirmButton");

        HBox confirmContainer = new HBox(confirm);
        confirmContainer.getStyleClass().add("confirmContainer");
        return confirmContainer;
    }

    /**
     * Creates the scroll container used by the players overlay.
     *
     * @return the configured scroll pane
     */
    private ScrollPane createScrollContainer() {
        playersPanel = createPlayersPanel();

        ScrollPane scroll = new ScrollPane(playersPanel);

        scroll.setFitToWidth(true);
        scroll.setPannable(true);

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scroll.getStyleClass().add("playersScrollPane");

        return scroll;
    }

    /**
     * Creates the label showing the current GUI state.
     *
     * @return the state-label container
     */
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

        HBox labelContainer = new HBox(labelState);
        labelContainer.getStyleClass().add("labelContainer");

        labelContainer.setAlignment(Pos.CENTER_LEFT);
        labelContainer.setMinHeight(40);
        labelContainer.setPrefHeight(60);
        labelContainer.setMaxHeight(80);

        HBox.setHgrow(labelState, Priority.ALWAYS);

        return labelContainer;
    }

    /**
     * Creates the game header.
     *
     * @return the header node
     */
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
                    int roundValue = roundNumberProperty.get() + 1;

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

    /**
     * Creates the center section of the main border pane.
     *
     * @return the center container
     */
    private VBox createCenterBorderPaneContainer() {
        VBox containerRows = createContainerRows();
        containerRows.getStyleClass().add("containerRows");
        containerRows.setMaxHeight(Double.MAX_VALUE);

        HBox confirmContainer = createConfirmContainer();
        HBox labelStateContainer = createLabelStateContainer();

        VBox centerBorderPane = new VBox(10, containerRows, confirmContainer, labelStateContainer);
        centerBorderPane.getStyleClass().add("centerBorderPane");
        centerBorderPane.setMaxHeight(Double.MAX_VALUE);

        VBox.setVgrow(containerRows, Priority.ALWAYS);

        return centerBorderPane;
    }

    /**
     * Creates the top action buttons.
     *
     * @return the top buttons container
     */
    private HBox createTopButtons() {
        Button playersButton = createPlayersButton();
        Button helpButton = createHelpButton();
        Button exitButton = createExitButton();

        HBox topButtons = new HBox(playersButton, helpButton, exitButton);
        topButtons.setPickOnBounds(false);
        topButtons.getStyleClass().add("topButtons");

        return topButtons;
    }

    /**
     * Creates the players button.
     *
     * @return the players button
     */
    private Button createPlayersButton() {
        Button players = new Button("PLAYERS");
        players.getStyleClass().add("playersButton");

        players.setOnAction(e -> {
            e.consume();
            showPlayersOverlay();
        });

        return players;
    }

    /**
     * Creates the top border-pane section.
     *
     * @return the top container
     */
    private HBox createTopBorderPane() {
        HBox header = createHeader();
        HBox topButtons = createTopButtons();
        HBox topBorderPane = new HBox(header, topButtons);
        HBox.setHgrow(topButtons, Priority.ALWAYS);
        return topBorderPane;
    }

    /**
     * Creates the players panel.
     *
     * @return the players panel
     */
    private VBox createPlayersPanel() {
        VBox panel = new VBox(10);
        panel.getStyleClass().add("panel");
        panel.setFillWidth(true);
        rebuildPlayers(panel);

        return panel;
    }

    /**
     * Creates the help button.
     *
     * @return the help button
     */
    private Button createHelpButton() {
        Button help = new Button("?");
        help.getStyleClass().add("helpButton");
        help.setOnAction(e -> helpOverlay.setVisible(true));

        return help;
    }

    /**
     * Creates a scroll pane for a horizontal card row.
     *
     * @param row the card row node
     * @return the configured scroll pane
     */
    private ScrollPane createCardRowScroll(HBox row) {
        row.setAlignment(Pos.CENTER);
        row.setFillHeight(false);

        StackPane holder = new StackPane(row);
        holder.setAlignment(Pos.CENTER);

        ScrollPane scroll = new ScrollPane(holder);

        scroll.setFitToHeight(true);
        scroll.setFitToWidth(false);
        scroll.setPannable(true);

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        var responsiveHeight = Bindings.createDoubleBinding(
                () -> clamp(
                        root.getHeight() * 0.22,
                        CARD_ROW_MIN_HEIGHT,
                        CARD_ROW_MAX_HEIGHT
                ),
                root.heightProperty()
        );

        scroll.setMinHeight(115);
        scroll.prefHeightProperty().bind(responsiveHeight);
        scroll.maxHeightProperty().bind(responsiveHeight);

        holder.minWidthProperty().bind(
                Bindings.createDoubleBinding(
                        () -> scroll.getViewportBounds().getWidth(),
                        scroll.viewportBoundsProperty()
                )
        );

        scroll.getStyleClass().add("cardRowScroll");

        scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.getDeltaY() != 0 && scroll.getHmax() > 0) {
                double current = scroll.getHvalue();
                double next = current - event.getDeltaY() / 1200.0;

                next = clamp(next, scroll.getHmin(), scroll.getHmax());

                scroll.setHvalue(next);
                event.consume();
            }
        });

        return scroll;
    }

    /**
     * Rebuilds the player information panel.
     *
     * @param panel the panel to rebuild
     */
    private void rebuildPlayers(VBox panel) {
        runCleanup(playersCleanup);

        panel.getChildren().clear();

        for (PlayerHandObservable p : gameState.getPlayerHands()) {

            VBox card = new VBox(8);
            card.setMaxWidth(Double.MAX_VALUE);
            card.getStyleClass().add("card");

            ImageView totem = createTotemImage(p.getTotem());

            Label name = new Label(p.getTotem().getPlayerName());
            name.setStyle("-fx-text-fill: #e8bf82; -fx-font-weight: bold;");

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

            HBox hand = new HBox(5);
            hand.setAlignment(Pos.CENTER_LEFT);

            for (CardId cardId : p.getPlayerCards()) {

                CardView cv = new CardView(cardId);

                cv.setPrefWidth(50);
                cv.setScaleX(0.8);
                cv.setScaleY(0.8);

                String description = CardDescriptionCatalog.getDescription(cardId);

                Tooltip tooltip = new Tooltip(description);
                tooltip.setWrapText(true);
                tooltip.setMaxWidth(250);
                tooltip.setShowDelay(Duration.millis(200));

                Tooltip.install(cv, tooltip);

                playersCleanup.add(() -> Tooltip.uninstall(cv, tooltip));

                hand.getChildren().add(cv);
            }

            ScrollPane handScroll = new ScrollPane(hand);
            handScroll.setFitToHeight(true);
            handScroll.setFitToWidth(false);
            handScroll.setPannable(true);

            handScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            handScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

            handScroll.getStyleClass().add("cardRowScroll");

            handScroll.setMinWidth(0);
            handScroll.setMaxWidth(Double.MAX_VALUE);

            handScroll.prefViewportWidthProperty().bind(card.widthProperty().subtract(20));

            playersCleanup.add(() -> {
                handScroll.prefViewportWidthProperty().unbind();

                for (Node node : hand.getChildren()) {
                    if (node instanceof CardView cv) {
                        cv.dispose();
                    }
                }

                hand.getChildren().clear();
                card.getChildren().clear();
            });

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

    /**
     * Formats a character type for display.
     *
     * @param type the character type
     * @return the display name
     */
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

    /**
     * Formats an invention name for display.
     *
     * @param invention the invention type
     * @return the formatted invention name
     */
    private String formatInvention(Invention invention) {
        String raw = invention.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(raw.charAt(0)) + raw.substring(1);
    }

    /**
     * Rebuilds the bidding trail.
     */
    private void rebuildBiddingTrail() {
        runCleanup(biddingTrailCleanup);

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

    /**
     * Creates the UI node for a bidding cell.
     *
     * @param cell the observable bidding cell
     * @return the created cell node
     */
    private StackPane createBiddingCell(BiddingCellObservable cell) {
        StackPane s = new StackPane();

        ImageView front = createCellImage(mapCell(cell.getPosition()));

        String backPath = "/it/polimi/ingsw/am38/tokens/cell_"
                + mapCell(cell.getPosition()) + "_back.png";

        ImageView back = new ImageView(getCachedImage(backPath));

        back.setFitWidth(115);
        back.setPreserveRatio(true);
        back.setVisible(false);

        StackPane totemLayer = new StackPane();
        totemLayer.setMouseTransparent(true);

        s.getChildren().addAll(back, front, totemLayer);

        ImageView totemView = new ImageView();
        totemView.setFitWidth(65);
        totemView.setPreserveRatio(true);
        totemView.setTranslateY(-30);

        totemLayer.getChildren().add(totemView);

        Runnable refreshTotem = () -> {

            TotemObservable currentTotem = cell.getTotem();

            if (currentTotem == null) {
                totemView.setImage(null);
                return;
            }

            String path = "/it/polimi/ingsw/am38/tokens/totem_"
                    + currentTotem.getColorType().name().toLowerCase()
                    + "_side.png";

            Image img = getCachedImage(path);

            if (totemView.getImage() != img) {
                totemView.setImage(img);
            }
        };

        refreshTotem.run();

        listenPropertyTemp(
                cell.totemProperty(),
                (obs, oldTotem, newTotem) -> {
                    if (Objects.equals(oldTotem, newTotem)) {
                        return;
                    }

                    refreshTotem.run();
                },
                biddingTrailCleanup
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

        biddingTrailCleanup.add(() -> {
            s.disableProperty().unbind();
            s.setOnMouseClicked(null);
            s.setOnMouseEntered(null);
            s.setOnMouseExited(null);
            totemView.setImage(null);
            totemLayer.getChildren().clear();
            s.getChildren().clear();
        });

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

            biddingTrailCleanup.add(() -> s.styleProperty().unbind());
        }

        addHoverAnimation(s);

        return s;
    }

    /**
     * Rebuilds the upper card row.
     */
    private void rebuildUpperRow() {
        runCleanup(upperRowCleanup);
        upperRow.getChildren().clear();

        var row = gameState
                .getCardOnBoard()
                .getUpperRow();

        if (row == null) return;

        row.getBuildings().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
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

            upperRowCleanup.add(() -> {
                cardNode.disableProperty().unbind();
                cardNode.setOnMouseClicked(null);
                cardNode.setOnMouseEntered(null);
                cardNode.setOnMouseExited(null);

                if (!cardNode.getChildren().isEmpty()
                        && cardNode.getChildren().get(0) instanceof CardView cv) {
                    cv.dispose();
                }

                cardNode.getChildren().clear();
            });

            upperRow.getChildren().add(cardNode);
        });

        row.getCharacters().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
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

            upperRowCleanup.add(() -> {
                cardNode.disableProperty().unbind();
                cardNode.setOnMouseClicked(null);
                cardNode.setOnMouseEntered(null);
                cardNode.setOnMouseExited(null);

                if (!cardNode.getChildren().isEmpty()
                        && cardNode.getChildren().get(0) instanceof CardView cv) {
                    cv.dispose();
                }

                cardNode.getChildren().clear();
            });

            upperRow.getChildren().add(cardNode);
        });

        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(Event::consume);
            cardNode.setDisable(true);

            upperRowCleanup.add(() -> {
                cardNode.setOnMouseClicked(null);
                cardNode.setOnMouseEntered(null);
                cardNode.setOnMouseExited(null);

                if (!cardNode.getChildren().isEmpty()
                        && cardNode.getChildren().get(0) instanceof CardView cv) {
                    cv.dispose();
                }

                cardNode.getChildren().clear();
            });

            upperRow.getChildren().add(cardNode);
        });
    }

    /**
     * Rebuilds the bottom card row.
     */
    private void rebuildBottomRow() {
        runCleanup(bottomRowCleanup);
        bottomRow.getChildren().clear();

        var row = gameState
                .getCardOnBoard()
                .getBottomRow();

        if (row == null) return;

        row.getBuildings().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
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

            bottomRowCleanup.add(() -> {
                cardNode.disableProperty().unbind();
                cardNode.setOnMouseClicked(null);
                cardNode.setOnMouseEntered(null);
                cardNode.setOnMouseExited(null);

                if (!cardNode.getChildren().isEmpty()
                        && cardNode.getChildren().get(0) instanceof CardView cv) {
                    cv.dispose();
                }

                cardNode.getChildren().clear();
            });

            bottomRow.getChildren().add(cardNode);
        });

        row.getCharacters().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(event -> {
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

            bottomRowCleanup.add(() -> {
                cardNode.disableProperty().unbind();
                cardNode.setOnMouseClicked(null);
                cardNode.setOnMouseEntered(null);
                cardNode.setOnMouseExited(null);

                if (!cardNode.getChildren().isEmpty()
                        && cardNode.getChildren().get(0) instanceof CardView cv) {
                    cv.dispose();
                }

                cardNode.getChildren().clear();
            });

            bottomRow.getChildren().add(cardNode);
        });

        row.getEvents().forEach(c -> {
            var cardNode = wrapCard(new CardView(c));

            cardNode.setOnMouseClicked(Event::consume);
            cardNode.setDisable(true);

            bottomRowCleanup.add(() -> {
                cardNode.setOnMouseClicked(null);
                cardNode.setOnMouseEntered(null);
                cardNode.setOnMouseExited(null);

                if (!cardNode.getChildren().isEmpty()
                        && cardNode.getChildren().get(0) instanceof CardView cv) {
                    cv.dispose();
                }

                cardNode.getChildren().clear();
            });

            bottomRow.getChildren().add(cardNode);
        });
    }

    /**
     * Shows a queued notification overlay.
     *
     * @param notificationContent the notification content
     */
    public void showOverlay(List<String> notificationContent) {
        runOnFxThread(() -> {
            if (notificationContent == null || destroyed) {
                return;
            }

            notificationQueue.add(notificationContent);

            if (!isNotificationShowing) {
                displayNextNotification();
            }
        });
    }

    /**
     * Displays the next notification in the queue.
     */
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

        dialogBox.setPadding(new Insets(30, 35, 30, 35));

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

        int textWrappingWidth = 500;

        javafx.scene.text.Text txtTitol = new javafx.scene.text.Text(titolo);
        txtTitol.setFill(Color.web("#e67e22"));
        txtTitol.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        txtTitol.setWrappingWidth(textWrappingWidth);
        txtTitol.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        txtTitol.setEffect(new DropShadow(3, 2, 2, Color.BLACK));

        javafx.scene.text.Text txtMessageUI = new javafx.scene.text.Text(messaggio);
        txtMessageUI.setFill(Color.web("#f5e6d3"));
        txtMessageUI.setFont(Font.font("Georgia", FontWeight.NORMAL, 16));
        txtMessageUI.setWrappingWidth(textWrappingWidth);
        txtMessageUI.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        txtMessageUI.setEffect(new DropShadow(3, 2, 2, Color.BLACK));

        javafx.scene.text.Text txtTimestamp = new javafx.scene.text.Text(timeStamp);
        txtTimestamp.setFill(Color.web("#8c7a6b"));
        txtTimestamp.setFont(Font.font("Georgia", FontWeight.BOLD, 12));
        txtTimestamp.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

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

        if ("Fine Partita".equals(titolo)) {
            okBtn.setText("Schermata punteggi");
            okBtn.setOnAction(e -> {
                if (goScoringBtn != null) {
                    goScoringBtn.run();
                }
            });
        } else {
            okBtn.setOnAction(e -> displayNextNotification());
        }

        dialogBox.getChildren().addAll(txtTitol, txtMessageUI, txtTimestamp, okBtn);
        overlay.getChildren().add(dialogBox);
        overlay.setVisible(true);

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

    /**
     * Wraps a card view inside a stack pane and applies hover animation.
     *
     * @param card the card view to wrap
     * @return the wrapped card node
     */
    private StackPane wrapCard(CardView card) {
        StackPane wrapper = new StackPane(card);
        wrapper.setPadding(new Insets(5));
        card.setPrefWidth(90);

        addHoverAnimation(wrapper);
        return wrapper;
    }

    /**
     * Creates an image view for a bidding cell.
     *
     * @param c the cell letter
     * @return the cell image view
     */
    private ImageView createCellImage(String c) {
        String path = "/it/polimi/ingsw/am38/tokens/cell_" + c + "_front.png";

        ImageView view = new ImageView(getCachedImage(path));
        view.setFitWidth(115);
        view.setPreserveRatio(true);

        return view;
    }

    /**
     * Creates a totem image view.
     *
     * @param t the observable totem
     * @return the totem image view
     */
    private ImageView createTotemImage(TotemObservable t) {
        ImageView view = new ImageView();
        view.setFitWidth(65);
        view.setPreserveRatio(true);

        if (t == null || t.getColorType() == null) {
            return view;
        }

        String path = "/it/polimi/ingsw/am38/tokens/totem_"
                + t.getColorType().name().toLowerCase()
                + "_side.png";

        Image img = getCachedImage(path);
        view.setImage(img);

        DropShadow glow = new DropShadow();
        glow.setRadius(20);
        glow.setSpread(0.45);

        Totem myTotem = myTotemSupplier.get();

        if (myTotem != null) {
            glow.setColor(
                    myTotem.getColor() == t.getColorType()
                            ? Color.GREEN
                            : Color.DARKGREY
            );
        }

        view.setEffect(glow);

        return view;
    }

    /**
     * Maps a numeric bidding cell position to a letter.
     *
     * @param p the numeric position
     * @return the corresponding letter
     */
    private String mapCell(int p) {
        return "ABCDEFG".substring(p, p + 1);
    }

    /**
     * Binds this view to observable game-state changes.
     */
    private void bindView() {
        GameStateObservable state = gameState;

        listenList(state.getPlayerHands(), change -> {
            List<PlayerHandObservable> addedHands = new ArrayList<>();

            while (change.next()) {
                if (change.wasAdded()) {
                    addedHands.addAll(change.getAddedSubList());
                }
            }

            runOnFxThread(() -> {
                rebuildPlayers(playersPanel);

                for (PlayerHandObservable hand : addedHands) {
                    bindSinglePlayerListeners(hand);
                }
            });
        });

        listenProperty(
                state.getCardOnBoard().upperRowProperty(),
                (obs, oldValue, newValue) -> runOnFxThread(() -> {
                    bindCardRowsListeners(state);
                    rebuildUpperRow();
                })
        );

        listenProperty(
                state.getCardOnBoard().bottomRowProperty(),
                (obs, oldValue, newValue) -> runOnFxThread(() -> {
                    bindCardRowsListeners(state);
                    rebuildBottomRow();
                })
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
                runOnFxThread(this::rebuildBiddingTrail);
            }
        });

        listenList(
                state.getOrderPath().getOrder(),
                change -> runOnFxThread(this::rebuildOrderPath)
        );

        bindCardRowsListeners(state);
        bindPlayersListeners(state);

        rebuildUpperRow();
        rebuildBottomRow();
        rebuildBiddingTrail();
        rebuildOrderPath();
    }

    /**
     * Binds listeners to the current upper and bottom card rows.
     *
     * @param state the observable game state
     */
    private void bindCardRowsListeners(GameStateObservable state) {
        if (state == null || state.getCardOnBoard() == null) {
            return;
        }

        var upper = state.getCardOnBoard().getUpperRow();
        var bottom = state.getCardOnBoard().getBottomRow();

        if (upper != boundUpperRow) {
            runCleanup(upperRowListenersCleanup);
            boundUpperRow = upper;

            if (upper != null) {
                listenListTemp(
                        upper.getBuildings(),
                        change -> runOnFxThread(this::rebuildUpperRow),
                        upperRowListenersCleanup
                );

                listenListTemp(
                        upper.getCharacters(),
                        change -> runOnFxThread(this::rebuildUpperRow),
                        upperRowListenersCleanup
                );

                listenListTemp(
                        upper.getEvents(),
                        change -> runOnFxThread(this::rebuildUpperRow),
                        upperRowListenersCleanup
                );
            }
        }

        if (bottom != boundBottomRow) {
            runCleanup(bottomRowListenersCleanup);
            boundBottomRow = bottom;

            if (bottom != null) {
                listenListTemp(
                        bottom.getBuildings(),
                        change -> runOnFxThread(this::rebuildBottomRow),
                        bottomRowListenersCleanup
                );

                listenListTemp(
                        bottom.getCharacters(),
                        change -> runOnFxThread(this::rebuildBottomRow),
                        bottomRowListenersCleanup
                );

                listenListTemp(
                        bottom.getEvents(),
                        change -> runOnFxThread(this::rebuildBottomRow),
                        bottomRowListenersCleanup
                );
            }
        }
    }

    /**
     * Binds listeners to a scoring table.
     *
     * @param scoringTable the scoring table to observe
     */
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
                (obs, oldValue, newValue) -> runOnFxThread(() -> rebuildPlayers(playersPanel))
        );

        listenProperty(
                scoringTable.prestigePointsProperty(),
                (obs, oldValue, newValue) -> runOnFxThread(() -> rebuildPlayers(playersPanel))
        );
    }

    /**
     * Binds listeners to all player hands.
     *
     * @param state the observable game state
     */
    private void bindPlayersListeners(GameStateObservable state) {
        if (state == null || state.getPlayerHands() == null) {
            return;
        }

        for (PlayerHandObservable hand : state.getPlayerHands()) {
            bindSinglePlayerListeners(hand);
        }
    }

    /**
     * Binds listeners to a single player hand.
     *
     * @param hand the player hand to observe
     */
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
                change -> runOnFxThread(() -> rebuildPlayers(playersPanel))
        );

        listenProperty(
                hand.scoringTableProperty(),
                (obs, oldValue, newValue) -> runOnFxThread(() -> {
                    rebuildPlayers(playersPanel);

                    if (newValue != null) {
                        bindScoringTableListener(newValue);
                    }
                })
        );

        listenProperty(
                hand.totemProperty(),
                (obs, oldValue, newValue) -> runOnFxThread(() -> rebuildPlayers(playersPanel))
        );

        if (hand.getScoringTable() != null) {
            bindScoringTableListener(hand.getScoringTable());
        }
    }

    /**
     * Adds hover scale animation to a node.
     *
     * @param node the node to animate
     */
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

    /**
     * Creates the help overlay.
     *
     * @return the help overlay
     */
    private StackPane createHelpOverlay() {
        StackPane overlay = new StackPane();
        overlay.setVisible(false);

        overlay.setStyle("""
        -fx-background-color: rgba(0,0,0,0.7);
    """);

        overlay.setPickOnBounds(true);

        ImageView img1 = new ImageView(
                getCachedImage("/it/polimi/ingsw/am38/imagesCard/help/HELP_CARD_FRONT.jpg")
        );

        ImageView img2 = new ImageView(
                getCachedImage("/it/polimi/ingsw/am38/imagesCard/help/HELP_CARD_BACK.jpg")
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
        overlay.setMouseTransparent(false);

        return overlay;
    }

    /**
     * Creates a player statistic label.
     *
     * @param icon the icon
     * @param text the label text
     * @param value the value
     * @param color the text color
     * @return the statistic label
     */
    private Label createStatLabel(String icon, String text, int value, String color) {
        Label label = new Label(icon + " " + text + ": " + value);

        label.setStyle(
                "-fx-text-fill: " + color + ";" +
                        "-fx-font-size: 13;" +
                        "-fx-font-weight: bold;"
        );

        return label;
    }

    /**
     * Rebuilds the order path UI.
     */
    private void rebuildOrderPath() {
        runCleanup(orderPathCleanup);

        orderPathColumn.getChildren().clear();

        int playerCount = gameState
                .getPlayerHands()
                .size();

        playerCount = (int) clamp(playerCount, 2, 5);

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

            double x = width * p.xRatio - (totemWidth / 2.0);
            double y = height * p.yRatio - (totemWidth / 2.0);

            totem.setLayoutX(x);
            totem.setLayoutY(y);

            totemLayer.getChildren().add(totem);
        }

        orderPathColumn.setPrefWidth(width);
        orderPathColumn.setAlignment(Pos.CENTER);

        addHoverAnimation(cell);

        orderPathCleanup.add(() -> {
            cell.setOnMouseEntered(null);
            cell.setOnMouseExited(null);
            totemLayer.getChildren().clear();
            cell.getChildren().clear();
        });

        orderPathColumn.getChildren().add(cell);
    }

    /**
     * Creates the order path image.
     *
     * @return the order path image view
     */
    private ImageView createOrderCellImage() {
        int playerCount = gameState.getPlayerHands().size();
        playerCount = (int) clamp(playerCount, 2, 5);

        String path = "/it/polimi/ingsw/am38/tokens/path_" + playerCount + "player.png";

        ImageView view = new ImageView(getCachedImage(path));
        view.setFitWidth(115);
        view.setPreserveRatio(true);

        return view;
    }

    /**
     * Creates the exit button.
     *
     * @return the exit button
     */
    private Button createExitButton() {
        Button exit = new Button("✖");
        exit.getStyleClass().add("exitButton");
        exit.setOnAction(e -> onExitClicked());

        return exit;
    }

    /**
     * Shows the exit confirmation dialog.
     */
    private void onExitClicked() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.75);");

        VBox dialog = new VBox();
        dialog.getStyleClass().add("exitDialog");
        dialog.setMaxWidth(300);

        Label title = new Label("CONFERMA USCITA");
        title.setStyle("-fx-text-fill: #e8bf82; -fx-font-size:16; -fx-font-weight:bold;");

        Label text = new Label("Vuoi uscire dalla partita?");
        text.setStyle("-fx-text-fill: #e8bf82;");

        Label warning = new Label("Perderai i progressi attuali.");
        warning.setStyle("-fx-text-fill: #ffb74d;");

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

    /**
     * Executes the exit-game flow.
     */
    private void exitGame() {
        loadingOverlay.setVisible(true);
        loadingOverlay.setMouseTransparent(false);

        if (onExitGame != null) {
            onExitGame.run();
        }
    }

    /**
     * Creates the loading overlay.
     *
     * @return the loading overlay
     */
    private StackPane createLoadingOverlay() {
        StackPane overlay = new StackPane();

        overlay.setVisible(false);
        overlay.setMouseTransparent(true);

        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.6);");

        Label l = new Label("Uscita dalla partita...");
        l.setStyle("-fx-text-fill: white; -fx-font-size: 18;");

        overlay.getChildren().add(l);

        return overlay;
    }

    /**
     * Shows a warning dialog.
     *
     * @param msg the warning message
     */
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

        dialog.setScaleX(0.8);
        dialog.setScaleY(0.8);

        ScaleTransition anim = new ScaleTransition(Duration.millis(150), dialog);
        anim.setToX(1);
        anim.setToY(1);
        anim.play();
    }

    /**
     * Refreshes the visual selection highlight on cards.
     */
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

    /**
     * Adds a persistent listener to an observable list and registers its cleanup.
     *
     * @param list the observable list
     * @param listener the listener to register
     * @param <T> the list element type
     */
    private <T> void listenList(
            ObservableList<T> list,
            ListChangeListener<? super T> listener
    ) {
        list.addListener(listener);
        cleanupActions.add(() -> list.removeListener(listener));
    }

    /**
     * Adds a persistent listener to an observable property and registers its cleanup.
     *
     * @param property the observable property
     * @param listener the listener to register
     * @param <T> the observed value type
     */
    private <T> void listenProperty(
            ObservableValue<T> property,
            ChangeListener<? super T> listener
    ) {
        property.addListener(listener);
        cleanupActions.add(() -> property.removeListener(listener));
    }

    /**
     * Releases all resources associated with this view.
     */
    @Override
    public void destroy() {
        destroyed = true;
        runCleanup(upperRowCleanup);
        runCleanup(bottomRowCleanup);
        runCleanup(biddingTrailCleanup);
        runCleanup(playersCleanup);
        runCleanup(orderPathCleanup);

        runCleanup(upperRowListenersCleanup);
        runCleanup(bottomRowListenersCleanup);

        for (Runnable cleanup : cleanupActions) {
            try {
                cleanup.run();
            } catch (Exception ignored) {
            }
        }

        cleanupActions.clear();

        boundHands.clear();
        boundScoringTables.clear();

        boundUpperRow = null;
        boundBottomRow = null;

        upperRow.getChildren().clear();
        bottomRow.getChildren().clear();

        biddingTrail.getChildren().clear();
        biddingCellsUI.clear();

        if (playersPanel != null) {
            playersPanel.getChildren().clear();
        }

        orderPathColumn.getChildren().clear();

        if (playersOverlay != null) {
            playersOverlay.getChildren().clear();
            playersOverlay.setVisible(false);
            playersOverlay.setMouseTransparent(true);
        }

        playersScroll = null;

        root.getChildren().clear();

        onConfirm = null;
        onExitGame = null;
        goScoringBtn = null;
        onPositionSelected = null;
        onSelectionLimitsDetected = null;
        onBuildingCardSelected = null;
        onCharacterCardSelected = null;

        selectedCardsSupplier = List::of;
        myTotemSupplier = () -> null;
        selectedPositionProperty = null;

        imageCache.clear();
        CardImageMapper.clearCache();
    }

    /**
     * Represents a relative coordinate used to place totems on the order path image.
     *
     * @param xRatio the horizontal ratio
     * @param yRatio the vertical ratio
     */
    private record RelativePoint(double xRatio, double yRatio) {
    }

    /**
     * Returns the relative totem positions for the order path.
     *
     * @param playerCount the number of players
     * @return the relative positions
     */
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

    /**
     * Computes the displayed height of an image view.
     *
     * @param view the image view
     * @return the displayed height
     */
    private double getDisplayedHeight(ImageView view) {
        Image img = view.getImage();

        if (img == null || img.getWidth() <= 0) {
            return 0;
        }

        return view.getFitWidth() * (img.getHeight() / img.getWidth());
    }

    /**
     * Returns the root node of this view.
     *
     * @return the root node
     */
    @Override
    public Parent getRoot() {
        return root;
    }

    /**
     * Registers the confirm action.
     *
     * @param onConfirm the confirm action
     */
    public void setOnConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
    }

    /**
     * Registers the exit-game action.
     *
     * @param onExitGame the exit-game action
     */
    public void setOnExitGame(Runnable onExitGame) {
        this.onExitGame = onExitGame;
    }

    /**
     * Registers the selected-position callback.
     *
     * @param onPositionSelected the selected-position callback
     */
    public void setOnPositionSelected(IntConsumer onPositionSelected) {
        this.onPositionSelected = onPositionSelected;
    }

    /**
     * Registers the building-card selection callback.
     *
     * @param onBuildingCardSelected the callback to register
     */
    public void setOnBuildingCardSelected(BiConsumer<CardId, CardRow> onBuildingCardSelected) {
        this.onBuildingCardSelected = onBuildingCardSelected;
    }

    /**
     * Registers the selection-limits callback.
     *
     * @param onSelectionLimitsDetected the callback receiving upper and lower limits
     */
    public void setOnSelectionLimitsDetected(BiConsumer<Integer, Integer> onSelectionLimitsDetected) {
        this.onSelectionLimitsDetected = onSelectionLimitsDetected;
    }

    /**
     * Registers the character-card selection callback.
     *
     * @param onCharacterCardSelected the callback to register
     */
    public void setOnCharacterCardSelected(BiConsumer<CardId, CardRow> onCharacterCardSelected) {
        this.onCharacterCardSelected = onCharacterCardSelected;
    }

    /**
     * Registers a selected-cell supplier.
     *
     * <p>The current implementation does not store the supplier because selected-cell
     * state is represented by {@code selectedPositionProperty}.</p>
     *
     * @param hasSelectedCellSupplier the selected-cell supplier
     */
    public void setHasSelectedCellSupplier(Supplier<Boolean> hasSelectedCellSupplier) {
    }

    /**
     * Registers the selected-cards supplier.
     *
     * @param selectedCardsSupplier the selected-cards supplier
     */
    public void setSelectedCardsSupplier(Supplier<List<CardId>> selectedCardsSupplier) {
        this.selectedCardsSupplier = selectedCardsSupplier;
    }

    /**
     * Registers the local-player totem supplier.
     *
     * @param myTotemSupplier the local-player totem supplier
     */
    public void setMyTotemSupplier(Supplier<Totem> myTotemSupplier) {
        this.myTotemSupplier = myTotemSupplier;
    }

    /**
     * Sets the selected-position property.
     *
     * @param selectedPositionProperty the selected-position property
     */
    public void setSelectedPositionProperty(IntegerProperty selectedPositionProperty) {
        this.selectedPositionProperty = selectedPositionProperty;
        runOnFxThread(this::rebuildBiddingTrail);
    }

    /**
     * Indicates whether the current state is a normal card-selection turn.
     *
     * @return {@code true} if the current state is {@link GuiState#CHOOSING_CARD}
     */
    private boolean isNormalCardTurn() {
        return guiStateProperty.getValue() == GuiState.CHOOSING_CARD;
    }

    /**
     * Indicates whether the current state is an extra-card turn.
     *
     * @return {@code true} if the current state is {@link GuiState#EXTRA_CARD_TURN}
     */
    private boolean isExtraCardTurn() {
        return guiStateProperty.getValue() == GuiState.EXTRA_CARD_TURN;
    }

    /**
     * Indicates whether upper-row cards can currently be selected.
     *
     * @return {@code true} if upper-row cards can be selected
     */
    private boolean canSelectUpperCards() {
        return isNormalCardTurn() || isExtraCardTurn();
    }

    /**
     * Indicates whether lower-row cards can currently be selected.
     *
     * @return {@code true} if lower-row cards can be selected
     */
    private boolean canSelectLowerCards() {
        return isNormalCardTurn();
    }

    /**
     * Runs an action on the JavaFX application thread.
     *
     * @param action the action to execute
     */
    private void runOnFxThread(Runnable action) {
        if (action == null || destroyed) {
            return;
        }

        Runnable safeAction = () -> {
            if (!destroyed) {
                action.run();
            }
        };

        if (Platform.isFxApplicationThread()) {
            safeAction.run();
        } else {
            Platform.runLater(safeAction);
        }
    }

    /**
     * Adds a cleanup action executed during {@link #destroy()}.
     *
     * @param cleanupAction the cleanup action
     */
    public void addCleanupAction(Runnable cleanupAction) {
        if (cleanupAction != null) {
            cleanupActions.add(cleanupAction);
        }
    }

    /**
     * Registers the action used to navigate to the scoring screen.
     *
     * @param goScoringBtn the scoring navigation action
     */
    public void setGoScoringBtn(Runnable goScoringBtn) {
        this.goScoringBtn = goScoringBtn;
    }

    /**
     * Installs listeners used to force a full responsive relayout.
     */
    private void installGlobalResponsiveRelayoutFix() {
        root.sceneProperty().addListener((sceneObs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }

            ChangeListener<Number> sceneSizeListener = (obs, oldValue, newValue) -> forceFullRelayout();

            newScene.widthProperty().addListener(sceneSizeListener);
            newScene.heightProperty().addListener(sceneSizeListener);

            cleanupActions.add(() -> {
                newScene.widthProperty().removeListener(sceneSizeListener);
                newScene.heightProperty().removeListener(sceneSizeListener);
            });

            newScene.windowProperty().addListener((windowObs, oldWindow, newWindow) -> {
                if (newWindow == null) {
                    return;
                }

                ChangeListener<Number> windowMoveResizeListener = (obs, oldValue, newValue) -> forceFullRelayout();

                newWindow.xProperty().addListener(windowMoveResizeListener);
                newWindow.yProperty().addListener(windowMoveResizeListener);
                newWindow.widthProperty().addListener(windowMoveResizeListener);
                newWindow.heightProperty().addListener(windowMoveResizeListener);

                cleanupActions.add(() -> {
                    newWindow.xProperty().removeListener(windowMoveResizeListener);
                    newWindow.yProperty().removeListener(windowMoveResizeListener);
                    newWindow.widthProperty().removeListener(windowMoveResizeListener);
                    newWindow.heightProperty().removeListener(windowMoveResizeListener);
                });
            });
        });
    }

    /**
     * Forces a full CSS and layout refresh of the main UI nodes.
     */
    private void forceFullRelayout() {
        runOnFxThread(() -> {
            root.applyCss();
            root.requestLayout();

            upperRowScroll.applyCss();
            upperRowScroll.requestLayout();

            bottomRowScroll.applyCss();
            bottomRowScroll.requestLayout();

            upperRow.applyCss();
            upperRow.requestLayout();

            bottomRow.applyCss();
            bottomRow.requestLayout();

            biddingRow.applyCss();
            biddingRow.requestLayout();

            biddingTrail.applyCss();
            biddingTrail.requestLayout();

            orderPathColumn.applyCss();
            orderPathColumn.requestLayout();

            if (playersOverlay != null) {
                playersOverlay.applyCss();
                playersOverlay.requestLayout();
            }

            if (playersScroll != null) {
                playersScroll.applyCss();
                playersScroll.requestLayout();
            }

            if (playersPanel != null) {
                playersPanel.applyCss();
                playersPanel.requestLayout();
            }

            Platform.runLater(() -> {
                if (!destroyed) {
                    root.applyCss();
                    root.requestLayout();
                }
            });
        });
    }

    /**
     * Clamps a value between a minimum and maximum value.
     *
     * <p>This helper is used instead of {@code Math.clamp} to preserve compatibility
     * with Java versions where {@code Math.clamp} is not available.</p>
     *
     * @param value the value to clamp
     * @param min the minimum allowed value
     * @param max the maximum allowed value
     * @return the clamped value
     */
    private static double clamp(double value, double min, double max) {
        return Math.clamp(value, min, max);
    }
}