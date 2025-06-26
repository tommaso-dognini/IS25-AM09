package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;

/**
 * The type Game state pane.
 */
public abstract class GameStatePane extends BorderPane {
    /**
     * The Game gui.
     */
    protected final GameGUI gameGUI;

    /**
     * Instantiates a new Game state pane.
     *
     * @param gameGUI the game gui
     */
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
     * Update state.
     */
    public abstract void updateState();

    /**
     * Process activation message.
     *
     * @param message the message
     */
    public void processActivationMessage(String message) {

    }

    /**
     * Update visibility for game level.
     *
     * @param gameLevel the game level
     */
    public void updateVisibilityForGameLevel(int gameLevel){

    }

    /**
     * Update card parameters.
     */
    public void updateCardParameters() {
        // Default implementation - può essere overridden dalle classi figlie
    }

    /**
     * Handle parameter update.
     *
     * @param parameterName the parameter name
     * @param value         the value
     */
    public void handleParameterUpdate(String parameterName, Object value) {
        // Default implementation per parametri comuni
        switch (parameterName) {
            case "double_engines":
            case "double_cannons":
            case "battery_holder":
                updateCardParameters();
                break;
            case "cabin_inhabitants":
            case "hold_resources":
            case "rarest_holder":
            case "card_resources":
            case "planets_list":
                updateCardParameters();
                break;
            default:
                // Altri parametri specifici
                break;
        }
    }


    /**
     * Handle model update.
     *
     * @param key   the key
     * @param value the value
     */
    public void handleModelUpdate(String key, Object value) {
        // Default implementation does nothing, override in subclasses
    }

    /**
     * Disable launch button.
     *
     * @param launchCountdownAlreadyInProgress the launch countdown already in progress
     */
    public void disableLaunchButton(String launchCountdownAlreadyInProgress) {
        
    }

    /**
     * Show card info for pile.
     *
     * @param pileNumber  the pile number
     * @param description the description
     */
    public void showCardInfoForPile(int pileNumber, String description) {
    }

    /**
     * Update planet occupation.
     */
    public void updatePlanetOccupation() {
    }

    /**
     * Update all popup views.
     */
    public void updateAllPopupViews() {
    }

    /**
     * Process ship error message.
     *
     * @param errorMsg the error msg
     */
    public void processShipErrorMessage(String errorMsg) {
    }

    /**
     * Update assembling board.
     */
    public void updateAssemblingBoard() {
    }

    /**
     * Update ship board.
     */
    public void updateShipBoard() {
    }

    /**
     * Update booked components.
     */
    public void updateBookedComponents() {
    }

    /**
     * Update handled component.
     */
    public void updateHandledComponent() {
    }

    /**
     * Update hourglass position.
     */
    public void updateHourglassPosition() {
    }

    /**
     * Update players.
     */
    public void updatePlayers() {

    }
}