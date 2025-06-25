package it.polimi.ingsw.is25am09.Model.Boards;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Flight board.
 */
public class FlightBoard implements Serializable {
    private final int positionPerLap;
    @JsonManagedReference("rocket-flightboard")
    private final Map<Integer,Rocket> positions;
    private int hourGlassPosition;
    private final int numHourGlassPositions;
    private final List<Integer> startingPositions;
    private final Game game;
    private final HourGlass hourGlass;
    private final List<Integer> rewardForWinners;
    private final int rewardForBestShip;
    private final Map<ResourceType, Integer> rewardForResources;
    private String imagePath;

    /**
     * Instantiates a new Flight board.
     *
     * @param positionPerLap        the position per lap
     * @param numHourGlassPositions the num hour glass positions
     * @param startingPositions     the starting positions
     * @param game                  the game
     * @param path                  the path
     */
    public FlightBoard(int positionPerLap, int numHourGlassPositions, List<Integer> startingPositions, Game game, String path) {
        this.positionPerLap = positionPerLap;
        this.positions = new HashMap<Integer, Rocket>();
        this.hourGlassPosition = 0;
        this.numHourGlassPositions = numHourGlassPositions;
        this.startingPositions = startingPositions;
        this.game = game;
        this.hourGlass = new HourGlass("HourGlass", "HourGlass", game);
        this.rewardForWinners = new ArrayList<>();
        this.imagePath = path;

        if (this.game.getGameLevel() == 1) {
            this.rewardForWinners.add(4);
            this.rewardForWinners.add(3);
            this.rewardForWinners.add(2);
            this.rewardForWinners.add(1);
            this.rewardForBestShip = 2;
        } else {
            this.rewardForWinners.add(8);
            this.rewardForWinners.add(6);
            this.rewardForWinners.add(4);
            this.rewardForWinners.add(2);
            this.rewardForBestShip = 4;
        }

        this.rewardForResources = new HashMap<>();
        this.rewardForResources.put(ResourceType.RED,4);
        this.rewardForResources.put(ResourceType.YELLOW,3);
        this.rewardForResources.put(ResourceType.GREEN,2);
        this.rewardForResources.put(ResourceType.BLUE,1);
    }

    /**
     * Init rocket positions.
     *
     * @param rockets the rockets
     */
    public void initRocketPositions(List<Rocket> rockets) {
        for (int i = 0; i < rockets.size(); i++) {
            this.positions.put(this.startingPositions.get(i), rockets.get(i));
        }
    }

    /**
     * Init rocket positions.
     *
     * @param rocket the rocket
     */
    public void initRocketPositions(Rocket rocket) {
        for (int i = 0; i < startingPositions.size(); i++) {
            if (!this.positions.containsKey(startingPositions.get(i))) {
                this.positions.put(this.startingPositions.get(i), rocket);
                break;
            }
        }
    }

    /**
     * Init rocket positions.
     *
     * @param rocket   the rocket
     * @param position the position
     * @throws Exception the exception
     */
    public void initRocketPositions(Rocket rocket, int position) throws Exception{
        if(position < 1 || position > 4){
            throw new Exception("Invalid position");
        }
        if(this.positions.containsKey(this.startingPositions.get(position-1))){
            throw new Exception("Position already occupied");
        }
        this.positions.put(this.startingPositions.get(position-1), rocket);
    }

    /**
     * Gets game.
     *
     * @return the game
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Gets rockets.
     *
     * @return the rockets
     */
    public List<Rocket> getRockets() {
        List<Rocket> rockets = new ArrayList<>();
        for (int i = 1; i <= this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null) {
                rockets.add(this.positions.get(i));
            }
        }
        return rockets;
    }

    /**
     * Gets free positions.
     *
     * @return the free positions
     */
    public List<Integer> getFreePositions() {
        List<Integer> freePositions = new ArrayList<>();
        for (int i = 1; i <= this.positionPerLap; i++) {
            if (!this.positions.containsKey(i) || this.positions.get(i) == null) {
                freePositions.add(i);
            }
        }
        return freePositions;
    }

    /**
     * Place rocket at position.
     *
     * @param rocket   the rocket
     * @param position the position
     * @throws Exception the exception
     */
    public void placeRocketAtPosition(Rocket rocket, int position) throws Exception {
        if (position < 1 || position > this.positionPerLap) {
            throw new Exception("Invalid position: " + position);
        }

        if (this.positions.containsKey(position) && this.positions.get(position) != null) {
            throw new Exception("Position " + position + " is already occupied");
        }

        this.positions.put(position, rocket);
    }

    /**
     * Gets flight board positions.
     *
     * @return the flight board positions
     */
    public Map<Integer, Rocket> getFlightBoardPositions() {
        return this.positions;
    }

    /**
     * Gets rockets positions.
     *
     * @return the rockets positions
     */
    public Map<Rocket, Integer> getRocketsPositions() {
        Map<Rocket, Integer> rocketsPositions = new HashMap<>();
        for (int i = 1; i <= this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null) {
                rocketsPositions.put(this.positions.get(i), i);
            }
        }
        return rocketsPositions;
    }

    /**
     * Gets rockets positions view.
     *
     * @return the rockets positions view
     */
    public Map<String, Integer> getRocketsPositionsView() {
        Map<String, Integer> rocketsPositions = new HashMap<>();
        for (int i = 1; i <= this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null) {
                rocketsPositions.put(this.positions.get(i).getPlayer().getName(), i);
            }
        }
        return rocketsPositions;
    }

    /**
     * Gets rocket position.
     *
     * @param rocket the rocket
     * @return the rocket position
     * @throws Exception the exception
     */
    public int getRocketPosition(Rocket rocket) throws Exception {
        int rocketPosition = -1;

        for (int i = 1; i <= this.positionPerLap; i++) {
            if (this.positions.get(i) != null && this.positions.get(i).equals(rocket)) {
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

    /**
     * Remove rocket.
     *
     * @param rocket the rocket
     */
    public void removeRocket(Rocket rocket) {
        for (int i = 1; i <= this.positionPerLap; i++) {
            if (this.positions.get(i) == rocket){
                this.positions.remove(i);
                break;
            }
        }
    }

    /**
     * Gets first rocket.
     *
     * @return the first rocket
     * @throws Exception the exception
     */
    public Rocket getFirstRocket() throws Exception {
        int candidateLeaderLap = -100;
        Rocket candidateLeader = null;
        for (int i = 1; i <= this.positionPerLap; i++) {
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

    /**
     * Move rocket.
     *
     * @param rocket the rocket
     * @param steps  the steps
     */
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

    /**
     * Is dubbed boolean.
     *
     * @param rocket the rocket
     * @return the boolean
     * @throws Exception the exception
     */
    public boolean isDubbed(Rocket rocket) throws Exception{
        int rocketPosition = 0;
        try {
            rocketPosition = this.getRocketPosition(rocket);
        } catch (Exception e) {
            throw new Exception("Rocket not found");
        }

        for (int i = 1; i <= this.positionPerLap; i++) {
            if (!this.positions.isEmpty() && this.positions.get(i) != null){
                if(this.positions.get(i).getLap() > rocket.getLap() && i > rocketPosition){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Move hour glass.
     *
     * @throws Exception the exception
     */
    public void moveHourGlass() throws Exception {
        if (this.hourGlassPosition + 1 < this.numHourGlassPositions) {
            this.hourGlassPosition++;
            this.hourGlass.turnUpsideDown();
        }else {
            //throws hourglass already at the end of the flight board exception
            throw new Exception("Hourglass already at the end of the flight board");
        }
    }

    /**
     * Gets hour glass position.
     *
     * @return the hour glass position
     */
    public int getHourGlassPosition() {
        return this.hourGlassPosition;
    }

    /**
     * Gets num hour glass positions.
     *
     * @return the num hour glass positions
     */
    public int getNumHourGlassPositions() {
        return this.numHourGlassPositions;
    }

    /**
     * Gets hour glass.
     *
     * @return the hour glass
     */
    public HourGlass getHourGlass() {
        return this.hourGlass;
    }

    /**
     * Gets reward for winners.
     *
     * @return the reward for winners
     */
    public List<Integer> getRewardForWinners() {
        return this.rewardForWinners;
    }

    /**
     * Gets reward for best ship.
     *
     * @return the reward for best ship
     */
    public int getRewardForBestShip() {
        return this.rewardForBestShip;
    }

    /**
     * Gets reward for resources.
     *
     * @return the reward for resources
     */
    public Map<ResourceType, Integer> getRewardForResources() {
        return this.rewardForResources;
    }
}