package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.Map;

/**
 * The type Tui assembling pane.
 */
public class TUIAssemblingPane extends TUIGameStatePane {
    private final TUIGameViewManager viewManager;

    /**
     * Instantiates a new Tui assembling pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIAssemblingPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
        this.viewManager = new TUIGameViewManager(gameTUI);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create title section
        pane.append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("🚀 SHIP ASSEMBLING PHASE 🚀", width))
                .append(TUIColors.RESET).append("\n\n");

        // Hourglass status
        pane.append(renderHourglassStatus(width)).append("\n");

        // View buttons section
        pane.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("SPACECRAFT MANAGEMENT:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Available Views", getViewButtonsText(), width - 4));
        pane.append("\n");

        // Context actions section
        pane.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("AVAILABLE ACTIONS:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Current Actions", getContextActionsText(), width - 4));

        return pane.toString();
    }

    private String renderHourglassStatus(int width) {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        int position = (int) localModel.getOrDefault("hourglass_position", 0);
        int maxPosition = 2;

        StringBuilder status = new StringBuilder();
        status.append(TUIColors.BRIGHT_YELLOW).append("⏳ ASSEMBLY TIMER: ").append(TUIColors.RESET);

        // Create progress bar
        String progressBar = TUIUtils.createProgressBar(position, maxPosition, 20);
        status.append(progressBar);
        status.append(String.format(" [%d/%d]", position, maxPosition));

        return TUIUtils.centerText(status.toString(), width);
    }

    private String getViewButtonsText() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        boolean isLearningFlight = (gameLevel == 1);

        StringBuilder text = new StringBuilder();
        text.append("1. 'depot' - View Components Depot\n");

        if (!isLearningFlight) {
            text.append("2. 'booked' - View Booked Components\n");
        }

        text.append("3. 'hand' - View Handled Component\n");
        text.append("4. 'all' - Open All Views\n");
        text.append("5. 'skip' - Skip Assembling Phase");

        return text.toString();
    }

    private String getContextActionsText() {
        boolean hasComponentInHand = hasComponentInHand();
        Map<String, Object> localModel = gameTUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        boolean isLearningFlight = (gameLevel == 1);

        StringBuilder text = new StringBuilder();

        // Always available actions
        text.append("• 'pick' - Pick component from depot\n");
        text.append("• 'pickf <x> <y>' - Pick flipped component at coordinates\n");
        text.append("• 'finish <pos>' - Finish assembling (position 1-4)\n");

        if (!isLearningFlight) {
            text.append("• 'timer' - Move hourglass forward\n");
            text.append("• 'checkpile <2-4>' - Check card pile\n");
        }

        if (hasComponentInHand) {
            text.append("\n" + TUIColors.BRIGHT_GREEN + "COMPONENT IN HAND:" + TUIColors.RESET + "\n");
            text.append("• 'place <x> <y>' - Place component on ship\n");
            text.append("• 'rotate' - Rotate component clockwise\n");
            text.append("• 'rotaten <n>' - Rotate component N times\n");
            text.append("• 'throw' - Discard component\n");

            if (!isLearningFlight) {
                text.append("• 'bookcomp' - Book component for later\n");
            }
        } else {
            text.append("\n" + TUIColors.BRIGHT_BLUE + "NO COMPONENT IN HAND:" + TUIColors.RESET + "\n");
            text.append("• 'pickship <x> <y>' - Pick from ship board\n");
            text.append("• 'rotateship <x> <y>' - Rotate ship component\n");
            text.append("• 'rotateshp <x> <y> <n>' - Rotate ship component N times\n");
            text.append("• 'throwat <x> <y>' - Throw component at coordinates\n");

            if (!isLearningFlight) {
                text.append("• 'pickbook <n>' - Pick booked component #n\n");
            }
        }

        return text.toString();
    }

    @Override
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String[] parts = input.trim().toLowerCase().split("\\s+");
        String command = parts[0];

        try {
            switch (command) {
                // View commands
                case "depot":
                case "assembling":
                    viewManager.showView("assemblingBoard");
                    break;
                case "booked":
                case "book":
                    if (isBookingAllowed()) {
                        viewManager.showView("bookedComponents");
                    } else {
                        gameTUI.showMessage("❌ Booking not available in learning flight", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "hand":
                case "handled":
                    viewManager.showView("handledComponent");
                    break;
                case "all":
                    openAllViews();
                    break;
                case "skip":
                    onSkipAssembling();
                    break;

                // Action commands
                case "pick":
                    onPickComponent();
                    break;
                case "pickf":
                    if (parts.length >= 3) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        onPickFlippedComponent(x, y);
                    } else {
                        gameTUI.showMessage("Usage: pickf <x> <y>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "place":
                    if (parts.length >= 3) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        onPlaceComponent(x, y);
                    } else {
                        gameTUI.showMessage("Usage: place <x> <y>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "rotate":
                    onRotateComponent();
                    break;
                case "rotaten":
                    if (parts.length >= 2) {
                        int n = Integer.parseInt(parts[1]);
                        onRotateComponentNTimes(n);
                    } else {
                        gameTUI.showMessage("Usage: rotaten <number>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "throw":
                    onThrowComponent();
                    break;
                case "bookcomp":
                    if (isBookingAllowed()) {
                        onBookComponent();
                    } else {
                        gameTUI.showMessage("❌ Booking not available in learning flight", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "pickship":
                    if (parts.length >= 3) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        onPickFromShip(x, y);
                    } else {
                        gameTUI.showMessage("Usage: pickship <x> <y>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "rotateship":
                    if (parts.length >= 3) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        onRotateShipBoardComponent(x, y);
                    } else {
                        gameTUI.showMessage("Usage: rotateship <x> <y>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "rotateshp":
                    if (parts.length >= 4) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        int n = Integer.parseInt(parts[3]);
                        onRotateShipBoardComponentNTimes(x, y, n);
                    } else {
                        gameTUI.showMessage("Usage: rotateshp <x> <y> <n>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "throwat":
                    if (parts.length >= 3) {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        onThrowComponentInCoordinates(x, y);
                    } else {
                        gameTUI.showMessage("Usage: throwat <x> <y>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                case "pickbook":
                    if (isBookingAllowed()) {
                        if (parts.length >= 2) {
                            int index = Integer.parseInt(parts[1]);
                            onPickBooked(index);
                        } else {
                            gameTUI.showMessage("Usage: pickbook <index>", TUIColors.BRIGHT_YELLOW);
                        }
                    } else {
                        gameTUI.showMessage("❌ Booking not available in learning flight", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "timer":
                case "hourglass":
                    if (isBookingAllowed()) {
                        onMoveHourglass();
                    } else {
                        gameTUI.showMessage("❌ Hourglass not available in learning flight", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "checkpile":
                    if (isBookingAllowed()) {
                        if (parts.length >= 2) {
                            int pile = Integer.parseInt(parts[1]);
                            onCheckCardPile(pile);
                        } else {
                            gameTUI.showMessage("Usage: checkpile <2-4>", TUIColors.BRIGHT_YELLOW);
                        }
                    } else {
                        gameTUI.showMessage("❌ Card checking not available in learning flight", TUIColors.BRIGHT_RED);
                    }
                    break;
                case "finish":
                    if (parts.length >= 2) {
                        int position = Integer.parseInt(parts[1]);
                        onFinishAssembling(position);
                    } else {
                        gameTUI.showMessage("Usage: finish <position 1-4>", TUIColors.BRIGHT_YELLOW);
                    }
                    break;
                default:
                    showHelp();
                    break;
            }
        } catch (NumberFormatException e) {
            gameTUI.showMessage("❌ Invalid number format", TUIColors.BRIGHT_RED);
        } catch (Exception e) {
            gameTUI.showMessage("❌ Error executing command: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    @Override
    public void updateState() {
        // Update view manager
        viewManager.updateAllViews();
    }

    @Override
    public void updateAllPopupViews() {
        viewManager.updateAllViews();
    }

    @Override
    public void showCardInfoForPile(int pileNumber, String message) {
        // Parse and display card information
        TUIUtils.clearScreen();

        System.out.println(TUIColors.STELLAR_YELLOW + TUIColors.BOLD +
                TUIUtils.centerText("CARD PILE " + pileNumber + " CONTENTS", 80) +
                TUIColors.RESET);
        System.out.println();

        // Display the message with better formatting
        String[] lines = message.split("\n");
        for (String line : lines) {
            if (line.trim().startsWith("Card ")) {
                System.out.println(TUIColors.BRIGHT_CYAN + TUIColors.BOLD + line + TUIColors.RESET);
            } else if (line.contains(":")) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    System.out.println(TUIColors.BRIGHT_YELLOW + parts[0] + ":" + TUIColors.RESET +
                            TUIColors.BRIGHT_WHITE + parts[1] + TUIColors.RESET);
                } else {
                    System.out.println(line);
                }
            } else if (line.equals("-------------------")) {
                System.out.println(TUIColors.DIM + "─".repeat(50) + TUIColors.RESET);
            } else {
                System.out.println(line);
            }
        }
    }

    private boolean hasComponentInHand() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Map<String, Object> component = (Map<String, Object>) localModel.get("your_handled_component");
        return component != null && !component.isEmpty();
    }

    private boolean isBookingAllowed() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        int gameLevel = (Integer) localModel.getOrDefault("game_level", 2);
        return gameLevel != 1; // Not allowed in learning flight
    }

    private void openAllViews() {
        viewManager.showView("assemblingBoard");
        viewManager.showView("shipBoard");
        if (isBookingAllowed()) {
            viewManager.showView("bookedComponents");
        }
        viewManager.showView("handledComponent");
    }

    private void onSkipAssembling() {
        gameTUI.processCommand("skipAssembling");
        viewManager.showView("shipBoard");
    }

    // Action handlers
    private void onPickComponent() {
        gameTUI.processCommand("pickComponent");
        viewManager.showView("handledComponent");
    }

    private void onPickFlippedComponent(int x, int y) {
        gameTUI.processCommand("pickFlippedComponent", x, y);
        viewManager.showView("handledComponent");
    }

    private void onPlaceComponent(int x, int y) {
        gameTUI.processCommand("placeComponent", x, y);
        viewManager.showView("shipBoard");
    }

    private void onRotateComponent() {
        gameTUI.processCommand("rotateHandlingComponent");
        viewManager.showView("handledComponent");
    }

    private void onRotateComponentNTimes(int n) {
        gameTUI.processCommand("rotateHandlingComponentNTimes", n);
        viewManager.showView("handledComponent");
    }

    private void onThrowComponent() {
        gameTUI.processCommand("throwComponent");
    }

    private void onBookComponent() {
        gameTUI.processCommand("setBookedComponent");
        viewManager.showView("bookedComponents");
    }

    private void onPickBooked(int index) {
        gameTUI.processCommand("pickComponentFromBookedComponents", index);
        viewManager.showView("handledComponent");
    }

    private void onPickFromShip(int x, int y) {
        gameTUI.processCommand("pickComponentFromShipBoard", x, y);
        viewManager.showView("shipBoard");
        viewManager.showView("handledComponent");
    }

    private void onRotateShipBoardComponent(int x, int y) {
        gameTUI.processCommand("rotateShipBoardComponent", x, y, true);
        viewManager.showView("shipBoard");
    }

    private void onRotateShipBoardComponentNTimes(int x, int y, int n) {
        gameTUI.processCommand("rotateShipBoardComponentNTimes", x, y, n, true);
        viewManager.showView("shipBoard");
    }

    private void onThrowComponentInCoordinates(int x, int y) {
        gameTUI.processCommand("throwComponentInCoordinates", x, y);
        viewManager.showView("assemblingBoard");
    }

    private void onMoveHourglass() {
        gameTUI.processCommand("moveHourGlass");
    }

    private void onCheckCardPile(int pile) {
        if (pile < 2 || pile > 4) {
            gameTUI.showMessage("❌ Pile index must be between 2 and 4", TUIColors.BRIGHT_RED);
            return;
        }
        gameTUI.processCommand("checkCardPile", pile);
    }

    private void onFinishAssembling(int position) {
        if (position < 1 || position > 4) {
            gameTUI.showMessage("❌ Position must be between 1 and 4", TUIColors.BRIGHT_RED);
            return;
        }
        gameTUI.processCommand("finishAssembling", position);
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_CYAN).append("AVAILABLE COMMANDS:\n").append(TUIColors.RESET);
        help.append("Views: depot, hand, all, skip\n");
        help.append("Actions: pick, place <x> <y>, rotate, throw, finish <pos>\n");
        help.append("Advanced: pickf <x> <y>, rotaten <n>, pickship <x> <y>\n");
        if (isBookingAllowed()) {
            help.append("Learning: booked, bookcomp, pickbook <n>, timer, checkpile <2-4>\n");
        }
        help.append("Type any command for detailed usage");

        gameTUI.showMessage(help.toString(), TUIColors.BRIGHT_YELLOW);
    }

    /**
     * Gets view manager.
     *
     * @return the view manager
     */
    public TUIGameViewManager getViewManager() {
        return viewManager;
    }
}