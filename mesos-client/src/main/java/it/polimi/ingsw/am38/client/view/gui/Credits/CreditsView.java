package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.InputStream;
import java.util.Objects;

/**
 * JavaFX view representing the credits screen.
 *
 * <p>This view displays the project credits, including the development team members
 * and the authors of the original board game. It also provides a button that allows
 * the user to return to the main menu.</p>
 *
 * <p>The view supports notification overlays, which can be displayed above the
 * credits screen when messages are received from the GUI notification system.</p>
 */
public class CreditsView implements GameView {

    private final StackPane root;

    private Runnable backBtnAction;

    private final StackPane overlay;

    /**
     * Creates a new credits view.
     *
     * <p>The constructor builds the credits layout, initializes the notification
     * overlay, loads the stylesheet and applies the background image.</p>
     */
    public CreditsView() {

        root = new StackPane();

        this.overlay = new StackPane();
        this.overlay.setVisible(false);

        VBox glassPane = new VBox(25);
        glassPane.setAlignment(Pos.CENTER);
        glassPane.setMaxSize(700, 600);
        glassPane.getStyleClass().add("glass-container");

        Label title = new Label("CREDITS");
        title.getStyleClass().add("main-title");

        Line sep1 = new Line(0, 0, 300, 0);
        sep1.setStroke(Color.web("#e67e22"));
        sep1.setStrokeWidth(2);

        VBox namesBox = new VBox(12);
        namesBox.setAlignment(Pos.CENTER);
        String[] members = {
                "Bramati Aurora",
                "Cannella Marco",
                "Civera Andrea",
                "Danese Tommaso"
        };

        for (String name : members) {
            Label n = new Label(name);
            n.getStyleClass().add("team-member");
            namesBox.getChildren().add(n);
        }

        VBox bottomInfo = new VBox(5);
        bottomInfo.setAlignment(Pos.CENTER);

        Label inspiredBy = new Label("Inspired by the board game by");
        inspiredBy.getStyleClass().add("inspired-text");

        Label authors = new Label("Yaniv Kahana & Simone Luciani");
        authors.getStyleClass().add("author-names");

        bottomInfo.getChildren().addAll(inspiredBy, authors);

        Button backBtn = createImageButton("RETURN TO CAMPFIRE", loadPrimitiveFont());
        backBtn.setOnAction(event -> backBtnAction.run());

        glassPane.getChildren().addAll(title, sep1, namesBox, bottomInfo, backBtn);
        root.getChildren().addAll(glassPane, this.overlay);

        root.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/it/polimi/ingsw/am38/styles/CreditsStyle.css")).toExternalForm()
        );

        setBackgroundImage();
    }

    /**
     * Loads the custom primitive font used by the credits screen.
     *
     * <p>If the custom font cannot be loaded, the method falls back to
     * {@code Georgia}.</p>
     *
     * @return the loaded font family name, or {@code Georgia} if loading fails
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
        } catch (Exception ignored) {
        }

        return fontFamily;
    }

    /**
     * Creates a styled image-based button.
     *
     * <p>The method attempts to load the shared button image and use it as the
     * button graphic. If the image cannot be loaded, the button is still created
     * with its text and CSS style class.</p>
     *
     * @param text the text displayed on the button
     * @param fontFamily the font family used for the button text
     * @return the configured button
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
     * Shows a notification overlay on top of the credits screen.
     *
     * <p>The overlay is displayed on the JavaFX application thread. It contains the
     * notification title, message, timestamp and an OK button used to close the
     * overlay.</p>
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

            Text txtMessaggio = new Text(message);
            txtMessaggio.setFont(Font.font(loadPrimitiveFont(), FontWeight.NORMAL, 16));
            txtMessaggio.getStyleClass().add("dialog-message");

            Text timeOverlay = new Text("Timestamp: " + timestamp);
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
     * Sets the background image of the credits screen.
     *
     * <p>The image is loaded from the application resources and applied to the root
     * container as a centered, non-repeating background.</p>
     */
    private void setBackgroundImage() {
        Image bgImage = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream(
                        "/it/polimi/ingsw/am38/backgrounds/sfondoCredits.png"
                ))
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
     * Sets the action executed when the back button is pressed.
     *
     * @param backBtnAction the action used to return from the credits screen
     */
    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    /**
     * Releases the UI nodes owned by this view.
     *
     * <p>The root children are cleared so that the view can be discarded by the GUI
     * router.</p>
     */
    @Override
    public void destroy() {
        root.getChildren().clear();
    }

    /**
     * Returns the root JavaFX node of this view.
     *
     * @return the root node of the credits screen
     */
    @Override
    public Parent getRoot() {
        return root;
    }
}