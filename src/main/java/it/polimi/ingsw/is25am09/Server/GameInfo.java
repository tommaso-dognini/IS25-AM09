package it.polimi.ingsw.is25am09.Server;

import java.io.Serializable;

/**
 * Data class containing information about a game session.
 * Used for displaying game status and determining if a game can be joined.
 */
public class GameInfo implements Serializable {
    public final String gameId;
    public final int currentPlayers;
    public final String status;
    public final boolean joinable;
    public final int gameLevel;

    /**
     * Constructs game information with the specified parameters.
     * @param gameId unique identifier for the game
     * @param currentPlayers number of players currently in the game
     * @param status current game status (e.g., "WAITING", "IN_PROGRESS")
     * @param joinable whether new players can join this game
     */
    public GameInfo(String gameId, int currentPlayers, String status, boolean joinable, int gamelevel) {
        this.gameId = gameId;
        this.currentPlayers = currentPlayers;
        this.status = status;
        this.joinable = joinable;
        this.gameLevel = gamelevel;
    }
}
