package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Reward state.
 */
public class RewardState implements State {
    private final Game game;
    private Map<Player, Integer> votes;
    private List<Player> playersWhoVoted;

    private Map<Player, Integer> getVotes() {
        return votes;
    }

    /**
     * Instantiates a new Reward state.
     *
     * @param game the game
     */
    public RewardState(Game game) {
        this.game = game;
        votes = new HashMap<>();
        playersWhoVoted = new ArrayList<>();
    }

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

    private void calculateFinalResults() {
        int numCosmicCredit;

        // CHECK BEST SHIP - trova il giocatore con più voti
        int minExposed = Integer.MAX_VALUE;
        List<Player> bestShipPlayer = new ArrayList<>();
        for(Player p : this.game.getAllPlayers()) {
            if (p.getShipBoard().getExposedConnectors() < minExposed) {
                minExposed = p.getShipBoard().getExposedConnectors();
                if(!bestShipPlayer.isEmpty())
                {
                    bestShipPlayer.clear();
                }
                bestShipPlayer.add(p);
            } else if (p.getShipBoard().getExposedConnectors() == minExposed) {
                bestShipPlayer.add(p);
            }
        }

        if (bestShipPlayer != null) {
            for (Player p : bestShipPlayer) {
                numCosmicCredit = p.getNumCosmicCredits();
                p.setNumCosmicCredits(numCosmicCredit + this.game.getFlightBoard().getRewardForBestShip());
            }
            game.sendConfirmBroadcast("Best Ship Award goes to: " + bestShipPlayer.stream().map(p -> p.getName()) + " (+" + this.game.getFlightBoard().getRewardForBestShip() + " credits)");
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

    private void scheduleGameShutdown() {
        this.game.sendConfirmBroadcast("Game has ended! The server will close in 30 seconds.");

        Timer shutdownTimer = new Timer();
        shutdownTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    game.sendConfirmBroadcast("SHUTDOWN");
                    game.shutdownGame();
                } catch (Exception e) {
                    System.err.println("Error during game shutdown: " + e.getMessage());
                }
            }
        }, 30000);
    }


    @Override
    public void applyEffect(Player player) throws Exception {
        throw new Exception("Invalid action!");
    }
}