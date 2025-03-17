package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Game.GameStatus;
import it.polimi.ingsw.is25am09.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Player.Player;

import java.util.*;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
*/

public class Deck {
    private LinkedList<Card> cards;
    private final Game game;

    public Deck(List<Card> cards, Game game) {
        this.cards = new LinkedList<>(cards);
        this.game = game;
    }

    public Game getGame() {
        return this.game;
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public void getFirstCard() throws Exception {
        if(this.getGame().getStatus() != GameStatus.DRAWING)
        {
            throw new Exception("Invalid action");
        }
        if (cards.isEmpty()) {
            throw new Exception("Deck is empty");
        }

        // poll() gives the first card of the deck and removes it from the deck
        this.game.setCurrentCard(cards.poll());

        // Create a list of rockets
        Map<Rocket, Integer> usersPositions = this.getGame().getFlightBoard().getRocketsPositions();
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

        this.game.setPlayerRankingBeforeDrawing(orderedPlayers);
    }
}

