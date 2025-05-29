package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer.GameUpdateMessage;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Star dust card.
 */
public class StarDustCard extends Card {
    /**
     * The Penalty map.
     */
    Map<Player, Integer> penaltyMap;

    /**
     * Instantiates a new Star dust card.
     *
     * @param name       the name
     * @param dayToUse   the day to use
     * @param usableOnce the usable once
     * @param game       the game
     * @param level      the level
     * @param path       the path
     */
    public StarDustCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.penaltyMap = new HashMap<>();
    }

    @Override
    public Map<String, Object> getCardSpecificParameters() {
        // Solo dayToUse, già aggiunto nei parametri comuni
        return new HashMap<>();
    }

    @Override
    public String getCardType() {
        return "STAR_DUST";
    }

    @Override
    public String getTypeSpecificDetails() {
        return "Type: " + getCardType() + "\n";
    }

    @Override
    public void findPlayer() {
        Map<Player, Integer> penaltyMap = new HashMap<>();

        // Get the list of players in the game
        List<Player> players = this.getGame().getPlayers();

        // For each player, calculate the penalty based on exposed connectors
        for (Player p : players) {
            int penalty = p.getShipBoard().getExposedConnectors();
            penaltyMap.put(p, penalty);
        }

        try {
            this.applyEffect();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void applyEffect() throws Exception {
        // Get the map of rockets and their positions
        Map<Rocket, Integer> usersPositions = this.getGame().getFlightBoard().getRocketsPositions();

        // Create a list of rockets from the map keys
        List<Rocket> rockets = new ArrayList<>(usersPositions.keySet());

        // Order the rockets by lap, first, and position, secondly
        rockets.sort((r1, r2) -> {
            int lapCompare = Integer.compare(r1.getLap(), r2.getLap());
            if (lapCompare != 0) {
                // If lap1 > lap2, return -1 to order in descending order of laps
                return -lapCompare;
            }
            // If laps are equal, compare positions in descending order
            int posCompare = Integer.compare(usersPositions.get(r1), usersPositions.get(r2));
            return -posCompare;
        });

        // Build a list of players ordered by the rockets' order
        List<Player> orderedPlayers = new ArrayList<>();
        for (Rocket rocket : rockets) {
            orderedPlayers.add(rocket.getPlayer());
        }

        // Reverse the list to meet the game rules
        Collections.reverse(orderedPlayers);

        // Apply the penalty to the players
        for (Player p : orderedPlayers) {
            super.game.sendConfirmBroadcast(p.getName() + " is being processed for StarDust effect.");
            // Get the penalty for the player
            int penalty = penaltyMap.getOrDefault(p, 0);
            if (penalty > 0) {
                // Display current rocket position before moving
                try {
                    System.out.println(p.getName() + " posizione attuale: " +
                                       this.getGame().getFlightBoard().getRocketPosition(p.getRocket()));

                    super.game.sendConfirmBroadcast(p.getName() + "actual position" + this.getGame().getFlightBoard().getRocketPosition(p.getRocket()));
                } catch (Exception e) {
                    throw new Exception(e);
                }
                // Move the rocket backward by the penalty value
                this.getGame().getFlightBoard().moveRocket(p.getRocket(), -penalty);
                super.game.sendConfirmBroadcast(p.getName() + " loses " + penalty + " days of flight and moves the rocket back.");
                System.out.println(p.getName() + " perde " + penalty + " giorni di volo e arretra il razzo.");
                // Display updated rocket position after moving
                try {
                    System.out.println(p.getName() + " posizione aggiornata: " +
                                       this.getGame().getFlightBoard().getRocketPosition(p.getRocket()));
                    super.game.sendConfirmBroadcast(p.getName() + " new position" + this.getGame().getFlightBoard().getRocketPosition(p.getRocket()));
                } catch (Exception e) {
                    throw new Exception(e);
                }
            } else {
                System.out.println(p.getName() + " non ha connettori esposti e non perde giorni di volo.");
                super.game.sendConfirmBroadcast(p.getName() + " has no exposed connectors and does not lose flight days.");
            }
        }
        GameUpdateMessage update = super.game.createUpdateWithBuilder(
                "NEW_FLIGHTBOARD_POSITIONS",
                "FlightBoard positions updated",
                true,
                null,
                message -> {
                    message.addModelUpdate("flightboard_positions", super.game.getFlightBoard().getRocketsPositionsView());
                }
        );

        super.game.sendModelUpdate(update);
        // Update game internal and current state after applying effect
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void applyEffectCard() {
        try {
            this.findPlayer();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}