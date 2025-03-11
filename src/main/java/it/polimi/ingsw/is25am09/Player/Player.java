package it.polimi.ingsw.is25am09.Player;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import java.awt.*;
import java.io.IOException;

public class Player {
    private final int playerId;
    private final String name;
    private ShipBoard shipBoard;
    private int numCosmicCredits;
    private final Rocket rocket;
    private final Game game;

    public Player(int playerId, String name, Game game, RocketColor color, FlightBoard flightBoard) {
        this.playerId = playerId;
        this.name = name;
        this.game = game;
        try {
            this.shipBoard = BoardsLoader.loadShipBoard("src/data.json", this);
        } catch (IOException e) {
            throw new RuntimeException("errore nel caricamento della shipboard");
        }
        this.numCosmicCredits = 0;
        this.rocket = new Rocket(name, name, color, this, flightBoard);
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getName() {
        return name;
    }

    public ShipBoard getShipBoard() {
        return shipBoard;
    }

    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    public void setNumCosmicCredits(int numCosmicCredits) {
        this.numCosmicCredits = numCosmicCredits;
    }

    public Rocket getRocket() {
        return rocket;
    }

    public Game getGame() {
        return game;
    }

    public void setShipBoard(ShipBoard shipBoard) {
        this.shipBoard = shipBoard;
    }
}
