package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class TUIShipBoardView extends TUIGameViewManager.TUIComponentView {
    private final String player;
    private Map<String, Object> shipBoardData;
    private List<List<Map<String, Object>>> grid;
    private List<List<String>> cellTypes;
    private int gridWidth = 0;
    private int gridHeight = 0;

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
        String title = (player == null || isCurrentPlayer) ? "🚀 YOUR SPACECRAFT 🚀" :
                "🚀 " + player.toUpperCase() + "'S SPACECRAFT 🚀";

        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText(title, 80) + TUIColors.RESET);
        System.out.println();

        if (shipBoardData == null || grid == null || cellTypes == null) {
            String message = (player == null || isCurrentPlayer) ? "Awaiting ship data..." :
                    "Awaiting " + player + "'s ship data...";
            System.out.println(TUIColors.BRIGHT_CYAN + TUIUtils.centerText(message, 80) + TUIColors.RESET);
            return;
        }

        drawShipGrid();
        System.out.println();
        displayShipStatus();

        System.out.println("\n\n" + TUIColors.BRIGHT_CYAN + TUIColors.BOLD +
                "Press ENTER to continue..." + TUIColors.RESET);
    }

    private boolean isDynamicallyCurrentPlayer() {
        String currentGamePlayerName = gameTUI.getPlayerName();
        if (currentGamePlayerName == null) return false;
        if (player == null) return true;
        return player.equals(currentGamePlayerName);
    }

    private void drawShipGrid() {
        // Get offset values
        int boardXOffset = 0;
        int boardYOffset = 0;

        if (shipBoardData.containsKey("x_offset") && shipBoardData.containsKey("y_offset")) {
            boardXOffset = ((Number) shipBoardData.get("x_offset")).intValue();
            boardYOffset = ((Number) shipBoardData.get("y_offset")).intValue();
        }

        // Draw column headers (absolute coordinates)
        System.out.print("   ");
        for (int x = 0; x < gridWidth; x++) {
            System.out.printf("%2d ", x + boardXOffset);
        }
        System.out.println();

        // Draw top border
        System.out.print("  " + TUIColors.BOX_TOP_LEFT);
        for (int x = 0; x < gridWidth; x++) {
            System.out.print(TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL);
        }
        System.out.println(TUIColors.BOX_TOP_RIGHT);

        // Draw grid with row headers
        for (int y = 0; y < gridHeight; y++) {
            // Row number (absolute coordinate)
            System.out.printf("%2d" + TUIColors.BOX_VERTICAL, y + boardYOffset);

            // Grid cells
            for (int x = 0; x < gridWidth; x++) {
                String cellContent = getCellContent(x, y);
                System.out.print(" " + cellContent + " ");
            }
            System.out.println(TUIColors.BOX_VERTICAL);
        }

        // Draw bottom border
        System.out.print("  " + TUIColors.BOX_BOTTOM_LEFT);
        for (int x = 0; x < gridWidth; x++) {
            System.out.print(TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL + TUIColors.BOX_HORIZONTAL);
        }
        System.out.println(TUIColors.BOX_BOTTOM_RIGHT);
    }

    private String getCellContent(int x, int y) {
        String cellType = cellTypes.get(y).get(x);
        Map<String, Object> componentData = grid.get(y).get(x);

        switch (cellType) {
            case "EMPTY":
                return TUIColors.DIM + "·" + TUIColors.RESET;
            case "UNUSABLE":
                return TUIColors.BRIGHT_BLACK + "█" + TUIColors.RESET;
            case "OCCUPIED":
                if (componentData != null && !componentData.isEmpty()) {
                    return getComponentSymbol(componentData);
                } else {
                    return TUIColors.BRIGHT_GREEN + "?" + TUIColors.RESET;
                }
            default:
                return TUIColors.BRIGHT_RED + "!" + TUIColors.RESET;
        }
    }

    private String getComponentSymbol(Map<String, Object> component) {
        String type = (String) component.get("type");
        boolean isDouble = (boolean) component.getOrDefault("is_double", false);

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

        // Add double indicator
        if (isDouble) {
            return color + TUIColors.BOLD + symbol + TUIColors.RESET;
        }

        return color + symbol + TUIColors.RESET;
    }

    private void displayShipStatus() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "SHIP STATUS:" + TUIColors.RESET);
        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(60) +
                TUIColors.BOX_TOP_RIGHT);

        displayCosmicCredits();
        displayEnergySystemsStatus();
        displayCargoStatus();
        displayCrewStatus();

        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(60) +
                TUIColors.BOX_BOTTOM_RIGHT);
    }

    private void displayCosmicCredits() {
        Object creditsObj = shipBoardData.get("num_cosmic_credits");
        String creditsText = "💰 COSMIC CREDITS: ";

        if (creditsObj != null) {
            try {
                int credits = Integer.parseInt(creditsObj.toString());
                creditsText += TUIColors.STELLAR_YELLOW + String.format("%,d credits", credits) + TUIColors.RESET;

                if (credits >= 30) {
                    creditsText += " ✨ Wealthy!";
                } else if (credits >= 20) {
                    creditsText += " ⭐ Well-funded";
                } else if (credits >= 10) {
                    creditsText += " 💫 Modest";
                } else if (credits > 3) {
                    creditsText += " 🌟 Limited";
                } else {
                    creditsText += " 💸 Broke!";
                }
            } catch (NumberFormatException e) {
                creditsText += creditsObj.toString();
            }
        } else {
            creditsText += TUIColors.DIM + "Unknown" + TUIColors.RESET;
        }

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIUtils.padRight(creditsText, 58) + " " + TUIColors.BOX_VERTICAL);
    }

    private void displayEnergySystemsStatus() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_YELLOW + "⚡ ENERGY SYSTEMS:" + TUIColors.RESET +
                " ".repeat(44) + TUIColors.BOX_VERTICAL);

        Object batteryMapObj = shipBoardData.get("battery_map");
        if (batteryMapObj instanceof Map) {
            Map<?, Integer> batteryMap = (Map<?, Integer>) batteryMapObj;

            if (batteryMap.isEmpty()) {
                System.out.println(TUIColors.BOX_VERTICAL + "   " +
                        TUIColors.DIM + "No active energy systems" + TUIColors.RESET +
                        " ".repeat(25) + TUIColors.BOX_VERTICAL);
            } else {
                int totalBatteries = 0;
                int systemCount = 0;

                for (Map.Entry<?, Integer> entry : batteryMap.entrySet()) {
                    if (entry.getValue() > 0) {
                        String coord = formatCoordinates(entry.getKey());
                        String line = String.format("   • %s: %d batteries", coord, entry.getValue());
                        System.out.println(TUIColors.BOX_VERTICAL + " " +
                                TUIUtils.padRight(line, 58) + " " + TUIColors.BOX_VERTICAL);
                        totalBatteries += entry.getValue();
                        systemCount++;
                    }
                }

                if (systemCount > 0) {
                    String summary = String.format("   Total: %d batteries in %d systems", totalBatteries, systemCount);
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + TUIUtils.padRight(summary, 58) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
            }
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + "   " +
                    TUIColors.DIM + "No energy systems detected" + TUIColors.RESET +
                    " ".repeat(26) + TUIColors.BOX_VERTICAL);
        }
    }

    private void displayCargoStatus() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.STELLAR_YELLOW + "📦 CARGO HOLDS:" + TUIColors.RESET +
                " ".repeat(45) + TUIColors.BOX_VERTICAL);

        Object resourceMapObj = shipBoardData.get("resource_map");
        if (resourceMapObj instanceof Map) {
            Map<?, ?> resourceMap = (Map<?, ?>) resourceMapObj;

            if (resourceMap.isEmpty()) {
                System.out.println(TUIColors.BOX_VERTICAL + "   " +
                        TUIColors.DIM + "All cargo holds empty" + TUIColors.RESET +
                        " ".repeat(31) + TUIColors.BOX_VERTICAL);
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
                                if (holdResources.length() > 0) holdResources.append(", ");
                                holdResources.append(getResourceEmoji(resEntry.getKey()))
                                        .append(resEntry.getKey()).append(":").append(resEntry.getValue());
                                holdTotal += resEntry.getValue();
                            }
                        }

                        if (holdTotal > 0) {
                            String line = String.format("   • %s: %s", coord, holdResources.toString());
                            if (line.length() > 56) {
                                line = line.substring(0, 53) + "...";
                            }
                            System.out.println(TUIColors.BOX_VERTICAL + " " +
                                    TUIUtils.padRight(line, 58) + " " + TUIColors.BOX_VERTICAL);
                            totalResources += holdTotal;
                            holdCount++;
                        }
                    }
                }

                if (holdCount > 0) {
                    String summary = String.format("   Total: %d resources in %d holds", totalResources, holdCount);
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + TUIUtils.padRight(summary, 58) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
            }
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + "   " +
                    TUIColors.DIM + "No cargo detected" + TUIColors.RESET +
                    " ".repeat(36) + TUIColors.BOX_VERTICAL);
        }
    }

    private void displayCrewStatus() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.GALAXY_PURPLE + "👥 CREW QUARTERS:" + TUIColors.RESET +
                " ".repeat(43) + TUIColors.BOX_VERTICAL);

        Object crewMapObj = shipBoardData.get("crew_map");
        if (crewMapObj instanceof Map) {
            Map<?, ?> crewMap = (Map<?, ?>) crewMapObj;

            if (crewMap.isEmpty()) {
                System.out.println(TUIColors.BOX_VERTICAL + "   " +
                        TUIColors.DIM + "All quarters empty" + TUIColors.RESET +
                        " ".repeat(34) + TUIColors.BOX_VERTICAL);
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
                                if (crewList.length() > 0) crewList.append(", ");
                                crewList.append(getCrewEmoji(crewEntry.getKey()))
                                        .append(crewEntry.getKey()).append(":").append(crewEntry.getValue());
                            }

                            String line = String.format("   • %s: %s", coord, crewList.toString());
                            if (line.length() > 56) {
                                line = line.substring(0, 53) + "...";
                            }
                            System.out.println(TUIColors.BOX_VERTICAL + " " +
                                    TUIUtils.padRight(line, 58) + " " + TUIColors.BOX_VERTICAL);
                            totalCrew += crew.size();
                            quarterCount++;
                        }
                    }
                }

                if (quarterCount > 0) {
                    String summary = String.format("   Total: %d crew in %d quarters", totalCrew, quarterCount);
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + TUIUtils.padRight(summary, 58) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
            }
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + "   " +
                    TUIColors.DIM + "No crew detected" + TUIColors.RESET +
                    " ".repeat(37) + TUIColors.BOX_VERTICAL);
        }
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
            default: return "👤";
        }
    }
}