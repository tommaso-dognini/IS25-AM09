package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Tui main game pane.
 */
public class TUIMainGamePane {
    private final GameTUI gameTUI;
    private final GlobalInputHandler globalInputHandler;
    private final Map<String, TUIGameStatePane> statePanes;
    private String currentState = "WAITING";

    /**
     * Instantiates a new Tui main game pane.
     *
     * @param gameTUI            the game tui
     * @param globalInputHandler the global input handler
     */
    public TUIMainGamePane(GameTUI gameTUI, GlobalInputHandler globalInputHandler) {
        this.gameTUI = gameTUI;
        this.globalInputHandler = globalInputHandler;
        this.statePanes = new HashMap<>();
        initializeStatePanes();
    }

    private void initializeStatePanes() {
        // Initialize all implemented state panes
        statePanes.put("WAITING", new TUIWaitingPane(gameTUI, globalInputHandler));
        statePanes.put("ASSEMBLING", new TUIAssemblingPane(gameTUI, globalInputHandler));
        statePanes.put("SHIPCHECKING", new TUIShipCheckingPane(gameTUI, globalInputHandler));
        statePanes.put("INHABITANTSPLACING", new TUIInhabitantsPlacingPane(gameTUI, globalInputHandler));
        statePanes.put("LEAVE", new TUILeavePane(gameTUI, globalInputHandler));
        statePanes.put("DRAWING", new TUIDrawingPane(gameTUI, globalInputHandler));
        statePanes.put("CHECKTURN", new TUICheckTurnPane(gameTUI, globalInputHandler));
        statePanes.put("REWARD", new TUIRewardPane(gameTUI, globalInputHandler));

         statePanes.put("TURN", new TUITurnPane(gameTUI, globalInputHandler));
         statePanes.put("ACTIVATE", new TUIActivatePane(gameTUI, globalInputHandler));
    }

    /**
     * Show state.
     *
     * @param state the state
     */
    public void showState(String state) {
        currentState = state;
        TUIGameStatePane pane = statePanes.get(state);
        if (pane != null) {
            pane.updateState();

            // Special handling for SHIPCHECKING state - check for pending error messages
            if ("SHIPCHECKING".equals(state)) {
                // Get any pending ship error message
                String pendingError = gameTUI.getPendingShipErrorMessage();
                if (pendingError != null && !pendingError.isEmpty()) {
                    System.out.println("[DEBUG] Processing pending ship error message in showState");
                    pane.processShipErrorMessage(pendingError);
                } else {
                    System.out.println("[DEBUG] No pending ship error message to process");
                }
            }
        } else {
            // Handle unknown states gracefully
            currentState = state; // Keep the state for fallback rendering
        }
    }

    /**
     * Render current pane string.
     *
     * @param width  the width
     * @param height the height
     * @return the string
     */
    public String renderCurrentPane(int width, int height) {
        TUIGameStatePane pane = statePanes.get(currentState);
        if (pane != null) {
            try {
                return pane.renderPane(width, height);
            } catch (Exception e) {
                return renderErrorPane(width, height, e);
            }
        } else {
            return renderUnknownStatePane(width, height);
        }
    }

    private String renderUnknownStatePane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        pane.append(TUIColors.BRIGHT_YELLOW).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("⚠️ UNKNOWN GAME STATE ⚠️", width))
                .append(TUIColors.RESET).append("\n\n");

        pane.append(TUIColors.BRIGHT_WHITE)
                .append(TUIUtils.centerText("Current state: " + currentState, width))
                .append(TUIColors.RESET).append("\n\n");

        pane.append(TUIColors.DIM)
                .append(TUIUtils.centerText("This game state is not yet implemented in the TUI.", width))
                .append(TUIColors.RESET).append("\n");

        pane.append(TUIColors.DIM)
                .append(TUIUtils.centerText("Please wait for the game to continue...", width))
                .append(TUIColors.RESET);

        return pane.toString();
    }

    private String renderErrorPane(int width, int height, Exception e) {
        StringBuilder pane = new StringBuilder();

        pane.append(TUIColors.BRIGHT_RED).append(TUIColors.BOLD)
                .append(TUIUtils.centerText("⚠️ RENDERING ERROR ⚠️", width))
                .append(TUIColors.RESET).append("\n\n");

        pane.append(TUIColors.BRIGHT_WHITE)
                .append(TUIUtils.centerText("Error rendering " + currentState + " pane", width))
                .append(TUIColors.RESET).append("\n\n");

        pane.append(TUIColors.DIM)
                .append(TUIUtils.centerText("Error: " + e.getMessage(), width))
                .append(TUIColors.RESET).append("\n\n");

        pane.append(TUIColors.BRIGHT_CYAN)
                .append(TUIUtils.centerText("The game will continue when this state resolves.", width))
                .append(TUIColors.RESET);

        return pane.toString();
    }

    /**
     * Handle input.
     *
     * @param input the input
     */
    public void handleInput(String input) {
        TUIGameStatePane pane = statePanes.get(currentState);
        if (pane != null) {
            try {
                pane.handleInput(input);
            } catch (Exception e) {
                gameTUI.showMessage("❌ Error processing input: " + e.getMessage(), TUIColors.BRIGHT_RED);
            }
        } else {
            gameTUI.showMessage("❌ No actions available in current state: " + currentState, TUIColors.BRIGHT_YELLOW);
        }
    }

    /**
     * Gets current pane.
     *
     * @return the current pane
     */
    public TUIGameStatePane getCurrentPane() {
        return statePanes.get(currentState);
    }

    /**
     * Gets state panes.
     *
     * @return the state panes
     */
    public Map<String, TUIGameStatePane> getStatePanes() {
        return statePanes;
    }

    /**
     * Update visibility for game level.
     *
     * @param gameLevel the game level
     */
    public void updateVisibilityForGameLevel(int gameLevel) {
        // Update all panes for game level changes
        for (TUIGameStatePane pane : statePanes.values()) {
            try {
                pane.updateVisibilityForGameLevel(gameLevel);
            } catch (Exception e) {
                // Log error but continue with other panes
                System.err.println("Error updating game level for pane: " + e.getMessage());
            }
        }
    }

    /**
     * Update all panes.
     */
// Additional utility methods for managing panes
    public void updateAllPanes() {
        for (TUIGameStatePane pane : statePanes.values()) {
            try {
                pane.updateState();
            } catch (Exception e) {
                System.err.println("Error updating pane: " + e.getMessage());
            }
        }
    }

    /**
     * Handle model update.
     *
     * @param key   the key
     * @param value the value
     */
    public void handleModelUpdate(String key, Object value) {
        // Notify current pane of model updates
        TUIGameStatePane currentPane = getCurrentPane();
        if (currentPane != null) {
            try {
                currentPane.handleModelUpdate(key, value);
            } catch (Exception e) {
                System.err.println("Error handling model update in current pane: " + e.getMessage());
            }
        }

        // Handle global updates that affect multiple panes
        switch (key) {
            case "game_level":
                updateVisibilityForGameLevel((Integer) value);
                break;
            case "players":
            case "all_players":
                // Update panes that show player information
                updatePlayerRelatedPanes();
                break;
            default:
                // Most updates only affect the current pane
                break;
        }
    }

    private void updatePlayerRelatedPanes() {
        String[] playerRelatedStates = {"WAITING", "REWARD", "DRAWING"};

        for (String state : playerRelatedStates) {
            TUIGameStatePane pane = statePanes.get(state);
            if (pane != null) {
                try {
                    pane.updateState();
                } catch (Exception e) {
                    System.err.println("Error updating " + state + " pane: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Gets current state.
     *
     * @return the current state
     */
    public String getCurrentState() {
        return currentState;
    }

    /**
     * Gets debug info.
     *
     * @return the debug info
     */
// Debug method
    public String getDebugInfo() {
        StringBuilder debug = new StringBuilder();
        debug.append("Current State: ").append(currentState).append("\n");
        debug.append("Available Panes: ").append(statePanes.keySet()).append("\n");
        debug.append("Current Pane: ").append(getCurrentPane() != null ?
                getCurrentPane().getClass().getSimpleName() : "null").append("\n");
        return debug.toString();
    }
}