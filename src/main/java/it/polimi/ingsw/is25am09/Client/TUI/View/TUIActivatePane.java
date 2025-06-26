package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The type Tui activate pane.
 */
public class TUIActivatePane extends TUIGameStatePane {
    private final TUIGameViewManager viewManager;
    // Maps to store components that need activation (matching GUI implementation)
    private final Map<String, List<int[]>> engineCoordinates = new HashMap<>();
    private final Map<String, List<int[]>> cannonCoordinates = new HashMap<>();
    private int enginePower = 0;
    private int firePower = 0;

    /**
     * Instantiates a new Tui activate pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIActivatePane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
        this.viewManager = new TUIGameViewManager(gameTUI);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create animated title section
        pane.append(TUIColors.COSMIC_CYAN).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("⚡ SHIP SYSTEMS ACTIVATION ⚡", width))
                .append(TUIColors.RESET).append("\n\n");

        // Current player status
        pane.append(renderPlayerStatus(width)).append("\n");

        pane.append(renderCardDetails(width)).append("\n");

        // Current activation state and instructions
        pane.append(renderActivationInstructions(width)).append("\n");

        // Components to activate or battery removal
        pane.append(renderComponentsToActivate(width)).append("\n");

        // View commands
        pane.append(renderViewCommands(width));

        return pane.toString();
    }

    private String renderPlayerStatus(int width) {
        StringBuilder status = new StringBuilder();
        
        String currentPlayer = gameTUI.getCurrentPlayer();
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();
        
        if (!isCurrentPlayer && currentPlayer != null) {
            status.append(TUIColors.BRIGHT_YELLOW)
                    .append(TUIUtils.centerText("⏳ Waiting for " + currentPlayer + " to activate their ship systems...", width))
                    .append(TUIColors.RESET);
        } else if (isCurrentPlayer) {
            status.append(TUIColors.BRIGHT_GREEN)
                    .append(TUIUtils.centerText("🎯 YOUR TURN: Activate your ship's systems", width))
                    .append(TUIColors.RESET);
        }

        return status.toString();
    }

    private String renderActivationInstructions(int width) {
        StringBuilder instructions = new StringBuilder();
        
        int internalState = gameTUI.getInternalState();
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();

        if (!isCurrentPlayer) {
            return "";
        }

        String instructionText = getInternalStateInstructions(internalState);
        if (!instructionText.isEmpty()) {
            instructions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                    .append("MISSION BRIEFING:").append(TUIColors.RESET).append("\n");
            instructions.append(createInfoBox("Current Objective", instructionText, width - 4)).append("\n");
        }

        return instructions.toString();
    }

    private String renderComponentsToActivate(int width) {
        StringBuilder components = new StringBuilder();
        
        int internalState = gameTUI.getInternalState();
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();

        if (!isCurrentPlayer) {
            components.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                    .append("SPACECRAFT SYSTEMS:").append(TUIColors.RESET).append("\n");
            components.append(createInfoBox("System Status", "Waiting for active player to complete activation...", width - 4));
            return components.toString();
        }

        // Special case for battery removal state
        if (internalState == -5) {
            return renderBatteryRemovalSection(width);
        }

        // Engine activation state
        if (internalState == 0) {
            return renderEngineActivationSection(width);
        }

        // Cannon activation state  
        if (internalState == 1) {
            return renderCannonActivationSection(width);
        }

        // Default fallback
        components.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("SYSTEM ACTIVATION:").append(TUIColors.RESET).append("\n");
        components.append(createInfoBox("Status", "Processing activation state: " + internalState, width - 4));

        return components.toString();
    }

    private String renderBatteryRemovalSection(int width) {
        StringBuilder section = new StringBuilder();
        
        section.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append("⚠️ ENERGY CRISIS - BATTERY REMOVAL REQUIRED ⚠️").append(TUIColors.RESET).append("\n");

        // Get battery information from ship board
        Map<String, Object> shipBoardData = getYourShipBoardData();
        if (shipBoardData == null) {
            section.append(createInfoBox("Energy System Status", 
                    "⚠️ Ship data loading... Please wait for synchronization.", width - 4));
            return section.toString();
        }

        Map<String, Integer> batteryMap = safeCastToStringIntegerMap(shipBoardData.get("battery_map"));
        if (batteryMap == null || batteryMap.isEmpty()) {
            section.append(createInfoBox("Energy System Status", 
                    "No energy holders with batteries found on your ship.", width - 4));
            return section.toString();
        }

        StringBuilder batteryInfo = new StringBuilder();
        batteryInfo.append("🔋 ENERGY HOLDERS WITH BATTERIES:\n\n");
        
        for (Map.Entry<String, Integer> entry : batteryMap.entrySet()) {
            String coordString = entry.getKey(); // "x,y"
            int batteryCount = entry.getValue();
            
            String[] coords = coordString.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            
            // Create battery status bar
            String batteryBar = createBatteryStatusBar(batteryCount, 3);
            batteryInfo.append(String.format("📍 Position (%d, %d): %s [%d batteries]\n", 
                    x, y, batteryBar, batteryCount));
        }
        
        batteryInfo.append("\n").append(TUIColors.BRIGHT_YELLOW)
                .append("COMMAND: 'removebattery <x> <y>' - Remove battery from position")
                .append(TUIColors.RESET).append("\n");
        batteryInfo.append("Example: 'removebattery 2 3'");

        section.append(createInfoBox("Battery Management", batteryInfo.toString(), width - 4));

        return section.toString();
    }

    private String renderEngineActivationSection(int width) {
        StringBuilder section = new StringBuilder();
        
        section.append(TUIColors.BRIGHT_BLUE).append(TUIColors.BOLD)
                .append("🚀 ENGINE POWER ACTIVATION").append(TUIColors.RESET).append("\n");

        if (engineCoordinates.isEmpty()) {
            section.append(createInfoBox("Engine Status", 
                    "No engines available for activation found on your ship.", width - 4));
            return section.toString();
        }

        StringBuilder engineInfo = new StringBuilder();
        engineInfo.append("⚡ ENGINES TO ACTIVATE:\n\n");
        engineInfo.append(String.format("Current Engine Power: %d\n\n", enginePower));

        for (Map.Entry<String, List<int[]>> entry : engineCoordinates.entrySet()) {
            String engineType = entry.getKey();
            List<int[]> coordinates = entry.getValue();

            engineInfo.append(String.format("🔧 %s ENGINES:\n", engineType.toUpperCase()));
            
            for (int[] coord : coordinates) {
                int x = coord[0];
                int y = coord[1];
                
                engineInfo.append(String.format("  📍 Position (%d, %d)\n", x, y));
                engineInfo.append(String.format("     • 'acceptengine %d %d' - Accept engine power\n", x, y));
                engineInfo.append(String.format("     • 'declineengine %d %d' - Decline engine power\n", x, y));
                engineInfo.append("\n");
            }
        }

        section.append(createInfoBox("Engine Activation", engineInfo.toString(), width - 4));

        return section.toString();
    }

    private String renderCannonActivationSection(int width) {
        StringBuilder section = new StringBuilder();
        
        section.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append("🔫 CANNON POWER ACTIVATION").append(TUIColors.RESET).append("\n");

        if (cannonCoordinates.isEmpty()) {
            section.append(createInfoBox("Cannon Status", 
                    "No cannons available for activation found on your ship.", width - 4));
            return section.toString();
        }

        StringBuilder cannonInfo = new StringBuilder();
        cannonInfo.append("💥 CANNONS TO ACTIVATE:\n\n");
        cannonInfo.append(String.format("Current Fire Power: %d\n\n", firePower));

        for (Map.Entry<String, List<int[]>> entry : cannonCoordinates.entrySet()) {
            String cannonType = entry.getKey();
            List<int[]> coordinates = entry.getValue();

            cannonInfo.append(String.format("🔧 %s CANNONS:\n", cannonType.toUpperCase()));
            
            for (int[] coord : coordinates) {
                int x = coord[0];
                int y = coord[1];
                
                cannonInfo.append(String.format("  📍 Position (%d, %d)\n", x, y));
                cannonInfo.append(String.format("     • 'acceptcannon %d %d' - Accept fire power\n", x, y));
                cannonInfo.append(String.format("     • 'declinecannon %d %d' - Decline fire power\n", x, y));
                cannonInfo.append("\n");
            }
        }

        section.append(createInfoBox("Cannon Activation", cannonInfo.toString(), width - 4));

        return section.toString();
    }

    private String renderViewCommands(int width) {
        StringBuilder commands = new StringBuilder();

        commands.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("VIEW COMMANDS:").append(TUIColors.RESET).append("\n");

        String viewText = "• 'ship' - View your spacecraft status\n" +
                "• 'card' - View current mission card details\n" +
                "• 'help' - Show command help\n" +
                "• 'refresh' - Refresh display";

        commands.append(createInfoBox("Available Views", viewText, width - 4));

        return commands.toString();
    }

    private String getInternalStateInstructions(int internalState) {
        if (internalState == -5) {
            return "⚠️ ENERGY OVERLOAD: You need to remove a battery from an energy holder component to stabilize your ship's power systems.";
        } else if (internalState == 0) {
            return "🚀 ENGINE ACTIVATION: Review your engines and decide whether to accept or decline power from each engine. Engine power affects your ship's movement capabilities.";
        } else if (internalState == 1) {
            return "🔫 CANNON ACTIVATION: Review your cannons and decide whether to accept or decline fire power from each cannon. Fire power affects your combat capabilities.";
        } else {
            return "⚡ SYSTEM ACTIVATION: Processing ship systems activation (Internal state: " + internalState + ")";
        }
    }

    private String createBatteryStatusBar(int current, int max) {
        StringBuilder bar = new StringBuilder();
        int filled = Math.min(current, max);
        
        for (int i = 0; i < filled; i++) {
            bar.append(TUIColors.BRIGHT_GREEN).append("█").append(TUIColors.RESET);
        }
        for (int i = filled; i < max; i++) {
            bar.append(TUIColors.DIM).append("░").append(TUIColors.RESET);
        }
        
        return bar.toString();
    }

    private String getCardDetailsText() {
        String currentCard = gameTUI.getCurrentCard();
        if (currentCard == null || currentCard.isEmpty()) {
            return "";
        }

        Map<String, Object> localModel = gameTUI.getLocalModel();
        StringBuilder details = new StringBuilder();

        // Always show day_to_use
        Object dayToUse = localModel.get("day_to_use");
        if (dayToUse != null) {
            details.append("📅 Day to Use: ").append(dayToUse).append("\n");
        }

        // Show card-specific parameters
        switch (currentCard) {
            case "AbandonedShip":
                appendIfExists(details, "💰 Cosmic Credits", localModel.get("num_cosmic_credits"));
                appendIfExists(details, "👥 Price in Crew", localModel.get("price_in_crew"));
                break;

            case "AbandonedStation":
                appendIfExists(details, "👥 Crew Number Needed", localModel.get("crew_number_needed"));
                Object resources = localModel.get("resources");
                if (resources instanceof Map) {
                    details.append("📦 Available Resources:\n");
                    Map<String, Integer> resourcesMap = (Map<String, Integer>) resources;
                    for (Map.Entry<String, Integer> entry : resourcesMap.entrySet()) {
                        details.append("   ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
                    }
                }
                break;

            case "MeteorShower":
                Object meteorList = localModel.get("meteor_list");
                if (meteorList instanceof List) {
                    details.append("☄️ Meteor List:\n");
                    List<Map<String, Object>> meteors = (List<Map<String, Object>>) meteorList;
                    for (Map<String, Object> meteor : meteors) {
                        details.append(String.format("   Meteor %s: Size %s, Side %s\n",
                                meteor.get("index"), meteor.get("size"), meteor.get("side")));
                    }
                }
                break;

            case "Pirates":
                appendIfExists(details, "💰 Cosmic Credits", localModel.get("num_cosmic_credits"));
                appendIfExists(details, "🔫 Fire Power", localModel.get("fire_power"));
                Object shotsList = localModel.get("shots_list");
                if (shotsList instanceof List) {
                    details.append("🎯 Shots List:\n");
                    List<Map<String, Object>> shots = (List<Map<String, Object>>) shotsList;
                    for (Map<String, Object> shot : shots) {
                        details.append(String.format("   Shot %s: Size %s, Side %s\n",
                                shot.get("index"), shot.get("size"), shot.get("side")));
                    }
                }
                break;

            case "Planets":
                Object planetsMap = localModel.get("planets_map");
                if (planetsMap instanceof Map) {
                    details.append("🌍 Available Planets:\n");
                    Map<String, Map<String, Integer>> planets = (Map<String, Map<String, Integer>>) planetsMap;

                    for (Map.Entry<String, Map<String, Integer>> planetEntry : planets.entrySet()) {
                        String planetName = planetEntry.getKey(); // "planet 0", "planet 1", etc.
                        Map<String, Integer> planetResources = planetEntry.getValue();

                        details.append("   ").append(planetName).append(":\n");

                        if (planetResources.isEmpty()) {
                            details.append("      No resources available\n");
                        } else {
                            for (Map.Entry<String, Integer> resourceEntry : planetResources.entrySet()) {
                                details.append("      ").append(resourceEntry.getKey()).append(": ").append(resourceEntry.getValue()).append("\n");
                            }
                        }
                    }
                } else {
                    details.append("🌍 No planets information available.\n");
                }
                break;

            case "Slavers":
                appendIfExists(details, "💰 Cosmic Credits", localModel.get("num_cosmic_credits"));
                appendIfExists(details, "🔫 Fire Power", localModel.get("fire_power"));
                appendIfExists(details, "👥 Crew to Remove", localModel.get("crew_number_to_remove"));
                break;

            case "Smugglers":
                appendIfExists(details, "⚠️ Penalty Points", localModel.get("penalty_points"));
                appendIfExists(details, "🔫 Fire Power", localModel.get("fire_power"));
                appendIfExists(details, "🎁 Reward", localModel.get("reward"));
                break;

            case "WarZone":
                Object warZoneLines = localModel.get("war_zone_lines");
                if (warZoneLines instanceof List) {
                    details.append("⚔️ War Zone Lines:\n");
                    List<String> lines = (List<String>) warZoneLines;
                    for (String line : lines) {
                        details.append("   ").append(line).append("\n");
                    }
                }

                Object penaltyLines = localModel.get("penalty_lines");
                if (penaltyLines instanceof List) {
                    details.append("💥 Penalty Lines:\n");
                    List<String> lines = (List<String>) penaltyLines;
                    for (String line : lines) {
                        details.append("   ").append(line).append("\n");
                    }
                }

                Object penaltyValues = localModel.get("penalty_values");
                if (penaltyValues instanceof List) {
                    details.append("📊 Penalty Values:\n");
                    List<Integer> values = (List<Integer>) penaltyValues;
                    for (int i = 0; i < values.size(); i++) {
                        details.append("   Position ").append(i).append(": ").append(values.get(i)).append("\n");
                    }
                }

                Object warShotsList = localModel.get("shots_list");
                if (warShotsList instanceof List) {
                    details.append("🎯 Shots List:\n");
                    List<Map<String, Object>> shots = (List<Map<String, Object>>) warShotsList;
                    for (Map<String, Object> shot : shots) {
                        details.append(String.format("   Shot %s: Size %s, Side %s\n",
                                shot.get("index"), shot.get("size"), shot.get("side")));
                    }
                }

                appendIfExists(details, "📊 Penalty Line", localModel.get("penalty_line"));
                break;

            default:
                details.append("ℹ️ No specific parameters available for this card type.\n");
                break;
        }

        return details.toString().trim();
    }

    private void appendIfExists(StringBuilder sb, String label, Object value) {
        if (value != null) {
            sb.append(label).append(": ").append(value).append("\n");
        }
    }

    private String renderCardDetails(int width) {
        String cardDetailsText = getCardDetailsText();
        if (cardDetailsText.isEmpty()) {
            return createInfoBox("Mission Details", "No mission card is currently active.", width - 4) + "\n";
        }
        return createInfoBox("Mission Details", cardDetailsText, width - 4) + "\n";
    }

    private void showCardDetails() {
        String currentCard = gameTUI.getCurrentCard();
        if (currentCard == null || currentCard.isEmpty()) {
            gameTUI.showMessage("❌ No mission card is currently active.", TUIColors.BRIGHT_RED);
            return;
        }

        StringBuilder details = new StringBuilder();

        details.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("=== MISSION CARD DETAILS ===").append(TUIColors.RESET).append("\n\n");

        details.append(TUIColors.STELLAR_YELLOW).append("Card: ").append(currentCard).append(TUIColors.RESET).append("\n\n");

        // Get the core card details text
        String cardDetailsText = getCardDetailsText();

        if (!cardDetailsText.isEmpty()) {
            // Add colors for the popup version
            String coloredDetails = cardDetailsText
                    .replaceAll("📅 Day to Use:", TUIColors.BRIGHT_GREEN + "📅 Day to Use:" + TUIColors.RESET)
                    .replaceAll("💰 Cosmic Credits:", TUIColors.BRIGHT_YELLOW + "💰 Cosmic Credits:" + TUIColors.RESET)
                    .replaceAll("👥 ", TUIColors.BRIGHT_BLUE + "👥 " + TUIColors.RESET)
                    .replaceAll("🔫 Fire Power:", TUIColors.BRIGHT_RED + "🔫 Fire Power:" + TUIColors.RESET)
                    .replaceAll("📦 Available Resources:", TUIColors.BRIGHT_BLUE + "📦 Available Resources:" + TUIColors.RESET)
                    .replaceAll("☄️ Meteor List:", TUIColors.BRIGHT_RED + "☄️ Meteor List:" + TUIColors.RESET)
                    .replaceAll("🎯 Shots List:", TUIColors.BRIGHT_RED + "🎯 Shots List:" + TUIColors.RESET)
                    .replaceAll("🌍 Available Planets:", TUIColors.BRIGHT_GREEN + "🌍 Available Planets:" + TUIColors.RESET)
                    .replaceAll("⚔️ War Zone Lines:", TUIColors.BRIGHT_RED + "⚔️ War Zone Lines:" + TUIColors.RESET)
                    .replaceAll("💥 Penalty Lines:", TUIColors.BRIGHT_YELLOW + "💥 Penalty Lines:" + TUIColors.RESET)
                    .replaceAll("📊 ", TUIColors.BRIGHT_CYAN + "📊 " + TUIColors.RESET)
                    .replaceAll("⚠️ Penalty Points:", TUIColors.BRIGHT_YELLOW + "⚠️ Penalty Points:" + TUIColors.RESET)
                    .replaceAll("🎁 Reward:", TUIColors.BRIGHT_GREEN + "🎁 Reward:" + TUIColors.RESET);

            details.append(coloredDetails);
        } else {
            details.append(TUIColors.BRIGHT_WHITE).append("ℹ️ No specific parameters available for this card type.").append(TUIColors.RESET);
        }

        gameTUI.showMessage(details.toString(), TUIColors.RESET);
    }
    @Override
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String[] parts = input.trim().toLowerCase().split("\\s+");
        String command = parts[0];

        try {
            switch (command) {
                // View commands
                case "ship":
                    viewManager.showView("shipBoard");
                    break;
                // Aggiungi questo case nel switch dell'handleInput di TUIActivatePane, dopo case "ship":

                case "card":
                    showCardDetails();
                    break;

                // General commands
                case "help":
                    showHelp();
                    break;
                case "refresh":
                    updateState();
                    break;

                // Battery removal command
                case "removebattery":
                    if (parts.length >= 3) {
                        handleRemoveBattery(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: removebattery <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;

                // Engine activation commands
                case "acceptengine":
                    if (parts.length >= 3) {
                        handleAcceptEngine(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: acceptengine <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "declineengine":
                    if (parts.length >= 3) {
                        handleDeclineEngine(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: declineengine <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;

                // Cannon activation commands
                case "acceptcannon":
                    if (parts.length >= 3) {
                        handleAcceptCannon(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: acceptcannon <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "declinecannon":
                    if (parts.length >= 3) {
                        handleDeclineCannon(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: declinecannon <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;

                default:
                    gameTUI.showMessage("❌ Unknown command: " + command + ". Type 'help' for available commands.", TUIColors.BRIGHT_RED);
                    break;
            }
        } catch (Exception e) {
            gameTUI.showMessage("❌ Error processing command: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    private void handleRemoveBattery(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("removeBattery", x, y);
            gameTUI.showMessage("🔋 Battery removal command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleAcceptEngine(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("acceptEnginePower", x, y);
            
            // Remove from local tracking (matching GUI behavior)
            removeComponentFromList(engineCoordinates, x, y);
            
            gameTUI.showMessage("🚀 Engine power accepted for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleDeclineEngine(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("declineEnginePower", x, y);
            
            // Remove from local tracking (matching GUI behavior)
            removeComponentFromList(engineCoordinates, x, y);
            
            gameTUI.showMessage("🚀 Engine power declined for position (" + x + ", " + y + ")", TUIColors.BRIGHT_YELLOW);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleAcceptCannon(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("acceptFirePower", x, y);
            
            // Remove from local tracking (matching GUI behavior)
            removeComponentFromList(cannonCoordinates, x, y);
            
            gameTUI.showMessage("🔫 Cannon power accepted for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleDeclineCannon(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("declineFirePower", x, y);
            
            // Remove from local tracking (matching GUI behavior)
            removeComponentFromList(cannonCoordinates, x, y);
            
            gameTUI.showMessage("🔫 Cannon power declined for position (" + x + ", " + y + ")", TUIColors.BRIGHT_YELLOW);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void removeComponentFromList(Map<String, List<int[]>> componentsMap, int x, int y) {
        for (List<int[]> coordinates : componentsMap.values()) {
            Iterator<int[]> iterator = coordinates.iterator();
            while (iterator.hasNext()) {
                int[] coord = iterator.next();
                if (coord[0] == x && coord[1] == y) {
                    iterator.remove();
                    return;
                }
            }
        }
    }

    private void openAllViews() {
        gameTUI.showMessage("📺 Opening all views...", TUIColors.BRIGHT_CYAN);
        viewManager.showView("shipBoard");
        viewManager.showView("assemblingBoard");
        viewManager.showView("handledComponent");
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append("=== SHIP SYSTEMS ACTIVATION COMMANDS ===").append(TUIColors.RESET).append("\n\n");

        help.append(TUIColors.BRIGHT_CYAN).append("View Commands:").append(TUIColors.RESET).append("\n");
        help.append("• ship - View your spacecraft systems\n");
        help.append("• card - View current mission card details\n");

        int internalState = gameTUI.getInternalState();

        if (internalState == -5) {
            help.append(TUIColors.BRIGHT_RED).append("Battery Management:").append(TUIColors.RESET).append("\n");
            help.append("• removebattery <x> <y> - Remove battery from position\n\n");
        } else if (internalState == 0) {
            help.append(TUIColors.BRIGHT_BLUE).append("Engine Activation:").append(TUIColors.RESET).append("\n");
            help.append("• acceptengine <x> <y> - Accept engine power\n");
            help.append("• declineengine <x> <y> - Decline engine power\n\n");
        } else if (internalState == 1) {
            help.append(TUIColors.BRIGHT_RED).append("Cannon Activation:").append(TUIColors.RESET).append("\n");
            help.append("• acceptcannon <x> <y> - Accept cannon fire power\n");
            help.append("• declinecannon <x> <y> - Decline cannon fire power\n\n");
        }

        help.append(TUIColors.BRIGHT_WHITE).append("General:").append(TUIColors.RESET).append("\n");
        help.append("• help - Show this help\n");
        help.append("• refresh - Refresh display\n");

        gameTUI.showMessage(help.toString(), TUIColors.RESET);
    }

    @Override
    public void updateState() {
        updateComponentsFromModel();
    }

    @Override
    public void updateCardParameters() {
        updateComponentsFromModel();
    }

    @Override
    public void handleParameterUpdate(String parameterName, Object value) {
        switch (parameterName) {
            case "double_engines":
                // Clear and update engine coordinates
                engineCoordinates.clear();
                List<int[]> doubleEngines = safeCastToIntArrayList(value);
                if (!doubleEngines.isEmpty()) {
                    engineCoordinates.put("double", doubleEngines);
                }
                break;

            case "double_cannons":
                // Clear and update cannon coordinates
                cannonCoordinates.clear();
                List<int[]> doubleCannons = safeCastToIntArrayList(value);
                if (!doubleCannons.isEmpty()) {
                    cannonCoordinates.put("double", doubleCannons);
                }
                break;

            case "your_ship_board":
                // Update ship board data
                updateState();
                break;

            case "battery_map":
                // Battery map updates are handled through your_ship_board
                if (gameTUI.getInternalState() == -5) {
                    updateState();
                }
                break;

            default:
                // Handle other parameter updates as needed
                break;
        }
    }

    @Override
    public void processActivationMessage(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        // Parse engine messages (matching GUI implementation)
        if (message.contains("Found double engine at coordinates")) {
            Pattern pattern = Pattern.compile("Found double engine at coordinates: (\\d+), (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                int x = Integer.parseInt(matcher.group(1));
                int y = Integer.parseInt(matcher.group(2));

                if (!engineCoordinates.containsKey("double")) {
                    engineCoordinates.put("double", new ArrayList<>());
                }
                engineCoordinates.get("double").add(new int[]{x, y});
                gameTUI.showMessage("🚀 Engine found at position (" + x + ", " + y + ")", TUIColors.BRIGHT_BLUE);
            }
        }
        // Parse cannon messages
        else if (message.contains("Found double cannon at coordinates")) {
            Pattern pattern = Pattern.compile("Found double cannon at coordinates: (\\d+), (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                int x = Integer.parseInt(matcher.group(1));
                int y = Integer.parseInt(matcher.group(2));

                if (!cannonCoordinates.containsKey("double")) {
                    cannonCoordinates.put("double", new ArrayList<>());
                }
                cannonCoordinates.get("double").add(new int[]{x, y});
                gameTUI.showMessage("🔫 Cannon found at position (" + x + ", " + y + ")", TUIColors.BRIGHT_RED);
            }
        }
        // Parse power messages
        else if (message.contains("Actual engine power")) {
            Pattern pattern = Pattern.compile("Actual engine power: (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                enginePower = Integer.parseInt(matcher.group(1));
                gameTUI.showMessage("⚡ Engine power updated: " + enginePower, TUIColors.BRIGHT_GREEN);
            }
        }
        else if (message.contains("Actual fire power")) {
            Pattern pattern = Pattern.compile("Actual fire power: (\\d+)");
            Matcher matcher = pattern.matcher(message);
            if (matcher.find()) {
                firePower = Integer.parseInt(matcher.group(1));
                gameTUI.showMessage("💥 Fire power updated: " + firePower, TUIColors.BRIGHT_GREEN);
            }
        }
    }

    private void updateComponentsFromModel() {
        engineCoordinates.clear();
        cannonCoordinates.clear();

        Map<String, Object> localModel = gameTUI.getLocalModel();

        // Update double engines from model coordinates
        if (localModel.containsKey("double_engines")) {
            List<int[]> doubleEngines = safeCastToIntArrayList(localModel.get("double_engines"));
            if (doubleEngines != null && !doubleEngines.isEmpty()) {
                engineCoordinates.put("double", doubleEngines);
            }
        }

        // Update double cannons from model coordinates
        if (localModel.containsKey("double_cannons")) {
            List<int[]> doubleCannons = safeCastToIntArrayList(localModel.get("double_cannons"));
            if (doubleCannons != null && !doubleCannons.isEmpty()) {
                cannonCoordinates.put("double", doubleCannons);
            }
        }
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("your_ship_board".equals(key)) {
            updateState();
        }
    }

    // Helper methods matching GUI functionality
    private Map<String, Object> getYourShipBoardData() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Map<String, Object> shipBoardData = (Map<String, Object>) localModel.get("your_ship_board");

        if (shipBoardData == null) {
            return null;
        }

        // For ActivatePane, we primarily check battery_map
        if (!shipBoardData.containsKey("battery_map")) {
            return null;
        }

        return shipBoardData;
    }

    private Map<String, Integer> safeCastToStringIntegerMap(Object obj) {
        if (obj instanceof Map) {
            try {
                return (Map<String, Integer>) obj;
            } catch (ClassCastException e) {
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private List<int[]> safeCastToIntArrayList(Object obj) {
        if (obj == null) {
            return new ArrayList<>();
        }

        if (!(obj instanceof List)) {
            return new ArrayList<>();
        }

        try {
            List<?> list = (List<?>) obj;
            List<int[]> result = new ArrayList<>();

            for (Object item : list) {
                if (item instanceof int[]) {
                    result.add((int[]) item);
                } else if (item instanceof String) {
                    // Parse coordinate strings like "1,2" or "[1,2]"
                    try {
                        String str = (String) item;
                        str = str.replace("[", "").replace("]", "").trim();
                        String[] parts = str.split(",");
                        if (parts.length == 2) {
                            int x = Integer.parseInt(parts[0].trim());
                            int y = Integer.parseInt(parts[1].trim());
                            result.add(new int[]{x, y});
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid coordinate strings
                    }
                } else if (item instanceof List) {
                    // Parse coordinate lists like [1, 2]
                    try {
                        List<?> coordList = (List<?>) item;
                        if (coordList.size() == 2 &&
                                coordList.get(0) instanceof Number &&
                                coordList.get(1) instanceof Number) {
                            int x = ((Number) coordList.get(0)).intValue();
                            int y = ((Number) coordList.get(1)).intValue();
                            result.add(new int[]{x, y});
                        }
                    } catch (Exception e) {
                        // Skip invalid coordinate lists
                    }
                }
            }

            return result;

        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}