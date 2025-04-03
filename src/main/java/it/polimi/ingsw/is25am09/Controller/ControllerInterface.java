package it.polimi.ingsw.is25am09.Controller;

/**
 * This interface defines the controller methods for the MVC pattern.
 * All controller-specific methods should be declared here.
 */
public interface ControllerInterface {
    /**
     * Example of a game-specific controller method
     *
     * @param clientId the client ID
     * @param gameAction the game action
     */
    void performGameAction(String clientId, String gameAction);

    /**
     * Register a player with the game
     *
     * @param playerId the player ID
     * @param playerName the player name
     * @return true if registration was successful, false otherwise
     */
    boolean registerPlayer(String playerId, String playerName);

    /**
     * Start a new game with the currently registered players
     *
     * @return true if the game was started successfully, false otherwise
     */
    boolean startGame();

    /**
     * End the current game
     */
    void endGame();

    // Add more controller methods based on your specific requirements
}