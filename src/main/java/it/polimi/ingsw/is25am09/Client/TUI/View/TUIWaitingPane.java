package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.List;
import java.util.Map;

/**
 * The type Tui waiting pane.
 */
public class TUIWaitingPane extends TUIGameStatePane {
    private boolean startButtonEnabled = false;


    /**
     * Instantiates a new Tui waiting pane.
     *
     * @param gameTUI      the game tui
     * @param inputHandler the input handler
     */
    public TUIWaitingPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create space-themed title
        pane.append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("★ ═══ GALAXY TRUCKER ═══ ★", width))
                .append(TUIColors.RESET).append("\n");

        pane.append(TUIColors.COSMIC_CYAN)
                .append(TUIUtils.centerText("╔════════════════════════════╗", width))
                .append(TUIColors.RESET).append("\n");
        pane.append(TUIColors.COSMIC_CYAN)
                .append(TUIUtils.centerText("║     WAITING FOR PILOTS     ║", width))
                .append(TUIColors.RESET).append("\n");
        pane.append(TUIColors.COSMIC_CYAN)
                .append(TUIUtils.centerText("╚════════════════════════════╝", width))
                .append(TUIColors.RESET).append("\n\n");

        // Player list section
        pane.append(TUIColors.BRIGHT_CYAN).append(TUIColors.BOLD)
                .append("CURRENT CREW MEMBERS:").append(TUIColors.RESET).append("\n");
        pane.append(TUIColors.BOX_TOP_LEFT);
        for (int i = 0; i < width - 2; i++) {
            pane.append(TUIColors.BOX_HORIZONTAL);
        }
        pane.append(TUIColors.BOX_TOP_RIGHT).append("\n");

        // Get players from model
        Map<String, Object> localModel = gameTUI.getLocalModel();
        List<String> players = (List<String>) localModel.get("players");

        if (players != null && !players.isEmpty()) {
            for (int i = 0; i < players.size(); i++) {
                String player = players.get(i);
                String line = String.format("│ %s👨‍🚀 %-" + (width - 8) + "s │",
                        TUIColors.BRIGHT_GREEN, player + TUIColors.RESET);
                pane.append(line).append("\n");
            }

            // Fill empty slots up to reasonable height
            int maxDisplaySlots = Math.min(8, Math.max(4, players.size() + 2));
            for (int i = players.size(); i < maxDisplaySlots; i++) {
                String emptyLine = String.format("│ %s... %-" + (width - 8) + "s │",
                        TUIColors.DIM, "awaiting pilot" + TUIColors.RESET);
                pane.append(emptyLine).append("\n");
            }
        } else {
            for (int i = 0; i < 4; i++) {
                String emptyLine = String.format("│ %s... %-" + (width - 8) + "s │",
                        TUIColors.DIM, "awaiting pilot" + TUIColors.RESET);
                pane.append(emptyLine).append("\n");
            }
        }

        pane.append(TUIColors.BOX_BOTTOM_LEFT);
        for (int i = 0; i < width - 2; i++) {
            pane.append(TUIColors.BOX_HORIZONTAL);
        }
        pane.append(TUIColors.BOX_BOTTOM_RIGHT).append("\n\n");

        // Status message
        String statusMessage = getStatusMessage(players);
        String statusColor = getStatusColor(players);
        pane.append(statusColor)
                .append(TUIUtils.centerText(statusMessage, width))
                .append(TUIColors.RESET).append("\n\n");

        // Action section
        pane.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append("MISSION CONTROL:").append(TUIColors.RESET).append("\n");

        if (startButtonEnabled) {
            pane.append(TUIColors.BRIGHT_GREEN)
                    .append("🚀 Type 'start' to LAUNCH MISSION").append(TUIColors.RESET).append("\n");
        } else {
            pane.append(TUIColors.BRIGHT_RED)
                    .append("⏳ Waiting for minimum crew (2 pilots needed)").append(TUIColors.RESET).append("\n");
        }

        // Add some space-themed decoration
        pane.append("\n").append(TUIColors.DIM);
        pane.append(TUIUtils.centerText("✦ ═══ ✦ ═══ ✦ ═══ ✦ ═══ ✦", width));
        pane.append(TUIColors.RESET).append("\n");

        // Add stars decoration
        pane.append(TUIColors.BRIGHT_WHITE);
        String stars = "";
        for (int i = 0; i < width; i += 8) {
            stars += "·   ★   ";
        }
        pane.append(TUIUtils.centerText(stars.substring(0, Math.min(stars.length(), width)), width));
        pane.append(TUIColors.RESET).append("\n");

        return pane.toString();
    }

    private String getStatusMessage(List<String> players) {
        if (players == null || players.isEmpty()) {
            return "🌌 AWAITING SPACE TRAVELERS... 🌌";
        }

        int playerCount = players.size();
        if (playerCount < 2) {
            int needed = 2 - playerCount;
            return String.format("Need %d more space traveler%s to embark!",
                    needed, needed > 1 ? "s" : "");
        } else {
            return String.format("🎯 CREW ASSEMBLED! Ready for launch with %d astronauts! 🎯", playerCount);
        }
    }

    private String getStatusColor(List<String> players) {
        if (players == null || players.isEmpty()) {
            return TUIColors.BRIGHT_BLUE;
        }

        int playerCount = players.size();
        if (playerCount < 2) {
            return TUIColors.BRIGHT_YELLOW;
        } else {
            return TUIColors.BRIGHT_GREEN;
        }
    }

    @Override
    public void handleInput(String input) {
        if (input == null) return;

        String command = input.toLowerCase().trim();

        switch (command) {
            case "start":
            case "launch":
                if (startButtonEnabled) {
                    onStartGame();
                } else {
                    gameTUI.showMessage("❌ Cannot start game: Need at least 2 players!", TUIColors.BRIGHT_RED);
                }
                break;

            case "refresh":
                updateState();
                break;

            default:
                gameTUI.showMessage("Available commands: 'start' (when ready), 'refresh', 'help'", TUIColors.BRIGHT_YELLOW);
                break;
        }
    }

    @Override
    public void updateState() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        List<String> players = (List<String>) localModel.get("players");

        // Update start button state
        startButtonEnabled = players != null && players.size() >= 2;
    }

    @Override
    public void disableLaunchButton(String message) {
        startButtonEnabled = false;
        gameTUI.showMessage("🚫 " + message, TUIColors.BRIGHT_YELLOW);
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players".equals(key)) {
            updateState();
        }
    }

    private void onStartGame() {
        // Add launch effect message
        gameTUI.showMessage("🚀 LAUNCHING MISSION... PREPARE FOR SPACE TRAVEL! 🚀", TUIColors.STELLAR_YELLOW);

        try {
            Thread.sleep(1000); // Brief delay for effect
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        gameTUI.processCommand("startGame");
    }
}