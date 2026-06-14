package it.polimi.ingsw.am38.client.view.cli.rendering;

import java.util.List;

/**
 * Provides utility methods for printing text boxes in the CLI.
 * <p>
 * This class is used to render multiple boxes horizontally, centering the text
 * inside each box and drawing simple ASCII borders around the content.
 */
public class BoxUtils {

    /**
     * Prints a list of boxes arranged horizontally.
     * <p>
     * Each element of {@code data} represents a single box, while each string
     * inside the array represents one row of text inside that box. Boxes may
     * have different heights and widths.
     *
     * @param data the list of box contents to print
     */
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

    /**
     * Generates an ASCII border with the given length.
     * <p>
     * The border alternates between {@code +} and {@code -} characters and is
     * adjusted so that it always ends with {@code +}.
     *
     * @param length the length of the border to generate
     * @return the generated border
     */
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

    /**
     * Centers the given text within a field of the specified width.
     *
     * @param text the text to center
     * @param width the target width
     * @return the centered text padded with spaces
     */
    private static String centerText(String text, int width) {
        int totalSpaces = width - text.length();
        int leftSpaces = totalSpaces / 2;
        int rightSpaces = totalSpaces - leftSpaces;

        return " ".repeat(leftSpaces) + text + " ".repeat(rightSpaces);
    }
}