package it.polimi.ingsw.is25am09.Player;
import it.polimi.ingsw.is25am09.Boards.*;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;
import it.polimi.ingsw.is25am09.ShipComponents.*;
import java.awt.*;
import java.io.IOException;

public class Player {
    private ShipComponent handledComponent;
    private ShipComponent lastHandledComponent;
    private final int playerId;
    private final String name;
    private ShipBoard shipBoard;
    private int numCosmicCredits;
    private final Rocket rocket;
    private final Game game;

    public Player(int playerId, String name, Game game, RocketColor color, FlightBoard flightBoard) throws Exception {
        this.handledComponent=null;
        this.lastHandledComponent=null;
        this.playerId = playerId;
        this.name = name;
        this.game = game;
        this.numCosmicCredits = 0;
        this.rocket = new Rocket(name, name, color, this, flightBoard);
        try{
            this.shipBoard = BoardsLoader.loadShipBoard("src/data.json", this);
        } catch (Exception e) {
            throw new Exception("Error creating the player! : "+ e);
        }
    }

    public ShipComponent getHandledComponent(){return this.handledComponent;}

    public void setHandledComponent(ShipComponent handledComponent){this.handledComponent=handledComponent;}

    public ShipComponent getLastHandledComponent(){return this.lastHandledComponent;}

    public void setLastHandledComponent(ShipComponent lastHandledComponent){
        this.lastHandledComponent=lastHandledComponent;
    }

    public void setLastHandledComponent(){
        this.lastHandledComponent=handledComponent;
        handledComponent=null;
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
