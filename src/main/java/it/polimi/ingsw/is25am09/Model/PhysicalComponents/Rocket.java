package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

import com.fasterxml.jackson.annotation.JsonBackReference;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;

/**
 * The type Rocket.
 */
public class Rocket extends PhysicalComponent {
    private final RocketColor color;
    @JsonBackReference("player-rocket")
    private final Player player;
    @JsonBackReference("rocket-flightboard")
    private final FlightBoard flightBoard;
    private int lap = 0;

    /**
     * Instantiates a new Rocket.
     *
     * @param name        the name
     * @param description the description
     * @param color       the color
     * @param player      the player
     * @param flightBoard the flight board
     */
    public Rocket(String name, String description, RocketColor color, Player player, FlightBoard flightBoard) {
        super(name, description);
        this.color = color;
        this.player = player;
        this.flightBoard = flightBoard;
    }

    /**
     * Get flight board flight board.
     *
     * @return the flight board
     */
    public FlightBoard getFlightBoard(){
        return this.flightBoard;
    }

    /**
     * Gets color.
     *
     * @return the color
     */
    public RocketColor getColor() {
        return color;
    }

    /**
     * Get player player.
     *
     * @return the player
     */
    public Player getPlayer(){
        return this.player;
    }

    /**
     * Get lap int.
     *
     * @return the int
     */
    public int getLap(){
        return this.lap;
    }

    /**
     * Increase lap.
     *
     * @param n the n
     */
    public void increaseLap(int n){
        this.lap += n;
    }

    /**
     * Is dubbed boolean.
     *
     * @return the boolean
     * @throws Exception the exception
     */
    public boolean isDubbed() throws Exception{
        try {
            return flightBoard.isDubbed(this);
        } catch (Exception e) {
            throw new Exception("Rocket not found");
        }
    }

    /**
     * Move rocket.
     *
     * @param rocket the rocket
     * @param steps  the steps
     */
    public void moveRocket(Rocket rocket, int steps){
        flightBoard.moveRocket(rocket, steps);
    }

}