package it.polimi.ingsw.is25am09.Client.TUI.View.Components;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.View.TUIGameViewManager;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.List;
import java.util.Map;

/**
 * The type Tui booked components view.
 */
public class TUIBookedComponentsView extends TUIGameViewManager.TUIComponentView {
    private List<Map<String, Object>> bookedComponents;

    /**
     * Instantiates a new Tui booked components view.
     *
     * @param gameTUI the game tui
     */
    public TUIBookedComponentsView(GameTUI gameTUI) {
        super(gameTUI);
    }

    @Override
    public void updateView() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        bookedComponents = (List<Map<String, Object>>) localModel.get("your_booked_components");
    }

    @Override
    public void display() {
        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("📚 RESERVED COMPONENTS STORAGE 📚", 80) +
                TUIColors.RESET);
        System.out.println();

        if (bookedComponents == null || bookedComponents.isEmpty()) {
            displayEmptyState();
        } else {
            displayBookedComponents();
        }

        System.out.println();
        displayCommands();
    }

    private void displayEmptyState() {
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╔═══════════════════════════════════════════════════╗", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║               NO RESERVED COMPONENTS              ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║     Components you book will be safely stored    ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║     here for later use during assembly phase     ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║            🏪 PERSONAL STORAGE BAY 🏪             ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╚═══════════════════════════════════════════════════╝", 80) +
                TUIColors.RESET);

        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN +
                TUIUtils.centerText("💡 Pick up a component and use 'bookcomp' to reserve it for later", 80) +
                TUIColors.RESET);
    }

    private void displayBookedComponents() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD +
                "YOUR RESERVED COMPONENTS:" + TUIColors.RESET);

        // Enhanced header with wider spacing for full connector display
        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(88) +
                TUIColors.BOX_TOP_RIGHT);

        // Table header with wider columns for full connector info
        String headerLine = String.format("║ %s#%s │ %-8s │ %-20s │ %-45s ║",
                TUIColors.BRIGHT_WHITE + TUIColors.BOLD, TUIColors.RESET,
                "SYMBOL", "TYPE", "SPECIFICATIONS & CONNECTORS");
        System.out.println(headerLine);

        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(88) +
                TUIColors.BOX_T_LEFT);

        // Display each booked component with enhanced details
        for (int i = 0; i < bookedComponents.size(); i++) {
            Map<String, Object> component = bookedComponents.get(i);
            displayEnhancedBookedComponent(i + 1, component);

            // Add separator between components (except for the last one)
            if (i < bookedComponents.size() - 1) {
                System.out.println(TUIColors.BOX_VERTICAL +
                        TUIColors.DIM + "─".repeat(88) + TUIColors.RESET +
                        TUIColors.BOX_VERTICAL);
            }
        }

        // Footer
        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(88) +
                TUIColors.BOX_BOTTOM_RIGHT);

        // Enhanced summary with storage info
        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN + "📊 STORAGE SUMMARY:" + TUIColors.RESET);
        System.out.println("  • " + TUIColors.STELLAR_YELLOW + bookedComponents.size() + TUIColors.RESET +
                " components reserved");

        // Count components by type
        Map<String, Integer> typeCounts = new java.util.HashMap<>();
        for (Map<String, Object> comp : bookedComponents) {
            String type = (String) comp.get("type");
            typeCounts.put(type, typeCounts.getOrDefault(type, 0) + 1);
        }

        if (typeCounts.size() > 1) {
            System.out.print("  • Types: ");
            boolean first = true;
            for (Map.Entry<String, Integer> entry : typeCounts.entrySet()) {
                if (!first) System.out.print(", ");
                System.out.print(getComponentColor(entry.getKey()) + entry.getValue() + "x " +
                        entry.getKey() + TUIColors.RESET);
                first = false;
            }
            System.out.println();
        }
    }

    private void displayEnhancedBookedComponent(int index, Map<String, Object> component) {
        String type = (String) component.get("type");
        String symbol = getEnhancedComponentSymbol(component);
        String color = getComponentColor(type);
        String specifications = getDetailedSpecifications(component);
        String connectors = getFullConnectorDisplay(component);

        // Component line with wider formatting for full connector display
        String fullSpecs = specifications + " " + connectors;
        String componentLine = String.format("║ %s%2d%s │ %s%-8s%s │ %-20s │ %-45s ║",
                TUIColors.BRIGHT_WHITE + TUIColors.BOLD, index, TUIColors.RESET,
                color, symbol, TUIColors.RESET,
                type.replace("_", " "),
                fullSpecs.length() > 45 ? fullSpecs.substring(0, 42) + "..." : fullSpecs);

        System.out.println(componentLine);
    }

    private String getFullConnectorDisplay(Map<String, Object> component) {
        Map<String, Object> connectors = (Map<String, Object>) component.get("connectors");
        if (connectors == null) return TUIColors.DIM + "[No connectors]" + TUIColors.RESET;

        int north = (Integer) connectors.getOrDefault("NORTH", 0);
        int east = (Integer) connectors.getOrDefault("EAST", 0);
        int south = (Integer) connectors.getOrDefault("SOUTH", 0);
        int west = (Integer) connectors.getOrDefault("WEST", 0);

        return TUIColors.BRIGHT_CYAN + "[↑" + north + "→" + east + "↓" + south + "←" + west + "]" + TUIColors.RESET;
    }

    private String getEnhancedComponentSymbol(Map<String, Object> component) {
        String type = (String) component.get("type");
        boolean isDouble = (boolean) component.getOrDefault("is_double", false);

        String baseSymbol = getComponentSymbol(type);

        if (isDouble && (type.equals("ENGINE") || type.equals("CANNON"))) {
            baseSymbol = baseSymbol + "+";
        }

        return baseSymbol;
    }

    private String getDetailedSpecifications(Map<String, Object> component) {
        String type = (String) component.get("type");
        StringBuilder specs = new StringBuilder();

        switch (type) {
            case "ENGINE":
            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = (boolean) component.getOrDefault("is_double", false);
                specs.append("→").append(pointing);
                if (isDouble) {
                    specs.append(" ⚡DOUBLE⚡");
                }
                break;

            case "HOLD":
                int size = (int) component.getOrDefault("size", 0);
                boolean isSpecial = (boolean) component.getOrDefault("is_special", false);
                specs.append("Capacity: ").append(size);
                if (isSpecial) {
                    specs.append(" ✨SPECIAL✨");
                } else {
                    specs.append(" (standard)");
                }
                break;

            case "CABIN":
                specs.append("Max crew: 2");
                Object colorObj = component.get("color");
                if (colorObj != null) {
                    specs.append(" | Color: ").append(colorObj);
                }
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) component.getOrDefault("max_batteries", 0);
                specs.append("Batteries: ").append(maxBatteries).append("/").append(maxBatteries);
                break;

            case "VITAL_SUPPORT":
                String alienColor = (String) component.getOrDefault("color", "");
                specs.append("For: ").append(getAlienEmoji(alienColor)).append(" ")
                        .append(alienColor).append(" aliens");
                break;

            case "SHIELD":
                Object protectedSidesObj = component.get("protected_sides");
                if (protectedSidesObj instanceof List) {
                    List<String> sides = (List<String>) protectedSidesObj;
                    specs.append("Protects: ").append(String.join(",", sides));
                } else {
                    specs.append("Protection component");
                }
                break;

            default:
                specs.append("Unknown component type");
        }

        return specs.toString();
    }

    private String getAlienEmoji(String alienColor) {
        switch (alienColor.toUpperCase()) {
            case "BROWN": return "👾";
            case "PURPLE": return "👽";
            default: return "👤";
        }
    }

    private void displayCommands() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "AVAILABLE ACTIONS:" + TUIColors.RESET);

        if (bookedComponents != null && !bookedComponents.isEmpty()) {
            System.out.println(TUIColors.BRIGHT_GREEN + "✓ Components available - You can:" + TUIColors.RESET);
            System.out.println("  • " + TUIColors.BRIGHT_WHITE + "'pickbook <number>'" + TUIColors.RESET +
                    " - Retrieve component by index");
            System.out.println("  • " + TUIColors.DIM + "Valid numbers: 1-" + bookedComponents.size() + TUIColors.RESET);

            // Show specific examples
            if (bookedComponents.size() >= 1) {
                Map<String, Object> firstComp = bookedComponents.get(0);
                String firstType = (String) firstComp.get("type");
                System.out.println("  • " + TUIColors.BRIGHT_YELLOW + "Example: 'pickbook 1'" + TUIColors.RESET +
                        " - picks " + firstType.toLowerCase());
            }
        } else {
            System.out.println(TUIColors.BRIGHT_YELLOW + "○ No components reserved - You can:" + TUIColors.RESET);
            System.out.println("  • Pick up a component from depot");
            System.out.println("  • Use " + TUIColors.BRIGHT_WHITE + "'bookcomp'" + TUIColors.RESET +
                    " while holding a component");
        }

        System.out.println();
        System.out.println(TUIColors.DIM + "💡 Tip: Booking saves valuable components for later strategic placement" + TUIColors.RESET);

        Map<String, Object> localModel = gameTUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        if (gameLevel == 1) {
            System.out.println(TUIColors.DIM + "⚠️  Note: Booking is disabled in learning flights (Level 1)" + TUIColors.RESET);
        }
    }

    private String getComponentSymbol(String type) {
        switch (type) {
            case "ENGINE": return "E";
            case "CANNON": return "C";
            case "HOLD": return "H";
            case "CABIN": return "B";
            case "VITAL_SUPPORT": return "V";
            case "ENERGY_HOLDER": return "G";
            case "SHIELD": return "S";
            default: return "?";
        }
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
}