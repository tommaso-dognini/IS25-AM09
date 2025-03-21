package it.polimi.ingsw.is25am09.Boards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;


// NOTE: none

public class FlightBoard {
    private final int positionPerLap;
    private final Map<Integer,Rocket> positions;
    private int hourGlassPosition;
    private final int numHourGlassPositions;
    private final List<Integer> startingPositions;
    private final Game game;
    private final HourGlass hourGlass;
    private final List<Integer> rewardForWinners;
    private final int rewardForBestShip;
    private final Map<ResourceType, Integer> rewardForResources;

    //Constructor
    public FlightBoard(int positionPerLap, int numHourGlassPositions, List<Integer> startingPositions, Game game) {
        this.positionPerLap = positionPerLap;
        this.positions = new HashMap<Integer, Rocket>();
        this.hourGlassPosition = 0;
        this.numHourGlassPositions = numHourGlassPositions;
        this.startingPositions = startingPositions;
        this.game = game;
        this.hourGlass = new HourGlass("HourGlass", "HourGlass", 60);
        this.rewardForWinners = new ArrayList<>();
        // hard coded for level 2
        this.rewardForWinners.add(4);
        this.rewardForWinners.add(3);
        this.rewardForWinners.add(2);
        this.rewardForWinners.add(1);
        this.rewardForBestShip = 2;

        this.rewardForResources = new HashMap<>();
        this.rewardForResources.put(ResourceType.RED,4);
        this.rewardForResources.put(ResourceType.YELLOW,3);
        this.rewardForResources.put(ResourceType.GREEN,2);
        this.rewardForResources.put(ResourceType.BLUE,1);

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
            if (!this.positions.containsKey(startingPositions.get(i))) {
                this.positions.put(this.startingPositions.get(i), rocket);
                break;
            }
        }
    }

    //Put the rocket into the position, positions goes from 1 to 4
    public void initRocketPositions(Rocket rocket, int position) throws Exception{
        if(position < 1 || position > 4){
            throw new Exception("Invalid position");
        }
        if(this.positions.containsKey(this.startingPositions.get(position-1))){
            throw new Exception("Position already occupied");
        }
        this.positions.put(this.startingPositions.get(position-1), rocket);
    }


    // getter for game
    public Game getGame() {
        return this.game;
    }

    // returns a list of all the rockets on the flight board
    public List<Rocket> getRockets() {
        List<Rocket> rockets = new ArrayList<>();
        for (int i = 0; i < this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null) {
                rockets.add(this.positions.get(i));
            }
        }
        return rockets;
    }

    // returns the positions on the flight board that are free
    // positions KEYS go from 1 to positionPerLap, every position can be used only by one rocket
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
    public Map<Integer, Rocket> getFlightBoardPositions() {
        return this.positions;
    }

    // Returns a map with the rockets and their positions on the flight board
    public Map<Rocket, Integer> getRocketsPositions() {
        Map<Rocket, Integer> rocketsPositions = new HashMap<>();
        for (int i = 0; i < this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null) {
                rocketsPositions.put(this.positions.get(i), i);
            }
        }
        return rocketsPositions;
    }

    // getter for the position of a single rocket
    public int getRocketPosition(Rocket rocket) throws Exception {
        int rocketPosition = -1;

        for (int i = 0; i <= this.positionPerLap; i++) {
            if (this.positions.get(i) == rocket) {
                rocketPosition = i;
                break;
            }
        }

        if (rocketPosition == -1) {
            //throws rocket not found exception
            throw new Exception("Rocket not found");
        }else {
            return rocketPosition;
        }
    }



    // removes rocket from the flight board
    public void removeRocket(Rocket rocket) {
        for (int i = 0; i < this.positionPerLap; i++) {
            if (this.positions.get(i) == rocket){
                this.positions.remove(i);
            }
        }
    }

    // returns the first rocket on the shipboard (leader)
    public Rocket getFirstRocket() throws Exception {
        int candidateLeaderLap = 0;
        Rocket candidateLeader = null;
        for (int i = 0; i < this.positionPerLap; i++) {
            if ( this.positions.get(i) != null && this.positions.get(i).getLap() >= candidateLeaderLap) {
                candidateLeaderLap = this.positions.get(i).getLap();
                candidateLeader = this.positions.get(i);

            }
        }
        if (candidateLeader != null) {
            return candidateLeader;
        } else{
            //throws no rocket found exception
            throw new Exception("Rocket not found");
        }
    }

    // moves the rocket forward or backwards of a number of steps given the free positions
    public void moveRocket(Rocket rocket, int steps) {

        int currentPosition;
        try {
            currentPosition = this.getRocketPosition(rocket);
        } catch (Exception e) {
            throw new RuntimeException("Rocket not found");
        }

        int newPosition;
        int totNumberPositions = this.positionPerLap;

        if (steps > 0) {    //move forward
            int i = currentPosition + 1;
            int j = 1;

            while(i <= totNumberPositions){

                if(!this.positions.containsKey(i)){
                    steps--;
                    if(steps == 0){
                        this.positions.put(i, rocket);
                        this.positions.remove(currentPosition);
                        return;
                    }
                }
                i++;
            }

            this.positions.remove(currentPosition);
            rocket.increaseLap(1);

            while(j < currentPosition + 5){

                if(!this.positions.containsKey(j)){
                    steps--;
                    if(steps == 0){
                        this.positions.put(j, rocket);
                        this.positions.remove(currentPosition);
                        return;
                    }
                }
                j++;
            }

        } else {    //move backwards (steps < 0)
            int i = currentPosition - 1;
            int j = totNumberPositions;

            while(i > 0){

                if(!this.positions.containsKey(i)){
                    steps++;
                    if(steps == 0){
                        this.positions.put(i, rocket);
                        this.positions.remove(currentPosition);
                        return;
                    }
                }
                i--;
            }

            this.positions.remove(currentPosition);
            rocket.increaseLap(-1);

            while(j > currentPosition - 5){

                if(!this.positions.containsKey(j)){
                    steps++;
                    if(steps == 0){
                        this.positions.put(j, rocket);
                        this.positions.remove(currentPosition);
                        return;
                    }
                }
                j--;
            }
        }
    }

    // returns a boolean value indicating if the rocket is dubbed
    public boolean isDubbed(Rocket rocket) throws Exception{
        int rocketPosition = 0;
        try {
            rocketPosition = this.getRocketPosition(rocket);
        } catch (Exception e) {
            throw new Exception("Rocket not found");
        }

        for (int i = 0; i < this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null){
                if(this.positions.get(i).getLap() > rocket.getLap() && i > rocketPosition){
                    return true;
                }
            }
        }
        return false;
    }

    // moves forward (one step) the hourglass on the flight board
    public void moveHourGlass() throws Exception {
        if (this.hourGlassPosition + 1 < this.numHourGlassPositions) {
            this.hourGlassPosition++;
            this.hourGlass.turnUpsideDown();
        }else {
            //throws hourglass already at the end of the flight board exception
            throw new Exception("Hourglass already at the end of the flight board");
        }
    }

    public int getHourGlassPosition() {
        return this.hourGlassPosition;
    }

    public int getNumHourGlassPositions() {
        return this.numHourGlassPositions;
    }

    public HourGlass getHourGlass() {
        return this.hourGlass;
    }

    public List<Integer> getRewardForWinners() {
        return this.rewardForWinners;
    }

    public int getRewardForBestShip() {
        return this.rewardForBestShip;
    }

    public Map<ResourceType, Integer> getRewardForResources() {
        return this.rewardForResources;
    }

}
