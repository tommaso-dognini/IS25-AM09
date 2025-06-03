package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;

import java.util.HashMap;
import java.util.Map;

public class TUIMainGamePane {
    private final GameTUI gameTUI;
    private final Map<String, TUIGameStatePane> statePanes;
    private String currentState = "WAITING";

    public TUIMainGamePane(GameTUI gameTUI, GlobalInputHandler globalInputHandler) {
        this.gameTUI = gameTUI;
        this.statePanes = new HashMap<>();

        // Initialize state panes
        statePanes.put("WAITING", new TUIWaitingPane(gameTUI, globalInputHandler));
        statePanes.put("ASSEMBLING", new TUIAssemblingPane(gameTUI, globalInputHandler));
//        statePanes.put("SHIPCHECKING", new TUIShipCheckingPane(gameTUI, globalInputHandler));
//        statePanes.put("INHABITANTSPLACING", new TUIInhabitantsPlacingPane(gameTUI, globalInputHandler));
//        statePanes.put("LEAVE", new TUILeavePane(gameTUI, globalInputHandler));
//        statePanes.put("DRAWING", new TUIDrawingPane(gameTUI, globalInputHandler));
//        statePanes.put("TURN", new TUITurnPane(gameTUI, globalInputHandler));
//        statePanes.put("ACTIVATE", new TUIActivatePane(gameTUI, globalInputHandler));
//        statePanes.put("CHECKTURN", new TUICheckTurnPane(gameTUI, globalInputHandler));
//        statePanes.put("REWARD", new TUIRewardPane(gameTUI, globalInputHandler));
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