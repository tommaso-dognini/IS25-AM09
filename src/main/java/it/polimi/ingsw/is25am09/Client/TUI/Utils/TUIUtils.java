package it.polimi.ingsw.is25am09.Client.TUI.Utils;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The type Tui utils.
 */
public class TUIUtils {
    private static final Random random = new Random();

    /**
     * Clear screen.
     */
    public static void clearScreen() {
        System.out.print(TUIColors.CLEAR_SCREEN + TUIColors.CURSOR_HOME);
        System.out.flush();
    }

    /**
     * Hide cursor.
     */
    public static void hideCursor() {
        System.out.print(TUIColors.HIDE_CURSOR);
        System.out.flush();
    }

    /**
     * Show cursor.
     */
    public static void showCursor() {
        System.out.print(TUIColors.SHOW_CURSOR);
        System.out.flush();
    }

    /**
     * Move to.
     *
     * @param row the row
     * @param col the col
     */
    public static void moveTo(int row, int col) {
        System.out.print(TUIColors.moveCursor(row, col));
        System.out.flush();
    }

    /**
     * Center text string.
     *
     * @param text  the text
     * @param width the width
     * @return the string
     */
    public static String centerText(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }

    /**
     * Pad right string.
     *
     * @param text  the text
     * @param width the width
     * @return the string
     */
    public static String padRight(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        return text + " ".repeat(width - text.length());
    }

    /**
     * Pad left string.
     *
     * @param text  the text
     * @param width the width
     * @return the string
     */
    public static String padLeft(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        return " ".repeat(width - text.length()) + text;
    }

    /**
     * Create box string.
     *
     * @param width  the width
     * @param height the height
     * @param title  the title
     * @return the string
     */
    public static String createBox(int width, int height, String title) {
        StringBuilder box = new StringBuilder();

        // Top border with title
        box.append(TUIColors.BOX_TOP_LEFT);
        if (title != null && !title.isEmpty()) {
            int titleSpace = width - 4; // Account for corners and spaces
            String truncatedTitle = title.length() > titleSpace ? title.substring(0, titleSpace) : title;
            int titlePadding = (titleSpace - truncatedTitle.length()) / 2;

            box.append(TUIColors.BOX_HORIZONTAL.repeat(titlePadding));
            box.append(" ").append(truncatedTitle).append(" ");
            box.append(TUIColors.BOX_HORIZONTAL.repeat(titleSpace - truncatedTitle.length() - titlePadding));
        } else {
            box.append(TUIColors.BOX_HORIZONTAL.repeat(width - 2));
        }
        box.append(TUIColors.BOX_TOP_RIGHT).append("\n");

        // Middle rows
        for (int i = 0; i < height - 2; i++) {
            box.append(TUIColors.BOX_VERTICAL);
            box.append(" ".repeat(width - 2));
            box.append(TUIColors.BOX_VERTICAL).append("\n");
        }

        // Bottom border
        box.append(TUIColors.BOX_BOTTOM_LEFT);
        box.append(TUIColors.BOX_HORIZONTAL.repeat(width - 2));
        box.append(TUIColors.BOX_BOTTOM_RIGHT);

        return box.toString();
    }

    /**
     * Create double box string.
     *
     * @param width  the width
     * @param height the height
     * @param title  the title
     * @return the string
     */
    public static String createDoubleBox(int width, int height, String title) {
        StringBuilder box = new StringBuilder();

        // Top border with title
        box.append(TUIColors.DOUBLE_TOP_LEFT);
        if (title != null && !title.isEmpty()) {
            int titleSpace = width - 4;
            String truncatedTitle = title.length() > titleSpace ? title.substring(0, titleSpace) : title;
            int titlePadding = (titleSpace - truncatedTitle.length()) / 2;

            box.append(TUIColors.DOUBLE_HORIZONTAL.repeat(titlePadding));
            box.append(" ").append(truncatedTitle).append(" ");
            box.append(TUIColors.DOUBLE_HORIZONTAL.repeat(titleSpace - truncatedTitle.length() - titlePadding));
        } else {
            box.append(TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2));
        }
        box.append(TUIColors.DOUBLE_TOP_RIGHT).append("\n");

        // Middle rows
        for (int i = 0; i < height - 2; i++) {
            box.append(TUIColors.DOUBLE_VERTICAL);
            box.append(" ".repeat(width - 2));
            box.append(TUIColors.DOUBLE_VERTICAL).append("\n");
        }

        // Bottom border
        box.append(TUIColors.DOUBLE_BOTTOM_LEFT);
        box.append(TUIColors.DOUBLE_HORIZONTAL.repeat(width - 2));
        box.append(TUIColors.DOUBLE_BOTTOM_RIGHT);

        return box.toString();
    }

    /**
     * Gets random star.
     *
     * @return the random star
     */
    public static String getRandomStar() {
        return TUIColors.STAR_CHARS[random.nextInt(TUIColors.STAR_CHARS.length)];
    }

    /**
     * Gets random gradient.
     *
     * @return the random gradient
     */
    public static String getRandomGradient() {
        return TUIColors.GRADIENT_CHARS[random.nextInt(TUIColors.GRADIENT_CHARS.length)];
    }

    /**
     * Colorize text string.
     *
     * @param text  the text
     * @param color the color
     * @return the string
     */
    public static String colorizeText(String text, String color) {
        return color + text + TUIColors.RESET;
    }

    /**
     * Sleep.
     *
     * @param milliseconds the milliseconds
     */
    public static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Create progress bar string.
     *
     * @param current the current
     * @param max     the max
     * @param width   the width
     * @return the string
     */
    public static String createProgressBar(int current, int max, int width) {
        int filled = (int) ((double) current / max * width);
        return TUIColors.BRIGHT_GREEN + "█".repeat(filled) +
                TUIColors.BRIGHT_BLACK + "░".repeat(width - filled) +
                TUIColors.RESET;
    }

    /**
     * Create space background string.
     *
     * @param width  the width
     * @param height the height
     * @return the string
     */
    public static String createSpaceBackground(int width, int height) {
        StringBuilder background = new StringBuilder();
        Random rand = ThreadLocalRandom.current();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (rand.nextInt(50) == 0) { // Stars
                    background.append(TUIColors.BRIGHT_WHITE).append("·").append(TUIColors.RESET);
                } else if (rand.nextInt(100) == 0) { // Bright stars
                    background.append(TUIColors.STELLAR_YELLOW).append("★").append(TUIColors.RESET);
                } else if (rand.nextInt(200) == 0) { // Nebula
                    background.append(TUIColors.NEBULA_PINK).append("▒").append(TUIColors.RESET);
                } else {
                    background.append(" ");
                }
            }
            if (y < height - 1) background.append("\n");
        }

        return background.toString();
    }

    /**
     * Pad center string.
     *
     * @param text  the text
     * @param width the width
     * @return the string
     */
    public static String padCenter(String text, int width) {
        if (text.length() >= width) {
            return text.substring(0, width);
        }
        int totalPadding = width - text.length();
        int leftPadding = totalPadding / 2;
        int rightPadding = totalPadding - leftPadding;
        return " ".repeat(leftPadding) + text + " ".repeat(rightPadding);
    }

    /**
     * Truncate text string.
     *
     * @param text      the text
     * @param maxLength the max length
     * @return the string
     */
    public static String truncateText(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Wrap text string.
     *
     * @param text  the text
     * @param width the width
     * @return the string
     */
    public static String wrapText(String text, int width) {
        if (text == null || text.length() <= width) {
            return text;
        }

        StringBuilder wrapped = new StringBuilder();
        String[] words = text.split(" ");
        int currentLineLength = 0;

        for (String word : words) {
            if (currentLineLength + word.length() + 1 > width) {
                if (wrapped.length() > 0) {
                    wrapped.append("\n");
                }
                wrapped.append(word);
                currentLineLength = word.length();
            } else {
                if (wrapped.length() > 0 && currentLineLength > 0) {
                    wrapped.append(" ");
                    currentLineLength++;
                }
                wrapped.append(word);
                currentLineLength += word.length();
            }
        }

        return wrapped.toString();
    }
}
