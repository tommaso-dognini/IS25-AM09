package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.*;

/**
 * Represents the final state of the game where rewards are calculated and the winner is determined.
 * This implementation of the State interface handles the voting for best ship
 * and the final score calculation.
 */
public class RewardState implements State {
    private final Game game;
    private Map<Player, Integer> votes;
    private List<Player> playersWhoVoted;


    /**
     * Constructor for the RewardState.
     * Initializes the voting system for best ship.
     *
     * @param game The game associated with this state
     */
    public RewardState(Game game) {
        this.game = game;
        votes = new HashMap<>();
        playersWhoVoted = new ArrayList<>();
    }

    /**
     * Allows a player to quit the game.
     *
     * @param player The player trying to quit
     * @throws Exception If the player is not the current player
     */
    @Override
    public void quitGame(Player player) throws Exception{
        this.game.gameQuitGame(player);
    }

    @Override
    public void leaveGame(Player player) throws Exception{
        throw new Exception("Invalid action!");
    }

    @Override
    public void continueGame(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addPlayer(String name) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startGame() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void setBookedComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void throwComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponent(Player player, int gridX, int gridY) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromShipBoard(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void pickComponentFromBookedComponents(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkCardPile(Player player, int index) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void moveHourglass(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling(Player player, int position) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishAssembling() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void startChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeComponent(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void endChecking() throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void finishPlacingInhabitants(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void getFirstCard(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineEnginePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptFirePower(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    @Override
    public void checkTurn() throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Allows a player to vote for the best ship in the game.
     * Once all players have voted, calculates the final scores and determines the winner.
     * The final scores are calculated based on:
     * 1. Best ship bonus (voted by players)
     * 2. Position rewards (based on rocket position)
     * 3. Resource rewards (resources collected during the game)
     * 4. Penalty for components in the slush pile
     *
     * After calculation, displays the final ranking of all players.
     *
     * @param player The player voting
     * @param playerWithBestShip The player being voted for as having the best ship
     * @throws Exception If the player has already voted
     */
    @Override
    public void chooseBestShip(Player player, Player playerWithBestShip) throws Exception {
        if(playersWhoVoted.contains(player)) {
            throw new Exception("You have already voted");
        }
        playersWhoVoted.add(player);
        votes.put(player, votes.get(player) + 1);

        //  if every player has voted, then do the automatic cals for reward
        if (playersWhoVoted.size()==this.game.getPlayers().size()) {
            int numCosmicCredit;

            // CHECK BEST SHIP
            int maxVote = 0;
            Player bestShipPlayer = null;
            for(Player p : votes.keySet()) {
                if (votes.get(p) > maxVote) {
                    maxVote = votes.get(p);
                    bestShipPlayer = p;
                }
            }
            if (bestShipPlayer != null) {
                numCosmicCredit = bestShipPlayer.getNumCosmicCredits();
                bestShipPlayer.setNumCosmicCredits(numCosmicCredit + this.game.getFlightBoard().getRewardForBestShip());
            }

            // CHECK POSITIONS
            // players who left still have a valid position
            Map<Rocket, Integer> rocketsPositions = this.game.getFlightBoard().getRocketsPositions();
            // put rockets in order
            List<Rocket> sortedRockets = rocketsPositions.entrySet().stream()
                    .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue())) // Ordine decrescente
                    .map(Map.Entry::getKey)
                    .toList();
            Rocket rocket;
            // assign reward to each player
            for (int i = 0; i < sortedRockets.size(); i++) {
                rocket = sortedRockets.get(i);
                numCosmicCredit = rocket.getPlayer().getNumCosmicCredits();
                rocket.getPlayer().setNumCosmicCredits(numCosmicCredit + this.game.getFlightBoard().getRewardForWinners().get(i));
            }

            // CHECK RESOURCES
            Map<ResourceType, Integer> resourcesMap = new HashMap<>();
            for (Player p : this.game.getAllPlayers()){
                if (this.game.getAllPlayers().contains(p)){
                    // check for active players
                    resourcesMap = p.getShipBoard().getTotalResourcesMap();
                    for (ResourceType r : resourcesMap.keySet()) {
                        numCosmicCredit = p.getNumCosmicCredits();
                        numCosmicCredit += resourcesMap.get(r) * this.game.getFlightBoard().getRewardForResources().get(r);
                        p.setNumCosmicCredits(numCosmicCredit);
                    }
                }else{
                    // check for inactive players (value/2)
                    resourcesMap = p.getShipBoard().getTotalResourcesMap();
                    for (ResourceType r : resourcesMap.keySet()) {
                        numCosmicCredit = p.getNumCosmicCredits();
                        numCosmicCredit += resourcesMap.get(r) * this.game.getFlightBoard().getRewardForResources().get(r) / 2 ;
                        p.setNumCosmicCredits(numCosmicCredit);
                    }
                }
            }

            // CHECK SLUSH PILE
            for(Player p : this.game.getAllPlayers()){
                numCosmicCredit = p.getNumCosmicCredits();
                numCosmicCredit = numCosmicCredit - p.getShipBoard().getNumberOfSlushComponents();
                p.setNumCosmicCredits(numCosmicCredit);
            }

            // SHOW RANKING
            List<Player> orderedPlayers =  this.game.getAllPlayers().stream()
                    .sorted(Comparator.comparingInt(Player::getNumCosmicCredits).reversed())
                    .toList();


            System.out.println("The final RANKING IS: ");
            this.game.sendConfirmBroadcast("The final RANKING IS: ");
            for(int i=0; i<orderedPlayers.size();i++){
                System.out.println(i+1 + ") " + orderedPlayers.get(i).getName() + "with " + orderedPlayers.get(i).getNumCosmicCredits() + "credits");
                this.game.sendConfirmBroadcast(i+1 + ") " + orderedPlayers.get(i).getName() + "with " + orderedPlayers.get(i).getNumCosmicCredits() + "credits");
            }
        }

        if (playersWhoVoted.size() == this.game.getAllPlayers().size()) {
            // mando un messaggio in cui dico che è finita e che tra tot tempo si chiude
            this.game.sendConfirmBroadcast("Game has ended! The server will close in 30 seconds.");

            // dopo mando il messaggio come shutdown che fa chiudere in automatico tutto
            Timer shutdownTimer = new Timer();
            shutdownTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    try {
                        // Send shutdown message
                        game.sendConfirmBroadcast("SHUTDOWN");

                        // Close all players connections
                        List <VirtualView> connections = game.getObserverManager().getConnections();
                        for (VirtualView v : connections) {
                            game.getObserverManager().removeConnection(v);
                        }

                        // remove the game and the controller from the game manager
                        game.getGameManager().removeGame(game.getGameId());

                        // Close timer
                        shutdownTimer.cancel();

                        // Log shutdown
                        System.out.println("Game session terminated after showing final results");
                    } catch (Exception e) {
                        System.err.println("Error during game shutdown: " + e.getMessage());
                    }
                }
            }, 30000); // 30 seconds delay
        }
    }

    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}