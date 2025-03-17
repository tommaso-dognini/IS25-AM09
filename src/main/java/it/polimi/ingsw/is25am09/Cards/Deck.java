package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Game.GameStatus;
import it.polimi.ingsw.is25am09.Player.Player;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/* CONTROLLI SOLO SU FUNZIONI ESPOSTE NELL'INTERFACCIA, LE ALTRE NO.
OGNI VOLTA CHE PASSO AL GIOCATORE SUCCESSIVO DEVO RIMETTERE LO STATO A 0
*/

public class Deck {
    protected LinkedList<Card> cards;
    protected final Game game;

    public Deck(List<Card> cards, Game game) {
        this.cards = new LinkedList<>(cards);
        this.game = game;
    }

    public Game getGame() {
        return this.game;
    }

    public void shuffle() {
        Collections.shuffle(cards);
        if(cards.getFirst().getLevel() != game.getGameLevel()){
            this.shuffle();
        }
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

    public Card removeCardByLevel(int level) throws Exception{
        for (Card card : this.cards) {
            if(card.getLevel() == level){
                this.cards.remove(card);
                return card;
            }
        }
        throw new Exception("Card with level " +level+ " not found");
    }

    public void addCards(List<Card> cards) {
        this.cards.addAll(cards);
        this.shuffle();
    }

    public void loadPileDeck(Deck deck, Map<Integer, Integer> cardsToLoad) throws Exception{
        throw new Exception("Invalid action! This isn't a pile deck");
    }

    public void showAllCards(Player player) throws Exception {
        throw new Exception("Invalid action! This isn't a pile deck");
    }
}

