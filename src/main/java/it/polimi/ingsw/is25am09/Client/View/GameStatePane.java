package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * Base class for all game state panels
 */
public abstract class GameStatePane extends BorderPane {
    protected final GameGUI gameGUI;

    public GameStatePane(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Apply base styles and constraints to prevent infinite growth
        setPadding(new Insets(10));

        // Set minimum size to avoid content being too compressed
        setMinSize(800, 600);

        // Set preferred size for initial display
        setPrefSize(1000, 750);

        // Let the pane compute its natural size but don't grow infinitely
        setMaxSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
    }

    /**
     * Called when this pane becomes visible and should update its state
     */
    public abstract void updateState();

    public void processActivationMessage(String message) {

    }

    /**
     * Handle a specific model update
     */
    public void handleModelUpdate(String key, Object value) {
        // Default implementation does nothing, override in subclasses
    }

    public void disableLaunchButton(String launchCountdownAlreadyInProgress) {
        
    }

    public void showCardInfoForPile(int pileNumber, String description) {
    }

    public void updatePlanetOccupation() {
    }

    public void updateAllPopupViews() {
    }

    public void processShipErrorMessage(String errorMsg) {
    }

    public void updateAssemblingBoard() {
    }

    public void updateShipBoard() {
    }

    public void updateBookedComponents() {
    }

    public void updateHandledComponent() {
    }

    public void updateHourglassPosition() {
    }

    public void updatePlayers() {

    }
}