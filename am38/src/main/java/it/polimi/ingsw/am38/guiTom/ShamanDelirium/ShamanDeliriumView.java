package it.polimi.ingsw.am38.guiTom.ShamanDelirium;

import it.polimi.ingsw.am38.guiTom.GameView;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;

public class ShamanDeliriumView implements GameView {

    private static int currentVisionIndex = 0;
    private static final List<Vision> visions = new ArrayList<>();
    private StackPane root;

    // Classe di supporto per i dati della visione
    private static class Vision {
        String imagePath;
        String description;
        Vision(String path, String desc) { this.imagePath = path; this.description = desc; }
    }

    public ShamanDeliriumView(ShamanDeliriumController controller) {
        currentVisionIndex = 0; // Reset ogni volta che entriamo
        setupVisions();

        root = new StackPane();
        root.setPrefSize(800, 600); // Si adatterà comunque allo schermo

        // 1. Immagine di Sfondo (Il Sogno)
        ImageView backgroundView = new ImageView();
        backgroundView.setPreserveRatio(true);
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.getStyleClass().add("background");

        // 2. Pannello Descrizione (In basso)
        VBox descBox = new VBox();
        descBox.setAlignment(Pos.CENTER);
        descBox.getStyleClass().add("shaman-desc-box");
        descBox.setMaxHeight(200);
        StackPane.setAlignment(descBox, Pos.BOTTOM_CENTER);

        Label descLabel = new Label();
        descLabel.getStyleClass().add("shaman-text");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(800);
        descBox.getChildren().add(descLabel);

        // 3. Pulsante di Navigazione (A destra)
        Button nextButton = new Button();
        nextButton.getStyleClass().add("shaman-next-button");
        StackPane.setAlignment(nextButton, Pos.CENTER_RIGHT);
        StackPane.setMargin(nextButton, new Insets(0, 40, 0, 0));

        // Funzione per aggiornare il contenuto
        Runnable updateView = () -> {
            Vision v = visions.get(currentVisionIndex);
            backgroundView.setImage(new Image(ShamanDeliriumView.class.getResourceAsStream(v.imagePath)));
            descLabel.setText(v.description);

            if (currentVisionIndex == visions.size() - 1) {
                nextButton.setText("TORNA ALLA REALTÀ");
                nextButton.setOnAction(e -> controller.backToMenu());
            } else {
                nextButton.setText("PROSSIMA VISIONE →");
                nextButton.setOnAction(e -> {
                    currentVisionIndex++;
                    // Qui chiamiamo ricorsivamente l'aggiornamento (o una logica di refresh)
                    // Per semplicità usiamo un trucco: eseguiamo di nuovo questo runnable
                });
            }
        };

        // Aggiornamento per il cambio index (Fix per il click)
        nextButton.setOnAction(e -> {
            currentVisionIndex++;
            if (currentVisionIndex < visions.size()) {
                // Eseguiamo l'aggiornamento dei contenuti senza cambiare scena
                Vision v = visions.get(currentVisionIndex);
                backgroundView.setImage(new Image(ShamanDeliriumView.class.getResourceAsStream(v.imagePath)));
                descLabel.setText(v.description);
                if(currentVisionIndex == visions.size() -1) nextButton.setText("TORNA ALLA REALTÀ");
            } else {
                controller.backToMenu();
            }
        });

        // Inizializzazione prima vista
        Vision first = visions.get(0);
        backgroundView.setImage(new Image(ShamanDeliriumView.class.getResourceAsStream(first.imagePath)));
        descLabel.setText(first.description);
        nextButton.setText("PROSSIMA VISIONE →");

        root.getChildren().addAll(backgroundView, descBox, nextButton);
        root.getStylesheets().add(ShamanDeliriumView.class.getResource("/it/polimi/ingsw/am38/styles/ShamanDeliriumStyle.css").toExternalForm());

    }

    private static void setupVisions() {
        visions.clear();
         visions.add(new Vision("/it/polimi/ingsw/am38/images/artistiCaverna.png",
                "LO SCIAMANO: Uomini strani entrano, guardano i miei bisonti e fanno clic. Poi sorridono. Mai visto un rituale così inutile."));
         visions.add(new Vision("/it/polimi/ingsw/am38/images/bus.png",
                "LO SCIAMANO: Un uomo è dentro una bestia magica che lo porta ovunque. Lui preferisce guardare una pietra luminosa."));
        visions.add(new Vision("/it/polimi/ingsw/am38/images/polimi.jpeg",
                "LO SCIAMANO: Nel grande tempio del sapere, i giovani entrano pieni di energia… e ne escono con meno capelli e più pergamene."));
        //visions.add(new Vision("/it/polimi/ingsw/am38/images/bucoNero.png",
        //        "LO SCIAMANO: Grandi uccelli di ferro volano verso un buco nel cielo che mangia la luce. Gli spiriti là dentro non restituiscono mai nulla."));
        visions.add(new Vision("/it/polimi/ingsw/am38/images/astronauta.jpg",
                "LO SCIAMANO: Un guerriero divino con un cranio di vetro gigante e rotondo. Non respira la nostra aria. Vive nel cielo, ma non ha le ali. Probabilmente è un cacciatore di stelle molto scarso."));
        //visions.add(new Vision("/it/polimi/ingsw/am38/images/bambinoAstronauta.png",
        //        "LO SCIAMANO: Un cucciolo d'uomo che indossa i resti di una nuvola. Sembra felice, ma come fa a grattarsi il naso dentro quella palla di vetro?"));
        visions.add(new Vision("/it/polimi/ingsw/am38/images/insieme.png",
                "LO SCIAMANO: Il futuro non cancella le impronte: ci costruisce sopra i propri passi. Dio BANANA!!!!!!!! :D"));

    }

    @Override
    public Parent getRoot() {
        return root;
    }

}