package it.polimi.ingsw.is25am09.Model.Game;
import it.polimi.ingsw.is25am09.CommunicationLayer.VirtualView;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The {@code RewardState} class represents the final state of the game where rewards are calculated and the winner is determined.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Handles voting for the best ship among players.</li>
 *   <li>Calculates final scores based on votes, positions, resources, and penalties.</li>
 *   <li>Displays the final ranking and schedules the game shutdown.</li>
 *   <li>Rejects all actions not valid during this phase by throwing exceptions.</li>
 * </ul>
 *
 * The class implements the {@link State} interface and delegates game logic to the {@link Game} instance provided at construction.
 *
 * @see State
 * @see Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public class RewardState implements State {
    private final Game game;
    private Map<Player, Integer> votes;
    private List<Player> playersWhoVoted;

    /**
     * Returns the map of votes for each player.
     *
     * @return the votes map
     */
    private Map<Player, Integer> getVotes() {
        return votes;
    }

    /**
     * Returns the list of players who have already voted.
     *
     * @return the list of players who voted
     */
    private List<Player> getPlayersWhoVoted() {
        return playersWhoVoted;
    }

    /**
     * Sets the list of players who have already voted.
     *
     * @param playersWhoVoted the list to set
     */
    private void setPlayersWhoVoted(List<Player> playersWhoVoted) {
        this.playersWhoVoted = playersWhoVoted;
    }

    /**
     * Sets the votes map for the players.
     *
     * @param votes the votes map to set
     */
    private void setVotes(Map<Player, Integer> votes) {
        this.votes = votes;
    }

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

    /**
     * Accepts payment and reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting payment and reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptPaymentAndReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an astronaut from the board at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the astronaut
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAstro(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines an action.
     * Not valid in this state.
     *
     * @param player The player declining the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void decline(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts an action.
     * Not valid in this state.
     *
     * @param player The player accepting the action
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void accept(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Stops an effect for a player.
     * Not valid in this state.
     *
     * @param player The player stopping the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void stopEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to remove
     * @param quantity The quantity of resources to remove
     * @param player The player removing the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Adds resources to a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resourceType The type of resource to add
     * @param quantity The quantity of resources to add
     * @param player The player adding the resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Chooses a planet for a player.
     * Not valid in this state.
     *
     * @param player The player choosing the planet
     * @param planetIndex The index of the chosen planet
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void choosePlanet(Player player, int planetIndex) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBatteryFromComponent(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes rare resources from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param quantity The quantity of rare resources to remove
     * @param player The player removing the rare resources
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeRare(int x, int y, int quantity, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a shot dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a shield.
     * Not valid in this state.
     *
     * @param player The player declining the shield
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineShield(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a shield for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the shield
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateShield(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Rolls a meteor dice for a player.
     * Not valid in this state.
     *
     * @param player The player rolling the dice
     * @param dice The dice to roll
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void rollMeteorDice(Player player, Dice dice) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Activates a double cannon for a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player activating the double cannon
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void activateDoubleCannon(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines to use a double cannon.
     * Not valid in this state.
     *
     * @param player The player declining the double cannon
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineDoubleCannon(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Accepts a reward for a player.
     * Not valid in this state.
     *
     * @param player The player accepting the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void acceptReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Declines a reward for a player.
     * Not valid in this state.
     *
     * @param player The player declining the reward
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void declineReward(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes an inhabitant from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param player The player removing the inhabitant
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Removes a battery from a component at specified coordinates.
     * Not valid in this state.
     *
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param player The player removing the battery
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void removeBattery(int x, int y, Player player) throws Exception {
        throw new Exception("Invalid action!");
    }

    /**
     * Checks if it's the player's turn.
     * Not valid in this state.
     *
     * @throws Exception Always throws exception as this action is invalid in this state
     */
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
        if (playersWhoVoted.contains(player)) {
            throw new Exception("You have already voted");
        }

        if(playersWhoVoted.isEmpty()) {
            for (Player p : game.getAllPlayers()) {
                getVotes().put(p, 0);
            }
        }

        playersWhoVoted.add(player);

        // CORRETTO: incrementa i voti del giocatore votato, non del votante
        votes.put(playerWithBestShip, votes.get(playerWithBestShip) + 1);

        game.sendModelUpdate(game.createUpdateWithBuilder(
                "VOTE_CAST",
                player.getName() + " voted for " + playerWithBestShip.getName(),
                true,
                null,
                message -> {
                    message.addModelUpdate("players_who_voted", playersWhoVoted.stream().map(Player::getName).collect(Collectors.toList()));

                    // Risultati parziali del voto (opzionale)
                    Map<String, Integer> currentVotes = new HashMap<>();
                    for (Map.Entry<Player, Integer> entry : votes.entrySet()) {
                        currentVotes.put(entry.getKey().getName(), entry.getValue());
                    }
                    message.addModelUpdate("current_votes", currentVotes);
                }
        ));


        // Se tutti hanno votato, calcola i risultati finali
        if (playersWhoVoted.size() == this.game.getAllPlayers().size()) {
            calculateFinalResults();
            scheduleGameShutdown();
        }
    }

    /**
     * Calculates the final results and scores for all players.
     * This method performs the following calculations:
     * 1. Determines the player with the best ship based on votes and awards bonus credits
     * 2. Calculates position rewards based on rocket positions on the flight board
     * 3. Calculates resource rewards for each player based on their collected resources
     *    (active players receive full rewards, inactive players receive half)
     * 4. Applies penalties for components in the slush pile
     * After calculations are complete, displays the final ranking of all players.
     */
    private void calculateFinalResults() {
        int numCosmicCredit;

        // CHECK BEST SHIP - trova il giocatore con più voti
        int maxVote = 0;
        Player bestShipPlayer = null;
        for(Player p : votes.keySet()) {
            if (votes.get(p) > maxVote) {
                maxVote = votes.get(p);
                bestShipPlayer = p;
            }
        }

        if (bestShipPlayer != null && maxVote > 0) {
            numCosmicCredit = bestShipPlayer.getNumCosmicCredits();
            bestShipPlayer.setNumCosmicCredits(numCosmicCredit + this.game.getFlightBoard().getRewardForBestShip());
            game.sendConfirmBroadcast("Best Ship Award goes to: " + bestShipPlayer.getName() + " (+" + this.game.getFlightBoard().getRewardForBestShip() + " credits)");
        }

        // CHECK POSITIONS
        Map<Rocket, Integer> rocketsPositions = this.game.getFlightBoard().getRocketsPositions();
        List<Rocket> sortedRockets = rocketsPositions.entrySet().stream()
                .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
                .map(Map.Entry::getKey)
                .toList();

        for (int i = 0; i < sortedRockets.size(); i++) {
            Rocket rocket = sortedRockets.get(i);
            numCosmicCredit = rocket.getPlayer().getNumCosmicCredits();
            int positionReward = this.game.getFlightBoard().getRewardForWinners().get(i);
            rocket.getPlayer().setNumCosmicCredits(numCosmicCredit + positionReward);
        }

        // CHECK RESOURCES
        for (Player p : this.game.getAllPlayers()) {
            Map<ResourceType, Integer> resourcesMap = p.getShipBoard().getTotalResourcesMap();
            for (ResourceType r : resourcesMap.keySet()) {
                numCosmicCredit = p.getNumCosmicCredits();
                int resourceReward = resourcesMap.get(r) * this.game.getFlightBoard().getRewardForResources().get(r);

                // Corretto: giocatori attivi ricevono reward completo, inattivi metà
                if (this.game.getPlayers().contains(p)) {
                    numCosmicCredit += resourceReward;
                } else {
                    numCosmicCredit += resourceReward / 2;
                }
                p.setNumCosmicCredits(numCosmicCredit);
            }
        }

        // CHECK SLUSH PILE
        for(Player p : this.game.getAllPlayers()) {
            numCosmicCredit = p.getNumCosmicCredits();
            numCosmicCredit = numCosmicCredit - p.getShipBoard().getNumberOfSlushComponents();
            p.setNumCosmicCredits(numCosmicCredit);
        }

        sendFinalResultsUpdate();

        // SHOW RANKING
        showFinalRanking();


    }

    private void sendFinalResultsUpdate() {
        // 1. Classifica finale ordinata
        List<Map<String, Object>> finalRanking = new ArrayList<>();
        List<Player> orderedPlayers = this.game.getAllPlayers().stream()
                .sorted(Comparator.comparingInt(Player::getNumCosmicCredits).reversed())
                .collect(Collectors.toList());

        for (int i = 0; i < orderedPlayers.size(); i++) {
            Player p = orderedPlayers.get(i);
            Map<String, Object> playerData = new HashMap<>();
            playerData.put("rank", i + 1);
            playerData.put("name", p.getName());
            playerData.put("credits", p.getNumCosmicCredits());
            playerData.put("active", this.game.getPlayers().contains(p));
            finalRanking.add(playerData);
        }

        // 2. Risultati del voto per best ship
        Map<String, Integer> bestShipVotes = new HashMap<>();
        String bestShipWinner = null;
        int maxVotes = 0;

        for (Map.Entry<Player, Integer> entry : votes.entrySet()) {
            String playerName = entry.getKey().getName();
            int voteCount = entry.getValue();
            bestShipVotes.put(playerName, voteCount);

            if (voteCount > maxVotes) {
                maxVotes = voteCount;
                bestShipWinner = playerName;
            }
        }

        // 3. Dettaglio dei punteggi (opzionale ma molto utile)
        Map<String, Object> scoreBreakdown = new HashMap<>();
        Map<Rocket, Integer> rocketsPositions = this.game.getFlightBoard().getRocketsPositions();
        List<Player> sortedByPosition = rocketsPositions.entrySet().stream()
                .sorted((entry1, entry2) -> entry2.getValue().compareTo(entry1.getValue()))
                .map(entry -> entry.getKey().getPlayer())
                .collect(Collectors.toList());

        for (Player p : this.game.getAllPlayers()) {
            Map<String, Object> breakdown = new HashMap<>();

            // Position reward
            int positionIndex = sortedByPosition.indexOf(p);
            int positionReward = positionIndex >= 0 && positionIndex < this.game.getFlightBoard().getRewardForWinners().size()
                    ? this.game.getFlightBoard().getRewardForWinners().get(positionIndex) : 0;
            breakdown.put("position_reward", positionReward);
            breakdown.put("position_rank", positionIndex + 1);

            // Resource rewards
            Map<ResourceType, Integer> resourcesMap = p.getShipBoard().getTotalResourcesMap();
            int totalResourceReward = 0;
            for (ResourceType r : resourcesMap.keySet()) {
                int resourceReward = resourcesMap.get(r) * this.game.getFlightBoard().getRewardForResources().get(r);
                if (!this.game.getPlayers().contains(p)) {
                    resourceReward /= 2; // Giocatori inattivi ricevono metà
                }
                totalResourceReward += resourceReward;
            }
            breakdown.put("resource_reward", totalResourceReward);

            // Best ship bonus
            int bestShipBonus = p.getName().equals(bestShipWinner) && maxVotes > 0
                    ? this.game.getFlightBoard().getRewardForBestShip() : 0;
            breakdown.put("best_ship_bonus", bestShipBonus);

            // Penalties
            int penalties = p.getShipBoard().getNumberOfSlushComponents();
            breakdown.put("penalties", penalties);

            // Final calculation
            breakdown.put("final_credits", p.getNumCosmicCredits());

            scoreBreakdown.put(p.getName(), breakdown);
        }

        // Invia tutto insieme
        String finalBestShipWinner = bestShipWinner;
        game.sendModelUpdate(game.createUpdateWithBuilder(
                "FINAL_RESULTS",
                "Final game results calculated",
                true,
                null,
                message -> {
                    message.addModelUpdate("final_ranking", finalRanking);
                    message.addModelUpdate("best_ship_votes", bestShipVotes);
                    message.addModelUpdate("best_ship_winner", finalBestShipWinner);
                    message.addModelUpdate("score_breakdown", scoreBreakdown);

                    // Aggiungi anche i dati delle reward per la GUI
                    message.addModelUpdate("reward_for_winners", this.game.getFlightBoard().getRewardForWinners());
                    message.addModelUpdate("reward_for_best_ship", this.game.getFlightBoard().getRewardForBestShip());
                    message.addModelUpdate("reward_for_resources", this.game.getFlightBoard().getRewardForResources());
                }
        ));
    }

    /**
     * Displays the final ranking of all players sorted by their cosmic credit count.
     * The ranking is printed to the console and broadcast to all players.
     * Players are sorted in descending order based on their cosmic credits.
     */
    private void showFinalRanking() {
        List<Player> orderedPlayers = this.game.getAllPlayers().stream()
                .sorted(Comparator.comparingInt(Player::getNumCosmicCredits).reversed())
                .toList();

        System.out.println("The final RANKING IS: ");
        this.game.sendConfirmBroadcast("The final RANKING IS: ");

        for(int i = 0; i < orderedPlayers.size(); i++) {
            String rankingEntry = (i+1) + ") " + orderedPlayers.get(i).getName() +
                    " with " + orderedPlayers.get(i).getNumCosmicCredits() + " credits";
            System.out.println(rankingEntry);
            this.game.sendConfirmBroadcast(rankingEntry);
        }
    }

    /**
     * Schedules the game server to shut down after a delay.
     * Notifies all players that the game has ended and that the server will close in 30 seconds.
     * After the delay, sends a final "SHUTDOWN" message to all clients.
     */
    private void scheduleGameShutdown() {
        this.game.sendConfirmBroadcast("Game has ended! The server will close in 30 seconds.");

        Timer shutdownTimer = new Timer();
        shutdownTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    game.sendConfirmBroadcast("SHUTDOWN");
                    // ... resto della logica di shutdown
                } catch (Exception e) {
                    System.err.println("Error during game shutdown: " + e.getMessage());
                }
            }
        }, 30000);
    }


    /**
     * Applies an effect for a player.
     * Not valid in this state.
     *
     * @param player The player applying the effect
     * @throws Exception Always throws exception as this action is invalid in this state
     */
    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}