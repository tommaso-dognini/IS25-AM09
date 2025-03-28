package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import java.util.*;

// COME GESTIRE L'ALTERNARSI DEI GIOCATORI?
// QUANDO CAMBIA PLAYER BISOGNA RIPARTIRE DALLO STATO 1, NON 0

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
state = 0 -> Default state
state = -1 -> effect terminated
 */

/*
if (super.getGame().getInternalState() != 0 || !super.getGame().getCurrentCard().getName().equals("MeteorShower")
                || this.game.getStatesMap().get("TURN") == this.game.getState())
 */

// super.getGame().setInternalState(NUMERO STATO);

public class StarDustCard extends Card {
    Map<Player, Integer> penaltyMap;

    public StarDustCard(String name, int dayToUse, boolean usableOnce, Game game, int level) {
        super(name, dayToUse, usableOnce, game, level);
        this.penaltyMap = new HashMap<>();
    }


    @Override
    public void findPlayer(){
        Map<Player, Integer> penaltyMap = new HashMap<>();

        // Get the list of players in the game
        List<Player> players = this.getGame().getPlayers();

        // For each player, calculate the penalty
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
        super.getGame().setInternalState(-1);
        this.game.setState(this.game.getStatesMap().get("CHECK_TURN"));
        this.game.getState().checkTurn();
    }

    @Override
    public void applyEffectCard(){
        try {
            this.findPlayer();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}