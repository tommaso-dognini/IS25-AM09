package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.List;
import java.util.Map;

public class TUIAssemblingBoardView extends TUIGameViewManager.TUIComponentView {
    private List<Map<String, Object>> flippedComponents;
    private int unflippedCount = 0;
    private int gridSize = 0;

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
                TUIUtils.centerText("🏭 COMPONENTS DEPOT 🏭", 80) +
                TUIColors.RESET);
        System.out.println();

        if (flippedComponents == null) {
            System.out.println(TUIColors.BRIGHT_RED + "Assembling board not initialized" + TUIColors.RESET);
            return;
        }

        drawGrid();

        System.out.println();
        System.out.println(TUIColors.BRIGHT_CYAN +
                "Unflipped components remaining: " + TUIColors.BRIGHT_YELLOW + unflippedCount + TUIColors.RESET);

        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN + "Commands:" + TUIColors.RESET);
        System.out.println("- 'pick' to pick an unflipped component");
        System.out.println("- 'pickf <x> <y>' to pick flipped component at coordinates");
        System.out.println(TUIColors.DIM + "Coordinates: X (columns 0-12), Y (rows 0-11)" + TUIColors.RESET);
    }

    private void drawGrid() {
        final int boardColumns = 13;
        final int boardRows = 12;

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
                    String componentSymbol = getComponentSymbol(component);
                    grid[y][x] = componentSymbol;
                }
            }
        }

        // Draw column headers
        System.out.print("   ");
        for (int x = 0; x < boardColumns; x++) {
            System.out.printf("%2d ", x);
        }
        System.out.println();

        // Draw top border
        System.out.print("  " + TUIColors.BOX_TOP_LEFT);
        for (int x = 0; x < boardColumns; x++) {
            System.out.print(TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL);
        }
        System.out.println(TUIColors.BOX_TOP_RIGHT);

        // Draw grid with row headers
        for (int y = 0; y < boardRows; y++) {
            // Row number
            System.out.printf("%2d" + TUIColors.BOX_VERTICAL, y);

            // Grid cells
            for (int x = 0; x < boardColumns; x++) {
                System.out.print(" " + grid[y][x] + " ");
            }
            System.out.println(TUIColors.BOX_VERTICAL);
        }

        // Draw bottom border
        System.out.print("  " + TUIColors.BOX_BOTTOM_LEFT);
        for (int x = 0; x < boardColumns; x++) {
            System.out.print(TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL);
        }
        System.out.println(TUIColors.BOX_BOTTOM_RIGHT);
    }

    private String getComponentSymbol(Map<String, Object> component) {
        String type = (String) component.get("type");
        boolean isDouble = (boolean) component.getOrDefault("is_double", false);
        int rotated = (int) component.getOrDefault("rotated", 0);

        String symbol;
        String color;

        switch (type) {
            case "ENGINE":
                symbol = "E";
                color = TUIColors.BRIGHT_BLUE;
                break;
            case "CANNON":
                symbol = "C";
                color = TUIColors.BRIGHT_RED;
                break;
            case "HOLD":
                symbol = "H";
                color = TUIColors.STELLAR_YELLOW;
                break;
            case "CABIN":
                symbol = "B";
                color = TUIColors.GALAXY_PURPLE;
                break;
            case "VITAL_SUPPORT":
                symbol = "V";
                color = TUIColors.BRIGHT_GREEN;
                break;
            case "ENERGY_HOLDER":
                symbol = "G";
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

        // Add rotation indicator
        String rotationIndicator = "";
        switch (rotated) {
            case 1: rotationIndicator = "↑"; break;
            case 2: rotationIndicator = "→"; break;
            case 3: rotationIndicator = "↓"; break;
            case 0: rotationIndicator = "←"; break;
        }

        // Add double indicator
        if (isDouble) {
            symbol = symbol + symbol;
        }

        return color + symbol + TUIColors.RESET;
    }

    private String getDetailedComponentInfo(Map<String, Object> component) {
        StringBuilder info = new StringBuilder();
        String type = (String) component.get("type");

        info.append(TUIColors.BRIGHT_CYAN).append("Type: ").append(TUIColors.RESET).append(type).append("\n");

        switch (type) {
            case "ENGINE":
            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = (boolean) component.getOrDefault("is_double", false);
                info.append("Pointing: ").append(pointing).append("\n");
                if (isDouble) {
                    info.append("Double ").append(type.toLowerCase()).append("\n");
                }
                break;

            case "HOLD":
                int size = (int) component.getOrDefault("size", 0);
                boolean isSpecial = (boolean) component.getOrDefault("is_special", false);
                info.append("Size: ").append(size).append("\n");
                if (isSpecial) {
                    info.append("Special hold\n");
                }
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) component.getOrDefault("max_batteries", 0);
                info.append("Max batteries: ").append(maxBatteries).append("\n");
                break;

            case "VITAL_SUPPORT":
                String alienColor = (String) component.getOrDefault("color", "");
                info.append("For: ").append(alienColor).append(" aliens\n");
                break;
        }

        int rotated = (int) component.getOrDefault("rotated", 0);
        if (rotated > 0) {
            info.append("Rotated: ").append(rotated * 90).append("° clockwise\n");
        }

        return info.toString();
    }
}