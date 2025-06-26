package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

/**
 * The type Tui drawing pane.
 */
public class TUIDrawingPane extends TUIGameStatePane {

    /**
     * Instantiates a new Tui drawing pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIDrawingPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create title section
        pane.append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("🎴 DRAWING PHASE 🎴", width))
                .append(TUIColors.RESET).append("\n\n");

        // Instructions section
        pane.append(renderInstructions(width)).append("\n\n");

        // Card placeholder section
        pane.append(renderCardPlaceholder(width)).append("\n\n");

        // Current turn status
        pane.append(renderTurnStatus(width)).append("\n\n");

        // Available actions section
        pane.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("AVAILABLE ACTIONS:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Current Actions", getActionsText(), width - 4));

        return pane.toString();
    }

    private String renderInstructions(int width) {
        StringBuilder instructions = new StringBuilder();

        instructions.append(TUIColors.BRIGHT_CYAN)
                .append(TUIUtils.centerText("🚀 PREPARE FOR SPACE ADVENTURE! 🚀", width))
                .append(TUIColors.RESET).append("\n\n");

        String[] instructionLines = {
                "It's time to draw your first adventure card!",
                "This card will determine what challenges await you in the depths of space.",
                "Each card presents unique obstacles and opportunities for cosmic credits.",
                "",
                "Ready to discover what the universe has in store for you?"
        };

        for (String line : instructionLines) {
            instructions.append(TUIColors.BRIGHT_WHITE)
                    .append(TUIUtils.centerText(line, width))
                    .append(TUIColors.RESET).append("\n");
        }

        return instructions.toString();
    }

    private String renderCardPlaceholder(int width) {
        StringBuilder cardArea = new StringBuilder();

        String[] cardLines = {
                "┌─────────────────────┐",
                "│                     │",
                "│         ???         │",
                "│                     │",
                "│    MYSTERY CARD     │",
                "│                     │",
                "│         ???         │",
                "│                     │",
                "└─────────────────────┘"
        };

        cardArea.append(TUIColors.GALAXY_PURPLE).append(TUIColors.BOLD);
        for (String line : cardLines) {
            cardArea.append(TUIUtils.centerText(line, width)).append("\n");
        }
        cardArea.append(TUIColors.RESET);

        // Add mystical effects
        cardArea.append("\n").append(TUIColors.BRIGHT_YELLOW)
                .append(TUIUtils.centerText("✨ ⭐ ✨ ⭐ ✨", width))
                .append(TUIColors.RESET);

        return cardArea.toString();
    }

    private String renderTurnStatus(int width) {
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();

        if (isCurrentPlayer) {
            return TUIColors.BRIGHT_GREEN + TUIColors.BOLD +
                    TUIUtils.centerText("🎯 IT'S YOUR TURN! 🎯", width) +
                    TUIColors.RESET + "\n" +
                    TUIColors.BRIGHT_WHITE +
                    TUIUtils.centerText("You can draw your card now!", width) +
                    TUIColors.RESET;
        } else {
            String currentPlayer = gameTUI.getCurrentPlayer();
            return TUIColors.BRIGHT_YELLOW +
                    TUIUtils.centerText("⏳ Waiting for " + currentPlayer + " to draw their card...", width) +
                    TUIColors.RESET + "\n" +
                    TUIColors.DIM +
                    TUIUtils.centerText("Please stand by for your turn.", width) +
                    TUIColors.RESET;
        }
    }

    private String getActionsText() {
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();

        if (isCurrentPlayer) {
            return "• 'draw' - Draw your first adventure card\n" +
                    "• 'card' - Draw your first adventure card (alternative command)";
        } else {
            return "• Waiting for your turn...\n" +
                    "• No actions available until it's your turn";
        }
    }

    @Override
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String command = input.trim().toLowerCase();

        // Check if it's the player's turn
        if (!gameTUI.isCurrentPlayer()) {
            gameTUI.showMessage("❌ It's not your turn! Wait for " + gameTUI.getCurrentPlayer() + " to play.",
                    TUIColors.BRIGHT_RED);
            return;
        }

        switch (command) {
            case "draw":
            case "card":
            case "drawcard":
            case "getcard":
                onDrawCard();
                break;
            case "help":
                showHelp();
                break;
            default:
                gameTUI.showMessage("❌ Unknown command. Type 'draw' to draw a card or 'help' for assistance.",
                        TUIColors.BRIGHT_YELLOW);
                break;
        }
    }

    private void onDrawCard() {
        // Visual feedback
        gameTUI.showMessage("🎴 Drawing your adventure card...", TUIColors.BRIGHT_CYAN);

        // Send the command to draw the first card
        gameTUI.processCommand("getFirstCard");

        // Additional visual feedback
        gameTUI.showMessage("✨ Card drawn! Prepare for adventure!", TUIColors.BRIGHT_GREEN);
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_CYAN).append("DRAWING PHASE HELP:\n").append(TUIColors.RESET);

        if (gameTUI.isCurrentPlayer()) {
            help.append("• 'draw' or 'card' - Draw your first adventure card\n");
            help.append("• This is the first step of your space journey!\n");
            help.append("• The card will determine your next challenge\n");
        } else {
            help.append("• Wait for your turn to draw a card\n");
            help.append("• Current player: ").append(gameTUI.getCurrentPlayer()).append("\n");
        }

        help.append("• Type any command to see available options");

        gameTUI.showMessage(help.toString(), TUIColors.BRIGHT_YELLOW);
    }

    @Override
    public void updateState() {
        // The pane will be re-rendered automatically, showing updated turn status
    }

    @Override
    public void updateAllPopupViews() {
        // No popup views in this pane
    }
}