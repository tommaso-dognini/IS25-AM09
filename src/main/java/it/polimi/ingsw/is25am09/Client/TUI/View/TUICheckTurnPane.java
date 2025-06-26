package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

/**
 * The type Tui check turn pane.
 */
public class TUICheckTurnPane extends TUIGameStatePane {

    /**
     * Instantiates a new Tui check turn pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUICheckTurnPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create animated title section
        pane.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("🛸 UPDATING MISSION STATUS 🛸", width))
                .append(TUIColors.RESET).append("\n\n");

        // Create status box
        pane.append(createStatusBox(width)).append("\n\n");

        // Loading animation simulation
        pane.append(TUIColors.BRIGHT_YELLOW)
                .append(TUIUtils.centerText("⚡ Synchronizing with Space Station...", width))
                .append(TUIColors.RESET).append("\n");

        // Progress bar simulation
        String progressBar = TUIUtils.createProgressBar(2, 3, width - 20);
        pane.append(TUIUtils.centerText(progressBar, width)).append("\n\n");

        // Instructions
        pane.append(TUIColors.BRIGHT_WHITE)
                .append(TUIUtils.centerText("Please stand by while the mission status is updated...", width))
                .append(TUIColors.RESET).append("\n");

        pane.append(TUIColors.DIM)
                .append(TUIUtils.centerText("This process is automatic and will complete shortly.", width))
                .append(TUIColors.RESET);

        return pane.toString();
    }

    private String createStatusBox(int width) {
        StringBuilder box = new StringBuilder();

        String[] messages = {
                "📡 Connecting to galactic network...",
                "🔄 Processing player actions...",
                "📊 Calculating turn results...",
                "✅ Mission status synchronized!"
        };

        int boxWidth = Math.min(width - 4, 60);

        box.append(TUIUtils.centerText(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(boxWidth - 2) +
                TUIColors.BOX_TOP_RIGHT, width)).append("\n");

        for (String message : messages) {
            String paddedMessage = TUIUtils.padCenter(message, boxWidth - 4);
            box.append(TUIUtils.centerText(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.BRIGHT_GREEN + paddedMessage + TUIColors.RESET +
                    " " + TUIColors.BOX_VERTICAL, width)).append("\n");
        }

        box.append(TUIUtils.centerText(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(boxWidth - 2) +
                TUIColors.BOX_BOTTOM_RIGHT, width));

        return box.toString();
    }

    @Override
    public void handleInput(String input) {
        // This pane is purely visual - no input handling needed
        // The game will automatically transition when ready
    }

    @Override
    public void updateState() {
        // No state updates needed - this is a transition pane
    }

    @Override
    public void updateAllPopupViews() {
        // No popup views in this pane
    }
}