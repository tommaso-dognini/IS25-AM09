package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Game.GameStatus;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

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
    }
}

