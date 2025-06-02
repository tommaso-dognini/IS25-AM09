package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.HashMap;
import java.util.Map;

public class TUIMainGamePane {
    private final GameTUI gameTUI;
    private final Map<String, TUIGameStatePane> statePanes;
    private String currentState = "WAITING";

    public TUIMainGamePane(GameTUI gameTUI) {
        this.gameTUI = gameTUI;
        this.statePanes = new HashMap<>();

        // Initialize state panes
//        statePanes.put("WAITING", new TUIWaitingPane(gameTUI));
//        statePanes.put("ASSEMBLING", new TUIAssemblingPane(gameTUI));
//        statePanes.put("SHIPCHECKING", new TUIShipCheckingPane(gameTUI));
//        statePanes.put("INHABITANTSPLACING", new TUIInhabitantsPlacingPane(gameTUI));
//        statePanes.put("LEAVE", new TUILeavePane(gameTUI));
//        statePanes.put("DRAWING", new TUIDrawingPane(gameTUI));
//        statePanes.put("TURN", new TUITurnPane(gameTUI));
//        statePanes.put("ACTIVATE", new TUIActivatePane(gameTUI));
//        statePanes.put("CHECKTURN", new TUICheckTurnPane(gameTUI));
//        statePanes.put("REWARD", new TUIRewardPane(gameTUI));
    }

    public void showState(String state) {
        currentState = state;
        TUIGameStatePane pane = statePanes.get(state);
        if (pane != null) {
            pane.updateState();
        }
    }

    public String renderCurrentPane(int width, int height) {
        TUIGameStatePane pane = statePanes.get(currentState);
        if (pane != null) {
            return pane.renderPane(width, height);
        }
        return "Unknown state: " + currentState;
    }

    public void handleInput(String input) {
        TUIGameStatePane pane = statePanes.get(currentState);
        if (pane != null) {
            pane.handleInput(input);
        }
    }

    public TUIGameStatePane getCurrentPane() {
        return statePanes.get(currentState);
    }

    public Map<String, TUIGameStatePane> getStatePanes() {
        return statePanes;
    }

    public void updateVisibilityForGameLevel(int gameLevel) {
        for (TUIGameStatePane pane : statePanes.values()) {
            pane.updateVisibilityForGameLevel(gameLevel);
        }
    }
}