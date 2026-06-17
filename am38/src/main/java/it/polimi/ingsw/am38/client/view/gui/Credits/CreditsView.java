package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.application.Platform;
import javafx.geometry.Insets;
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
import javafx.scene.text.TextAlignment;

import java.io.InputStream;
import java.util.Objects;

public class CreditsView implements GameView {

    private final StackPane root;

    private Runnable backBtnAction;

    private final StackPane overlay;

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
        String[] members = {"Bramati Aurora", "Cannella Marco",
                            "Civera Andrea", "Danese Tommaso"};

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

        root.getStylesheets().add(getClass().getResource("/it/polimi/ingsw/am38/styles/CreditsStyle.css").toExternalForm());
        setBackgroundImage();
    }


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

    private void setBackgroundImage() {
        Image bgImage = new Image(
                Objects.requireNonNull(getClass().getResourceAsStream("/it/polimi/ingsw/am38/backgrounds/sfondoCredits.png"))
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



    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    @Override
    public void destroy() {
        root.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}