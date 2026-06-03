package it.polimi.ingsw.am38.view.cli.rendering;
import java.util.List;

public class BoxUtils {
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
                System.out.println(rigaOrizzontaleCompleta);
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
