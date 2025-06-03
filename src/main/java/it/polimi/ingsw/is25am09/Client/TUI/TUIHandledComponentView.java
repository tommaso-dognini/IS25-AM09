package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.Map;

public class TUIHandledComponentView extends TUIGameViewManager.TUIComponentView {
    private Map<String, Object> handledComponent;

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
                TUIUtils.centerText("🤖 HANDLED COMPONENT 🤖", 80) +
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
                TUIUtils.centerText("╔═══════════════════════════════════╗", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║         NO COMPONENT IN HAND      ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║    Pick a component from depot    ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║      to see it displayed here     ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║                                   ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("║           🔽 🔽 🔽               ║", 80) +
                TUIColors.RESET);
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("╚═══════════════════════════════════╝", 80) +
                TUIColors.RESET);

        System.out.println();
        System.out.println(TUIColors.BRIGHT_GREEN +
                TUIUtils.centerText("💡 Use 'pick' command to grab a component from the depot", 80) +
                TUIColors.RESET);
    }

    private void displayComponent() {
        String type = (String) handledComponent.get("type");

        // Component header
        System.out.println(TUIColors.BRIGHT_GREEN + TUIColors.BOLD +
                TUIUtils.centerText("COMPONENT TYPE: " + formatTypeForDisplay(type), 80) +
                TUIColors.RESET);

        // Visual representation
        displayComponentVisual();

        System.out.println();

        // Component details
        displayComponentDetails();
    }

    private void displayComponentVisual() {
        String type = (String) handledComponent.get("type");
        int rotated = (int) handledComponent.getOrDefault("rotated", 0);
        boolean isDouble = (boolean) handledComponent.getOrDefault("is_double", false);

        String symbol = getComponentSymbol(type);
        String color = getComponentColor(type);

        // Create a visual box around the component
        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("┌─────────────────┐", 80) +
                TUIColors.RESET);

        for (int i = 0; i < 3; i++) {
            if (i == 1) {
                // Center line with component
                String componentDisplay = color + TUIColors.BOLD + symbol + TUIColors.RESET;
                if (isDouble) {
                    componentDisplay += " " + color + TUIColors.BOLD + symbol + TUIColors.RESET;
                }

                String centerLine = "│       " + componentDisplay + "       │";
                if (isDouble) {
                    centerLine = "│      " + componentDisplay + "      │";
                }

                System.out.println(TUIColors.BRIGHT_CYAN +
                        TUIUtils.centerText(centerLine, 80) +
                        TUIColors.RESET);
            } else {
                System.out.println(TUIColors.BRIGHT_CYAN +
                        TUIUtils.centerText("│                 │", 80) +
                        TUIColors.RESET);
            }
        }

        System.out.println(TUIColors.BRIGHT_CYAN +
                TUIUtils.centerText("└─────────────────┘", 80) +
                TUIColors.RESET);

        // Rotation indicator
        if (rotated > 0) {
            String rotationText = "Rotated: " + (rotated * 90) + "° clockwise";
            System.out.println(TUIColors.BRIGHT_YELLOW +
                    TUIUtils.centerText(rotationText, 80) +
                    TUIColors.RESET);
        }
    }

    private void displayComponentDetails() {
        String type = (String) handledComponent.get("type");

        System.out.println(TUIColors.BRIGHT_YELLOW + TUIColors.BOLD + "COMPONENT DETAILS:" + TUIColors.RESET);
        System.out.println(TUIColors.BOX_TOP_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(50) +
                TUIColors.BOX_TOP_RIGHT);

        switch (type) {
            case "ENGINE":
            case "CANNON":
                String pointing = (String) handledComponent.get("pointing");
                boolean isDouble = (boolean) handledComponent.getOrDefault("is_double", false);

                System.out.println(TUIColors.BOX_VERTICAL + " " +
                        TUIColors.BRIGHT_GREEN + "Pointing Direction: " + TUIColors.RESET +
                        TUIUtils.padRight(pointing, 28) + " " + TUIColors.BOX_VERTICAL);

                if (isDouble) {
                    String doubleText = "Double " + type.toLowerCase() + " - Extra powerful!";
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.STELLAR_YELLOW + TUIUtils.padRight(doubleText, 48) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
                break;

            case "HOLD":
                int size = (int) handledComponent.getOrDefault("size", 0);
                boolean isSpecial = (boolean) handledComponent.getOrDefault("is_special", false);

                System.out.println(TUIColors.BOX_VERTICAL + " " +
                        TUIColors.BRIGHT_GREEN + "Storage Size: " + TUIColors.RESET +
                        TUIUtils.padRight(String.valueOf(size), 35) + " " + TUIColors.BOX_VERTICAL);

                if (isSpecial) {
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.STELLAR_YELLOW + TUIUtils.padRight("Special Hold - Can store any resource type", 48) + TUIColors.RESET +
                            " " + TUIColors.BOX_VERTICAL);
                }
                break;

            case "CABIN":
                System.out.println(TUIColors.BOX_VERTICAL + " " +
                        TUIColors.BRIGHT_GREEN + "Max Inhabitants: " + TUIColors.RESET +
                        TUIUtils.padRight("2", 31) + " " + TUIColors.BOX_VERTICAL);
                break;

            case "SHIELD":
                Object protectedSides = handledComponent.get("protected_sides");
                if (protectedSides != null) {
                    System.out.println(TUIColors.BOX_VERTICAL + " " +
                            TUIColors.BRIGHT_GREEN + "Protected Sides: " + TUIColors.RESET +
                            TUIUtils.padRight(protectedSides.toString(), 32) + " " + TUIColors.BOX_VERTICAL);
                }
                System.out.println(TUIColors.BOX_VERTICAL + " " +
                        TUIColors.BRIGHT_BLUE + TUIUtils.padRight("Protects from attacks and meteors", 48) + TUIColors.RESET +
                        " " + TUIColors.BOX_VERTICAL);
                break;

            case "ENERGY_HOLDER":
                int maxBatteries = (int) handledComponent.getOrDefault("max_batteries", 0);
                System.out.println(TUIColors.BOX_VERTICAL + " " +
                        TUIColors.BRIGHT_GREEN + "Max Batteries: " + TUIColors.RESET +
                        TUIUtils.padRight(String.valueOf(maxBatteries), 33) + " " + TUIColors.BOX_VERTICAL);
                break;

            case "VITAL_SUPPORT":
                String alienColor = (String) handledComponent.getOrDefault("color", "");
                System.out.println(TUIColors.BOX_VERTICAL + " " +
                        TUIColors.BRIGHT_GREEN + "For Alien Type: " + TUIColors.RESET +
                        TUIUtils.padRight(alienColor + " aliens", 32) + " " + TUIColors.BOX_VERTICAL);
                break;
        }

        System.out.println(TUIColors.BOX_BOTTOM_LEFT +
                TUIColors.BOX_HORIZONTAL.repeat(50) +
                TUIColors.BOX_BOTTOM_RIGHT);
    }

    private void displayAvailableActions() {
        boolean hasComponent = handledComponent != null && !handledComponent.isEmpty();
        Map<String, Object> localModel = gameTUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        boolean isLearningFlight = (gameLevel == 1);

        System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + "AVAILABLE ACTIONS:" + TUIColors.RESET);

        if (hasComponent) {
            System.out.println(TUIColors.BRIGHT_GREEN + "✓ Component in hand - You can:" + TUIColors.RESET);
            System.out.println("  • 'place <x> <y>' - Place component on your ship");
            System.out.println("  • 'rotate' - Rotate component clockwise");
            System.out.println("  • 'rotaten <n>' - Rotate component N times");
            System.out.println("  • 'throw' - Discard this component");

            if (!isLearningFlight) {
                System.out.println("  • 'bookcomp' - Book component for later use");
            }
        } else {
            System.out.println(TUIColors.BRIGHT_YELLOW + "○ No component in hand - You can:" + TUIColors.RESET);
            System.out.println("  • 'pick' - Pick a component from depot");

            if (!isLearningFlight) {
                System.out.println("  • 'pickbook <n>' - Pick booked component #n");
            }
        }

        System.out.println();
        System.out.println(TUIColors.DIM + "Note: All rotations are clockwise" + TUIColors.RESET);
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

    private String formatTypeForDisplay(String type) {
        if (type == null) return "";

        // Convert SNAKE_CASE to Title Case
        String[] words = type.split("_");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                result.append(word.substring(0, 1).toUpperCase());
                result.append(word.substring(1).toLowerCase());
                result.append(" ");
            }
        }

        return result.toString().trim();
    }
}