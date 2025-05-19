package it.polimi.ingsw.is25am09.Model.PhysicalComponents;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.Boards.FlightBoard;
import it.polimi.ingsw.is25am09.Model.ShipComponents.RocketColor;

public class Rocket extends PhysicalComponent {
    private final RocketColor color;
    @JsonBackReference("player-rocket")
    private final Player player;
    @JsonBackReference("rocket-flightboard")
    private final FlightBoard flightBoard;
    private int lap = 0;

    public Rocket(String name, String description, RocketColor color, Player player, FlightBoard flightBoard) {
        super(name, description);
        this.color = color;
        this.player = player;
        this.flightBoard = flightBoard;
    }

    public FlightBoard getFlightBoard(){
        return this.flightBoard;
    }

    public RocketColor getColor() {
        return color;
    }

    public Player getPlayer(){
        return this.player;
    }

    public int getLap(){
        return this.lap;
    }

    public void increaseLap(int n){
        this.lap += n;
    }

    public boolean isDubbed() throws Exception{
        try {
            return flightBoard.isDubbed(this);
        } catch (Exception e) {
            throw new Exception("Rocket not found");
        }
    }

    public void moveRocket(Rocket rocket, int steps){
        flightBoard.moveRocket(rocket, steps);
    }

}