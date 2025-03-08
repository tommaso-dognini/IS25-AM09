package it.polimi.ingsw.is25am09.Boards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhisicalComponents.Rocket;

public class FlightBoard {
    private int positionPerLap;
    private Map<Integer,Rocket> positions;
    private int hourGlassPosition;
    private int numHourGlassPositions;
    private List<Integer> startingPositions;
    private Game game;

    //Constructor
    public FlightBoard(int positionPerLap, int numHourGlassPositions, List<Integer> startingPositions, Game game) {
        this.positionPerLap = positionPerLap;
        this.positions = new HashMap<Integer, Rocket>();
        this.hourGlassPosition = 0;
        this.numHourGlassPositions = numHourGlassPositions;
        this.startingPositions = startingPositions;
        this.game = game;
    }

    // Initializes the flight board with the rockets in the starting positions
    // The list of rocket goes from the first (leader) to the last player
    public void initRocketPositions(List<Rocket> rockets) {
        for (int i = 0; i < rockets.size(); i++) {
                this.positions.put(this.startingPositions.get(i), rockets.get(i));
        }
    }
    //Polymorphic method: in case of placement of a single rocket
    // Places the rocket in the first available starting position
    public void initRocketPositions(Rocket rocket) {
        for (int i = 0; i < startingPositions.size(); i++) {
            if (!this.positions.containsKey(startingPositions.get(i)) || this.positions.get(i) == null ) {
                this.positions.put(this.startingPositions.get(i), rocket);
            }
        }
    }

    // getter for game
    public Game getGame() {
        return this.game;
    }

    //positions KEYS go from 1 to positionPerLap, every position can be used only by one rocket
    public List<Integer> getFreePositions() {
        List<Integer> freePositions = new ArrayList<>();
        for (int i = 0; i < this.positionPerLap; i++) {
            if (!this.positions.containsKey(i) || this.positions.get(i) == null) {
                freePositions.add(i);
            }
        }
        return freePositions;
    }

    // getter for positions
    public Map<Integer, Rocket> getRocketsPositions() {
        return this.positions;
    }

    // getter for the position of a single rocket
    public int getRocketPosition(Rocket rocket) {
        for (int i = 0; i < this.positionPerLap; i++) {
            if (this.positions.get(i) == rocket){
                return i;
            }
        }
        //throws rocket not found exception
    }


}
