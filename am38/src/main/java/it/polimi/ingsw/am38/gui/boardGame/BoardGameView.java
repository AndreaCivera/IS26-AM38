package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.CardView;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.observablemodel.*;
import javafx.animation.*;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.Random;

public class BoardGameView implements GameView {

    private final StackPane root = new StackPane();

    private final HBox upperRow = new HBox(12);
    private final HBox biddingTrail = new HBox(18);
    private final HBox bottomRow = new HBox(12);

    private final BoardGameController controller;

    private VBox playersPanel;
    private StackPane playersWrapper;
    private boolean playersOpen = true;

    private final Random random = new Random();

    public BoardGameView(BoardGameController controller) {
        this.controller = controller;

        root.setStyle("-fx-background-color: black;");

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));

        setupLayout(layout);
        bindView();

        root.getChildren().addAll(createParticles(), layout);
    }

    // =========================
    // ✅ LAYOUT
    // =========================
    private void setupLayout(BorderPane layout) {

        upperRow.setAlignment(Pos.BOTTOM_CENTER);   // ✅ CAMBIATO
        bottomRow.setAlignment(Pos.TOP_CENTER);     // ✅ CAMBIATO
        biddingTrail.setAlignment(Pos.CENTER);

        // ✅ TABLE PIÙ COMPATTA
        VBox table = new VBox(12, upperRow, biddingTrail, bottomRow); // ✅ 18 → 12
        table.setAlignment(Pos.CENTER);

        StackPane boardContainer = new StackPane(table);

        // ✅ padding meno verticale
        boardContainer.setPadding(new Insets(12, 20, 12, 20)); // ✅ 20 → ridotto

        // ✅ LIMITI IMPORTANTI (evita stretching)
        boardContainer.setMaxWidth(850);
        boardContainer.setPrefWidth(850);
        boardContainer.setMaxHeight(500); // ✅ AGGIUNTO

        boardContainer.setStyle("""
        -fx-background-color: rgba(255,255,255,0.05);
        -fx-background-radius: 18;
        -fx-border-color: rgba(255,200,120,0.6);
        -fx-border-width: 2;
        -fx-border-radius: 18;
    """);

        // ✅ avvicina carte alle celle
        upperRow.setTranslateY(10);   // ✅ AGGIUNTO
        bottomRow.setTranslateY(-10); // ✅ AGGIUNTO

        // ✅ BOTTONE
        Button confirm = new Button("CONFERMA");
        confirm.setStyle("""
        -fx-background-color: linear-gradient(#6a2b18, #1d0703);
        -fx-text-fill: #e8bf82;
        -fx-background-radius: 15;
    """);

        VBox center = new VBox(12, boardContainer, confirm); // ✅ 15 → 12
        center.setAlignment(Pos.CENTER);

        layout.setCenter(center);
        layout.setTop(createHeader());

        // ✅ PLAYER PANEL
        playersPanel = createPlayersPanel();

        playersWrapper = new StackPane(playersPanel);
        playersWrapper.setPrefWidth(240);
        playersWrapper.setMaxWidth(240);

        layout.setRight(playersWrapper);

        root.getChildren().add(createToggleButton());
    }

    // =========================
    // ✅ HEADER
    // =========================
    private HBox createHeader() {

        Label title = new Label("STONE AGE");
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
            -fx-background-color: rgba(0,0,0,0.65);
            -fx-border-color: gold;
        """);

        panel.getChildren().add(new Label("PLAYERS"));

        rebuildPlayers(panel);

        return panel;
    }

    private void rebuildPlayers(VBox panel) {

        panel.getChildren().remove(1, panel.getChildren().size());

        for (PlayerHandObservable p : controller.getGameState().getPlayerHands()) {

            VBox card = new VBox(4);
            card.setPadding(new Insets(6));

            ImageView totem = createTotemImage(p.getTotem());

            Label name = new Label(p.getTotem().getPlayerName());
            Label score = new Label("⭐ " +
                    (p.getScoringTable() != null ? p.getScoringTable().getPrestigePoints() : 0));

            Label food = new Label("🍖 " +
                    (p.getScoringTable() != null ? p.getScoringTable().getFoodPoints().getValue() : 0));

            card.getChildren().addAll(new HBox(6, totem, name), score, food);
            panel.getChildren().add(card);
        }
    }

    // =========================
    // ✅ CELLE
    // =========================
    private void rebuildBiddingTrail() {

        biddingTrail.getChildren().clear();

        for (var cell : controller.getGameState().getBiddingTrail().getBiddingCells()) {

            StackPane s = new StackPane();

            ImageView cellImg = createCellImage(mapCell(cell.getPosition()));
            s.getChildren().add(cellImg);

            if (cell.getTotem() != null) {
                ImageView t = createTotemImage(cell.getTotem());
                t.setTranslateY(-30);
                s.getChildren().add(t);
            }

            addHoverAnimation(s);
            biddingTrail.getChildren().add(s);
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

        row.getBuildings()
                .forEach(c -> upperRow.getChildren().add(wrapCard(new CardView(c))));

        row.getCharacters()
                .forEach(c -> upperRow.getChildren().add(wrapCard(new CardView(c))));

        row.getEvents()
                .forEach(c -> upperRow.getChildren().add(wrapCard(new CardView(c))));
    }


    private void rebuildBottomRow() {

        bottomRow.getChildren().clear();

        var row = controller.getGameState()
                .getCardOnBoard()
                .getBottomRow();

        if (row == null) return;

        row.getBuildings()
                .forEach(c -> bottomRow.getChildren().add(wrapCard(new CardView(c))));

        row.getCharacters()
                .forEach(c -> bottomRow.getChildren().add(wrapCard(new CardView(c))));

        row.getEvents()
                .forEach(c -> bottomRow.getChildren().add(wrapCard(new CardView(c))));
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
                        t.getColorType().name().toLowerCase() + "_front.png"));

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

        rebuildUpperRow();
        rebuildBottomRow();
        rebuildBiddingTrail();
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

    @Override
    public Parent getRoot() {
        return root;
    }
}