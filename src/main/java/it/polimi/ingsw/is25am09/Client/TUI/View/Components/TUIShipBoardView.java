package it.polimi.ingsw.is25am09.Client.TUI.View.Components;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.View.TUIGameViewManager;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * The type Tui ship board view.
 */
public class TUIShipBoardView extends TUIGameViewManager.TUIComponentView {
    private final String player;
    private Map<String, Object> shipBoardData;
    private List<List<Map<String, Object>>> grid;
    private List<List<String>> cellTypes;
    private int gridWidth = 0;
    private int gridHeight = 0;

    /**
     * Instantiates a new Tui ship board view.
     *
     * @param gameTUI    the game tui
     * @param playerName the player name
     */
    public TUIShipBoardView(GameTUI gameTUI, String playerName) {
        super(gameTUI);
        this.player = playerName;
    }

    @Override
    public void updateView() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        boolean isCurrentPlayer = isDynamicallyCurrentPlayer();

        if (player == null || isCurrentPlayer) {
            // Use your_ship_board for current player
            shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");
        } else {
            // Use other_ship_boards for other players
            Object otherShipBoardsObj = localModel.get("other_ship_boards");
            if (otherShipBoardsObj instanceof Map) {
                Map<String, Map<String, Object>> otherShipBoards = (Map<String, Map<String, Object>>) otherShipBoardsObj;
                shipBoardData = otherShipBoards.get(player);
            }
        }

        if (shipBoardData != null && shipBoardData.containsKey("width") &&
                shipBoardData.containsKey("height") && shipBoardData.containsKey("grid") &&
                shipBoardData.containsKey("cell_types")) {

            gridWidth = ((Number) shipBoardData.get("width")).intValue();
            gridHeight = ((Number) shipBoardData.get("height")).intValue();
            grid = (List<List<Map<String, Object>>>) shipBoardData.get("grid");
            cellTypes = (List<List<String>>) shipBoardData.get("cell_types");
        }
    }

    @Override
    public void display() {
        boolean isCurrentPlayer = isDynamicallyCurrentPlayer();
        String playerDisplayName = (player == null || isCurrentPlayer) ? "YOUR" : player.toUpperCase();
        String title = "🚀 " + playerDisplayName + "'S SPACECRAFT 🚀";

        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText(title, 80) + TUIColors.RESET);

        // Show ship status line
        if (shipBoardData != null) {
            displayShipStatusLine();
        }
        System.out.println();

        if (shipBoardData == null || grid == null || cellTypes == null) {
            String message = (player == null || isCurrentPlayer) ?
                    "🔄 Awaiting ship data..." : "🔄 Awaiting " + player + "'s ship data...";
            System.out.println(TUIColors.BRIGHT_CYAN + TUIUtils.centerText(message, 80) + TUIColors.RESET);
            return;
        }

        drawEnhancedShipGrid();
        System.out.println();
        displayShipStatus();
    }

    private void displayShipStatusLine() {
        Object creditsObj = shipBoardData.get("num_cosmic_credits");
        boolean assemblingComplete = (boolean) shipBoardData.getOrDefault("assembling_terminated", false);
        boolean noErrors = (boolean) shipBoardData.getOrDefault("no_construction_errors", true);

        StringBuilder statusLine = new StringBuilder();

        // Credits
        if (creditsObj != null) {
            int credits = Integer.parseInt(creditsObj.toString());
            statusLine.append("💰 ").append(credits).append(" credits");
        }

        // Assembly status
        if (assemblingComplete) {
            statusLine.append("  ✅ Assembly Complete");
        } else {
            statusLine.append("  🔧 Under Construction");
        }

        // Structural integrity
        if (noErrors) {
            statusLine.append("  🟢 Structurally Sound");
        } else {
            statusLine.append("  🔴 Structural Issues");
        }

        System.out.println(TUIColors.BRIGHT_GREEN +
                TUIUtils.centerText(statusLine.toString(), 80) + TUIColors.RESET);
    }

    private boolean isDynamicallyCurrentPlayer() {
        String currentGamePlayerName = gameTUI.getPlayerName();
        if (currentGamePlayerName == null) return false;
        if (player == null) return true;
        return player.equals(currentGamePlayerName);
    }

    private void drawEnhancedShipGrid() {
        // Get offset values
        int boardXOffset = 0;
        int boardYOffset = 0;

        if (shipBoardData.containsKey("x_offset") && shipBoardData.containsKey("y_offset")) {
            boardXOffset = ((Number) shipBoardData.get("x_offset")).intValue();
            boardYOffset = ((Number) shipBoardData.get("y_offset")).intValue();
        }

        // Fixed cell width for consistent layout
        final int CELL_WIDTH = 15;

        // Draw column headers with fixed spacing
        System.out.print("   ");
        for (int x = 0; x < gridWidth; x++) {
            System.out.printf("%" + CELL_WIDTH + "d", x + boardXOffset);
        }
        System.out.println();

        // Draw top border
        System.out.print("   ┌");
        for (int x = 0; x < gridWidth; x++) {
            System.out.print("─".repeat(CELL_WIDTH));
            if (x < gridWidth - 1) System.out.print("┬");
        }
        System.out.println("┐");

        // Draw grid rows
        for (int y = 0; y < gridHeight; y++) {
            // Row number
            System.out.printf("%2d│", y + boardYOffset);

            // Grid cells with fixed width
            for (int x = 0; x < gridWidth; x++) {
                String cellContent = getEnhancedCellContent(x, y);
                // Simple left-align with padding to fill exact width
                String paddedContent = padToWidth(cellContent, CELL_WIDTH);
                System.out.print(paddedContent);
                if (x < gridWidth - 1) {
                    System.out.print("│");
                }
            }
            System.out.println("│");

            // Add horizontal separator between rows (except last)
            if (y < gridHeight - 1) {
                System.out.print("   ├");
                for (int x = 0; x < gridWidth; x++) {
                    System.out.print("─".repeat(CELL_WIDTH));
                    if (x < gridWidth - 1) System.out.print("┼");
                }
                System.out.println("┤");
            }
        }

        // Draw bottom border
        System.out.print("   └");
        for (int x = 0; x < gridWidth; x++) {
            System.out.print("─".repeat(CELL_WIDTH));
            if (x < gridWidth - 1) System.out.print("┴");
        }
        System.out.println("┘");

        // Display grid legend
        displayGridLegend();
    }

    private String padToWidth(String content, int width) {
        if (content == null) content = "";

        // Calculate visible length (without color codes)
        String visibleContent = content.replaceAll("\u001B\\[[;\\d]*m", "");
        int visibleLength = visibleContent.length();

        if (visibleLength >= width) {
            // If content is too long, truncate
            return content.substring(0, Math.min(content.length(), width));
        }

        // Add padding to reach exact width
        int paddingNeeded = width - visibleLength;
        return " " + content + " ".repeat(Math.max(0, paddingNeeded - 1));
    }

    private String getEnhancedCellContent(int x, int y) {
        String cellType = cellTypes.get(y).get(x);
        Map<String, Object> componentData = grid.get(y).get(x);

        switch (cellType) {
            case "EMPTY":
                return TUIColors.DIM + "·" + TUIColors.RESET;
            case "UNUSABLE":
                return TUIColors.BRIGHT_BLACK + "█" + TUIColors.RESET;
            case "OCCUPIED":
                if (componentData != null && !componentData.isEmpty()) {
                    return getEnhancedComponentSymbol(componentData);
                } else {
                    return TUIColors.BRIGHT_GREEN + "?" + TUIColors.RESET;
                }
            default:
                return TUIColors.BRIGHT_RED + "!" + TUIColors.RESET;
        }
    }

    private String getEnhancedComponentSymbol(Map<String, Object> component) {
        String type = (String) component.get("type");
        boolean isDouble = (boolean) component.getOrDefault("is_double", false);
        boolean welded = (boolean) component.getOrDefault("welded", false);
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
                symbol = isSpecial ? "H*" : "H";
                color = TUIColors.STELLAR_YELLOW;
                break;
            case "CABIN":
                Object colorObj = component.get("color");
                if (colorObj != null && colorObj.toString().equals("BROWN")) {
                    symbol = "B♦";
                } else {
                    symbol = "B";
                }
                color = TUIColors.GALAXY_PURPLE;
                break;
            case "VITAL_SUPPORT":
                String vitalColor = (String) component.getOrDefault("color", "");
                symbol = vitalColor.equals("BROWN") ? "V♦" : "V♠";
                color = TUIColors.BRIGHT_GREEN;
                break;
            case "ENERGY_HOLDER":
                int currentBatteries = (int) component.getOrDefault("current_batteries", 0);
                int maxBatteries = (int) component.getOrDefault("max_batteries", 0);
                symbol = currentBatteries > 0 ? "G" + currentBatteries : "G" + maxBatteries;
                color = currentBatteries > 0 ? TUIColors.BRIGHT_YELLOW : TUIColors.DIM + TUIColors.BRIGHT_YELLOW;
                break;
            case "SHIELD":
                symbol = "S";
                color = TUIColors.COSMIC_CYAN;
                break;
            default:
                symbol = "?";
                color = TUIColors.BRIGHT_WHITE;
        }

        // Add welding indicator
        if (welded) {
            color += TUIColors.BOLD;
        }

        // Add complete connector info
        String connectorInfo = getFullConnectorString(connectors);

        return color + symbol + TUIColors.RESET + connectorInfo;
    }

    private String getFullConnectorString(Map<String, Object> connectors) {
        if (connectors == null) return "";

        int north = (Integer) connectors.getOrDefault("NORTH", 0);
        int east = (Integer) connectors.getOrDefault("EAST", 0);
        int south = (Integer) connectors.getOrDefault("SOUTH", 0);
        int west = (Integer) connectors.getOrDefault("WEST", 0);

        return TUIColors.DIM + "[↑" + north + "→" + east + "↓" + south + "←" + west + "]" + TUIColors.RESET;
    }

    private void displayGridLegend() {
        System.out.println();
        System.out.println(TUIColors.BRIGHT_PURPLE + TUIColors.BOLD + "SYMBOL LEGEND:" + TUIColors.RESET);

        String[] legends = {
                TUIColors.BRIGHT_BLUE + "E/E+" + TUIColors.RESET + " = Engine (single/double)",
                TUIColors.BRIGHT_RED + "C/C+" + TUIColors.RESET + " = Cannon (single/double)",
                TUIColors.STELLAR_YELLOW + "H/H*" + TUIColors.RESET + " = Hold (standard/special)",
                TUIColors.GALAXY_PURPLE + "B/B♦" + TUIColors.RESET + " = Cabin (normal/colored)",
                TUIColors.BRIGHT_GREEN + "V♦/V♠" + TUIColors.RESET + " = Vital Support (brown/purple)",
                TUIColors.BRIGHT_YELLOW + "G1-3" + TUIColors.RESET + " = Energy Holder (capacity/current)",
                TUIColors.COSMIC_CYAN + "S" + TUIColors.RESET + " = Shield",
                TUIColors.DIM + "·" + TUIColors.RESET + " = Empty space"
        };

        // Print in 2 columns
        for (int i = 0; i < legends.length; i += 2) {
            String left = legends[i];
            String right = (i + 1 < legends.length) ? legends[i + 1] : "";
            System.out.printf("  %-40s  %s%n", left, right);
        }

        System.out.println();
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "CONNECTOR INFO:" + TUIColors.RESET);
        System.out.println("  " + TUIColors.DIM + "E[↑1→3↓2←0]" + TUIColors.RESET + " = Engine with connectors: North:1, East:3, South:2, West:0");
        System.out.println("  " + TUIColors.BRIGHT_GREEN + "Type 1,2" + TUIColors.RESET + " = Standard  " +
                TUIColors.BRIGHT_YELLOW + "Type 3" + TUIColors.RESET + " = Universal  " +
                TUIColors.DIM + "Type 0" + TUIColors.RESET + " = None");
        System.out.println("  " + TUIColors.BOLD + "Bold" + TUIColors.RESET + " = Welded components");
    }

    private void displayShipStatus() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "DETAILED SHIP STATUS:" + TUIColors.RESET);
        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(78) +
                TUIColors.BOX_TOP_RIGHT);

        displayCosmicCredits();
        displayEnergySystemsStatus();
        displayCargoStatus();
        displayCrewStatus();
        displayShipIntegrity();

        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(78) +
                TUIColors.BOX_BOTTOM_RIGHT);
    }

    private void displayCosmicCredits() {
        Object creditsObj = shipBoardData.get("num_cosmic_credits");
        String creditsText = "💰 COSMIC CREDITS: ";

        if (creditsObj != null) {
            try {
                int credits = Integer.parseInt(creditsObj.toString());
                creditsText += TUIColors.STELLAR_YELLOW + String.format("%,d credits", credits) + TUIColors.RESET;

                String statusEmoji;
                String statusText;
                if (credits >= 50) {
                    statusEmoji = "💎";
                    statusText = "Ultra Rich!";
                } else if (credits >= 30) {
                    statusEmoji = "✨";
                    statusText = "Wealthy!";
                } else if (credits >= 20) {
                    statusEmoji = "⭐";
                    statusText = "Well-funded";
                } else if (credits >= 10) {
                    statusEmoji = "💫";
                    statusText = "Modest";
                } else if (credits >= 5) {
                    statusEmoji = "🌟";
                    statusText = "Limited";
                } else if (credits > 0) {
                    statusEmoji = "💸";
                    statusText = "Broke";
                } else {
                    statusEmoji = "💀";
                    statusText = "Bankrupt!";
                }
                creditsText += " " + statusEmoji + " " + statusText;
            } catch (NumberFormatException e) {
                creditsText += creditsObj.toString();
            }
        } else {
            creditsText += TUIColors.DIM + "Unknown" + TUIColors.RESET;
        }

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIUtils.padRight(creditsText, 76) + " " + TUIColors.BOX_VERTICAL);
    }

    private void displayEnergySystemsStatus() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_YELLOW + TUIColors.BOLD + "⚡ ENERGY SYSTEMS:" + TUIColors.RESET +
                " ".repeat(59) + TUIColors.BOX_VERTICAL);

        Object batteryMapObj = shipBoardData.get("battery_map");
        if (batteryMapObj instanceof Map) {
            Map<?, Integer> batteryMap = (Map<?, Integer>) batteryMapObj;

            if (batteryMap.isEmpty()) {
                System.out.println(TUIColors.BOX_VERTICAL + "   " +
                        TUIColors.DIM + "⚠️  No active energy systems detected" + TUIColors.RESET +
                        " ".repeat(40) + TUIColors.BOX_VERTICAL);
            } else {
                int totalBatteries = 0;
                int systemCount = 0;

                for (Map.Entry<?, Integer> entry : batteryMap.entrySet()) {
                    if (entry.getValue() > 0) {
                        String coord = formatCoordinates(entry.getKey());
                        String batteryBar = createBatteryBar(entry.getValue(), 5); // Max 5 for display
                        String line = String.format("   🔋 %s: %s (%d batteries)",
                                coord, batteryBar, entry.getValue());
                        System.out.println(TUIColors.BOX_VERTICAL + " " +
                                TUIUtils.padRight(line, 76) + " " + TUIColors.BOX_VERTICAL);
                        totalBatteries += entry.getValue();
                        systemCount++;
                    }
                }

                if (systemCount > 0) {
                    String summary = String.format("   ⚡ Total: %d batteries across %d energy holders",
                            totalBatteries, systemCount);
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + TUIUtils.padRight(summary, 76) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
            }
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + "   " +
                    TUIColors.DIM + "❌ Energy system data unavailable" + TUIColors.RESET +
                    " ".repeat(42) + TUIColors.BOX_VERTICAL);
        }
    }

    private String createBatteryBar(int current, int max) {
        StringBuilder bar = new StringBuilder();
        int displayMax = Math.min(max, 8); // Limit display to 8 segments
        int filled = Math.min(current, displayMax);

        for (int i = 0; i < filled; i++) {
            bar.append(TUIColors.BRIGHT_GREEN + "█" + TUIColors.RESET);
        }
        for (int i = filled; i < displayMax; i++) {
            bar.append(TUIColors.DIM + "░" + TUIColors.RESET);
        }

        return bar.toString();
    }

    private void displayCargoStatus() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.STELLAR_YELLOW + TUIColors.BOLD + "📦 CARGO HOLDS:" + TUIColors.RESET +
                " ".repeat(62) + TUIColors.BOX_VERTICAL);

        Object resourceMapObj = shipBoardData.get("resource_map");
        if (resourceMapObj instanceof Map) {
            Map<?, ?> resourceMap = (Map<?, ?>) resourceMapObj;

            if (resourceMap.isEmpty()) {
                System.out.println(TUIColors.BOX_VERTICAL + "   " +
                        TUIColors.DIM + "📭 All cargo holds empty" + TUIColors.RESET +
                        " ".repeat(48) + TUIColors.BOX_VERTICAL);
            } else {
                int totalResources = 0;
                int holdCount = 0;

                for (Map.Entry<?, ?> entry : resourceMap.entrySet()) {
                    Object resourcesObj = entry.getValue();
                    if (resourcesObj instanceof Map) {
                        Map<String, Integer> resources = (Map<String, Integer>) resourcesObj;
                        String coord = formatCoordinates(entry.getKey());

                        StringBuilder holdResources = new StringBuilder();
                        int holdTotal = 0;

                        for (Map.Entry<String, Integer> resEntry : resources.entrySet()) {
                            if (resEntry.getValue() > 0) {
                                if (holdResources.length() > 0) holdResources.append(" ");
                                holdResources.append(getResourceEmoji(resEntry.getKey()))
                                        .append(resEntry.getValue());
                                holdTotal += resEntry.getValue();
                            }
                        }

                        if (holdTotal > 0) {
                            String line = String.format("   📦 %s: %s (total: %d)",
                                    coord, holdResources.toString(), holdTotal);
                            if (line.length() > 74) {
                                line = line.substring(0, 71) + "...";
                            }
                            System.out.println(TUIColors.BOX_VERTICAL + " " +
                                    TUIUtils.padRight(line, 76) + " " + TUIColors.BOX_VERTICAL);
                            totalResources += holdTotal;
                            holdCount++;
                        }
                    }
                }

                if (holdCount > 0) {
                    String summary = String.format("   📊 Total: %d resources in %d holds",
                            totalResources, holdCount);
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + TUIUtils.padRight(summary, 76) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
            }
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + "   " +
                    TUIColors.DIM + "❌ Cargo data unavailable" + TUIColors.RESET +
                    " ".repeat(50) + TUIColors.BOX_VERTICAL);
        }
    }

    private void displayCrewStatus() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.GALAXY_PURPLE + TUIColors.BOLD + "👥 CREW QUARTERS:" + TUIColors.RESET +
                " ".repeat(60) + TUIColors.BOX_VERTICAL);

        Object crewMapObj = shipBoardData.get("crew_map");
        if (crewMapObj instanceof Map) {
            Map<?, ?> crewMap = (Map<?, ?>) crewMapObj;

            if (crewMap.isEmpty()) {
                System.out.println(TUIColors.BOX_VERTICAL + "   " +
                        TUIColors.DIM + "🏠 All quarters empty" + TUIColors.RESET +
                        " ".repeat(51) + TUIColors.BOX_VERTICAL);
            } else {
                int totalCrew = 0;
                int quarterCount = 0;

                for (Map.Entry<?, ?> entry : crewMap.entrySet()) {
                    Object crewObj = entry.getValue();
                    if (crewObj instanceof List) {
                        List<String> crew = (List<String>) crewObj;
                        String coord = formatCoordinates(entry.getKey());

                        if (!crew.isEmpty()) {
                            StringBuilder crewList = new StringBuilder();
                            Map<String, Integer> crewCount = new HashMap<>();

                            for (String crewMember : crew) {
                                crewCount.put(crewMember, crewCount.getOrDefault(crewMember, 0) + 1);
                            }

                            for (Map.Entry<String, Integer> crewEntry : crewCount.entrySet()) {
                                if (crewList.length() > 0) crewList.append(" ");
                                crewList.append(getCrewEmoji(crewEntry.getKey()))
                                        .append(crewEntry.getValue());
                            }

                            String line = String.format("   🏠 %s: %s (total: %d crew)",
                                    coord, crewList.toString(), crew.size());
                            if (line.length() > 74) {
                                line = line.substring(0, 71) + "...";
                            }
                            System.out.println(TUIColors.BOX_VERTICAL + " " +
                                    TUIUtils.padRight(line, 76) + " " + TUIColors.BOX_VERTICAL);
                            totalCrew += crew.size();
                            quarterCount++;
                        }
                    }
                }

                if (quarterCount > 0) {
                    String summary = String.format("   👨‍🚀 Total: %d crew members in %d quarters",
                            totalCrew, quarterCount);
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + TUIUtils.padRight(summary, 76) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
            }
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + "   " +
                    TUIColors.DIM + "❌ Crew data unavailable" + TUIColors.RESET +
                    " ".repeat(51) + TUIColors.BOX_VERTICAL);
        }
    }

    private void displayShipIntegrity() {
        boolean assemblingComplete = (boolean) shipBoardData.getOrDefault("assembling_terminated", false);
        boolean noErrors = (boolean) shipBoardData.getOrDefault("no_construction_errors", true);

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_PURPLE + TUIColors.BOLD + "🔧 SHIP INTEGRITY:" + TUIColors.RESET +
                " ".repeat(60) + TUIColors.BOX_VERTICAL);

        String assemblyStatus = assemblingComplete ?
                TUIColors.BRIGHT_GREEN + "✅ Assembly Complete" + TUIColors.RESET :
                TUIColors.BRIGHT_YELLOW + "🔧 Under Construction" + TUIColors.RESET;

        String structuralStatus = noErrors ?
                TUIColors.BRIGHT_GREEN + "✅ Structurally Sound" + TUIColors.RESET :
                TUIColors.BRIGHT_RED + "⚠️  Structural Issues Detected" + TUIColors.RESET;

        System.out.println(TUIColors.BOX_VERTICAL + "   " +
                TUIUtils.padRight("Assembly Status: " + assemblyStatus, 74) + " " + TUIColors.BOX_VERTICAL);
        System.out.println(TUIColors.BOX_VERTICAL + "   " +
                TUIUtils.padRight("Structural Status: " + structuralStatus, 74) + " " + TUIColors.BOX_VERTICAL);

        // Calculate ship statistics
        int componentCount = 0;
        if (grid != null) {
            for (List<Map<String, Object>> row : grid) {
                for (Map<String, Object> cell : row) {
                    if (cell != null && !cell.isEmpty()) {
                        componentCount++;
                    }
                }
            }
        }

        String statsLine = String.format("Components Installed: %d", componentCount);
        System.out.println(TUIColors.BOX_VERTICAL + "   " +
                TUIUtils.padRight(statsLine, 76) + " " + TUIColors.BOX_VERTICAL);
    }

    private String formatCoordinates(Object coordObj) {
        if (coordObj instanceof String) {
            String coordStr = (String) coordObj;
            if (coordStr.contains(",")) {
                String[] parts = coordStr.split(",");
                if (parts.length >= 2) {
                    return String.format("(%s,%s)", parts[0].trim(), parts[1].trim());
                }
            }
        }
        return coordObj.toString();
    }

    private String getResourceEmoji(String resourceType) {
        switch (resourceType.toUpperCase()) {
            case "RED": return "🔴";
            case "BLUE": return "🔵";
            case "GREEN": return "🟢";
            case "YELLOW": return "🟡";
            default: return "⚪";
        }
    }

    private String getCrewEmoji(String crewType) {
        switch (crewType.toUpperCase()) {
            case "NORMAL": return "👤";
            case "PURPLE_ALIEN": return "👽";
            case "BROWN_ALIEN": return "👾";
            default: return "👨‍🚀";
        }
    }
}