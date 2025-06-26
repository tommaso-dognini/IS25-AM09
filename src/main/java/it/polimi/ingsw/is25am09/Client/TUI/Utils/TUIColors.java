package it.polimi.ingsw.is25am09.Client.TUI.Utils;

/**
 * The type Tui colors.
 */
public class TUIColors {
    /**
     * The constant RESET.
     */
// Reset
    public static final String RESET = "\033[0m";

    /**
     * The constant BLACK.
     */
// Regular Colors
    public static final String BLACK = "\033[0;30m";
    /**
     * The constant RED.
     */
    public static final String RED = "\033[0;31m";
    /**
     * The constant GREEN.
     */
    public static final String GREEN = "\033[0;32m";
    /**
     * The constant YELLOW.
     */
    public static final String YELLOW = "\033[0;33m";
    /**
     * The constant BLUE.
     */
    public static final String BLUE = "\033[0;34m";
    /**
     * The constant PURPLE.
     */
    public static final String PURPLE = "\033[0;35m";
    /**
     * The constant CYAN.
     */
    public static final String CYAN = "\033[0;36m";
    /**
     * The constant WHITE.
     */
    public static final String WHITE = "\033[0;37m";

    /**
     * The constant BRIGHT_BLACK.
     */
// Bright Colors
    public static final String BRIGHT_BLACK = "\033[0;90m";
    /**
     * The constant BRIGHT_RED.
     */
    public static final String BRIGHT_RED = "\033[0;91m";
    /**
     * The constant BRIGHT_GREEN.
     */
    public static final String BRIGHT_GREEN = "\033[0;92m";
    /**
     * The constant BRIGHT_YELLOW.
     */
    public static final String BRIGHT_YELLOW = "\033[0;93m";
    /**
     * The constant BRIGHT_BLUE.
     */
    public static final String BRIGHT_BLUE = "\033[0;94m";
    /**
     * The constant BRIGHT_PURPLE.
     */
    public static final String BRIGHT_PURPLE = "\033[0;95m";
    /**
     * The constant BRIGHT_CYAN.
     */
    public static final String BRIGHT_CYAN = "\033[0;96m";
    /**
     * The constant BRIGHT_WHITE.
     */
    public static final String BRIGHT_WHITE = "\033[0;97m";

    /**
     * The constant BG_BLACK.
     */
// Background Colors
    public static final String BG_BLACK = "\033[40m";
    /**
     * The constant BG_RED.
     */
    public static final String BG_RED = "\033[41m";
    /**
     * The constant BG_GREEN.
     */
    public static final String BG_GREEN = "\033[42m";
    /**
     * The constant BG_YELLOW.
     */
    public static final String BG_YELLOW = "\033[43m";
    /**
     * The constant BG_BLUE.
     */
    public static final String BG_BLUE = "\033[44m";
    /**
     * The constant BG_PURPLE.
     */
    public static final String BG_PURPLE = "\033[45m";
    /**
     * The constant BG_CYAN.
     */
    public static final String BG_CYAN = "\033[46m";
    /**
     * The constant BG_WHITE.
     */
    public static final String BG_WHITE = "\033[47m";

    /**
     * The constant BOLD.
     */
// Text Styles
    public static final String BOLD = "\033[1m";
    /**
     * The constant DIM.
     */
    public static final String DIM = "\033[2m";
    /**
     * The constant ITALIC.
     */
    public static final String ITALIC = "\033[3m";
    /**
     * The constant UNDERLINE.
     */
    public static final String UNDERLINE = "\033[4m";
    /**
     * The constant BLINK.
     */
    public static final String BLINK = "\033[5m";
    /**
     * The constant REVERSE.
     */
    public static final String REVERSE = "\033[7m";
    /**
     * The constant STRIKETHROUGH.
     */
    public static final String STRIKETHROUGH = "\033[9m";

    /**
     * The constant CLEAR_SCREEN.
     */
// Cursor Control
    public static final String CLEAR_SCREEN = "\033[2J";
    /**
     * The constant CLEAR_LINE.
     */
    public static final String CLEAR_LINE = "\033[2K";
    /**
     * The constant CURSOR_HOME.
     */
    public static final String CURSOR_HOME = "\033[H";
    /**
     * The constant HIDE_CURSOR.
     */
    public static final String HIDE_CURSOR = "\033[?25l";
    /**
     * The constant SHOW_CURSOR.
     */
    public static final String SHOW_CURSOR = "\033[?25h";

    /**
     * The constant BOX_HORIZONTAL.
     */
// Box Drawing Characters
    public static final String BOX_HORIZONTAL = "─";
    /**
     * The constant BOX_VERTICAL.
     */
    public static final String BOX_VERTICAL = "│";
    /**
     * The constant BOX_TOP_LEFT.
     */
    public static final String BOX_TOP_LEFT = "┌";
    /**
     * The constant BOX_TOP_RIGHT.
     */
    public static final String BOX_TOP_RIGHT = "┐";
    /**
     * The constant BOX_BOTTOM_LEFT.
     */
    public static final String BOX_BOTTOM_LEFT = "└";
    /**
     * The constant BOX_BOTTOM_RIGHT.
     */
    public static final String BOX_BOTTOM_RIGHT = "┘";
    /**
     * The constant BOX_CROSS.
     */
    public static final String BOX_CROSS = "┼";
    /**
     * The constant BOX_T_DOWN.
     */
    public static final String BOX_T_DOWN = "┬";
    /**
     * The constant BOX_T_UP.
     */
    public static final String BOX_T_UP = "┴";
    /**
     * The constant BOX_T_RIGHT.
     */
    public static final String BOX_T_RIGHT = "├";
    /**
     * The constant BOX_T_LEFT.
     */
    public static final String BOX_T_LEFT = "┤";

    /**
     * The constant DOUBLE_HORIZONTAL.
     */
// Double Line Box Characters
    public static final String DOUBLE_HORIZONTAL = "═";
    /**
     * The constant DOUBLE_VERTICAL.
     */
    public static final String DOUBLE_VERTICAL = "║";
    /**
     * The constant DOUBLE_TOP_LEFT.
     */
    public static final String DOUBLE_TOP_LEFT = "╔";
    /**
     * The constant DOUBLE_TOP_RIGHT.
     */
    public static final String DOUBLE_TOP_RIGHT = "╗";
    /**
     * The constant DOUBLE_BOTTOM_LEFT.
     */
    public static final String DOUBLE_BOTTOM_LEFT = "╚";
    /**
     * The constant DOUBLE_BOTTOM_RIGHT.
     */
    public static final String DOUBLE_BOTTOM_RIGHT = "╝";

    /**
     * The constant GRADIENT_CHARS.
     */
// Gradient Characters (for space effects)
    public static final String[] GRADIENT_CHARS = {"░", "▒", "▓", "█"};
    /**
     * The constant STAR_CHARS.
     */
    public static final String[] STAR_CHARS = {"·", "•", "★", "✦", "✧", "✯"};

    /**
     * The constant SPACE_BLUE.
     */
// Game Theme Colors
    public static final String SPACE_BLUE = "\033[38;5;25m";
    /**
     * The constant GALAXY_PURPLE.
     */
    public static final String GALAXY_PURPLE = "\033[38;5;135m";
    /**
     * The constant COSMIC_CYAN.
     */
    public static final String COSMIC_CYAN = "\033[38;5;51m";
    /**
     * The constant STELLAR_YELLOW.
     */
    public static final String STELLAR_YELLOW = "\033[38;5;226m";
    /**
     * The constant NEBULA_PINK.
     */
    public static final String NEBULA_PINK = "\033[38;5;205m";
    /**
     * The constant ASTEROID_GRAY.
     */
    public static final String ASTEROID_GRAY = "\033[38;5;244m";

    /**
     * The constant BRIGHT_GOLD.
     */
    public static final String BRIGHT_GOLD = "\033[38;5;220m";
    /**
     * The constant DARK_GOLD.
     */
    public static final String DARK_GOLD = "\033[38;5;178m";
    /**
     * The constant SILVER.
     */
    public static final String SILVER = "\033[38;5;250m";
    /**
     * The constant BRIGHT_ORANGE.
     */
    public static final String BRIGHT_ORANGE = "\033[38;5;208m";

    /**
     * The constant BOX_LIGHT_HORIZONTAL.
     */
    public static final String BOX_LIGHT_HORIZONTAL = "─";
    /**
     * The constant BOX_HEAVY_HORIZONTAL.
     */
    public static final String BOX_HEAVY_HORIZONTAL = "━";
    /**
     * The constant BOX_DOTTED_HORIZONTAL.
     */
    public static final String BOX_DOTTED_HORIZONTAL = "┅";

    /**
     * Move cursor string.
     *
     * @param row the row
     * @param col the col
     * @return the string
     */
    public static String moveCursor(int row, int col) {
        return String.format("\033[%d;%dH", row, col);
    }

    /**
     * Rgb string.
     *
     * @param r the r
     * @param g the g
     * @param b the b
     * @return the string
     */
    public static String rgb(int r, int g, int b) {
        return String.format("\033[38;2;%d;%d;%dm", r, g, b);
    }

    /**
     * Bg rgb string.
     *
     * @param r the r
     * @param g the g
     * @param b the b
     * @return the string
     */
    public static String bgRgb(int r, int g, int b) {
        return String.format("\033[48;2;%d;%d;%dm", r, g, b);
    }
}