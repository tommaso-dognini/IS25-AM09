package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Main game pane.
 */
public class MainGamePane extends StackPane {
    private final GameGUI gameGUI;
    private final Map<String, GameStatePane> statePanes;
    private String currentState = "WAITING";

    /**
     * Instantiates a new Main game pane.
     *
     * @param gameGUI the game gui
     */
    public MainGamePane(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Set sizing constraints to prevent infinite expansion
        setMinSize(800, 600);
        setPrefSize(1000, 750);
        // No max size to allow responsive behavior, but content will be constrained

        // Initialize state panes
        statePanes = new HashMap<>();
        statePanes.put("WAITING", new WaitingPane(gameGUI));
        statePanes.put("ASSEMBLING", new AssemblingPane(gameGUI));
        statePanes.put("SHIPCHECKING", new ShipCheckingPane(gameGUI));
        statePanes.put("INHABITANTSPLACING", new InhabitantsPlacingPane(gameGUI));
        statePanes.put("LEAVE", new LeavePane(gameGUI));
        statePanes.put("DRAWING", new DrawingPane(gameGUI));
        statePanes.put("TURN", new TurnPane(gameGUI));
        statePanes.put("ACTIVATE", new ActivatePane(gameGUI));
        statePanes.put("CHECKTURN", new CheckTurnPane(gameGUI));
        statePanes.put("REWARD", new RewardPane(gameGUI));

        // Apply size constraints to all panes to prevent infinite expansion
        for (GameStatePane pane : statePanes.values()) {
            // Let the panes fill the available space but prevent them from forcing expansion
            pane.setMinSize(800, 600);
            pane.setPrefSize(1000, 750);
            pane.setMaxSize(USE_COMPUTED_SIZE, USE_COMPUTED_SIZE);

            // Set fitting constraints - these prevent a child from forcing its parent larger
            StackPane.setMargin(pane, new Insets(0));

            // Make sure each pane is initially invisible
            pane.setVisible(false);

            // Add to container
            getChildren().add(pane);
        }

        // Show initial state
        showState("WAITING");
    }

// Modify the showState method in MainGamePane.java

    /**
     * Show state.
     *
     * @param state the state
     */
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

            // Special handling for SHIPCHECKING state - check for pending error messages
            if ("SHIPCHECKING".equals(state)) {
                // Get any pending ship error message
                String pendingError = gameGUI.getPendingShipErrorMessage();
                if (pendingError != null && !pendingError.isEmpty()) {
                    System.out.println("[DEBUG] Processing pending ship error message in showState");
                    pane.processShipErrorMessage(pendingError);
                } else {
                    System.out.println("[DEBUG] No pending ship error message to process");
                }
            }
        }
    }

    /**
     * Update visibility for game level.
     *
     * @param gameLevel the game level
     */
    public void updateVisibilityForGameLevel(int gameLevel) {
        // Chiama il metodo su tutti i panes che hanno bisogno di aggiornare la visibilità
        for (GameStatePane pane : statePanes.values()) {
                pane.updateVisibilityForGameLevel(gameLevel);
        }
    }

    /**
     * Update assembling board.
     */
// Methods to update specific components on the active pane
    public void updateAssemblingBoard() {
        GameStatePane pane = statePanes.get(currentState);
        pane.updateAssemblingBoard();
    }

    /**
     * Update ship board.
     */
    public void updateShipBoard() {
        for (GameStatePane pane : statePanes.values()) {
                pane.updateShipBoard();
        }
    }

    /**
     * Update booked components.
     */
    public void updateBookedComponents() {
        GameStatePane pane = statePanes.get(currentState);
            pane.updateBookedComponents();
    }

    /**
     * Update handled component.
     */
    public void updateHandledComponent() {
        GameStatePane pane = statePanes.get(currentState);
        pane.updateHandledComponent();
    }

    /**
     * Update hourglass position.
     */
    public void updateHourglassPosition() {
        GameStatePane pane = statePanes.get(currentState);
        pane.updateHourglassPosition();
    }

    /**
     * Update players.
     */
    public void updatePlayers() {
        GameStatePane pane = statePanes.get(currentState);
        pane.updatePlayers();
    }

    /**
     * Update state.
     *
     * @param key   the key
     * @param value the value
     */
// Generic update method that passes updates to the active pane
    public void updateState(String key, Object value) {
        GameStatePane pane = statePanes.get(currentState);
        if (pane != null) {
            pane.handleModelUpdate(key, value);
        }
    }

    /**
     * Gets current pane.
     *
     * @return the current pane
     */
    public GameStatePane getCurrentPane() {
        GameStatePane pane = statePanes.get(currentState);
            return pane;
    }

    /**
     * Gets state panes.
     *
     * @return the state panes
     */
    public Map<String, GameStatePane> getStatePanes() {
        return this.statePanes;
    }


    /**
     * The interface Has ship board.
     */
// Interface for panes that contain a ship board
    public interface HasShipBoard {
        /**
         * Update ship board.
         */
        void updateShipBoard();
    }
}