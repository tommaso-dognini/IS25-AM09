package it.polimi.ingsw.is25am09.Client.TUI.View.Components;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.View.TUIGameViewManager;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.List;
import java.util.Map;

/**
 * The type Tui handled component view.
 */
public class TUIHandledComponentView extends TUIGameViewManager.TUIComponentView {
    private Map<String, Object> handledComponent;

    /**
     * Instantiates a new Tui handled component view.
     *
     * @param gameTUI the game tui
     */
    public TUIHandledComponentView(GameTUI gameTUI) {
        super(gameTUI);
    }

    @Override
    public void updateView() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        handledComponent = (Map<String, Object>) localModel.get("your_handled_component");
    }

    @Override
    public void display() {
        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("🤖 COMPONENT IN HAND 🤖", 80) +
                TUIColors.RESET);
        System.out.println();

        if (handledComponent == null || handledComponent.isEmpty()) {
            displayEmptyState();
        } else {
            displayComponent();
        }

        System.out.println();
        displayAvailableActions();
    }

    private void displayEmptyState() {
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╔═══════════════════════════════════════════╗", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                           ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║            NO COMPONENT IN HAND           ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                           ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║      🔽 Pick a component from depot 🔽     ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║         to see it displayed here         ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                           ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║              🤲 EMPTY HANDS 🤲             ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                           ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╚═══════════════════════════════════════════╝", 80) +
                TUIColors.RESET);

        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN +
                TUIUtils.centerText("💡 Commands: 'pick' (random) or 'pickf <x> <y>' (specific)", 80) +
                TUIColors.RESET);
    }

    private void displayComponent() {
        String type = (String) handledComponent.get("type");
        String color = getComponentColor(type);

        // Enhanced header with component type
        System.out.println(TUIColors.BRIGHT_GREEN + TUIColors.BOLD +
                TUIUtils.centerText("HOLDING: " + formatTypeForDisplay(type), 80) +
                TUIColors.RESET);
        System.out.println();

        // Create enhanced visual representation
        displayEnhancedComponentVisual();
        System.out.println();

        // Display detailed specifications in a structured way
        displayComponentSpecifications();
        System.out.println();

        // Display connection information
        displayConnectionInfo();
    }

    private void displayEnhancedComponentVisual() {
        String type = (String) handledComponent.get("type");
        boolean isDouble = (boolean) handledComponent.getOrDefault("is_double", false);
        boolean welded = (boolean) handledComponent.getOrDefault("welded", false);

        String symbol = getVisualSymbol(type, isDouble);
        String color = getComponentColor(type);

        // Get connectors for display
        Map<String, Object> connectors = (Map<String, Object>) handledComponent.get("connectors");
        String fullConnectorStr = getFullConnectorString(connectors);

        // Create a clean visual representation
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╔═══════════════════════════════════════════════════════╗", 80) +
                TUIColors.RESET);

        // Component symbol line
        String componentDisplay = color + TUIColors.BOLD + symbol + TUIColors.RESET;
        String componentLine = String.format("║                     %s                     ║", componentDisplay);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText(componentLine, 80) +
                TUIColors.RESET);

        // Connector info line
        String connectorLine = String.format("║                 %s                 ║", fullConnectorStr);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText(connectorLine, 80) +
                TUIColors.RESET);

        // Bottom border
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╚═══════════════════════════════════════════════════════╝", 80) +
                TUIColors.RESET);

        // Status indicators below the component
        System.out.println();
        displayStatusIndicators(welded);
    }

    private String getFullConnectorString(Map<String, Object> connectors) {
        if (connectors == null) return TUIColors.DIM + "[No connectors]" + TUIColors.RESET;

        int north = (Integer) connectors.getOrDefault("NORTH", 0);
        int east = (Integer) connectors.getOrDefault("EAST", 0);
        int south = (Integer) connectors.getOrDefault("SOUTH", 0);
        int west = (Integer) connectors.getOrDefault("WEST", 0);

        return TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "[↑" + north + "→" + east + "↓" + south + "←" + west + "]" + TUIColors.RESET;
    }

    private void displayStatusIndicators(boolean welded) {
        StringBuilder status = new StringBuilder();

        if (welded) {
            status.append(TUIColors.BRIGHT_RED + "🔗 Welded" + TUIColors.RESET);
        } else {
            status.append(TUIColors.BRIGHT_GREEN + "✓ Ready to place" + TUIColors.RESET);
        }

        System.out.println(TUIUtils.centerText(status.toString(), 80));
    }

    private void displayComponentSpecifications() {
        String type = (String) handledComponent.get("type");

        System.out.println(TUIColors.BRIGHT_YELLOW + TUIColors.BOLD +
                "TECHNICAL SPECIFICATIONS:" + TUIColors.RESET);

        // Create specification box
        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(60) +
                TUIColors.BOX_TOP_RIGHT);

        // Basic info
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + "Component Type: " + TUIColors.RESET +
                TUIUtils.padRight(formatTypeForDisplay(type), 41) + " " + TUIColors.BOX_VERTICAL);

        // Type-specific specifications
        switch (type) {
            case "ENGINE":
            case "CANNON":
                displayEngineCannonSpecs();
                break;
            case "HOLD":
                displayHoldSpecs();
                break;
            case "CABIN":
                displayCabinSpecs();
                break;
            case "SHIELD":
                displayShieldSpecs();
                break;
            case "ENERGY_HOLDER":
                displayEnergyHolderSpecs();
                break;
            case "VITAL_SUPPORT":
                displayVitalSupportSpecs();
                break;
        }

        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(60) +
                TUIColors.BOX_BOTTOM_RIGHT);
    }

    private void displayEngineCannonSpecs() {
        String pointing = (String) handledComponent.get("pointing");
        boolean isDouble = (boolean) handledComponent.getOrDefault("is_double", false);
        String type = (String) handledComponent.get("type");

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + "Pointing Direction: " + TUIColors.RESET +
                TUIUtils.padRight(pointing + " " + getDirectionEmoji(pointing), 35) + " " + TUIColors.BOX_VERTICAL);

        if (isDouble) {
            String powerText = "⚡ DOUBLE " + type.toUpperCase() + " - ENHANCED POWER! ⚡";
            System.out.println(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.STELLAR_YELLOW + TUIUtils.padRight(powerText, 58) + TUIColors.RESET +
                    " " + TUIColors.BOX_VERTICAL);
        }

        String effectText = type.equals("ENGINE") ?
                "Effect: Provides thrust for movement" :
                "Effect: Fires at threats and enemies";
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_CYAN + TUIUtils.padRight(effectText, 58) + TUIColors.RESET +
                " " + TUIColors.BOX_VERTICAL);
    }

    private void displayHoldSpecs() {
        int size = (int) handledComponent.getOrDefault("size", 0);
        boolean isSpecial = (boolean) handledComponent.getOrDefault("is_special", false);

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + "Storage Capacity: " + TUIColors.RESET +
                TUIUtils.padRight(size + " resource units", 35) + " " + TUIColors.BOX_VERTICAL);

        if (isSpecial) {
            System.out.println(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.STELLAR_YELLOW + TUIUtils.padRight("✨ SPECIAL HOLD - Can store ANY resource type ✨", 58) + TUIColors.RESET +
                    " " + TUIColors.BOX_VERTICAL);
        } else {
            System.out.println(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.BRIGHT_BLUE + TUIUtils.padRight("Standard hold - Single resource type only", 58) + TUIColors.RESET +
                    " " + TUIColors.BOX_VERTICAL);
        }
    }

    private void displayCabinSpecs() {
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + "Max Inhabitants: " + TUIColors.RESET +
                TUIUtils.padRight("2 crew members", 35) + " " + TUIColors.BOX_VERTICAL);

        Object colorObj = handledComponent.get("color");
        if (colorObj != null) {
            System.out.println(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.BRIGHT_GREEN + "Cabin Color: " + TUIColors.RESET +
                    TUIUtils.padRight(colorObj.toString(), 43) + " " + TUIColors.BOX_VERTICAL);
        }

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_BLUE + TUIUtils.padRight("Houses crew for ship operations and scoring", 58) + TUIColors.RESET +
                " " + TUIColors.BOX_VERTICAL);
    }

    private void displayShieldSpecs() {
        Object protectedSidesObj = handledComponent.get("protected_sides");
        if (protectedSidesObj instanceof List) {
            List<String> sides = (List<String>) protectedSidesObj;
            System.out.println(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.BRIGHT_GREEN + "Protected Sides: " + TUIColors.RESET +
                    TUIUtils.padRight(String.join(", ", sides), 35) + " " + TUIColors.BOX_VERTICAL);
        }

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_BLUE + TUIUtils.padRight("🛡️ Deflects meteors and enemy fire", 58) + TUIColors.RESET +
                " " + TUIColors.BOX_VERTICAL);
    }

    private void displayEnergyHolderSpecs() {
        int maxBatteries = (int) handledComponent.getOrDefault("max_batteries", 0);
        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + "Battery Capacity: " + TUIColors.RESET +
                TUIUtils.padRight(maxBatteries + " batteries", 35) + " " + TUIColors.BOX_VERTICAL);

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_BLUE + TUIUtils.padRight("⚡ Powers engines and cannons during flight", 58) + TUIColors.RESET +
                " " + TUIColors.BOX_VERTICAL);
    }

    private void displayVitalSupportSpecs() {
        String alienColor = (String) handledComponent.getOrDefault("color", "");
        String emoji = getAlienEmoji(alienColor);

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_GREEN + "Supports: " + TUIColors.RESET +
                TUIUtils.padRight(emoji + " " + alienColor + " aliens", 43) + " " + TUIColors.BOX_VERTICAL);

        System.out.println(TUIColors.BOX_VERTICAL + " " +
                TUIColors.BRIGHT_BLUE + TUIUtils.padRight("💚 Keeps alien crew members alive and functional", 58) + TUIColors.RESET +
                " " + TUIColors.BOX_VERTICAL);
    }

    private void displayConnectionInfo() {
        Map<String, Object> connectors = (Map<String, Object>) handledComponent.get("connectors");
        if (connectors == null) return;

        System.out.println(TUIColors.BRIGHT_PURPLE + TUIColors.BOLD +
                "🔌 CONNECTION PORTS (MOST IMPORTANT!):" + TUIColors.RESET);

        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(60) +
                TUIColors.BOX_TOP_RIGHT);

        for (String side : new String[]{"NORTH", "SOUTH", "EAST", "WEST"}) {
            Integer connType = (Integer) connectors.get(side);
            String description = getConnectorDescription(connType);
            String emoji = getDirectionEmoji(side);
            String coloredType = getConnectorTypeColor(connType);

            System.out.println(TUIColors.BOX_VERTICAL + " " +
                    TUIColors.BRIGHT_GREEN + emoji + " " + side + ": " + TUIColors.RESET +
                    coloredType + " " +
                    TUIUtils.padRight(description, 35) + " " + TUIColors.BOX_VERTICAL);
        }

        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(60) +
                TUIColors.BOX_BOTTOM_RIGHT);

        // Add connection rules
        System.out.println();
        System.out.println(TUIColors.BRIGHT_YELLOW + TUIColors.BOLD + "CONNECTION RULES:" + TUIColors.RESET);
        System.out.println("  • " + TUIColors.BRIGHT_GREEN + "Type 3 (Universal)" + TUIColors.RESET + " connects to any other connector");
        System.out.println("  • " + TUIColors.BRIGHT_YELLOW + "Type 1,2 (Standard)" + TUIColors.RESET + " connect to Type 3 or same type");
        System.out.println("  • " + TUIColors.DIM + "Type 0 (None)" + TUIColors.RESET + " cannot connect to anything");
    }

    private String getConnectorTypeColor(Integer type) {
        if (type == null || type == 0) return TUIColors.DIM + "[0]" + TUIColors.RESET;
        switch (type) {
            case 1:
            case 2:
                return TUIColors.BRIGHT_YELLOW + TUIColors.BOLD + "[" + type + "]" + TUIColors.RESET;
            case 3:
                return TUIColors.BRIGHT_GREEN + TUIColors.BOLD + "[" + type + "]" + TUIColors.RESET;
            default:
                return TUIColors.BRIGHT_RED + "[?]" + TUIColors.RESET;
        }
    }

    private String getConnectorDescription(Integer type) {
        if (type == null) return "No connector";
        switch (type) {
            case 0: return TUIColors.DIM + "No connector" + TUIColors.RESET;
            case 1: return TUIColors.BRIGHT_YELLOW + "Standard connector" + TUIColors.RESET;
            case 2: return TUIColors.BRIGHT_YELLOW + "Standard connector" + TUIColors.RESET;
            case 3: return TUIColors.BRIGHT_GREEN + "Universal connector" + TUIColors.RESET;
            default: return "Unknown (" + type + ")";
        }
    }

    private void displayAvailableActions() {
        boolean hasComponent = handledComponent != null && !handledComponent.isEmpty();
        Map<String, Object> localModel = gameTUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        boolean isLearningFlight = (gameLevel == 1);

        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "AVAILABLE ACTIONS:" + TUIColors.RESET);

        if (hasComponent) {
            System.out.println(TUIColors.BRIGHT_GREEN + "✓ Component ready - You can:" + TUIColors.RESET);
            System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'place <x> <y>'" + TUIColors.RESET +
                    " - Place on your ship at coordinates");
            System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'throw'" + TUIColors.RESET +
                    " - Discard component");

            if (!isLearningFlight) {
                System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'bookcomp'" + TUIColors.RESET +
                        " - Reserve for later use");
            }
        } else {
            System.out.println(TUIColors.BRIGHT_YELLOW + "○ No component - You can:" + TUIColors.RESET);
            System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'pick'" + TUIColors.RESET +
                    " - Grab random component from depot");
            System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'pickf <x> <y>'" + TUIColors.RESET +
                    " - Pick specific component from depot");

            if (!isLearningFlight) {
                System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'pickbook <n>'" + TUIColors.RESET +
                        " - Retrieve reserved component");
            }
        }

        System.out.println();
        System.out.println(TUIColors.DIM + "💡 Tip: Check connectors carefully before placing - they must match!" + TUIColors.RESET);
        if (hasComponent) {
            Map<String, Object> connectors = (Map<String, Object>) handledComponent.get("connectors");
            if (connectors != null) {
                System.out.println(TUIColors.DIM + "🔌 Current connectors: " +
                        getConnectorSummary(connectors) + TUIColors.RESET);
            }
        }
    }

    private String getConnectorSummary(Map<String, Object> connectors) {
        if (connectors == null) return "No connectors";

        int north = (Integer) connectors.getOrDefault("NORTH", 0);
        int east = (Integer) connectors.getOrDefault("EAST", 0);
        int south = (Integer) connectors.getOrDefault("SOUTH", 0);
        int west = (Integer) connectors.getOrDefault("WEST", 0);

        return "[↑" + north + "→" + east + "↓" + south + "←" + west + "]";
    }

    private String getVisualSymbol(String type, boolean isDouble) {
        String baseSymbol;
        switch (type) {
            case "ENGINE": baseSymbol = "⚡"; break;
            case "CANNON": baseSymbol = "💥"; break;
            case "HOLD": baseSymbol = "📦"; break;
            case "CABIN": baseSymbol = "🏠"; break;
            case "VITAL_SUPPORT": baseSymbol = "💚"; break;
            case "ENERGY_HOLDER": baseSymbol = "🔋"; break;
            case "SHIELD": baseSymbol = "🛡️"; break;
            default: baseSymbol = "❓"; break;
        }

        if (isDouble && (type.equals("ENGINE") || type.equals("CANNON"))) {
            return baseSymbol + baseSymbol;
        }

        return baseSymbol;
    }

    private String getComponentColor(String type) {
        switch (type) {
            case "ENGINE": return TUIColors.BRIGHT_BLUE;
            case "CANNON": return TUIColors.BRIGHT_RED;
            case "HOLD": return TUIColors.STELLAR_YELLOW;
            case "CABIN": return TUIColors.GALAXY_PURPLE;
            case "VITAL_SUPPORT": return TUIColors.BRIGHT_GREEN;
            case "ENERGY_HOLDER": return TUIColors.BRIGHT_YELLOW;
            case "SHIELD": return TUIColors.COSMIC_CYAN;
            default: return TUIColors.BRIGHT_WHITE;
        }
    }

    private String formatTypeForDisplay(String type) {
        if (type == null) return "";
        return type.replace("_", " ");
    }

    private String getDirectionEmoji(String direction) {
        switch (direction.toUpperCase()) {
            case "NORTH": return "⬆️";
            case "SOUTH": return "⬇️";
            case "EAST": return "➡️";
            case "WEST": return "⬅️";
            default: return "🔄";
        }
    }

    private String getAlienEmoji(String alienColor) {
        switch (alienColor.toUpperCase()) {
            case "BROWN": return "👾";
            case "PURPLE": return "👽";
            default: return "👤";
        }
    }
}