package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.List;
import java.util.Map;

public class TUIBookedComponentsView extends TUIGameViewManager.TUIComponentView {
    private List<Map<String, Object>> bookedComponents;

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
                TUIUtils.centerText("📚 BOOKED COMPONENTS 📚", 80) +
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
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("╔═══════════════════════════════════╗", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("║        NO BOOKED COMPONENTS       ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("║                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("║   Components you book will be     ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("║   stored here for later use      ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("║                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("║       📦 RESERVE STORAGE 📦       ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_YELLOW +
                TUIUtils.centerText("╚═══════════════════════════════════╝", 80) +
                TUIColors.RESET);

        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN +
                TUIUtils.centerText("💡 Use 'bookcomp' when holding a component to reserve it", 80) +
                TUIColors.RESET);
    }

    private void displayBookedComponents() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD +
                "RESERVED COMPONENTS:" + TUIColors.RESET);

        // Header
        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(70) +
                TUIColors.BOX_TOP_RIGHT);

        // Table header
        String headerLine = String.format("║ %s%-3s%s │ %-15s │ %-30s │ %s%-8s%s ║",
                TUIColors.BRIGHT_WHITE, "#", TUIColors.RESET,
                "TYPE",
                "DETAILS",
                TUIColors.BRIGHT_WHITE, "STATUS", TUIColors.RESET);
        System.out.println(headerLine);

        System.out.println(TUIColors.BOX_T_RIGHT +
                TUIColors.BOX_HORIZONTAL.repeat(70) +
                TUIColors.BOX_T_LEFT);

        // Display each booked component
        for (int i = 0; i < bookedComponents.size(); i++) {
            Map<String, Object> component = bookedComponents.get(i);
            displayBookedComponent(i + 1, component);
        }

        // Footer
        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(70) +
                TUIColors.BOX_BOTTOM_RIGHT);

        // Summary
        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN + "Total booked: " +
                TUIColors.STELLAR_YELLOW + bookedComponents.size() + " components" + TUIColors.RESET);
    }

    private void displayBookedComponent(int index, Map<String, Object> component) {
        String type = (String) component.get("type");
        String symbol = getComponentSymbol(type);
        String color = getComponentColor(type);
        String details = getComponentDetails(component);

        // Component line
        String componentLine = String.format("║ %s%2d%s │ %s%s %-12s%s │ %-30s │ %sREADY%s    ║",
                TUIColors.BRIGHT_WHITE, index, TUIColors.RESET,
                color, symbol, type, TUIColors.RESET,
                details.length() > 30 ? details.substring(0, 27) + "..." : details,
                TUIColors.BRIGHT_GREEN, TUIColors.RESET);

        System.out.println(componentLine);

        // Add separator between components (except for the last one)
        if (index < bookedComponents.size()) {
            System.out.println(TUIColors.BOX_VERTICAL +
                    TUIColors.DIM + "─".repeat(70) + TUIColors.RESET +
                    TUIColors.BOX_VERTICAL);
        }
    }

    private String getComponentDetails(Map<String, Object> component) {
        String type = (String) component.get("type");
        StringBuilder details = new StringBuilder();

        switch (type) {
            case "ENGINE":
            case "CANNON":
                String pointing = (String) component.get("pointing");
                boolean isDouble = (boolean) component.getOrDefault("is_double", false);
                details.append("→").append(pointing);
                if (isDouble) {
                    details.append(" (Double)");
                }
                break;

            case "HOLD":
                int size = (int) component.getOrDefault("size", 0);
                boolean isSpecial = (boolean) component.getOrDefault("is_special", false);
                details.append("Size:").append(size);
                if (isSpecial) {
                    details.append(" (Special)");
                }
                break;

            case "CABIN":
                details.append("Max crew: 2");
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) component.getOrDefault("max_batteries", 0);
                details.append("Max batteries: ").append(maxBatteries);
                break;

            case "VITAL_SUPPORT":
                String alienColor = (String) component.getOrDefault("color", "");
                details.append("For: ").append(alienColor).append(" aliens");
                break;

            case "SHIELD":
                details.append("Protection component");
                break;

            default:
                details.append("Unknown component");
        }

        // Add rotation info if rotated
        int rotated = (int) component.getOrDefault("rotated", 0);
        if (rotated > 0) {
            details.append(" [").append(rotated * 90).append("°]");
        }

        return details.toString();
    }

    private void displayCommands() {
        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "AVAILABLE COMMANDS:" + TUIColors.RESET);

        if (bookedComponents != null && !bookedComponents.isEmpty()) {
            System.out.println(TUIColors.BRIGHT_GREEN + "✓ Components available - You can:" + TUIColors.RESET);
            System.out.println("  • 'pickbook <number>' - Pick component by number (e.g., 'pickbook 1')");
            System.out.println("  • Valid numbers: 1-" + bookedComponents.size());
        } else {
            System.out.println(TUIColors.BRIGHT_YELLOW + "○ No components booked - You can:" + TUIColors.RESET);
            System.out.println("  • Pick up a component and use 'bookcomp' to reserve it");
        }

        System.out.println();
        System.out.println(TUIColors.DIM + "Note: Booking is not available in learning flights (Level 1)" + TUIColors.RESET);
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