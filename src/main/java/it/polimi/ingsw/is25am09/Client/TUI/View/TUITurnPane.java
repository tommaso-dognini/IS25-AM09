package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The type Tui turn pane.
 */
public class TUITurnPane extends TUIGameStatePane {
    private final TUIGameViewManager viewManager;
    private Map<Integer, String> planetOccupationStatus = new HashMap<>();
    private String currentCardDescription = "";
    private String lastShipErrorMessage = "";
    
    // Maps per gestire attivazione motori e cannoni (come nella GUI)
    private final Map<String, List<int[]>> engineCoordinates = new HashMap<>(); 
    private final Map<String, List<int[]>> cannonCoordinates = new HashMap<>();
    private int enginePower = 0;
    private int firePower = 0;

    /**
     * Instantiates a new Tui turn pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUITurnPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
        this.viewManager = new TUIGameViewManager(gameTUI);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create animated title section
        pane.append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("⚡ MISSION EXECUTION PHASE ⚡", width))
                .append(TUIColors.RESET).append("\n\n");

        // Current card info
        pane.append(renderCurrentCardInfo(width)).append("\n");

        pane.append(renderCardDetails(width)).append("\n");

        // Turn status
        pane.append(renderTurnStatus(width)).append("\n");

        // Current state actions
        pane.append(renderCurrentActions(width));

        return pane.toString();
    }

    private String renderCurrentCardInfo(int width) {
        StringBuilder info = new StringBuilder();
        
        String currentCard = gameTUI.getCurrentCard();
        if (currentCard == null || currentCard.isEmpty()) {
            currentCard = "No Mission Active";
        }

        // Card title
        info.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("CURRENT MISSION: ").append(TUIColors.STELLAR_YELLOW)
                .append(currentCard.toUpperCase()).append(TUIColors.RESET).append("\n");

        // Card description box
        String description = getCardDescription(currentCard);
        if (!description.isEmpty()) {
            info.append(createInfoBox("Mission Briefing", description, width - 4)).append("\n");
        }

        return info.toString();
    }

    private String renderTurnStatus(int width) {
        StringBuilder status = new StringBuilder();
        
        String currentPlayer = gameTUI.getCurrentPlayer();
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();
        int internalState = gameTUI.getInternalState();
        
        if (!isCurrentPlayer && currentPlayer != null) {
            status.append(TUIColors.BRIGHT_YELLOW)
                    .append(TUIUtils.centerText("⏳ Waiting for " + currentPlayer + " to complete their mission...", width))
                    .append(TUIColors.RESET).append("\n");
        } else if (isCurrentPlayer) {
            String statusText = getInternalStateDescription(internalState);
            status.append(TUIColors.BRIGHT_GREEN)
                    .append(TUIUtils.centerText("🎯 YOUR TURN: " + statusText, width))
                    .append(TUIColors.RESET).append("\n");
        }

        return status.toString();
    }

    private String renderCurrentActions(int width) {
        StringBuilder actions = new StringBuilder();
        
        boolean isCurrentPlayer = gameTUI.isCurrentPlayer();
        if (!isCurrentPlayer) {
            // Show view commands only
            actions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                    .append("AVAILABLE VIEWS:").append(TUIColors.RESET).append("\n");
            actions.append(createInfoBox("View Commands", getViewCommandsText(), width - 4));
            return actions.toString();
        }

        int internalState = gameTUI.getInternalState();
        String currentCard = gameTUI.getCurrentCard();

        // Special case for battery removal
        if (internalState == -5) {
            actions.append(renderBatteryRemovalActions(width));
            return actions.toString();
        }

        // Card-specific actions
        actions.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("MISSION ACTIONS:").append(TUIColors.RESET).append("\n");

        String cardActions = getCardSpecificActions(currentCard, internalState);
        if (!cardActions.isEmpty()) {
            actions.append(createInfoBox("Available Actions", cardActions, width - 4)).append("\n");
        }

        // Always show view commands
        actions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("VIEW COMMANDS:").append(TUIColors.RESET).append("\n");
        actions.append(createInfoBox("View Options", getViewCommandsText(), width - 4));

        return actions.toString();
    }

    private String renderBatteryRemovalActions(int width) {
        StringBuilder actions = new StringBuilder();
        
        actions.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append("⚠️ ENERGY CRISIS - BATTERY REMOVAL REQUIRED ⚠️").append(TUIColors.RESET).append("\n\n");

        // Get battery information from ship board
        Map<String, Object> shipBoardData = getYourShipBoardData();
        if (shipBoardData == null) {
            actions.append(TUIColors.BRIGHT_YELLOW)
                    .append(TUIUtils.centerText("⚠️ Ship data loading... Please wait.", width))
                    .append(TUIColors.RESET);
            return actions.toString();
        }

        Map<String, Integer> batteryMap = safeCastToStringIntegerMap(shipBoardData.get("battery_map"));
        if (batteryMap == null || batteryMap.isEmpty()) {
            actions.append(TUIColors.BRIGHT_YELLOW)
                    .append(TUIUtils.centerText("No energy holders with batteries found.", width))
                    .append(TUIColors.RESET);
            return actions.toString();
        }

        StringBuilder batteryInfo = new StringBuilder();
        batteryInfo.append("Energy Holders with Batteries:\n\n");
        
        for (Map.Entry<String, Integer> entry : batteryMap.entrySet()) {
            String coordString = entry.getKey(); // "x,y"
            int batteryCount = entry.getValue();
            
            String[] coords = coordString.split(",");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            
            batteryInfo.append(String.format("🔋 Position (%d, %d): %d batteries\n", x, y, batteryCount));
        }
        
        batteryInfo.append("\nCommand: 'removebattery <x> <y>' - Remove battery from position\n");
        batteryInfo.append("Example: 'removebattery 2 3'");

        actions.append(createInfoBox("Battery Removal", batteryInfo.toString(), width - 4)).append("\n");
        
        // Show view commands as well
        actions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("VIEW COMMANDS:").append(TUIColors.RESET).append("\n");
        actions.append(createInfoBox("View Options", getViewCommandsText(), width - 4));

        return actions.toString();
    }

    private String getCardDescription(String cardName) {
        if (cardName == null) return "";
        
        switch (cardName) {
            case "AbandonedShip":
                return "An abandoned ship drifts in space. You can salvage it for resources, but removing crew might be required.";
            case "AbandonedStation":
                return "A deserted space station offers trading opportunities. Exchange resources carefully.";
            case "MeteorShower":
                return "Dangerous meteors threaten your ship. Roll dice to determine impact and activate defenses.";
            case "Pirates":
                return "Space pirates attack! Defend yourself or negotiate. Combat may be unavoidable.";
            case "Planets":
                return "Planetary destinations offer resource trading opportunities. Choose wisely.";
            case "Slavers":
                return "Slavers seek to capture your crew. Protect your inhabitants or face consequences.";
            case "Smugglers":
                return "Smugglers offer illicit trades. Rare goods and power sources at a price.";
            case "WarZone":
                return "You've entered a dangerous war zone. Multiple threats require careful navigation.";
            case "Epidemy":
                return "A deadly epidemic spreads automatically. No action required.";
            case "OpenSpace":
                return "Safe travel through open space. Automatic navigation in progress.";
            case "StarDust":
                return "Cosmic dust clouds provide automatic benefits. No action needed.";
            default:
                return currentCardDescription.isEmpty() ? "Mission details will be provided..." : currentCardDescription;
        }
    }

    private String getInternalStateDescription(int state) {
        if (state == -5) {
            return "Remove a battery from an energy holder";
        }
        
        String currentCard = gameTUI.getCurrentCard();
        switch (currentCard) {
            case "AbandonedShip":
                return getAbandonedShipStateDesc(state);
            case "AbandonedStation":
                return getAbandonedStationStateDesc(state);
            case "MeteorShower":
                return getMeteorShowerStateDesc(state);
            case "Pirates":
                return getPiratesStateDesc(state);
            case "Planets":
                return getPlanetsStateDesc(state);
            case "Slavers":
                return getSlaversStateDesc(state);
            case "Smugglers":
                return getSmugglersStateDesc(state);
            case "WarZone":
                return getWarZoneStateDesc(state);
            default:
                return "Execute mission (State: " + state + ")";
        }
    }

    private String getAbandonedShipStateDesc(int state) {
        switch (state) {
            case 0: return "Accept salvage payment or decline";
            case 2: return "Remove crew members from ship";
            default: return "Processing abandoned ship";
        }
    }

    private String getAbandonedStationStateDesc(int state) {
        switch (state) {
            case 0: return "Accept station trade or decline";
            case 1: return "Manage resource exchange";
            default: return "Processing station interaction";
        }
    }

    private String getMeteorShowerStateDesc(int state) {
        switch (state) {
            case 0: return "Roll meteor dice to determine damage";
            case 1: return "Apply meteor effects";
            case 2: return "Activate shield protection";
            case 3: return "Activate double cannon defense";
            default: return "Processing meteor shower";
        }
    }

    private String getPiratesStateDesc(int state) {
        switch (state) {
            case 1: return "Roll combat dice";
            case 2: return "Apply combat effects";
            case 3: return "Activate shield defense";
            case 4: return "Accept pirate reward or decline";
            default: return "Processing pirate encounter";
        }
    }

    private String getPlanetsStateDesc(int state) {
        switch (state) {
            case 0: return "Choose planet destination or decline";
            case 2: return "Manage planetary resource trade";
            default: return "Processing planetary visit";
        }
    }

    private String getSlaversStateDesc(int state) {
        switch (state) {
            case 1: return "Remove inhabitants from ship";
            case 4: return "Accept slaver reward or decline";
            default: return "Processing slaver encounter";
        }
    }

    private String getSmugglersStateDesc(int state) {
        switch (state) {
            case 1: return "Accept smuggler trade or decline";
            case 2: return "Remove rare goods";
            case 3: return "Remove battery from component";
            case 4: return "Manage smuggler resource exchange";
            default: return "Processing smuggler trade";
        }
    }

    private String getWarZoneStateDesc(int state) {
        switch (state) {
            case 2: return "Remove crew from dangerous areas";
            case 3: return "Remove resources from ship";
            case 4: return "Roll combat dice";
            case 5: return "Activate shield protection";
            case 6: return "Apply war zone effects";
            default: return "Processing war zone navigation";
        }
    }

    private String getCardSpecificActions(String cardName, int internalState) {
        if (cardName == null) return "";
        
        switch (cardName) {
            case "AbandonedShip":
                return getAbandonedShipActions(internalState);
            case "AbandonedStation":
                return getAbandonedStationActions(internalState);
            case "MeteorShower":
                return getMeteorShowerActions(internalState);
            case "Pirates":
                return getPiratesActions(internalState);
            case "Planets":
                return getPlanetsActions(internalState);
            case "Slavers":
                return getSlaversActions(internalState);
            case "Smugglers":
                return getSmugglersActions(internalState);
            case "WarZone":
                return getWarZoneActions(internalState);
            default:
                return "";
        }
    }

    private String getAbandonedShipActions(int state) {
        switch (state) {
            case 0:
                return "• 'accept' - Accept salvage payment and reward\n" +
                       "• 'decline' - Refuse the salvage opportunity";
            case 2:
                return "• 'removeastro <x> <y>' - Remove crew member at coordinates\n" +
                       "Example: 'removeastro 2 3'";
            default:
                return "";
        }
    }

    private String getAbandonedStationActions(int state) {
        switch (state) {
            case 0:
                return "• 'accept' - Accept station trading opportunity\n" +
                       "• 'decline' - Skip station interaction";
            case 1:
                StringBuilder stationActions = new StringBuilder();
                
                // Show available station resources
                Map<String, Object> localModel = gameTUI.getLocalModel();
                Map<String, Integer> cardResources = safeCastToResourceMap(localModel.get("card_resources"));
                
                if (cardResources != null && !cardResources.isEmpty()) {
                    stationActions.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                            .append("🛰️ STATION RESOURCES AVAILABLE:")
                            .append(TUIColors.RESET).append("\n");
                    
                    for (Map.Entry<String, Integer> entry : cardResources.entrySet()) {
                        String resourceType = entry.getKey();
                        Integer quantity = entry.getValue();
                        if (quantity > 0) {
                            String emoji = getResourceEmoji(resourceType);
                            stationActions.append(String.format("   %s %s: %d available\n", 
                                    emoji, formatResourceType(resourceType), quantity));
                        }
                    }
                    stationActions.append("\n");
                }
                
                stationActions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                        .append("TRADING COMMANDS:")
                        .append(TUIColors.RESET).append("\n");
                stationActions.append("• 'addres <type> <amount> <x> <y>' - Take resources from station\n");
                stationActions.append("• 'removeres <type> <amount> <x> <y>' - Give resources to station\n");
                stationActions.append("• 'stop' - Complete station trade\n\n");
                stationActions.append("Resource types: red, yellow, green, blue\n");
                stationActions.append("Examples: 'addres red 2 8 9', 'removeres blue 1 8 9'\n");
                
                return stationActions.toString();
            default:
                return "";
        }
    }

    private String getMeteorShowerActions(int state) {
        switch (state) {
            case 0:
                return "• 'rollmeteor' - Roll meteor dice to determine damage";
            case 1:
                return "• 'apply' - Apply meteor shower effects";
            case 2:
                return "• 'shield <x> <y>' - Activate shield at coordinates\n" +
                       "• 'declineshield' - Don't use shield protection";
            case 3:
                return "• 'doublecannon <x> <y>' - Activate double cannon at coordinates\n" +
                       "• 'declinecannon' - Don't use double cannon";
            default:
                return "";
        }
    }

    private String getPiratesActions(int state) {
        switch (state) {
            case 1:
                return "• 'rollshot' - Roll combat dice against pirates";
            case 2:
                return "• 'apply' - Apply combat effects";
            case 3:
                return "• 'shield <x> <y>' - Activate shield protection\n" +
                       "• 'declineshield' - Face combat without shield";
            case 4:
                return "• 'acceptreward' - Accept pirate's reward\n" +
                       "• 'declinereward' - Refuse the reward";
            default:
                return "";
        }
    }

    private String getPlanetsActions(int state) {
        switch (state) {
            case 0:
                StringBuilder planetActions = new StringBuilder();
                planetActions.append("• 'planet <index>' - Choose planet by index\n");
                planetActions.append("• 'decline' - Skip planetary visit\n\n");

                // Get planet data from local model (same as GUI)
                Map<String, Object> localModel = gameTUI.getLocalModel();
                Map<String, String> planetsList = safeCastToStringMap(localModel.get("planets_list"));

                if (planetsList != null && !planetsList.isEmpty()) {
                    planetActions.append("Available Planets:\n");
                    for (Map.Entry<String, String> entry : planetsList.entrySet()) {
                        String planetIndex = entry.getKey();
                        String occupationStatus = entry.getValue();

                        boolean isFree = "free".equalsIgnoreCase(occupationStatus);
                        String statusDisplay = isFree ? "Available" : "Occupied by " + occupationStatus;
                        String availabilityNote = isFree ? "" : " (Unavailable)";

                        planetActions.append(String.format("🪐 Planet %s: %s%s\n",
                                planetIndex, statusDisplay, availabilityNote));
                    }
                } else {
                    planetActions.append("⚠️ Planet data loading... Please wait.\n");
                }

                return planetActions.toString();
            case 2:
                StringBuilder tradeActions = new StringBuilder();
                
                // FIRST: Show available card resources prominently (same as GUI)
                Map<String, Object> localModel2 = gameTUI.getLocalModel();
                Map<String, Integer> cardResources = safeCastToResourceMap(localModel2.get("card_resources"));
                
                if (cardResources != null && !cardResources.isEmpty()) {
                    tradeActions.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                            .append("🌍 PLANETARY RESOURCES AVAILABLE:")
                            .append(TUIColors.RESET).append("\n");
                    
                    for (Map.Entry<String, Integer> entry : cardResources.entrySet()) {
                        String resourceType = entry.getKey();
                        Integer quantity = entry.getValue();
                        if (quantity > 0) {
                            String emoji = getResourceEmoji(resourceType);
                            tradeActions.append(String.format("   %s %s: %d available\n", 
                                    emoji, formatResourceType(resourceType), quantity));
                        }
                    }
                    tradeActions.append("\n");
                } else {
                    tradeActions.append(TUIColors.BRIGHT_YELLOW)
                            .append("⚠️ No planetary resources available for trade\n\n")
                            .append(TUIColors.RESET);
                }
                
                // SECOND: Show trading commands
                tradeActions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                        .append("TRADING COMMANDS:")
                        .append(TUIColors.RESET).append("\n");
                tradeActions.append("• 'addres <type> <amount> <x> <y>' - Take resources from planet\n");
                tradeActions.append("• 'removeres <type> <amount> <x> <y>' - Give resources to planet\n");
                tradeActions.append("• 'stop' - Complete planetary trade\n\n");
                tradeActions.append("Resource types: red, yellow, green, blue\n");
                tradeActions.append("Examples: 'addres red 2 8 9', 'removeres blue 1 8 9'\n");
                
                return tradeActions.toString();
            default:
                return "";
        }
    }

    // Add this method to the TUITurnPane class
    private Map<String, String> safeCastToStringMap(Object obj) {
        if (obj instanceof Map) {
            try {
                Map<?, ?> map = (Map<?, ?>) obj;
                // Verify that keys and values are strings
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (!(entry.getKey() instanceof String) || !(entry.getValue() instanceof String)) {
                        System.err.println("Warning: Map contains non-String keys/values");
                        return new HashMap<>();
                    }
                }
                return (Map<String, String>) obj;
            } catch (Exception e) {
                System.err.println("Error casting to Map<String, String>: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }

    private String getSlaversActions(int state) {
        switch (state) {
            case 1:
                return "• 'removeinhabitant <x> <y>' - Remove inhabitant at coordinates\n" +
                       "Example: 'removeinhabitant 3 2'";
            case 4:
                return "• 'acceptreward' - Accept slaver's compensation\n" +
                       "• 'declinereward' - Refuse compensation";
            default:
                return "";
        }
    }

    private String getSmugglersActions(int state) {
        switch (state) {
            case 1:
                return "• 'accept' - Accept smuggler's trade offer\n" +
                       "• 'decline' - Refuse smuggler interaction";
            case 2:
                return "• 'removerare <x> <y> <quantity>' - Remove rare goods at coordinates\n" +
                       "Example: 'removerare 1 4 1'";
            case 3:
                return "• 'removebattcomp <x> <y>' - Remove battery from component\n" +
                       "Example: 'removebattcomp 2 3'";
            case 4:
                StringBuilder smugglerActions = new StringBuilder();
                
                // Show available smuggler resources
                Map<String, Object> localModel = gameTUI.getLocalModel();
                Map<String, Integer> cardResources = safeCastToResourceMap(localModel.get("card_resources"));
                
                if (cardResources != null && !cardResources.isEmpty()) {
                    smugglerActions.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                            .append("📦 SMUGGLER GOODS AVAILABLE:")
                            .append(TUIColors.RESET).append("\n");
                    
                    for (Map.Entry<String, Integer> entry : cardResources.entrySet()) {
                        String resourceType = entry.getKey();
                        Integer quantity = entry.getValue();
                        if (quantity > 0) {
                            String emoji = getResourceEmoji(resourceType);
                            smugglerActions.append(String.format("   %s %s: %d available\n", 
                                    emoji, formatResourceType(resourceType), quantity));
                        }
                    }
                    smugglerActions.append("\n");
                }
                
                smugglerActions.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                        .append("TRADING COMMANDS:")
                        .append(TUIColors.RESET).append("\n");
                smugglerActions.append("• 'addres <type> <amount> <x> <y>' - Take smuggled goods\n");
                smugglerActions.append("• 'removeres <type> <amount> <x> <y>' - Trade your resources\n");
                smugglerActions.append("• 'stop' - Complete smuggler trade\n\n");
                smugglerActions.append("Resource types: red, yellow, green, blue\n");
                smugglerActions.append("Examples: 'addres red 1 8 9', 'removeres green 2 8 9'\n");
                
                return smugglerActions.toString();
            default:
                return "";
        }
    }

    private String getWarZoneActions(int state) {
        switch (state) {
            case 2:
                return "• 'removeastro <x> <y>' - Remove crew from danger zone\n" +
                       "Example: 'removeastro 0 2'";
            case 3:
                return "• 'removeres <type> <amount>' - Remove resources from ship\n" +
                       "Examples: 'removeres red 1', 'removeres yellow 2'";
            case 4:
                return "• 'rollshot' - Roll combat dice for war zone";
            case 5:
                return "• 'shield <x> <y>' - Activate shield protection\n" +
                       "• 'declineshield' - Face war zone without protection";
            case 6:
                return "• 'apply' - Apply war zone effects";
            default:
                return "";
        }
    }

    private String getViewCommandsText() {
        return "• 'ship' - View your spacecraft status\n" +
                "• 'card' - View current mission card details\n" +
                "• 'help' - Show this help\n" +
                "• 'refresh' - Refresh display";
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

    // 2. AGGIUNGI questo metodo helper:
    private void appendIfExists(StringBuilder sb, String label, Object value) {
        if (value != null) {
            sb.append(label).append(": ").append(value).append("\n");
        }
    }

    // 3. AGGIUNGI renderCardDetails() che usa la logica condivisa:
    private String renderCardDetails(int width) {
        String cardDetailsText = getCardDetailsText();
        if (cardDetailsText.isEmpty()) {
            return createInfoBox("Mission Details", "No mission card is currently active.", width - 4) + "\n";
        }
        return createInfoBox("Mission Details", cardDetailsText, width - 4) + "\n";
    }

    // 4. SOSTITUISCI showCardDetails() per usare la logica condivisa:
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
                // Aggiungi questo case nel switch dell'handleInput, dopo case "ship":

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

                // Card-specific commands
                case "accept":
                    if (gameTUI.getCurrentCard().equals("AbandonedShip")){
                        gameTUI.processCommand("acceptpaymentandreward");
                    } else {
                        gameTUI.processCommand("accept");
                    }
                    break;
                case "decline":
                    gameTUI.processCommand("decline");
                    break;
                case "rollmeteor":
                    gameTUI.processCommand("rollMeteorDice");
                    break;
                case "rollshot":
                    gameTUI.processCommand("rollShotDice");
                    break;
                case "apply":
                    gameTUI.processCommand("applyEffect");
                    break;
                case "stop":
                    gameTUI.processCommand("stopEffect");
                    break;

                // Shield and cannon commands
                case "shield":
                    if (parts.length >= 3) {
                        handleShieldActivation(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: shield <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "declineshield":
                    gameTUI.processCommand("declineShield");
                    break;
                case "doublecannon":
                    if (parts.length >= 3) {
                        handleDoubleCannonActivation(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: doublecannon <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "declinecannon":
                    gameTUI.processCommand("declineDoubleCannon");
                    break;

                // Resource commands
                case "addres":
                    if (parts.length >= 5) {
                        handleAddResources(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: addres <type> <amount> <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "removeres":
                    if (parts.length >= 5) {
                        handleRemoveResources(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: removeres <type> <amount> <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;

                // Crew and component removal
                case "removeastro":
                    if (parts.length >= 3) {
                        handleRemoveAstronaut(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: removeastro <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "removeinhabitant":
                    if (parts.length >= 3) {
                        handleRemoveInhabitant(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: removeinhabitant <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "removerare":
                    if (parts.length >= 4) {
                        handleRemoveRare(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: removerare <x> <y> <quantity>", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "removebattcomp":
                    if (parts.length >= 3) {
                        handleRemoveBatteryFromComponent(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: removebattcomp <x> <y>", TUIColors.BRIGHT_RED);
                    }
                    break;

                // Planet commands
                case "planet":
                    if (parts.length >= 2) {
                        handleChoosePlanet(parts);
                    } else {
                        gameTUI.showMessage("❌ Usage: planet <index>", TUIColors.BRIGHT_RED);
                    }
                    break;

                // Reward commands
                case "acceptreward":
                    gameTUI.processCommand("acceptReward");
                    break;
                case "declinereward":
                    gameTUI.processCommand("declineReward");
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

    private void handleShieldActivation(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("activateShield", x, y);
            gameTUI.showMessage("🛡️ Shield activation command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleDoubleCannonActivation(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("activateDoubleCannon", x, y);
            gameTUI.showMessage("🔫 Double cannon activation command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleAddResources(String[] parts) {
        try {
            String resourceType = parts[1];
            int amount = Integer.parseInt(parts[2]);
            int x = Integer.parseInt(parts[3]);
            int y = Integer.parseInt(parts[4]);
            
            if (!isValidResourceType(resourceType)) {
                gameTUI.showMessage("❌ Invalid resource type. Use: red, blue, green, yellow", TUIColors.BRIGHT_RED);
                return;
            }
            
            gameTUI.processCommand("addResources", x, y, resourceType, amount);
            gameTUI.showMessage("📦 Adding " + amount + " " + resourceType + " resources", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid amount. Use a number.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleRemoveResources(String[] parts) {
        try {
            String resourceType = parts[1];
            int amount = Integer.parseInt(parts[2]);
            int x = Integer.parseInt(parts[3]);
            int y = Integer.parseInt(parts[4]);
            
            if (!isValidResourceType(resourceType)) {
                gameTUI.showMessage("❌ Invalid resource type. Use: red, blue, green, yellow", TUIColors.BRIGHT_RED);
                return;
            }
            
            gameTUI.processCommand("removeResources", x, y, resourceType, amount);
            gameTUI.showMessage("📦 Removing " + amount + " " + resourceType + " resources", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid amount. Use a number.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleRemoveAstronaut(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("removeAstro", x, y);
            gameTUI.showMessage("👨‍🚀 Astronaut removal command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleRemoveInhabitant(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("removeAnInhabitant", x, y);
            gameTUI.showMessage("👥 Inhabitant removal command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleRemoveRare(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            int quantity = Integer.parseInt(parts[3]);
            gameTUI.processCommand("removeRare", x, y, quantity);
            gameTUI.showMessage("💎 Rare goods removal command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleRemoveBatteryFromComponent(String[] parts) {
        try {
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            gameTUI.processCommand("removeBatteryFromComponent", x, y);
            gameTUI.showMessage("🔋 Component battery removal command sent for position (" + x + ", " + y + ")", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid coordinates. Use numbers only.", TUIColors.BRIGHT_RED);
        }
    }

    private void handleChoosePlanet(String[] parts) {
        try {
            int planetIndex = Integer.parseInt(parts[1]);
            gameTUI.processCommand("choosePlanet", planetIndex);
            gameTUI.showMessage("🪐 Planet " + planetIndex + " selection command sent", TUIColors.BRIGHT_GREEN);
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid planet index. Use a number.", TUIColors.BRIGHT_RED);
        }
    }

    private boolean isValidResourceType(String type) {
        return type.equals("red") || type.equals("blue") || type.equals("green") || type.equals("yellow");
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
                .append("=== TURN PHASE COMMANDS ===").append(TUIColors.RESET).append("\n\n");

        help.append(TUIColors.BRIGHT_CYAN).append("View Commands:").append(TUIColors.RESET).append("\n");
        help.append("• ship - View your spacecraft\n");
        help.append("• card - View current mission card details\n");
        help.append("• depot - View components depot\n");

        String currentCard = gameTUI.getCurrentCard();
        int internalState = gameTUI.getInternalState();

        if (internalState == -5) {
            help.append(TUIColors.BRIGHT_RED).append("Battery Removal:").append(TUIColors.RESET).append("\n");
            help.append("• removebattery <x> <y> - Remove battery from position\n\n");
        } else if (currentCard != null && !currentCard.isEmpty()) {
            help.append(TUIColors.BRIGHT_GREEN).append("Mission Actions (").append(currentCard).append("):").append(TUIColors.RESET).append("\n");
            String actions = getCardSpecificActions(currentCard, internalState);
            if (!actions.isEmpty()) {
                help.append(actions).append("\n\n");
            }
        }

        help.append(TUIColors.BRIGHT_WHITE).append("General:").append(TUIColors.RESET).append("\n");
        help.append("• help - Show this help\n");
        help.append("• refresh - Refresh display\n");

        gameTUI.showMessage(help.toString(), TUIColors.RESET);
    }

    @Override
    public void updateState() {
        // Updates are handled automatically through model updates
    }

    @Override
    public void updatePlanetOccupation() {
        // This method is called when planet occupation status updates are received
        updateState();
    }

    @Override
    public void processShipErrorMessage(String errorMsg) {
        lastShipErrorMessage = errorMsg;
        if (errorMsg != null && !errorMsg.isEmpty()) {
            gameTUI.showMessage("⚠️ Ship Error: " + errorMsg, TUIColors.BRIGHT_RED);
        }
    }

    @Override
    public void handleParameterUpdate(String parameterName, Object value) {
        switch (parameterName) {
            case "double_engines":
                List<int[]> doubleEngines = safeCastToIntArrayList(value);
                if (!doubleEngines.isEmpty()) {
                    engineCoordinates.put("double", doubleEngines);
                }
                break;

            case "double_cannons":
                List<int[]> doubleCannons = safeCastToIntArrayList(value);
                if (!doubleCannons.isEmpty()) {
                    cannonCoordinates.put("double", doubleCannons);
                }
                break;

            case "your_ship_board":
                // Update ship board data
                updateState();
                break;

            default:
                // Handle other parameter updates as needed
                break;
        }
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        switch (key) {
            case "planet_occupation":
                if (value instanceof Map) {
                    planetOccupationStatus = (Map<Integer, String>) value;
                }
                break;
            default:
                super.handleModelUpdate(key, value);
                break;
        }
    }

    // Helper methods matching GUI functionality
    private Map<String, Object> getYourShipBoardData() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        return (Map<String, Object>) localModel.get("your_ship_board");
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
    
    // Helper method to safely cast to resource map
    private Map<String, Integer> safeCastToResourceMap(Object obj) {
        if (obj instanceof Map) {
            try {
                Map<?, ?> map = (Map<?, ?>) obj;
                Map<String, Integer> result = new HashMap<>();
                
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (entry.getKey() instanceof String && entry.getValue() instanceof Number) {
                        String key = (String) entry.getKey();
                        Integer value = ((Number) entry.getValue()).intValue();
                        result.put(key, value);
                    }
                }
                return result;
            } catch (Exception e) {
                System.err.println("Warning: Failed to cast to resource map: " + e.getMessage());
                return new HashMap<>();
            }
        }
        return new HashMap<>();
    }
    
    // Helper method to get resource emoji
    private String getResourceEmoji(String resourceType) {
        if (resourceType == null) return "🔷";
        
        switch (resourceType.toLowerCase()) {
            case "red":
                return "🔴";
            case "yellow":
                return "🟡";
            case "green":
                return "🟢";
            case "blue":
                return "🔵";
            default:
                return "🔷";
        }
    }
    
    // Helper method to format resource type name
    private String formatResourceType(String resourceType) {
        if (resourceType == null) return "Unknown";
        
        switch (resourceType.toLowerCase()) {
            case "red":
                return "Red Resources";
            case "yellow":
                return "Yellow Resources";
            case "green":
                return "Green Resources";
            case "blue":
                return "Blue Resources";
            default:
                return resourceType.substring(0, 1).toUpperCase() + resourceType.substring(1).toLowerCase();
        }
    }
}