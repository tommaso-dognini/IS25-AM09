package it.polimi.ingsw.is25am09.Server;

import java.io.Serializable;

/**
 * The type Game info.
 */
public class GameInfo implements Serializable {
    /**
     * The Game id.
     */
    public final String gameId;
    /**
     * The Current players.
     */
    public final int currentPlayers;
    /**
     * The Status.
     */
    public final String status;
    /**
     * The Joinable.
     */
    public final boolean joinable;
    /**
     * The Game level.
     */
    public final int gameLevel;

    /**
     * Instantiates a new Game info.
     *
     * @param gameId         the game id
     * @param currentPlayers the current players
     * @param status         the status
     * @param joinable       the joinable
     * @param gamelevel      the gamelevel
     */
    public GameInfo(String gameId, int currentPlayers, String status, boolean joinable, int gamelevel) {
        this.gameId = gameId;
        this.currentPlayers = currentPlayers;
        this.status = status;
        this.joinable = joinable;
        this.gameLevel = gamelevel;
    }
}
