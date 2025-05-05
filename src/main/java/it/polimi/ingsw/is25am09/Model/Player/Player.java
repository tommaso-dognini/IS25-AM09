package it.polimi.ingsw.is25am09.Model.Player;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.Model.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.PlayerInterface;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

public class Player implements PlayerInterface {
    private ShipComponent handledComponent;
    private ShipComponent lastHandledComponent;
    private final String name;
    @JsonManagedReference("player-shipboard")
    private ShipBoard shipBoard;
    private int numCosmicCredits;
    @JsonManagedReference("player-rocket")
    private final Rocket rocket;
    @JsonBackReference("game-players")
    private final Game game;

    public Player(String name, Game game, RocketColor color, FlightBoard flightBoard) throws Exception {
        this.handledComponent=null;
        this.lastHandledComponent=null;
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
