package it.polimi.ingsw.is25am09.Cards;

import it.polimi.ingsw.is25am09.Game.*;
import it.polimi.ingsw.is25am09.Player.*;

import java.util.*;

public class PileDeck extends Deck{
    public PileDeck(List<Card> cards, Game game) {
        super(cards, game);
    }

    @Override
    public void getFirstCard() throws Exception {
        throw new Exception("Invalid action! This is a pile deck, you must watch all of the cards, not only the first one!");
    }

    //cardsToLoad is a map where the key is the cards level and the value is the number of cards to load
    @Override
    public void loadPileDeck(Deck deck, Map<Integer, Integer> cardsToLoad) throws Exception{
        for(Integer i : cardsToLoad.keySet()){
            for(int j = 0; j < cardsToLoad.get(i); j++){
                try {
                    this.cards.add(deck.removeCardByLevel(i));
                } catch (Exception e) {
                    throw new Exception("Error while loading the pile deck: " + e.getMessage());
                }
            }
        }
        deck.shuffle();
    }

    @Override
    public void showAllCards(Player player) {
        //TO player (to be implemented)
        for (Card card : this.cards) {
            System.out.println(card.getName());  //temporary
        }
    }
}
