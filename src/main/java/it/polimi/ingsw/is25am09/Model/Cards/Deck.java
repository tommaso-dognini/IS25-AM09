package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.io.Serializable;
import java.util.*;

/**
 * The type Deck.
 */
public class Deck implements Serializable {
    /**
     * The Cards.
     */
    protected LinkedList<Card> cards;
    /**
     * The Game.
     */
    protected final Game game;

    /**
     * Instantiates a new Deck.
     *
     * @param cards the cards
     * @param game  the game
     */
    public Deck(List<Card> cards, Game game) {
        this.cards = new LinkedList<>(cards);
        this.game = game;
    }

    /**
     * Gets cards.
     *
     * @return the cards
     */
    public List<Card> getCards() {
        return this.cards;
    }

    /**
     * Gets game.
     *
     * @return the game
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Shuffle.
     */
    public void shuffle() {
        Collections.shuffle(cards);
        if (cards.getFirst().getLevel() != game.getGameLevel()) {
            this.shuffle();
        }
    }


    /**
     * Gets first card.
     *
     * @throws Exception the exception
     */
    public void getFirstCard() throws Exception {
        if (this.game.getStatesMap().get("DRAWING") != this.game.getState()) {
            throw new Exception("Invalid action");
        }
        if (cards.isEmpty()) {
            throw new Exception("Deck is empty");
        }

        // Poll the first card from the deck and set it as the current card
        this.game.setCurrentCard(cards.poll());

        // testing purpose

//         while(!this.game.getCurrentCard().getName().equals("Slavers") &&
//                 !this.game.getCurrentCard().getName().equals("MeteorShower") &&
//                 !this.game.getCurrentCard().getName().equals("AbandonedShip") &&
//                 !this.game.getCurrentCard().getName().equals("AbandonedStation") &&
//                 !this.game.getCurrentCard().getName().equals("Pirates")) {
//             if (cards.isEmpty()) {
//                 throw new Exception("Deck is empty");
//             }
//             System.out.println("Card drawn: " + this.game.getCurrentCard().getName());
//             this.game.setCurrentCard(cards.poll());
//         }


        if (this.game.getPlayers().size() < 2)
        {
            while (this.game.getCurrentCard().getName().equals("WarZone")) {
                if (cards.isEmpty()) {
                    throw new Exception("Deck is empty");
                }
                // If the card is a WarZoneCard, poll another card
                this.game.setCurrentCard(cards.poll());
            }
        }

        // Create a list of rockets based on their positions
        Map<Rocket, Integer> usersPositions = this.getGame().getFlightBoard().getRocketsPositions();
        List<Rocket> rockets = new ArrayList<>(usersPositions.keySet());

        // Order the rockets by lap (descending) and by position (descending)
        rockets.sort((r1, r2) -> {
            int lapCompare = Integer.compare(r1.getLap(), r2.getLap());
            if (lapCompare != 0) {
                return -lapCompare;
            }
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


    /**
     * Remove card by level card.
     *
     * @param level the level
     * @return the card
     * @throws Exception the exception
     */
    public Card removeCardByLevel(int level) throws Exception {
        for (Card card : this.cards) {
            if (card.getLevel() == level) {
                this.cards.remove(card);
                return card;
            }
        }
        throw new Exception("Card with level " + level + " not found");
    }

    /**
     * Add cards.
     *
     * @param cards the cards
     */
    public void addCards(List<Card> cards) {
        this.cards.addAll(cards);
        this.shuffle();
    }

    /**
     * Load pile deck.
     *
     * @param deck        the deck
     * @param cardsToLoad the cards to load
     * @throws Exception the exception
     */
    public void loadPileDeck(Deck deck, Map<Integer, Integer> cardsToLoad) throws Exception {
        throw new Exception("Invalid action! This isn't a pile deck");
    }

    /**
     * Show all cards.
     *
     * @param player the player
     * @throws Exception the exception
     */
    public void showAllCards(Player player) throws Exception {
        throw new Exception("Invalid action! This isn't a pile deck");
    }
}