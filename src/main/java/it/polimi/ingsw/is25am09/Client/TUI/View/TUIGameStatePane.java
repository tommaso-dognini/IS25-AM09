package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

/**
 * The type Tui game state pane.
 */
public abstract class TUIGameStatePane {
    /**
     * The Game tui.
     */
    protected final GameTUI gameTUI;
    /**
     * The Input handler.
     */
    protected final GlobalInputHandler inputHandler;

    /**
     * Instantiates a new Tui game state pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIGameStatePane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        this.gameTUI = gameTUI;
        this.inputHandler = inputHandler;
    }

    /**
     * Render pane string.
     *
     * @param width  the width
     * @param height the height
     * @return the string
     */
    public abstract String renderPane(int width, int height);

    /**
     * Handle input.
     *
     * @param input the input
     */
    public abstract void handleInput(String input);

    /**
     * Update state.
     */
    public abstract void updateState();

    /**
     * Process activation message.
     *
     * @param message the message
     */
    public void processActivationMessage(String message) {
        // Default implementation
    }

    /**
     * Update visibility for game level.
     *
     * @param gameLevel the game level
     */
    public void updateVisibilityForGameLevel(int gameLevel) {
        // Default implementation
    }

    /**
     * Update card parameters.
     */
    public void updateCardParameters() {
        // Default implementation
    }

    /**
     * Handle parameter update.
     *
     * @param parameterName the parameter name
     * @param value         the value
     */
    public void handleParameterUpdate(String parameterName, Object value) {
        // Default implementation
    }

    /**
     * Handle model update.
     *
     * @param key   the key
     * @param value the value
     */
    public void handleModelUpdate(String key, Object value) {
        // Default implementation
    }

    /**
     * Disable launch button.
     *
     * @param message the message
     */
    public void disableLaunchButton(String message) {
        // Default implementation
    }

    /**
     * Show card info for pile.
     *
     * @param pileNumber  the pile number
     * @param description the description
     */
    public void showCardInfoForPile(int pileNumber, String description) {
        // Default implementation
    }

    /**
     * Update planet occupation.
     */
    public void updatePlanetOccupation() {
        // Default implementation
    }

    /**
     * Update all popup views.
     */
    public void updateAllPopupViews() {
        // Default implementation
    }

    /**
     * Process ship error message.
     *
     * @param errorMsg the error msg
     */
    public void processShipErrorMessage(String errorMsg) {
        // Default implementation
    }

    /**
     * Create command help string.
     *
     * @param commands the commands
     * @return the string
     */
    protected String createCommandHelp(String... commands) {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_YELLOW).append("Commands: ").append(TUIColors.RESET);

        for (int i = 0; i < commands.length; i++) {
            if (i > 0) help.append(", ");
            help.append(TUIColors.BRIGHT_GREEN).append(commands[i]).append(TUIColors.RESET);
        }

        return help.toString();
    }

    /**
     * Create info box string.
     *
     * @param title   the title
     * @param content the content
     * @param width   the width
     * @return the string
     */
    protected String createInfoBox(String title, String content, int width) {
        StringBuilder box = new StringBuilder();

        box.append(TUIColors.BRIGHT_CYAN)
                .append(TUIColors.BOX_TOP_LEFT)
                .append(TUIColors.BOX_HORIZONTAL.repeat(width - 2))
                .append(TUIColors.BOX_TOP_RIGHT)
                .append(TUIColors.RESET).append("\n");

        box.append(TUIColors.BOX_VERTICAL).append(" ")
                .append(TUIColors.BOLD).append(title).append(TUIColors.RESET);

        int remaining = width - 4 - title.length();
        box.append(" ".repeat(Math.max(0, remaining)))
                .append(" ").append(TUIColors.BOX_VERTICAL).append("\n");

        box.append(TUIColors.BOX_T_RIGHT)
                .append(TUIColors.BOX_HORIZONTAL.repeat(width - 2))
                .append(TUIColors.BOX_T_LEFT).append("\n");

        // Content lines
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.length() > width - 4) {
                // Word wrap
                String[] words = line.split(" ");
                StringBuilder currentLine = new StringBuilder();

                for (String word : words) {
                    if (currentLine.length() + word.length() + 1 <= width - 4) {
                        if (currentLine.length() > 0) currentLine.append(" ");
                        currentLine.append(word);
                    } else {
                        // Output current line
                        box.append(TUIColors.BOX_VERTICAL).append(" ")
                                .append(currentLine.toString());
                        remaining = width - 4 - currentLine.length();
                        box.append(" ".repeat(Math.max(0, remaining)))
                                .append(" ").append(TUIColors.BOX_VERTICAL).append("\n");

                        currentLine = new StringBuilder(word);
                    }
                }

                if (currentLine.length() > 0) {
                    box.append(TUIColors.BOX_VERTICAL).append(" ")
                            .append(currentLine.toString());
                    remaining = width - 4 - currentLine.length();
                    box.append(" ".repeat(Math.max(0, remaining)))
                            .append(" ").append(TUIColors.BOX_VERTICAL).append("\n");
                }
            } else {
                box.append(TUIColors.BOX_VERTICAL).append(" ")
                        .append(TUIUtils.padRight(line, width - 4))
                        .append(" ").append(TUIColors.BOX_VERTICAL).append("\n");
            }
        }

        box.append(TUIColors.BRIGHT_CYAN)
                .append(TUIColors.BOX_BOTTOM_LEFT)
                .append(TUIColors.BOX_HORIZONTAL.repeat(width - 2))
                .append(TUIColors.BOX_BOTTOM_RIGHT)
                .append(TUIColors.RESET);

        return box.toString();
    }
}