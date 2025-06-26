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

import java.io.Serializable;

/**
 * The type Player.
 */
public class Player implements Serializable {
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
    private boolean leaved = false;

    /**
     * Instantiates a new Player.
     *
     * @param name        the name
     * @param game        the game
     * @param color       the color
     * @param flightBoard the flight board
     * @throws Exception the exception
     */
    public Player(String name, Game game, RocketColor color, FlightBoard flightBoard) throws Exception {
        this.handledComponent=null;
        this.lastHandledComponent=null;
        this.name = name;
        this.game = game;
        this.numCosmicCredits = 0;
        this.rocket = new Rocket(name, name, color, this, flightBoard);
        try{
            if (this.game.getGameLevel() == 2) {
                this.shipBoard = BoardsLoader.loadShipBoard("/data.json", this);
            }
            else
            {
                this.shipBoard = BoardsLoader.loadShipBoard("/data_prova.json", this);
            }

        } catch (Exception e) {
            throw new Exception("Error creating the player: "+ e);
        }
    }

    /**
     * Sets leaved.
     *
     * @param leaved the leaved
     */
    public void setLeaved(boolean leaved) {
        this.leaved = leaved;
    }


    /**
     * Gets leaved.
     *
     * @return the leaved
     */
    public boolean getLeaved() {
        return this.leaved;
    }

    /**
     * Get handled component ship component.
     *
     * @return the ship component
     */
    public ShipComponent getHandledComponent(){return this.handledComponent;}

    /**
     * Set handled component.
     *
     * @param handledComponent the handled component
     */
    public void setHandledComponent(ShipComponent handledComponent){this.handledComponent=handledComponent;}

    /**
     * Get last handled component ship component.
     *
     * @return the ship component
     */
    public ShipComponent getLastHandledComponent(){return this.lastHandledComponent;}

    /**
     * Set last handled component.
     *
     * @param lastHandledComponent the last handled component
     */
    public void setLastHandledComponent(ShipComponent lastHandledComponent){
        this.lastHandledComponent=lastHandledComponent;
    }

    /**
     * Set last handled component.
     */
    public void setLastHandledComponent(){
        this.lastHandledComponent=handledComponent;
        handledComponent=null;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets ship board.
     *
     * @return the ship board
     */
    public ShipBoard getShipBoard() {
        return shipBoard;
    }

    /**
     * Gets num cosmic credits.
     *
     * @return the num cosmic credits
     */
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    /**
     * Sets num cosmic credits.
     *
     * @param numCosmicCredits the num cosmic credits
     */
    public void setNumCosmicCredits(int numCosmicCredits) {
        this.numCosmicCredits = numCosmicCredits;
    }

    /**
     * Gets rocket.
     *
     * @return the rocket
     */
    public Rocket getRocket() {
        return rocket;
    }

    /**
     * Gets game.
     *
     * @return the game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Sets ship board.
     *
     * @param shipBoard the ship board
     */
    public void setShipBoard(ShipBoard shipBoard) {
        this.shipBoard = shipBoard;
    }
}
