package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import java.util.*;

/**
 * The PileDeck class represents a deck of cards that functions as a pile deck.
 * It extends the Deck class and provides additional functionality for handling a pile deck.
 */
public class PileDeck extends Deck {

    /**
     * Indicates whether the cards in this deck are visible.
     */
    final boolean visible;

    /**
     * Constructs a new PileDeck with the provided list of cards, game instance, and visibility flag.
     *
     * @param cards   the list of cards for the deck
     * @param game    the current game instance
     * @param visible true if the deck cards are visible
     */
    public PileDeck(List<Card> cards, Game game, boolean visible) {
        super(cards, game);
        this.visible = visible;
    }


    /**
     * This method is not valid for a pile deck and always throws an exception.
     *
     * @throws Exception always, as viewing only the first card is not allowed in a pile deck
     */
    @Override
    public void getFirstCard() throws Exception {
        throw new Exception("Invalid action! This is a pile deck, you must watch all of the cards, not only the first one!");
    }

    /**
     * Loads cards into the pile deck from another deck based on a map of card levels and counts.
     *
     * @param deck        the deck from which cards are loaded
     * @param cardsToLoad a map where the key represents the card level and the value represents the number of cards to load
     * @throws Exception if an error occurs while loading the cards
     */
    @Override
    public void loadPileDeck(Deck deck, Map<Integer, Integer> cardsToLoad) throws Exception {
        for (Integer i : cardsToLoad.keySet()) {
            for (int j = 0; j < cardsToLoad.get(i); j++) {
                try {
                    this.cards.add(deck.removeCardByLevel(i));
                } catch (Exception e) {
                    throw new Exception("Error while loading the pile deck: " + e.getMessage());
                }
            }
        }
        deck.shuffle();
    }

    /**
     * Displays all cards in the pile deck to the provided player if the deck is visible.
     *
     * @param player the player requesting to see the cards
     * @throws Exception if the deck is not visible
     */
    @Override
    public void showAllCards(Player player) throws Exception {
        // TO player (to be implemented)
        if (!visible)
            throw new Exception("Invalid action! You can't see the cards of this pile deck");
        for (Card card : this.cards) {
            System.out.println(card);  // TODO: view update
        }
    }

    /**
     * Retrieves the list of cards in the deck.
     *
     * @return a list of cards
     */
    public List<Card> getCards() {
        return this.cards;
    }
}