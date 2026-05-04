package it.polimi.ingsw.am38.view;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BoxUtils {
/*
    public static String getStringBox(Map<String, String> data, String color) {

        List<String> dataToDraw = new ArrayList<>();
        int maxWidthLines = 0;
        int padding = 5;

        //add content lines to draw

        for (Map.Entry<String, String> entry : data.entrySet()) {
            String line = entry.getKey() + ": " + entry.getValue();
            dataToDraw.add(line);
            if (line.length() > maxWidthLines) {
                maxWidthLines = line.length();
            }
        }

        int boxWidth = maxWidthLines + (padding * 2);
        StringBuilder sb = new StringBuilder();

        // 2. Costruiamo il bordo superiore (+-+-+-)
        String horizontalLine = generateHorizontal(boxWidth + 4);
        sb.append(horizontalLine).append("\n");

        // 3. Costruiamo le righe centrali
        for (String line: dataToDraw) {
            sb.append("|");

            int totalSpaces = boxWidth - line.length();
            int sxSpaces = totalSpaces / 2;
            int dxSpaces = totalSpaces - sxSpaces;

            // Aggiungiamo spazi a sinistra, il testo, e spazi a destra
            sb.append(" ".repeat(sxSpaces + 1));
            sb.append(line);
            sb.append(" ".repeat(dxSpaces + 1));

            sb.append("|\n"); // Carattere laterale destro


        }

        sb.append(horizontalLine);

        return sb.toString();
    }

    private static String generateHorizontal(int length) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < length; i++) {
            b.append(i % 2 == 0 ? "+" : "-");
        }
        return b.toString();
    }
*/
        public static void printHorizontalBoxes(List<String[]> data) {

            int maxRigheDati = 0;
            int[] larghezzeBox = new int[data.size()];

            // 1. Calcoliamo l'altezza massima e la larghezza di ogni box
            for (int i = 0; i < data.size(); i++) {
                maxRigheDati = Math.max(maxRigheDati, data.get(i).length);
                int maxLenTesto = 0;
                for (String riga : data.get(i)) {
                    maxLenTesto = Math.max(maxLenTesto, riga.length());
                }
                larghezzeBox[i] = maxLenTesto;
            }

            // 2. Costruiamo e stampiamo riga per riga
            // Altezza totale = maxRigheDati + 2 (bordi sopra e sotto)
            for (int r = 0; r < maxRigheDati + 2; r++) {
                StringBuilder rigaOrizzontaleCompleta = new StringBuilder();

                for (int p = 0; p < data.size(); p++) {
                    String[] datiPersona = data.get(p);
                    int largh = larghezzeBox[p];

                    if (r == 0 || r == maxRigheDati + 1) {
                        // Disegna il bordo superiore o inferiore (+-+-+)
                        rigaOrizzontaleCompleta.append(generaBordo(largh + 4));
                    } else {
                        // Disegna il contenuto del box
                        int rigaDatiIndex = r - 1;
                        String testo = (rigaDatiIndex < datiPersona.length) ? datiPersona[rigaDatiIndex] : "";
                        rigaOrizzontaleCompleta.append("| ").append(centraTesto(testo, largh)).append(" |");
                    }

                    // Aggiunge spazio tra un box e l'altro
                    if (p < data.size() - 1) {
                        rigaOrizzontaleCompleta.append("    ");
                    }
                }
                System.out.println(rigaOrizzontaleCompleta.toString());
            }
        }

        private static String generaBordo(int lunghezza) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < lunghezza; i++) {
                sb.append(i % 2 == 0 ? "+" : "-");
            }
            // Forza l'ultimo carattere a '+' se la lunghezza è pari
            if (sb.charAt(sb.length() - 1) == '-') sb.setCharAt(sb.length() - 1, '+');
            return sb.toString();
        }

        private static String centraTesto(String testo, int larghezza) {
            int spaziTotali = larghezza - testo.length();
            int spaziSinistra = spaziTotali / 2;
            int spaziDestra = spaziTotali - spaziSinistra;
            return " ".repeat(spaziSinistra) + testo + " ".repeat(spaziDestra);
        }
}
