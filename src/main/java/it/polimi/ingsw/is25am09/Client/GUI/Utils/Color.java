package it.polimi.ingsw.is25am09.Client.GUI.Utils;

/**
 * The enum Color.
 */
public enum Color {
    /**
     * The Reset.
     */
// Color end string, color reset
    RESET("\033[0m"),

    /**
     * The Black.
     */
// Regular Colors. Normal color, no bold, background color etc.
    BLACK("\033[0;30m"),    // BLACK
    /**
     * Red color.
     */
    RED("\033[0;31m"),      // RED
    /**
     * Green color.
     */
    GREEN("\033[0;32m"),    // GREEN
    /**
     * Yellow color.
     */
    YELLOW("\033[0;33m"),   // YELLOW
    /**
     * Blue color.
     */
    BLUE("\033[0;34m"),     // BLUE
    /**
     * Magenta color.
     */
    MAGENTA("\033[0;35m"),  // MAGENTA
    /**
     * Cyan color.
     */
    CYAN("\033[0;36m"),     // CYAN
    /**
     * White color.
     */
    WHITE("\033[0;37m"),    // WHITE

    /**
     * Black bold color.
     */
// Bold
    BLACK_BOLD("\033[1;30m"),   // BLACK
    /**
     * Red bold color.
     */
    RED_BOLD("\033[1;31m"),     // RED
    /**
     * Green bold color.
     */
    GREEN_BOLD("\033[1;32m"),   // GREEN
    /**
     * Yellow bold color.
     */
    YELLOW_BOLD("\033[1;33m"),  // YELLOW
    /**
     * Blue bold color.
     */
    BLUE_BOLD("\033[1;34m"),    // BLUE
    /**
     * Magenta bold color.
     */
    MAGENTA_BOLD("\033[1;35m"), // MAGENTA
    /**
     * Cyan bold color.
     */
    CYAN_BOLD("\033[1;36m"),    // CYAN
    /**
     * White bold color.
     */
    WHITE_BOLD("\033[1;37m"),   // WHITE

    /**
     * Black underlined color.
     */
// Underline
    BLACK_UNDERLINED("\033[4;30m"),     // BLACK
    /**
     * Red underlined color.
     */
    RED_UNDERLINED("\033[4;31m"),       // RED
    /**
     * Green underlined color.
     */
    GREEN_UNDERLINED("\033[4;32m"),     // GREEN
    /**
     * Yellow underlined color.
     */
    YELLOW_UNDERLINED("\033[4;33m"),    // YELLOW
    /**
     * Blue underlined color.
     */
    BLUE_UNDERLINED("\033[4;34m"),      // BLUE
    /**
     * Magenta underlined color.
     */
    MAGENTA_UNDERLINED("\033[4;35m"),   // MAGENTA
    /**
     * Cyan underlined color.
     */
    CYAN_UNDERLINED("\033[4;36m"),      // CYAN
    /**
     * White underlined color.
     */
    WHITE_UNDERLINED("\033[4;37m"),     // WHITE

    /**
     * Black background color.
     */
// Background
    BLACK_BACKGROUND("\033[40m"),   // BLACK
    /**
     * Red background color.
     */
    RED_BACKGROUND("\033[41m"),     // RED
    /**
     * Green background color.
     */
    GREEN_BACKGROUND("\033[42m"),   // GREEN
    /**
     * Yellow background color.
     */
    YELLOW_BACKGROUND("\033[43m"),  // YELLOW
    /**
     * Blue background color.
     */
    BLUE_BACKGROUND("\033[44m"),    // BLUE
    /**
     * Magenta background color.
     */
    MAGENTA_BACKGROUND("\033[45m"), // MAGENTA
    /**
     * Cyan background color.
     */
    CYAN_BACKGROUND("\033[46m"),    // CYAN
    /**
     * White background color.
     */
    WHITE_BACKGROUND("\033[47m"),   // WHITE

    /**
     * The Black bright.
     */
// High Intensity
    BLACK_BRIGHT("\033[0;90m"),     // BLACK
    /**
     * Red bright color.
     */
    RED_BRIGHT("\033[0;91m"),       // RED
    /**
     * Green bright color.
     */
    GREEN_BRIGHT("\033[0;92m"),     // GREEN
    /**
     * Yellow bright color.
     */
    YELLOW_BRIGHT("\033[0;93m"),    // YELLOW
    /**
     * Blue bright color.
     */
    BLUE_BRIGHT("\033[0;94m"),      // BLUE
    /**
     * Magenta bright color.
     */
    MAGENTA_BRIGHT("\033[0;95m"),   // MAGENTA
    /**
     * Cyan bright color.
     */
    CYAN_BRIGHT("\033[0;96m"),      // CYAN
    /**
     * White bright color.
     */
    WHITE_BRIGHT("\033[0;97m"),     // WHITE

    /**
     * The Black bold bright.
     */
// Bold High Intensity
    BLACK_BOLD_BRIGHT("\033[1;90m"),    // BLACK
    /**
     * Red bold bright color.
     */
    RED_BOLD_BRIGHT("\033[1;91m"),      // RED
    /**
     * Green bold bright color.
     */
    GREEN_BOLD_BRIGHT("\033[1;92m"),    // GREEN
    /**
     * Yellow bold bright color.
     */
    YELLOW_BOLD_BRIGHT("\033[1;93m"),   // YELLOW
    /**
     * Blue bold bright color.
     */
    BLUE_BOLD_BRIGHT("\033[1;94m"),     // BLUE
    /**
     * Magenta bold bright color.
     */
    MAGENTA_BOLD_BRIGHT("\033[1;95m"),  // MAGENTA
    /**
     * Cyan bold bright color.
     */
    CYAN_BOLD_BRIGHT("\033[1;96m"),     // CYAN
    /**
     * White bold bright color.
     */
    WHITE_BOLD_BRIGHT("\033[1;97m"),    // WHITE

    /**
     * The Black background bright.
     */
// High Intensity backgrounds
    BLACK_BACKGROUND_BRIGHT("\033[0;100m"),     // BLACK
    /**
     * Red background bright color.
     */
    RED_BACKGROUND_BRIGHT("\033[0;101m"),       // RED
    /**
     * Green background bright color.
     */
    GREEN_BACKGROUND_BRIGHT("\033[0;102m"),     // GREEN
    /**
     * Yellow background bright color.
     */
    YELLOW_BACKGROUND_BRIGHT("\033[0;103m"),    // YELLOW
    /**
     * Blue background bright color.
     */
    BLUE_BACKGROUND_BRIGHT("\033[0;104m"),      // BLUE
    /**
     * Magenta background bright color.
     */
    MAGENTA_BACKGROUND_BRIGHT("\033[0;105m"),   // MAGENTA
    /**
     * Cyan background bright color.
     */
    CYAN_BACKGROUND_BRIGHT("\033[0;106m"),      // CYAN
    /**
     * White background bright color.
     */
    WHITE_BACKGROUND_BRIGHT("\033[0;107m");     // WHITE

    private final String code;

    Color(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return code;
    }
}