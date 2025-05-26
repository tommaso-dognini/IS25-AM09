package it.polimi.ingsw.is25am09.Model.Boards;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.HourGlass;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

/**
 * Represents the flight board in the game.
 * <p>
 * Tracks the positions of player rockets, hourglass, and game rewards. Provides methods for managing rocket positions, hourglass movement, and reward distribution.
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
     * Constructor for the FlightBoard.
     *
     * @param positionPerLap Total number of positions in one lap
     * @param numHourGlassPositions Number of hour glass positions
     * @param startingPositions List of starting positions for the rockets
     * @param game Reference to the game
     * @param path Image path for the flight board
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

    /**
     * Initializes the flight board with the rockets in the starting positions.
     * The list of rockets goes from the first (leader) to the last player.
     *
     * @param rockets List of rockets to place on the board
     */
    public void initRocketPositions(List<Rocket> rockets) {
        for (int i = 0; i < rockets.size(); i++) {
            this.positions.put(this.startingPositions.get(i), rockets.get(i));
        }
    }

    /**
     * Polymorphic method: Places a single rocket in the first available starting position.
     *
     * @param rocket The rocket to place on the board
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
     * Puts the rocket into the specified position. Positions range from 1 to 4.
     *
     * @param rocket The rocket to place on the board
     * @param position The position where to place the rocket (1-4)
     * @throws Exception If the position is invalid or already occupied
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
     * Gets the game associated with this flight board.
     *
     * @return The game reference
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Returns a list of all the rockets on the flight board.
     *
     * @return List of all rockets on the board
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
     * Returns the positions on the flight board that are free.
     * Position keys range from 1 to positionPerLap, and each position can be used by only one rocket.
     *
     * @return List of free positions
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
     * Places a rocket at a specific position on the flight board.
     * Used for reconnecting players to restore their previous position.
     *
     * @param rocket The rocket to place
     * @param position The specific position where to place the rocket
     * @throws Exception If the position is invalid or already occupied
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
     * Gets the positions map of the flight board.
     *
     * @return Map of positions and rockets
     */
    public Map<Integer, Rocket> getFlightBoardPositions() {
        return this.positions;
    }

    /**
     * Returns a map with the rockets and their positions on the flight board.
     *
     * @return Map of rockets and their positions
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
     * Returns a map with player names and their rocket positions on the flight board.
     *
     * @return Map of player names and their rocket positions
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
     * Gets the position of a specific rocket on the flight board.
     *
     * @param rocket The rocket to find
     * @return The position of the rocket
     * @throws Exception If the rocket is not found on the board
     */
    public int getRocketPosition(Rocket rocket) throws Exception {
        int rocketPosition = -1;

        for (int i = 1; i <= this.positionPerLap; i++) {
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

    /**
     * Removes a rocket from the flight board.
     *
     * @param rocket The rocket to remove
     */
    public void removeRocket(Rocket rocket) {
        for (int i = 1; i <= this.positionPerLap; i++) {
            if (this.positions.get(i) == rocket){
                this.positions.remove(i);
            }
        }
    }

    /**
     * Returns the first rocket on the flight board (the leader).
     *
     * @return The leading rocket
     * @throws Exception If no rockets are found on the board
     */
    public Rocket getFirstRocket() throws Exception {
        int candidateLeaderLap = 0;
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
     * Moves the rocket forward or backward by a number of steps given the free positions.
     * Positive steps move forward, negative steps move backward.
     *
     * @param rocket The rocket to move
     * @param steps Number of steps to move (positive for forward, negative for backward)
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
     * Checks if the rocket has been lapped (dubbed) by another rocket.
     *
     * @param rocket The rocket to check
     * @return True if the rocket has been lapped, false otherwise
     * @throws Exception If the rocket is not found on the board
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
     * Moves forward (one step) the hourglass on the flight board.
     *
     * @throws Exception If the hourglass is already at the end of the board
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
     * Gets the current position of the hourglass.
     *
     * @return The hourglass position
     */
    public int getHourGlassPosition() {
        return this.hourGlassPosition;
    }

    /**
     * Gets the total number of hourglass positions.
     *
     * @return Number of hourglass positions
     */
    public int getNumHourGlassPositions() {
        return this.numHourGlassPositions;
    }

    /**
     * Gets the hourglass object.
     *
     * @return The hourglass
     */
    public HourGlass getHourGlass() {
        return this.hourGlass;
    }

    /**
     * Gets the list of rewards for winners.
     *
     * @return List of rewards for winners
     */
    public List<Integer> getRewardForWinners() {
        return this.rewardForWinners;
    }

    /**
     * Gets the reward points for having the best ship.
     *
     * @return Reward points for best ship
     */
    public int getRewardForBestShip() {
        return this.rewardForBestShip;
    }

    /**
     * Gets the mapping of resource types to their reward values.
     *
     * @return Map of resource types and their rewards
     */
    public Map<ResourceType, Integer> getRewardForResources() {
        return this.rewardForResources;
    }

    /**
     * Gets the image path for the flight board.
     *
     * @return The image path
     */
    public String getImagePath() {
        return imagePath;
    }
}