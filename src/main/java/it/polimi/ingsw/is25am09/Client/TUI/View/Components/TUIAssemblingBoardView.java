package it.polimi.ingsw.is25am09.Client.TUI.View.Components;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.View.TUIGameViewManager;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.List;
import java.util.Map;

/**
 * The type Tui assembling board view.
 */
public class TUIAssemblingBoardView extends TUIGameViewManager.TUIComponentView {
    private List<Map<String, Object>> flippedComponents;
    private int unflippedCount = 0;
    private int gridSize = 0;

    /**
     * Instantiates a new Tui assembling board view.
     *
     * @param gameTUI the game tui
     */
    public TUIAssemblingBoardView(GameTUI gameTUI) {
        super(gameTUI);
    }

    @Override
    public void updateView() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Map<String, Object> assemblingBoardData = (Map<String, Object>) localModel.get("assembling_board");

        if (assemblingBoardData != null) {
            flippedComponents = (List<Map<String, Object>>) assemblingBoardData.get("flipped_components");
            unflippedCount = (int) assemblingBoardData.getOrDefault("unflipped_count", 0);
            gridSize = (int) assemblingBoardData.getOrDefault("grid_size", 0);
        }
    }

    @Override
    public void display() {
        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("🏭 SPACE COMPONENTS DEPOT 🏭", 80) +
                TUIColors.RESET);
        System.out.println();

        if (flippedComponents == null) {
            System.out.println(TUIColors.BRIGHT_RED + "Components depot not initialized" + TUIColors.RESET);
            return;
        }

        drawFixedGrid();
        System.out.println();
        showComponentsLegend();
        System.out.println();
        showAvailableCommands();
    }

    private void drawFixedGrid() {
        final int boardColumns = 13;
        final int boardRows = 12;
        final int CELL_WIDTH = 15; // Fixed width for all cells

        // Create grid representation
        String[][] grid = new String[boardRows][boardColumns];

        // Initialize empty grid
        for (int y = 0; y < boardRows; y++) {
            for (int x = 0; x < boardColumns; x++) {
                grid[y][x] = TUIColors.DIM + "·" + TUIColors.RESET;
            }
        }

        // Place flipped components
        if (flippedComponents != null) {
            for (Map<String, Object> component : flippedComponents) {
                int x = (int) component.get("x");
                int y = (int) component.get("y");

                if (x >= 0 && x < boardColumns && y >= 0 && y < boardRows) {
                    String componentSymbol = getEnhancedComponentSymbol(component);
                    grid[y][x] = componentSymbol;
                }
            }
        }

        // Draw column headers
        System.out.print("   ");
        for (int x = 0; x < boardColumns; x++) {
            System.out.printf("%" + CELL_WIDTH + "d", x);
        }
        System.out.println();

        // Draw top border
        System.out.print("   ┌");
        for (int x = 0; x < boardColumns; x++) {
            System.out.print("─".repeat(CELL_WIDTH));
            if (x < boardColumns - 1) System.out.print("┬");
        }
        System.out.println("┐");

        // Draw grid rows with separators
        for (int y = 0; y < boardRows; y++) {
            // Row number
            System.out.printf("%2d│", y);

            // Grid cells
            for (int x = 0; x < boardColumns; x++) {
                String cellContent = grid[y][x];
                String paddedContent = padToExactWidth(cellContent, CELL_WIDTH);
                System.out.print(paddedContent);
                if (x < boardColumns - 1) {
                    System.out.print("│");
                }
            }
            System.out.println("│");

            // Horizontal separator between rows (except last)
            if (y < boardRows - 1) {
                System.out.print("   ├");
                for (int x = 0; x < boardColumns; x++) {
                    System.out.print("─".repeat(CELL_WIDTH));
                    if (x < boardColumns - 1) System.out.print("┼");
                }
                System.out.println("┤");
            }
        }

        // Draw bottom border
        System.out.print("   └");
        for (int x = 0; x < boardColumns; x++) {
            System.out.print("─".repeat(CELL_WIDTH));
            if (x < boardColumns - 1) System.out.print("┴");
        }
        System.out.println("┘");

        // Show depot status
        System.out.println();
        System.out.println(TUIColors.BRIGHT_CYAN + "📦 DEPOT STATUS:" + TUIColors.RESET);
        System.out.println("  • " + TUIColors.BRIGHT_GREEN + "Flipped components: " +
                TUIColors.STELLAR_YELLOW + (flippedComponents != null ? flippedComponents.size() : 0) + TUIColors.RESET);
        System.out.println("  • " + TUIColors.BRIGHT_BLUE + "Hidden components: " +
                TUIColors.STELLAR_YELLOW + unflippedCount + TUIColors.RESET);
        System.out.println("  • " + TUIColors.BRIGHT_PURPLE + "Total available: " +
                TUIColors.STELLAR_YELLOW + ((flippedComponents != null ? flippedComponents.size() : 0) + unflippedCount) + TUIColors.RESET);
    }

    private String padToExactWidth(String content, int width) {
        if (content == null) content = "";

        // Calculate visible length (without ANSI color codes)
        String visibleContent = content.replaceAll("\u001B\\[[;\\d]*m", "");
        int visibleLength = visibleContent.length();

        if (visibleLength >= width) {
            // Truncate if too long
            return content.substring(0, Math.min(content.length(), width));
        }

        // Pad with spaces to reach exact width
        int paddingNeeded = width - visibleLength;
        return " " + content + " ".repeat(Math.max(0, paddingNeeded - 1));
    }

    private String getEnhancedComponentSymbol(Map<String, Object> component) {
        String type = (String) component.get("type");
        boolean isDouble = (boolean) component.getOrDefault("is_double", false);
        Map<String, Object> connectors = (Map<String, Object>) component.get("connectors");

        String symbol;
        String color;

        switch (type) {
            case "ENGINE":
                symbol = isDouble ? "E+" : "E";
                color = TUIColors.BRIGHT_BLUE;
                break;
            case "CANNON":
                symbol = isDouble ? "C+" : "C";
                color = TUIColors.BRIGHT_RED;
                break;
            case "HOLD":
                boolean isSpecial = (boolean) component.getOrDefault("is_special", false);
                int size = (int) component.getOrDefault("size", 1);
                symbol = isSpecial ? "H*" : "H" + size;
                color = TUIColors.STELLAR_YELLOW;
                break;
            case "CABIN":
                symbol = "B";
                color = TUIColors.GALAXY_PURPLE;
                break;
            case "VITAL_SUPPORT":
                String vitalColor = (String) component.getOrDefault("color", "");
                symbol = getVitalSymbol(vitalColor);
                color = TUIColors.BRIGHT_GREEN;
                break;
            case "ENERGY_HOLDER":
                int maxBatteries = (int) component.getOrDefault("max_batteries", 1);
                symbol = "G" + maxBatteries;
                color = TUIColors.BRIGHT_YELLOW;
                break;
            case "SHIELD":
                symbol = "S";
                color = TUIColors.COSMIC_CYAN;
                break;
            default:
                symbol = "?";
                color = TUIColors.BRIGHT_WHITE;
        }

        // Add connector info in full format
        String connectorStr = getFullConnectorString(connectors);

        return color + TUIColors.BOLD + symbol + TUIColors.RESET + connectorStr;
    }

    private String getFullConnectorString(Map<String, Object> connectors) {
        if (connectors == null) return "";

        int north = (Integer) connectors.getOrDefault("NORTH", 0);
        int east = (Integer) connectors.getOrDefault("EAST", 0);
        int south = (Integer) connectors.getOrDefault("SOUTH", 0);
        int west = (Integer) connectors.getOrDefault("WEST", 0);

        return TUIColors.DIM + "[↑" + north + "→" + east + "↓" + south + "←" + west + "]" + TUIColors.RESET;
    }

    private String getVitalSymbol(String vitalColor) {
        switch (vitalColor.toUpperCase()) {
            case "BROWN": return "V♦";
            case "PURPLE": return "V♠";
            default: return "V";
        }
    }

    private void showComponentsLegend() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "COMPONENT LEGEND:" + TUIColors.RESET);

        String[] legends = {
                TUIColors.BRIGHT_BLUE + TUIColors.BOLD + "E" + TUIColors.RESET + "/E+ = Engine (single/double)",
                TUIColors.BRIGHT_RED + TUIColors.BOLD + "C" + TUIColors.RESET + "/C+ = Cannon (single/double)",
                TUIColors.STELLAR_YELLOW + TUIColors.BOLD + "H" + TUIColors.RESET + "1-3 = Hold (size 1-3)",
                TUIColors.STELLAR_YELLOW + TUIColors.BOLD + "H*" + TUIColors.RESET + " = Special Hold",
                TUIColors.GALAXY_PURPLE + TUIColors.BOLD + "B" + TUIColors.RESET + " = Cabin",
                TUIColors.BRIGHT_GREEN + TUIColors.BOLD + "V" + TUIColors.RESET + "♦/♠ = Vital Support",
                TUIColors.BRIGHT_YELLOW + TUIColors.BOLD + "G" + TUIColors.RESET + "1-3 = Energy Holder",
                TUIColors.COSMIC_CYAN + TUIColors.BOLD + "S" + TUIColors.RESET + " = Shield"
        };

        // Print in 2 columns
        for (int i = 0; i < legends.length; i += 2) {
            String left = legends[i];
            String right = (i + 1 < legends.length) ? legends[i + 1] : "";
            System.out.printf("  %-35s  %s%n", stripColors(left), right);
        }

        System.out.println();
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "CONNECTOR NOTATION:" + TUIColors.RESET);
        System.out.println("  " + TUIColors.DIM + "E[↑1→3↓2←0]" + TUIColors.RESET + " = Engine with connectors: North:1, East:3, South:2, West:0");
        System.out.println("  " + TUIColors.BRIGHT_GREEN + "Type 1,2" + TUIColors.RESET + " = Standard connectors");
        System.out.println("  " + TUIColors.BRIGHT_YELLOW + "Type 3" + TUIColors.RESET + " = Universal connectors");
        System.out.println("  " + TUIColors.DIM + "Type 0" + TUIColors.RESET + " = No connector");
    }

    private void showAvailableCommands() {
        System.out.println(TUIColors.BRIGHT_GREEN + TUIColors.BOLD + "AVAILABLE COMMANDS:" + TUIColors.RESET);
        System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'pick'" + TUIColors.RESET +
                " - Grab a random component from hidden pile");
        System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'pickf <x> <y>'" + TUIColors.RESET +
                " - Pick specific flipped component");
        System.out.println();
        System.out.println(TUIColors.DIM + "Example: 'pickf 5 3' picks component at coordinates (5,3)" + TUIColors.RESET);
        System.out.println(TUIColors.DIM + "Coordinates: X=0-12 (columns), Y=0-11 (rows)" + TUIColors.RESET);
    }

    private String stripColors(String text) {
        return text.replaceAll("\u001B\\[[;\\d]*m", "");
    }
}