package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Rocket;
import it.polimi.ingsw.is25am09.Model.Player.Player;

import java.util.*;

/**
 * Represents a deck of cards in the game.
 * <p>
 * The deck provides methods to shuffle, draw, remove cards by level, add cards,
 * load a pile deck, and show all cards. Certain operations may throw exceptions
 * when executed in an invalid game state or when the deck does not contain the
 * requested card.
 * </p>
 */
public class Deck {
    protected LinkedList<Card> cards;
    protected final Game game;

    /**
     * Constructs a new deck with the given list of cards and associated game.
     *
     * @param cards the list of cards to initialize the deck with
     * @param game  the game instance associated with this deck
     */
    public Deck(List<Card> cards, Game game) {
        this.cards = new LinkedList<>(cards);
        this.game = game;
    }

    public List<Card> getCards() {
        return this.cards;
    }

    /**
     * Returns the game associated with this deck.
     *
     * @return the game instance
     */
    public Game getGame() {
        return this.game;
    }

    /**
     * Shuffles the deck.
     * <p>
     * The deck is recursively shuffled until the first card's level matches the game's level.
     * </p>
     */
    public void shuffle() {
        Collections.shuffle(cards);
        if (cards.getFirst().getLevel() != game.getGameLevel()) {
            this.shuffle();
        }
    }



    /**
     * Draws the first card from the deck and updates the game state accordingly.
     * <p>
     * The drawn card is removed from the deck and set as the current card for the game.
     * Then, player ranking is determined by ordering rockets according to lap and position.
     * </p>
     *
     * @throws Exception if the game state is not valid for drawing or if the deck is empty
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

        // If you need to find a specific card for testing
        Optional<Card> piratesCard = cards.stream()
                .filter(card -> "Pirates".equals(card.getName()))
                .findFirst();

        if (piratesCard.isPresent()) {
            // Remove it from the deck first
            cards.remove(piratesCard.get());
            // Then set it as current card
            this.game.setCurrentCard(piratesCard.get());
        } else {
            // Handle the case where the card isn't found
            System.out.println("Pirates card not found in the deck");
        }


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
     * Removes and returns the first card found with the specified level from the deck.
     *
     * @param level the level of the card to remove
     * @return the removed card
     * @throws Exception if no card with the given level is found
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
     * Adds a list of cards to the deck and shuffles it afterwards.
     *
     * @param cards the list of cards to add
     */
    public void addCards(List<Card> cards) {
        this.cards.addAll(cards);
        this.shuffle();
    }

    /**
     * Attempts to load a pile deck into this deck.
     * <p>
     * This method always throws an exception since this deck is not a pile deck.
     * </p>
     *
     * @param deck        the deck from which to load cards
     * @param cardsToLoad a mapping of card levels to the number of cards to load
     * @throws Exception always thrown to signal an invalid action
     */
    public void loadPileDeck(Deck deck, Map<Integer, Integer> cardsToLoad) throws Exception {
        throw new Exception("Invalid action! This isn't a pile deck");
    }

    /**
     * Displays all cards available to the given player.
     * <p>
     * This method always throws an exception since this deck is not a pile deck.
     * </p>
     *
     * @param player the player for which the cards would be shown
     * @throws Exception always thrown to signal an invalid action
     */
    public void showAllCards(Player player) throws Exception {
        throw new Exception("Invalid action! This isn't a pile deck");
    }
}