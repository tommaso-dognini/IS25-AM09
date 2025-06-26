package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The type Tui ship checking pane.
 */
public class TUIShipCheckingPane extends TUIGameStatePane {
    private final TUIGameViewManager viewManager;
    private String currentErrorMessage = "";
    private List<Point> invalidPoints = new ArrayList<>();
    private boolean hasDisconnectedComponents = false;

    /**
     * Instantiates a new Tui ship checking pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIShipCheckingPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
        this.viewManager = new TUIGameViewManager(gameTUI);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create title section
        pane.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("🔧 SHIP INSPECTION PHASE 🔧", width))
                .append(TUIColors.RESET).append("\n\n");

        // Instructions section
        pane.append(renderInstructions(width)).append("\n\n");

        // Error messages section (if any)
        if (!currentErrorMessage.isEmpty()) {
            pane.append(renderErrorMessages(width)).append("\n\n");
        }

        // Ship board access section
        pane.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("SPACECRAFT INSPECTION:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Ship Board Access", getShipBoardText(), width - 4));
        pane.append("\n");

        // Manual removal section
        pane.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append("COMPONENT REMOVAL:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Manual Removal Commands", getManualRemovalText(), width - 4));
        pane.append("\n");

        // Status section
        pane.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("INSPECTION STATUS:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Current Status", getStatusText(), width - 4));

        return pane.toString();
    }

    private String renderInstructions(int width) {
        StringBuilder instructions = new StringBuilder();

        instructions.append(TUIColors.BRIGHT_WHITE)
                .append(TUIUtils.centerText("🛠️ Final spacecraft inspection before launch! 🛠️", width))
                .append(TUIColors.RESET).append("\n\n");

        String[] instructionLines = {
                "Your spacecraft must pass safety inspection before departure.",
                "Check for invalid components and structural integrity issues.",
                "Remove any components that violate construction rules.",
                "",
                "A safe ship is a successful ship - don't cut corners!"
        };

        for (String line : instructionLines) {
            if (!line.isEmpty()) {
                instructions.append(TUIColors.BRIGHT_CYAN)
                        .append(TUIUtils.centerText(line, width))
                        .append(TUIColors.RESET).append("\n");
            } else {
                instructions.append("\n");
            }
        }

        return instructions.toString();
    }

    private String renderErrorMessages(int width) {
        if (currentErrorMessage.isEmpty()) return "";

        StringBuilder errorSection = new StringBuilder();

        errorSection.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append("⚠️  STRUCTURAL VIOLATIONS DETECTED ⚠️").append(TUIColors.RESET).append("\n\n");

        // Parse error message and format it nicely
        String[] lines = currentErrorMessage.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            if (line.contains("Invalid components detected:")) {
                errorSection.append(TUIColors.BRIGHT_RED)
                        .append(TUIUtils.centerText("🚫 " + line + " 🚫", width))
                        .append(TUIColors.RESET).append("\n");
            } else if (line.startsWith("• At position")) {
                errorSection.append(TUIColors.BRIGHT_YELLOW)
                        .append(TUIUtils.centerText(line, width))
                        .append(TUIColors.RESET).append("\n");
            } else {
                errorSection.append(TUIColors.BRIGHT_WHITE)
                        .append(TUIUtils.centerText(line, width))
                        .append(TUIColors.RESET).append("\n");
            }
        }

        if (hasDisconnectedComponents) {
            errorSection.append("\n").append(TUIColors.BRIGHT_ORANGE).append(TUIColors.BOLD)
                    .append(TUIUtils.centerText("⚡ DISCONNECTED COMPONENTS WARNING ⚡", width))
                    .append(TUIColors.RESET).append("\n");
            errorSection.append(TUIColors.BRIGHT_WHITE)
                    .append(TUIUtils.centerText("Removing one disconnected component will remove all connected pieces!", width))
                    .append(TUIColors.RESET);
        }

        return errorSection.toString();
    }

    private String getShipBoardText() {
        return "• 'ship' - Inspect your spacecraft structure\n" +
                "• Review structural integrity and component placement";
    }

    private String getManualRemovalText() {
        return "• 'remove <x> <y>' - Remove component at coordinates\n" +
                "   Example: 'remove 2 3' - Remove component at (2,3)\n" +
                "• 'clear' - Clear current error highlights\n" +
                "• Use coordinates from error messages above";
    }

    private String getStatusText() {
        StringBuilder status = new StringBuilder();

        if (invalidPoints.isEmpty()) {
            status.append("✅ No structural violations detected\n");
            status.append("🚀 Your spacecraft appears ready for launch!");
        } else {
            status.append("❌ ").append(invalidPoints.size()).append(" structural violations found\n");
            status.append("🔧 Remove invalid components to proceed\n");
            if (hasDisconnectedComponents) {
                status.append("⚠️  Some components are disconnected from main ship");
            }
        }

        return status.toString();
    }

    @Override
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String[] parts = input.trim().toLowerCase().split("\\s+");
        String command = parts[0];

        try {
            switch (command) {
                case "ship":
                case "shipboard":
                case "inspect":
                    viewManager.showView("shipBoard");
                    break;

                case "remove":
                    if (parts.length >= 3) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        onRemoveComponent(x, y);
                    } else {
                        gameTUI.showMessage("Usage: remove <x> <y>\nExample: remove 2 3",
                                TUIColors.BRIGHT_YELLOW);
                    }
                    break;

                case "clear":
                    onClearErrors();
                    break;

                case "help":
                    showHelp();
                    break;

                default:
                    gameTUI.showMessage("❌ Unknown command. Type 'help' for available commands.",
                            TUIColors.BRIGHT_YELLOW);
                    break;
            }
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Please enter valid numbers.", TUIColors.BRIGHT_RED);
        } catch (Exception e) {
            gameTUI.showMessage("❌ Error executing command: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    private void onRemoveComponent(int x, int y) {
        // Send the remove command
        gameTUI.processCommand("removeComponent", x, y);

        // Show confirmation
        gameTUI.showMessage("🔧 Component at (" + x + "," + y + ") removed", TUIColors.BRIGHT_GREEN);

        // Clear error highlights since we're removing a component
        clearInvalidCells();

        // Update ship view if it's open
        viewManager.updateAllViews();
    }

    private void onClearErrors() {
        clearInvalidCells();
        gameTUI.showMessage("✅ Error highlights cleared", TUIColors.BRIGHT_GREEN);
    }

    private void clearInvalidCells() {
        currentErrorMessage = "";
        invalidPoints.clear();
        hasDisconnectedComponents = false;
    }

    @Override
    public void processShipErrorMessage(String errorMessage) {
        // Reset state
        hasDisconnectedComponents = false;
        clearInvalidCells();

        // Store the error message
        currentErrorMessage = errorMessage;

        // Extract coordinates using regex
        Pattern pattern = Pattern.compile("\\(([-]?\\d+),([-]?\\d+)\\)");
        Matcher matcher = pattern.matcher(errorMessage);

        StringBuilder messageBuilder = new StringBuilder("Invalid components detected:\n");

        while (matcher.find()) {
            int x = Integer.parseInt(matcher.group(1));
            int y = Integer.parseInt(matcher.group(2));

            // Check for disconnected components (negative coordinates)
            if (x < 0 || y < 0) {
                hasDisconnectedComponents = true;
            }

            invalidPoints.add(new Point(x, y));
            messageBuilder.append("• At position (").append(x).append(",").append(y).append(")\n");
        }

        // Add special message for disconnected components
        if (hasDisconnectedComponents) {
            messageBuilder.append("\nSome components are disconnected from the main ship. ");
            messageBuilder.append("Removing one disconnected component will automatically remove all connected pieces that are detached from the main ship.");
        }

        // Update the stored message
        if (!invalidPoints.isEmpty()) {
            currentErrorMessage = messageBuilder.toString();

            // Show immediate feedback
            gameTUI.showMessage("⚠️  Structural violations detected! Check the inspection panel.",
                    TUIColors.BRIGHT_RED);
        } else {
            currentErrorMessage = "";
        }
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_CYAN).append("SHIP CHECKING HELP:\n").append(TUIColors.RESET);
        help.append("\nOBJECTIVE:\n");
        help.append("Remove invalid components to pass spacecraft inspection.\n\n");

        help.append("INSPECTION COMMANDS:\n");
        help.append("• 'ship' - View your spacecraft for visual inspection\n");
        help.append("• 'remove <x> <y>' - Remove component at specific coordinates\n");
        help.append("• 'clear' - Clear current error highlights\n");

        help.append("\nERROR HANDLING:\n");
        help.append("• Red coordinates in error messages show problem locations\n");
        help.append("• Negative coordinates indicate disconnected components\n");
        help.append("• Removing disconnected parts removes entire detached sections\n");

        help.append("\nTIPS:\n");
        help.append("• Components must be properly connected to the ship\n");
        help.append("• Check connector types and orientations\n");
        help.append("• All ship parts must form a connected structure");

        gameTUI.showMessage(help.toString(), TUIColors.BRIGHT_YELLOW);
    }

    @Override
    public void updateState() {
        viewManager.updateAllViews();
    }

    @Override
    public void updateAllPopupViews() {
        viewManager.updateAllViews();
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            viewManager.updateAllViews();
        }
    }

    /**
     * The type Point.
     */
// Helper class for coordinates
    public static class Point {
        /**
         * The X.
         */
        public final int x;
        /**
         * The Y.
         */
        public final int y;

        /**
         * Instantiates a new Point.
         *
         * @param x the x
         * @param y the y
         */
        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "(" + x + "," + y + ")";
        }
    }
}