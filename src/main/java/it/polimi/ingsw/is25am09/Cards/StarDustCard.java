package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.PhysicalComponents.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;


public class StarDustCard extends Card {
    public StarDustCard(String name, int dayToUse, boolean usableOnce, Game game) {
        super(name, dayToUse, usableOnce, game);
    }

    @Override
    public Map<Player, Integer> findPlayer(){
        Map<Player, Integer> penaltyMap = new HashMap<>();

        // Get the list of players in the game
        List<Player> players = this.getGame().getPlayers();

        // For each player, calculate the penalty
        for (Player p : players) {
            int penalty = p.getShipBoard().getExposedConnectors();
            penaltyMap.put(p, penalty);
        }
        return penaltyMap;
    }

    @Override
    public void applyEffect(Map<Player, Integer> penaltyMap) throws Exception {
        // Get the map of rockets and their positions
        Map<Rocket, Integer> usersPositions = this.getGame().getFlightBoard().getUsersPositions();

        // Create a list of rockets
        List<Rocket> rockets = new ArrayList<>(usersPositions.keySet());

        // Order the rockets by lap, first, and position, secondly
        rockets.sort((r1, r2) -> {
            int lapCompare = Integer.compare(r1.getLap(), r2.getLap());
            if (lapCompare != 0) {
                // If lap1 > lap2, return -1
                return -lapCompare;
            }

            // If lap1 = lap2, compare the positions
            int posCompare = Integer.compare(usersPositions.get(r1), usersPositions.get(r2));
            return -posCompare;
        });

        // Build a list of players ordered by the rockets' order
        List<Player> orderedPlayers = new ArrayList<>();
        for (Rocket rocket : rockets) {
            orderedPlayers.add(rocket.getPlayer());
        }

        // Reverse the list
        Collections.reverse(orderedPlayers);

        // Apply the penalty to the players
        for (Player p : orderedPlayers) {
            // Get the penalty for the player
            int penalty = penaltyMap.getOrDefault(p, 0);
            if (penalty > 0) {
                // Move the rocket back
                try {
                    System.out.println(p.getName() + " posizione attuale: " + this.getGame().getFlightBoard().getRocketPosition(p.getRocket()));
                } catch (Exception e) {
                    throw new Exception(e);
                }
                this.getGame().getFlightBoard().moveRocket(p.getRocket(), -penalty);
                System.out.println(p.getName() + " perde " + penalty + " giorni di volo e arretra il razzo.");
                try {
                    System.out.println(p.getName() + " posizione aggiornata: " + this.getGame().getFlightBoard().getRocketPosition(p.getRocket()));
                } catch (Exception e) {
                    throw new Exception(e);
                }
            } else {
                System.out.println(p.getName() + " non ha connettori esposti e non perde giorni di volo.");
            }
        }
    }

}