package it.polimi.ingsw.is25am09.Client.TUI.Utils;

public class TUIColors {
    // Reset
    public static final String RESET = "\033[0m";

    // Regular Colors
    public static final String BLACK = "\033[0;30m";
    public static final String RED = "\033[0;31m";
    public static final String GREEN = "\033[0;32m";
    public static final String YELLOW = "\033[0;33m";
    public static final String BLUE = "\033[0;34m";
    public static final String PURPLE = "\033[0;35m";
    public static final String CYAN = "\033[0;36m";
    public static final String WHITE = "\033[0;37m";

    // Bright Colors
    public static final String BRIGHT_BLACK = "\033[0;90m";
    public static final String BRIGHT_RED = "\033[0;91m";
    public static final String BRIGHT_GREEN = "\033[0;92m";
    public static final String BRIGHT_YELLOW = "\033[0;93m";
    public static final String BRIGHT_BLUE = "\033[0;94m";
    public static final String BRIGHT_PURPLE = "\033[0;95m";
    public static final String BRIGHT_CYAN = "\033[0;96m";
    public static final String BRIGHT_WHITE = "\033[0;97m";

    // Background Colors
    public static final String BG_BLACK = "\033[40m";
    public static final String BG_RED = "\033[41m";
    public static final String BG_GREEN = "\033[42m";
    public static final String BG_YELLOW = "\033[43m";
    public static final String BG_BLUE = "\033[44m";
    public static final String BG_PURPLE = "\033[45m";
    public static final String BG_CYAN = "\033[46m";
    public static final String BG_WHITE = "\033[47m";

    // Text Styles
    public static final String BOLD = "\033[1m";
    public static final String DIM = "\033[2m";
    public static final String ITALIC = "\033[3m";
    public static final String UNDERLINE = "\033[4m";
    public static final String BLINK = "\033[5m";
    public static final String REVERSE = "\033[7m";
    public static final String STRIKETHROUGH = "\033[9m";

    // Cursor Control
    public static final String CLEAR_SCREEN = "\033[2J";
    public static final String CLEAR_LINE = "\033[2K";
    public static final String CURSOR_HOME = "\033[H";
    public static final String HIDE_CURSOR = "\033[?25l";
    public static final String SHOW_CURSOR = "\033[?25h";

    // Box Drawing Characters
    public static final String BOX_HORIZONTAL = "─";
    public static final String BOX_VERTICAL = "│";
    public static final String BOX_TOP_LEFT = "┌";
    public static final String BOX_TOP_RIGHT = "┐";
    public static final String BOX_BOTTOM_LEFT = "└";
    public static final String BOX_BOTTOM_RIGHT = "┘";
    public static final String BOX_CROSS = "┼";
    public static final String BOX_T_DOWN = "┬";
    public static final String BOX_T_UP = "┴";
    public static final String BOX_T_RIGHT = "├";
    public static final String BOX_T_LEFT = "┤";

    // Double Line Box Characters
    public static final String DOUBLE_HORIZONTAL = "═";
    public static final String DOUBLE_VERTICAL = "║";
    public static final String DOUBLE_TOP_LEFT = "╔";
    public static final String DOUBLE_TOP_RIGHT = "╗";
    public static final String DOUBLE_BOTTOM_LEFT = "╚";
    public static final String DOUBLE_BOTTOM_RIGHT = "╝";

    // Gradient Characters (for space effects)
    public static final String[] GRADIENT_CHARS = {"░", "▒", "▓", "█"};
    public static final String[] STAR_CHARS = {"·", "•", "★", "✦", "✧", "✯"};

    // Game Theme Colors
    public static final String SPACE_BLUE = "\033[38;5;25m";
    public static final String GALAXY_PURPLE = "\033[38;5;135m";
    public static final String COSMIC_CYAN = "\033[38;5;51m";
    public static final String STELLAR_YELLOW = "\033[38;5;226m";
    public static final String NEBULA_PINK = "\033[38;5;205m";
    public static final String ASTEROID_GRAY = "\033[38;5;244m";

    public static final String BRIGHT_GOLD = "\033[38;5;220m";
    public static final String DARK_GOLD = "\033[38;5;178m";
    public static final String SILVER = "\033[38;5;250m";
    public static final String BRIGHT_ORANGE = "\033[38;5;208m";

    public static final String BOX_LIGHT_HORIZONTAL = "─";
    public static final String BOX_HEAVY_HORIZONTAL = "━";
    public static final String BOX_DOTTED_HORIZONTAL = "┅";

    public static String moveCursor(int row, int col) {
        return String.format("\033[%d;%dH", row, col);
    }

    public static String rgb(int r, int g, int b) {
        return String.format("\033[38;2;%d;%d;%dm", r, g, b);
    }

    public static String bgRgb(int r, int g, int b) {
        return String.format("\033[48;2;%d;%d;%dm", r, g, b);
    }
}