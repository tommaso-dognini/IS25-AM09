package it.polimi.ingsw.is25am09.Model;

import it.polimi.ingsw.is25am09.Model.Game.ObserverManager;
import it.polimi.ingsw.is25am09.Model.Game.State;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.util.List;
import java.util.Map;

/**
 * The {@code GameInterface} interface defines the contract for the main game logic and state transitions.
 * <p>
 * It provides methods for player actions, game state management, and utility functions for the game engine.
 * All implementing classes must provide concrete logic for each method, including error handling and state validation.
 */
public interface GameInterface  {
    /**
     * Quits the game for the specified player (not included in the final ranking).
     * @param player the player quitting the game
     */
    void quitGame(Player player);

    /**
     * Leaves the game for the specified player (included in the final ranking).
     * @param player the player leaving the game
     */
    void leaveGame(Player player);

    /**
     * Adds a new player to the game.
     * @param name the name of the player to add
     */
    void addPlayer(String name);

    /**
     * Starts the game, transitioning to the assembling phase.
     */
    void startGame();

    /**
     * Puts the player's handled tile in the booked pile during assembling.
     * @param player the player calling the method
     */
    void setBookedComponent(Player player);

    /**
     * Picks a random unflipped component for the player during assembling.
     * @param player the player calling the method
     */
    void pickComponent(Player player);

    /**
     * Picks a specific component from the grid for the player during assembling.
     * @param player the player
     * @param gridX the x coordinate on the grid
     * @param gridY the y coordinate on the grid
     */
    void pickComponent(Player player, int gridX, int gridY);

    /**
     * Picks a component from the player's ship board.
     * @param player the player
     * @param x the x coordinate on the ship board
     * @param y the y coordinate on the ship board
     */
    void pickComponentFromShipBoard(Player player, int x, int y);

    /**
     * Picks a component from the player's booked pile.
     * @param player the player
     * @param index the index in the booked pile
     */
    void pickComponentFromBookedComponents(Player player, int index);

    /**
     * Places the handled component on the ship board.
     * @param player the player
     * @param x the x coordinate on the ship board
     * @param y the y coordinate on the ship board
     */
    void placeComponent(Player player, int x, int y);

    /**
     * Throws the handled component back to the grid.
     * @param player the player
     */
    void throwComponent(Player player);

    /**
     * Throws the handled component back to a specific position in the grid.
     * @param player the player
     * @param gridX the x coordinate on the grid
     * @param gridY the y coordinate on the grid
     */
    void throwComponent(Player player, int gridX, int gridY);

    /**
     * Rotates a component on the ship board multiple times.
     * @param player the player
     * @param x the x coordinate
     * @param y the y coordinate
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise);

    /**
     * Rotates a component on the ship board once.
     * @param player the player
     * @param x the x coordinate
     * @param y the y coordinate
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    void rotateComponent(Player player, int x, int y, boolean clockwise);

    /**
     * Rotates the handled component once.
     * @param player the player
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    void rotateComponent(Player player, boolean clockwise);

    /**
     * Rotates the handled component multiple times.
     * @param player the player
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     */
    void rotateComponent(Player player, int nTimes, boolean clockwise);

    /**
     * Checks a pile of cards in advance.
     * @param player the player
     * @param index the pile index
     */
    void checkCardPile(Player player, int index);

    /**
     * Moves the hourglass for the player.
     * @param player the player
     */
    void moveHourglass(Player player);

    /**
     * Finishes assembling for a player and sets their position.
     * @param player the player
     * @param position the position to set
     */
    void finishAssembling(Player player, int position);

    /**
     * Finishes assembling for all players.
     */
    void finishAssembling();

    /**
     * Removes a component from the ship board and adds it to the slush pile.
     * @param player the player
     * @param x the x coordinate
     * @param y the y coordinate
     */
    void removeComponent(Player player, int x, int y);

    /**
     * Ends the ship checking phase for a player.
     * @param player the player
     */
    void endChecking(Player player);

    /**
     * Places an inhabitant on the ship board.
     * @param player the player
     * @param inhabitantType the type of inhabitant
     * @param x the x coordinate
     * @param y the y coordinate
     */
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y);

    /**
     * Finishes the inhabitants placing phase for a player.
     * @param player the player
     */
    void finishPlacingInhabitants(Player player);

    /**
     * Draws the first card for the player.
     * @param player the player
     */
    void getFirstCard(Player player);

    /**
     * Accepts engine power for a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void acceptEnginePower(int x, int y, Player player);

    /**
     * Declines engine power for a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void declineEnginePower(int x, int y, Player player);

    /**
     * Declines fire power for a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void declineFirePower(int x, int y, Player player);

    /**
     * Accepts fire power for a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void acceptFirePower(int x, int y, Player player);

    /**
     * Accepts payment and reward for the player.
     * @param player the player
     */
    void acceptPaymentAndReward(Player player);

    /**
     * Removes an astronaut from the ship board.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void removeAstro(int x, int y, Player player);

    /**
     * Declines an action for the player.
     * @param player the player
     */
    void decline(Player player);

    /**
     * Accepts an action for the player.
     * @param player the player
     */
    void accept(Player player);

    /**
     * Stops an effect for the player.
     * @param player the player
     */
    void stopEffect(Player player);

    /**
     * Removes resources from a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param resourceType the type of resource
     * @param quantity the quantity to remove
     * @param player the player
     */
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player);

    /**
     * Adds resources to a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param resourceType the type of resource
     * @param quantity the quantity to add
     * @param player the player
     */
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player);

    /**
     * Allows the player to choose a planet by index.
     * @param player the player
     * @param planetIndex the index of the chosen planet
     */
    void choosePlanet(Player player, int planetIndex);

    /**
     * Removes a battery from a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void removeBatteryFromComponent(int x, int y, Player player);

    /**
     * Removes rare resources from a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param quantity the quantity to remove
     * @param player the player
     */
    void removeRare(int x, int y, int quantity, Player player);

    /**
     * Rolls a shot dice for the player.
     * @param player the player
     * @param dice the dice to roll
     */
    void rollShotDice(Player player, Dice dice);

    /**
     * Declines to use a shield for the player.
     * @param player the player
     */
    void declineShield(Player player);

    /**
     * Activates a shield for a component.
     * @param player the player
     * @param x the x coordinate
     * @param y the y coordinate
     */
    void activateShield(Player player, int x, int y);

    /**
     * Rolls a meteor dice for the player.
     * @param player the player
     * @param dice the dice to roll
     */
    void rollMeteorDice(Player player, Dice dice);

    /**
     * Activates a double cannon for a component.
     * @param player the player
     * @param x the x coordinate
     * @param y the y coordinate
     */
    void activateDoubleCannon(Player player, int x, int y);

    /**
     * Declines to use a double cannon for the player.
     * @param player the player
     */
    void declineDoubleCannon(Player player);

    /**
     * Accepts a reward for the player.
     * @param player the player
     */
    void acceptReward(Player player);

    /**
     * Declines a reward for the player.
     * @param player the player
     */
    void declineReward(Player player);

    /**
     * Removes an inhabitant from a component.
     * @param player the player
     * @param x the x coordinate
     * @param y the y coordinate
     */
    void removeAnInhabitant(Player player, int x, int y);

    /**
     * Applies an effect for the player.
     * @param player the player
     */
    void applyEffect(Player player);

    /**
     * Removes a battery from a component.
     * @param x the x coordinate
     * @param y the y coordinate
     * @param player the player
     */
    void removeBattery(int x, int y, Player player);

    /**
     * Checks the current turn and handles automatic transitions.
     */
    void checkTurn();

    /**
     * Allows a player to vote for the best ship in the game.
     * @param player the player
     * @param playerWithBestShip the player being voted for as having the best ship
     */
    void chooseBestShip(Player player, Player playerWithBestShip);

    /**
     * Returns the number of players in the game.
     * @return the number of players
     */
    int getNumberOfPlayers();

    /**
     * Returns the number of hourglass positions.
     * @return the number of hourglass positions
     */
    int getNumHourGlassPositions();

    /**
     * Returns the current hourglass position.
     * @return the hourglass position
     */
    int getHourGlassPosition();

    /**
     * Starts the waiting timer for the game.
     */
    void startWaitingTimer();

    /**
     * Returns the player with the specified name.
     * @param name the name of the player
     * @return the player with the given name
     */
    Player getPlayerByName(String name);

    /**
     * Returns the observer manager for the game.
     * @return the observer manager
     */
    ObserverManager getObserverManager();

    /**
     * Returns the current state of the game.
     * @return the current state
     */
    State getState();

    /**
     * Returns the list of active players.
     * @return the list of players
     */
    List<Player> getPlayers();

    /**
     * Returns the list of disconnected players.
     * @return the list of disconnected players
     */
    List<Player> getDisconnectedPlayers();

    /**
     * Handles a player quitting the game (internal logic).
     * @param disconnectedPlayer the player quitting
     */
    void gameQuitGame(Player disconnectedPlayer);

    /**
     * Continues the game for the specified player (internal logic).
     * @param player the player
     */
    void continueGame(Player player);

    void skipAssembling(Player player);
}

