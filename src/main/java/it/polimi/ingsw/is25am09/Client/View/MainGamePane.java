package it.polimi.ingsw.is25am09.Client.View;
import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

public class MainGamePane extends StackPane {
    private final GameGUI gameGUI;
    private final Map<String, GameStatePane> statePanes;
    private String currentState = "WAITING";

    public MainGamePane(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Initialize state panes
        statePanes = new HashMap<>();
        statePanes.put("WAITING", new WaitingPane(gameGUI));
        statePanes.put("ASSEMBLING", new AssemblingPane(gameGUI));
        statePanes.put("SHIPCHECKING", new ShipCheckingPane(gameGUI));
        statePanes.put("INHABITANTSPLACING", new InhabitantsPlacingPane(gameGUI));
        statePanes.put("DRAWING", new DrawingPane(gameGUI));
        statePanes.put("TURN", new TurnPane(gameGUI));
        statePanes.put("ACTIVATE", new ActivatePane(gameGUI));
        statePanes.put("CHECKTURN", new CheckTurnPane(gameGUI));
        statePanes.put("REWARD", new RewardPane(gameGUI));

        // Add all panes to stack, only the current one will be visible
        for (GameStatePane pane : statePanes.values()) {
            pane.setVisible(false);
            getChildren().add(pane);
        }

        // Show initial state
        showState("WAITING");
    }

    public void showState(String state) {
        // Hide all panes
        for (GameStatePane pane : statePanes.values()) {
            pane.setVisible(false);
        }

        // Show the requested pane
        GameStatePane pane = statePanes.get(state);
        if (pane != null) {
            pane.setVisible(true);
            pane.updateState(); // Update the pane when it becomes visible
            currentState = state;
        }
    }

    // Methods to update specific components on the active pane
    public void updateAssemblingBoard() {
        GameStatePane pane = statePanes.get(currentState);
        if (pane instanceof AssemblingPane) {
            ((AssemblingPane) pane).updateAssemblingBoard();
        }
    }

    public void updateShipBoard() {
        for (GameStatePane pane : statePanes.values()) {
            if (pane instanceof HasShipBoard) {
                ((HasShipBoard) pane).updateShipBoard();
            }
        }
    }

    public void updateBookedComponents() {
        GameStatePane pane = statePanes.get(currentState);
        if (pane instanceof AssemblingPane) {
            ((AssemblingPane) pane).updateBookedComponents();
        }
    }

    public void updateHandledComponent() {
        GameStatePane pane = statePanes.get(currentState);
        if (pane instanceof AssemblingPane) {
            ((AssemblingPane) pane).updateHandledComponent();
        }
    }

    public void updateHourglassPosition() {
        GameStatePane pane = statePanes.get(currentState);
        if (pane instanceof AssemblingPane) {
            ((AssemblingPane) pane).updateHourglassPosition();
        }
    }

    public void updatePlayers() {
        GameStatePane pane = statePanes.get(currentState);
        if (pane instanceof WaitingPane) {
            ((WaitingPane) pane).updatePlayers();
        }
    }

    // Generic update method that passes updates to the active pane
    public void updateState(String key, Object value) {
        GameStatePane pane = statePanes.get(currentState);
        if (pane != null) {
            pane.handleModelUpdate(key, value);
        }
    }

    // Interface for panes that contain a ship board
    public interface HasShipBoard {
        void updateShipBoard();
    }
}