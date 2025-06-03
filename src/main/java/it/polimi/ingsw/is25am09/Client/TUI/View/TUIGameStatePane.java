package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

public abstract class TUIGameStatePane {
    protected final GameTUI gameTUI;
    protected final GlobalInputHandler inputHandler;

    public TUIGameStatePane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        this.gameTUI = gameTUI;
        this.inputHandler = inputHandler;
    }

    public abstract String renderPane(int width, int height);
    public abstract void handleInput(String input);
    public abstract void updateState();

    public void processActivationMessage(String message) {
        // Default implementation
    }

    public void updateVisibilityForGameLevel(int gameLevel) {
        // Default implementation
    }

    public void updateCardParameters() {
        // Default implementation
    }

    public void handleParameterUpdate(String parameterName, Object value) {
        // Default implementation
    }

    public void handleModelUpdate(String key, Object value) {
        // Default implementation
    }

    public void disableLaunchButton(String message) {
        // Default implementation
    }

    public void showCardInfoForPile(int pileNumber, String description) {
        // Default implementation
    }

    public void updatePlanetOccupation() {
        // Default implementation
    }

    public void updateAllPopupViews() {
        // Default implementation
    }

    public void processShipErrorMessage(String errorMsg) {
        // Default implementation
    }

    protected String createCommandHelp(String... commands) {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_YELLOW).append("Commands: ").append(TUIColors.RESET);

        for (int i = 0; i < commands.length; i++) {
            if (i > 0) help.append(", ");
            help.append(TUIColors.BRIGHT_GREEN).append(commands[i]).append(TUIColors.RESET);
        }

        return help.toString();
    }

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