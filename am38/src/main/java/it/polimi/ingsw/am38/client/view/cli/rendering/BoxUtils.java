package it.polimi.ingsw.am38.client.view.cli.rendering;

import java.util.List;

public class BoxUtils {

    public static void printHorizontalBoxes(List<String[]> data) {

        int maxDataRows = 0;
        int[] boxWidths = new int[data.size()];

        // Compute the maximum box height and the width of each box.
        for (int i = 0; i < data.size(); i++) {
            maxDataRows = Math.max(maxDataRows, data.get(i).length);

            int maxTextLength = 0;
            for (String row : data.get(i)) {
                maxTextLength = Math.max(maxTextLength, row.length());
            }

            boxWidths[i] = maxTextLength;
        }

        // Print each row, including top and bottom borders.
        for (int r = 0; r < maxDataRows + 2; r++) {
            StringBuilder fullRow = new StringBuilder();

            for (int p = 0; p < data.size(); p++) {
                String[] boxData = data.get(p);
                int width = boxWidths[p];

                if (r == 0 || r == maxDataRows + 1) {
                    // Draw top or bottom border.
                    fullRow.append(generateBorder(width + 4));
                } else {
                    // Draw box content.
                    int dataRowIndex = r - 1;
                    String text = dataRowIndex < boxData.length ? boxData[dataRowIndex] : "";

                    fullRow.append("| ")
                            .append(centerText(text, width))
                            .append(" |");
                }

                if (p < data.size() - 1) {
                    fullRow.append("    ");
                }
            }

            System.out.println(fullRow);
        }
    }

    private static String generateBorder(int length) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            sb.append(i % 2 == 0 ? "+" : "-");
        }

        // Ensures the border ends with '+'.
        if (sb.charAt(sb.length() - 1) == '-') {
            sb.setCharAt(sb.length() - 1, '+');
        }

        return sb.toString();
    }

    private static String centerText(String text, int width) {
        int totalSpaces = width - text.length();
        int leftSpaces = totalSpaces / 2;
        int rightSpaces = totalSpaces - leftSpaces;

        return " ".repeat(leftSpaces) + text + " ".repeat(rightSpaces);
    }
}