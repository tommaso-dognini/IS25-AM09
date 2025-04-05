package it.polimi.ingsw.is25am09.View;

/**
 * This interface defines the view methods for the MVC pattern.
 * All view-specific methods should be declared here.
 */
public interface ViewInterface {
    /**
     * Update the game state for the client
     *
     * @param gameState the new game state
     */
    void updateGameState(String gameState);

    /**
     * Notify the client of another player's action
     *
     * @param playerId the ID of the player who performed the action
     * @param action the action performed
     */
    void notifyPlayerAction(String playerId, String action);

    /**
     * Notify the client that the game has started
     */
    void notifyGameStart();

    /**
     * Notify the client that the game has ended
     *
     * @param winner the ID of the winning player, or null if no winner
     */
    void notifyGameEnd(String winner);

    // Add more view methods based on your specific requirements
}