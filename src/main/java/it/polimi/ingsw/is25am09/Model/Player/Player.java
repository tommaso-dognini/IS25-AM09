package it.polimi.ingsw.is25am09.Model.Player;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.Model.Boards.BoardsLoader;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.Boards.ShipBoard;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

/**
 * Represents a player in the Galaxy Trucker game.
 * Each player has a ship board, rocket, cosmic credits, and can handle ship components.
 */
public class Player {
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

    /**
     * Constructs a new player with the specified properties.
     * @param name the player's name
     * @param game the game instance this player belongs to
     * @param color the color of the player's rocket
     * @param flightBoard the flight board for tracking player position
     * @throws Exception if there's an error loading the ship board
     */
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
            throw new Exception("Error creating the player: "+ e);
        }
    }

    /**
     * Gets the component currently being handled by the player.
     * @return the handled component, or null if none
     */
    public ShipComponent getHandledComponent(){return this.handledComponent;}

    /**
     * Sets the component currently being handled by the player.
     * @param handledComponent the component to handle
     */
    public void setHandledComponent(ShipComponent handledComponent){this.handledComponent=handledComponent;}

    /**
     * Gets the last component that was handled by the player.
     * @return the last handled component, or null if none
     */
    public ShipComponent getLastHandledComponent(){return this.lastHandledComponent;}

    /**
     * Sets the last handled component explicitly.
     * @param lastHandledComponent the component to set as last handled
     */
    public void setLastHandledComponent(ShipComponent lastHandledComponent){
        this.lastHandledComponent=lastHandledComponent;
    }

    /**
     * Moves the currently handled component to last handled and clears the current one.
     */
    public void setLastHandledComponent(){
        this.lastHandledComponent=handledComponent;
        handledComponent=null;
    }

    /**
     * Gets the player's name.
     * @return the player name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's ship board.
     * @return the ship board
     */
    public ShipBoard getShipBoard() {
        return shipBoard;
    }

    /**
     * Gets the player's current cosmic credits.
     * @return the number of cosmic credits
     */
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    /**
     * Sets the player's cosmic credits.
     * @param numCosmicCredits the new number of cosmic credits
     */
    public void setNumCosmicCredits(int numCosmicCredits) {
        this.numCosmicCredits = numCosmicCredits;
    }

    /**
     * Gets the player's rocket.
     * @return the rocket instance
     */
    public Rocket getRocket() {
        return rocket;
    }

    /**
     * Gets the game instance this player belongs to.
     * @return the game instance
     */
    public Game getGame() {
        return game;
    }

    /**
     * Sets the player's ship board.
     * @param shipBoard the new ship board
     */
    public void setShipBoard(ShipBoard shipBoard) {
        this.shipBoard = shipBoard;
    }
}
