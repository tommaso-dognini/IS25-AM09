package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.Map;

/**
 * The type Tui inhabitants placing pane.
 */
public class TUIInhabitantsPlacingPane extends TUIGameStatePane {
    private final TUIGameViewManager viewManager;

    /**
     * Instantiates a new Tui inhabitants placing pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIInhabitantsPlacingPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
        this.viewManager = new TUIGameViewManager(gameTUI);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create title section
        pane.append(TUIColors.GALAXY_PURPLE).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("👥 CREW PLACEMENT PHASE 👥", width))
                .append(TUIColors.RESET).append("\n\n");

        // Instructions section
        pane.append(renderInstructions(width)).append("\n\n");

        // Available inhabitants section
        pane.append(renderAvailableInhabitants(width)).append("\n\n");

        // Ship board access section
        pane.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("SPACECRAFT MANAGEMENT:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Ship Board Access", getShipBoardText(), width - 4));
        pane.append("\n");

        // Manual placement section
        pane.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("MANUAL CREW PLACEMENT:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Manual Placement Commands", getManualPlacementText(), width - 4));
        pane.append("\n");

        // General actions section
        pane.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append("GENERAL ACTIONS:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Available Actions", getGeneralActionsText(), width - 4));

        return pane.toString();
    }

    private String renderInstructions(int width) {
        StringBuilder instructions = new StringBuilder();

        instructions.append(TUIColors.BRIGHT_WHITE)
                .append(TUIUtils.centerText("🚀 Time to assign your crew to their stations! 🚀", width))
                .append(TUIColors.RESET).append("\n\n");

        String[] instructionLines = {
                "Your spacecraft is ready, but it needs a crew to operate effectively.",
                "Place inhabitants in cabin components to maximize your ship's potential.",
                "Different crew types have different capabilities - choose wisely!"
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

    private String renderAvailableInhabitants(int width) {
        StringBuilder inhabitants = new StringBuilder();

        int gameLevel = getGameLevel();
        String availableText;

        if (gameLevel == 1) {
            availableText = "👤 Available Crew: Humans only";
        } else {
            availableText = "👤 Available Crew: Humans, 👽 Purple Aliens, 👾 Brown Aliens";
        }

        inhabitants.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("AVAILABLE CREW TYPES:").append(TUIColors.RESET).append("\n");

        inhabitants.append(createInfoBox("Crew Roster", availableText + "\n\n" + getCrewDescriptions(), width - 4));

        return inhabitants.toString();
    }

    private String getCrewDescriptions() {
        int gameLevel = getGameLevel();
        StringBuilder descriptions = new StringBuilder();

        descriptions.append("👤 HUMANS (NORMAL)\n");
        descriptions.append("   Standard crew members - reliable and versatile\n");

        if (gameLevel != 1) {
            descriptions.append("\n👽 PURPLE ALIENS\n");
            descriptions.append("   Advanced alien species with special abilities\n");
            descriptions.append("\n👾 BROWN ALIENS\n");
            descriptions.append("   Exotic alien species with unique characteristics");
        }

        return descriptions.toString();
    }

    private String getShipBoardText() {
        return "• 'ship' - View your spacecraft and crew quarters\n" +
                "• Review your current crew placement";
    }

    private String getManualPlacementText() {
        StringBuilder text = new StringBuilder();
        text.append("• 'place <x> <y> <type>' - Place inhabitant at coordinates\n");
        text.append("   Example: 'place 2 3 NORMAL' - Place human at (2,3)\n");
        text.append("   Example: 'place 1 4 PURPLE_ALIEN' - Place purple alien at (1,4)\n");

        int gameLevel = getGameLevel();
        if (gameLevel == 1) {
            text.append("\n📝 Available types: NORMAL");
        } else {
            text.append("\n📝 Available types: NORMAL, PURPLE_ALIEN, BROWN_ALIEN");
        }

        return text.toString();
    }

    private String getGeneralActionsText() {
        return "• 'finish' - Complete crew placement phase\n" +
                "• 'help' - Show detailed help information\n" +
                "• 'ship' - View your spacecraft";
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
                    viewManager.showView("shipBoard");
                    break;

                case "place":
                    if (parts.length >= 4) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        String type = parts[3].toUpperCase();
                        onPlaceInhabitant(x, y, type);
                    } else {
                        gameTUI.showMessage("Usage: place <x> <y> <type>\nExample: place 2 3 NORMAL",
                                TUIColors.BRIGHT_YELLOW);
                    }
                    break;

                case "finish":
                case "complete":
                    onFinishPlacing();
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

    private void onPlaceInhabitant(int x, int y, String type) {
        // Validate inhabitant type based on game level
        int gameLevel = getGameLevel();

        if (gameLevel == 1 && !type.equals("NORMAL")) {
            gameTUI.showMessage("❌ Only NORMAL inhabitants available in learning flight!",
                    TUIColors.BRIGHT_RED);
            return;
        }

        if (!isValidInhabitantType(type)) {
            String validTypes = gameLevel == 1 ? "NORMAL" : "NORMAL, PURPLE_ALIEN, BROWN_ALIEN";
            gameTUI.showMessage("❌ Invalid inhabitant type. Valid types: " + validTypes,
                    TUIColors.BRIGHT_RED);
            return;
        }

        // Send the command
        gameTUI.processCommand("placeInhabitant", type, x, y);

        // Show confirmation
        String inhabitantEmoji = getInhabitantEmoji(type);
        gameTUI.showMessage("✅ " + inhabitantEmoji + " " + type + " placed at (" + x + "," + y + ")",
                TUIColors.BRIGHT_GREEN);

        // Update ship view if it's open
        viewManager.updateAllViews();
    }

    private void onFinishPlacing() {
        gameTUI.processCommand("finishPlacingInhabitants");
        gameTUI.showMessage("✅ Crew placement completed! Your ship is ready for adventure!",
                TUIColors.BRIGHT_GREEN);
    }

    private boolean isValidInhabitantType(String type) {
        return type.equals("NORMAL") || type.equals("PURPLE_ALIEN") || type.equals("BROWN_ALIEN");
    }

    private String getInhabitantEmoji(String type) {
        switch (type) {
            case "NORMAL": return "👤";
            case "PURPLE_ALIEN": return "👽";
            case "BROWN_ALIEN": return "👾";
            default: return "👨‍🚀";
        }
    }

    private int getGameLevel() {
        return (Integer) gameTUI.getLocalModel().getOrDefault("game_level", 2);
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_CYAN).append("INHABITANTS PLACEMENT HELP:\n").append(TUIColors.RESET);
        help.append("\nOBJECTIVE:\n");
        help.append("Place crew members in cabin components to prepare your ship for space travel.\n\n");

        help.append("PLACEMENT COMMANDS:\n");
        help.append("• 'place <x> <y> <type>' - Place inhabitant at coordinates\n");

        int gameLevel = getGameLevel();
        if (gameLevel == 1) {
            help.append("• Available types: NORMAL (👤)\n");
        } else {
            help.append("• Available types: NORMAL (👤), PURPLE_ALIEN (👽), BROWN_ALIEN (👾)\n");
        }

        help.append("\nVIEWING:\n");
        help.append("• 'ship' - View your spacecraft and current crew placement\n");

        help.append("\nCOMPLETION:\n");
        help.append("• 'finish' - Complete the crew placement phase\n");

        help.append("\nTIPS:\n");
        help.append("• Only cabin components can hold crew members\n");
        help.append("• Each cabin can hold multiple inhabitants\n");
        help.append("• Different crew types may have different benefits");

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
        } else if ("game_level".equals(key)) {
            // Game level changed - this affects available inhabitant types
            // The pane will show updated information on next render
        }
    }
}