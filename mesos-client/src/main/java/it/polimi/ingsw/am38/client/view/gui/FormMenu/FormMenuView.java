package it.polimi.ingsw.am38.client.view.gui.FormMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * View for the form menu screen.
 * <p>
 * This view displays the navigation buttons used to join a lobby, open the
 * results screen, or return to the main menu. It also manages animated visual
 * effects and notification overlays.
 * </p>
 */
public class FormMenuView implements GameView {

    /**
     * The animations currently running in this view.
     */
    private final List<Animation> runningAnimations = new ArrayList<>();

    /**
     * The cleanup actions executed when the view is destroyed.
     */
    private final List<Runnable> cleanupActions = new ArrayList<>();

    /**
     * Indicates whether this view has already been destroyed.
     */
    private boolean destroyed = false;

    /**
     * The root container of the view.
     */
    private final StackPane root;

    /**
     * The action executed when the join button is pressed.
     */
    private Runnable btnJoinAction;

    /**
     * The action executed when the results button is pressed.
     */
    private Runnable btnResultsAction;

    /**
     * The action executed when the back button is pressed.
     */
    private Runnable btnBackAction;

    /**
     * The overlay container used to display notifications.
     */
    private final StackPane overlay;

    /**
     * Creates a new form menu view.
     */
    public FormMenuView() {

        root = new StackPane();
        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        String font = loadPrimitiveFont();

        ImageView background = new ImageView(new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoScelta1.jpeg"))
        ));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(root.widthProperty());
        background.fitHeightProperty().bind(root.heightProperty());
        cleanupActions.add(() -> background.fitWidthProperty().unbind());
        cleanupActions.add(() -> background.fitHeightProperty().unbind());

        Region darkBackgroundOverlay = new Region();
        darkBackgroundOverlay.getStyleClass().add("dark-overlay");
        darkBackgroundOverlay.prefWidthProperty().bind(root.widthProperty());
        darkBackgroundOverlay.prefHeightProperty().bind(root.heightProperty());
        cleanupActions.add(() -> darkBackgroundOverlay.prefWidthProperty().unbind());
        cleanupActions.add(() -> darkBackgroundOverlay.prefHeightProperty().unbind());

        Pane particlesLayer = createFloatingTotems();

        VBox menuBox = new VBox(22);
        menuBox.getStyleClass().add("menu-box");
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setPadding(new Insets(100, 35, 40, 35));

        Button btnJoin = createImageButton("JOIN LOBBY", font);
        btnJoin.setOnAction(e-> btnJoinAction.run());

        Button btnResults = createImageButton("RESULTS", font);
        btnResults.setOnAction(e-> btnResultsAction.run());

        Button btnBack = createImageButton("BACK", font);
        btnBack.setOnAction(e-> btnBackAction.run());

        menuBox.getChildren().addAll( btnJoin, btnResults, btnBack);

        setBackgroundImage();
        root.getChildren().addAll(particlesLayer, menuBox, this.overlay);

        root.getStylesheets().add(Objects.requireNonNull(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/FormMenuStyle.css"
        )).toExternalForm());

        playIntro(menuBox);
    }

    /**
     * Shows a notification overlay.
     *
     * @param title the notification title
     * @param message the notification message
     * @param timestamp the notification timestamp
     */
    public void showOverlay(String title, String message, long timestamp) {
        Platform.runLater(() -> {

            overlay.getChildren().clear();
            overlay.getStyleClass().add("overlay-pane");

            VBox dialogBox = new VBox();
            dialogBox.getStyleClass().add("dialog-box");

            Text titleOverlay = new Text(title);
            titleOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.BOLD, 22));
            titleOverlay.getStyleClass().add("dialog-title");

            Text txtMessaggio = new javafx.scene.text.Text(message);
            txtMessaggio.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16));
            txtMessaggio.getStyleClass().add("dialog-message");

            Text timeOverlay = new Text("Timestamp: " + String.valueOf(timestamp));
            timeOverlay.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 13));
            timeOverlay.getStyleClass().add("dialog-timestamp");

            Button okBtn = createImageButton("OK", loadPrimitiveFont());

            okBtn.setOnAction(e -> {
                overlay.setVisible(false);
                overlay.getChildren().clear();
            });

            dialogBox.getChildren().addAll(titleOverlay, txtMessaggio, timeOverlay, okBtn);
            overlay.getChildren().add(dialogBox);

            overlay.setVisible(true);
        });
    }

    /**
     * Sets the background image of the form menu screen.
     */
    private void setBackgroundImage() {
        Image bgImage = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoScelta2.png"))
        );

        BackgroundSize backgroundSize = new BackgroundSize(
                BackgroundSize.AUTO,
                BackgroundSize.AUTO,
                false,
                false,
                true,
                true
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

    /**
     * Creates a button using an image background.
     *
     * @param text the button text
     * @param fontFamily the font family used by the button
     * @return the created button
     */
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

    /**
     * Creates the layer containing floating totem particles.
     *
     * @return the created particle layer
     */
    private Pane createFloatingTotems() {

        Pane pane = new Pane();
        pane.setMouseTransparent(true);

        pane.prefWidthProperty().bind(root.widthProperty());
        pane.prefHeightProperty().bind(root.heightProperty());

        cleanupActions.add(() -> pane.prefWidthProperty().unbind());
        cleanupActions.add(() -> pane.prefHeightProperty().unbind());

        Random random = new Random();

        Platform.runLater(() -> {

            if (destroyed) {
                return;
            }

            double screenWidth = pane.getWidth();
            double screenHeight = pane.getHeight();

            for (int i = 0; i < 12; i++) {

                if (destroyed) {
                    return;
                }

                Circle totem = new Circle(6 + random.nextInt(8));
                totem.setFill(Color.rgb(160, 32, 240, 0.2));

                totem.setLayoutX(random.nextDouble() * screenWidth);
                totem.setLayoutY(random.nextDouble() * screenHeight);

                pane.getChildren().add(totem);

                TranslateTransition move = new TranslateTransition(
                        Duration.seconds(6 + random.nextInt(6)), totem
                );
                move.setByY(-80 - random.nextInt(80));
                move.setAutoReverse(true);
                move.setCycleCount(Animation.INDEFINITE);

                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(10 + random.nextInt(10)), totem
                );
                rotate.setByAngle(360);
                rotate.setCycleCount(Animation.INDEFINITE);

                runningAnimations.add(move);
                runningAnimations.add(rotate);

                move.play();
                rotate.play();
            }
        });

        return pane;
    }

    /**
     * Plays the introductory animation for the menu box.
     *
     * @param box the menu box to animate
     */
    private void playIntro(VBox box) {
        box.setOpacity(0);
        box.setTranslateY(40);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), box);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.seconds(0.8), box);
        slide.setToY(0);

        ParallelTransition intro = new ParallelTransition(fade, slide);
        runningAnimations.add(intro);

        intro.setOnFinished(e -> runningAnimations.remove(intro));
        intro.play();
    }

    /**
     * Sets the action executed when the back button is pressed.
     *
     * @param btnBackAction the back button action
     */
    public void setBtnBackAction(Runnable btnBackAction) {
        this.btnBackAction = btnBackAction;
    }

    /**
     * Sets the action executed when the join button is pressed.
     *
     * @param btnJoinAction the join button action
     */
    public void setBtnJoinAction(Runnable btnJoinAction) {
        this.btnJoinAction = btnJoinAction;
    }

    /**
     * Sets the action executed when the results button is pressed.
     *
     * @param btnResultsAction the results button action
     */
    public void setBtnResultsAction(Runnable btnResultsAction) {
        this.btnResultsAction = btnResultsAction;
    }

    /**
     * Destroys this view and releases its resources.
     */
    @Override
    public void destroy() {

        if (destroyed) {
            return;
        }

        System.out.println("Destroy FormMenuView");

        destroyed = true;

        List<Animation> animations = new ArrayList<>(runningAnimations);
        runningAnimations.clear();

        for (Animation animation : animations) {
            try {
                animation.stop();
            } catch (Exception e) {
                System.err.println("Errore stop animazione FormMenuView: " + e.getMessage());
            }
        }

        List<Runnable> cleanups = new ArrayList<>(cleanupActions);
        cleanupActions.clear();

        for (Runnable cleanup : cleanups) {
            try {
                cleanup.run();
            } catch (Exception e) {
                System.err.println("Errore cleanup FormMenuView: " + e.getMessage());
            }
        }

        root.getChildren().clear();
        root.setBackground(null);
        root.setStyle(null);
    }

    /**
     * Loads the primitive font used by the form menu view.
     *
     * @return the loaded font family, or the fallback font family if loading fails
     */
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

    /**
     * Returns the root node of this view.
     *
     * @return the root node of this view
     */
    @Override
    public Parent getRoot() {
        return root;
    }
}