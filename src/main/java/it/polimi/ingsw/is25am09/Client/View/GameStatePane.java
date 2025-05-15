package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.scene.layout.BorderPane;

/**
 * Base class for all game state panels
 */
public abstract class GameStatePane extends BorderPane {
    protected final GameGUI gameGUI;

    public GameStatePane(GameGUI gameGUI) {
        this.gameGUI = gameGUI;
    }

    /**
     * Called when this pane becomes visible and should update its state
     */
    public abstract void updateState();

    /**
     * Handle a specific model update
     */
    public void handleModelUpdate(String key, Object value) {
        // Default implementation does nothing, override in subclasses
    }
}