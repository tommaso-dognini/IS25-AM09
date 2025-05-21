package it.polimi.ingsw.is25am09.Server;

public class GameInfo {
    public final String gameId;
    public final int currentPlayers;
    public final String status;
    public final boolean joinable;

    public GameInfo(String gameId, int currentPlayers, String status, boolean joinable) {
        this.gameId = gameId;
        this.currentPlayers = currentPlayers;
        this.status = status;
        this.joinable = joinable;
    }
}
