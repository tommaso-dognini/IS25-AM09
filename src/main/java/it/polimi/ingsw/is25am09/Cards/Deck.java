package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.*;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;

public class Deck {
    private LinkedList<Card> cards;

    public Deck(List<Card> cards) {
        this.cards = new LinkedList<>(cards);
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card getFirstCard() throws NoSuchElementException {
        if (cards.isEmpty()) {
            throw new NoSuchElementException("Il mazzo è vuoto!");
        }

        // poll() gives the first card of the deck and removes it from the deck
        return cards.poll();
    }
}

