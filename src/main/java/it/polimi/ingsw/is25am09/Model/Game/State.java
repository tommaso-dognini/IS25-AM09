package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

/**
 * The {@code State} interface defines the contract for all game states in the state machine.
 * <p>
 * Each concrete state class implements this interface to handle the allowed actions for that phase of the game.
 * Methods throw exceptions if the action is not valid in the current state.
 *
 * @see it.polimi.ingsw.is25am09.Model.Game.Game
 * @see it.polimi.ingsw.is25am09.Model.Player.Player
 */
public interface State {
    /**
     * Quits the game without being in the final ranking.
     * @param player the player quitting the game
     * @throws Exception if the action is not allowed in the current state
     */
    void quitGame(Player player) throws Exception;

    /**
     * Leaves the game and is included in the final ranking.
     * @param player the player leaving the game
     * @throws Exception if the action is not allowed in the current state
     */
    void leaveGame(Player player) throws Exception;

    /**
     * Continues the game for the specified player.
     * @param player the player continuing the game
     * @throws Exception if the action is not allowed in the current state
     */
    void continueGame(Player player) throws Exception;

    /**
     * Adds a player to the game.
     * @param name the name of the player to add
     * @throws Exception if the action is not allowed in the current state
     */
    void addPlayer(String name) throws Exception;

    /**
     * Starts the game, transitioning to the assembling phase.
     * @throws Exception if the action is not allowed in the current state
     */
    void startGame() throws Exception;

    /**
     * Sets a booked component for the player.
     * @param player the player booking the component
     * @throws Exception if the action is not allowed in the current state
     */
    void setBookedComponent(Player player) throws Exception;

    /**
     * Picks a random unflipped component from the grid for the player.
     * @param player the player picking the component
     * @throws Exception if the action is not allowed in the current state
     */
    void pickComponent(Player player) throws Exception;

    /**
     * Picks a specific component from the grid for the player.
     * @param player the player picking the component
     * @param gridX the x-coordinate in the grid
     * @param gridY the y-coordinate in the grid
     * @throws Exception if the action is not allowed in the current state
     */
    void pickComponent(Player player, int gridX, int gridY) throws Exception;

    /**
     * Picks a component from the player's ship board.
     * @param player the player picking the component
     * @param x the x-coordinate on the ship board
     * @param y the y-coordinate on the ship board
     * @throws Exception if the action is not allowed in the current state
     */
    void pickComponentFromShipBoard(Player player, int x, int y) throws Exception;

    /**
     * Picks a component from the player's booked components.
     * @param player the player picking the component
     * @param index the index in the booked components
     * @throws Exception if the action is not allowed in the current state
     */
    void pickComponentFromBookedComponents(Player player, int index) throws Exception;

    /**
     * Places the handled component on the ship board.
     * @param player the player placing the component
     * @param x the x-coordinate on the ship board
     * @param y the y-coordinate on the ship board
     * @throws Exception if the action is not allowed in the current state
     */
    void placeComponent(Player player, int x, int y) throws Exception;

    /**
     * Throws the handled component back to the grid.
     * @param player the player throwing the component
     * @throws Exception if the action is not allowed in the current state
     */
    void throwComponent(Player player) throws Exception;

    /**
     * Throws the handled component back to a specific position in the grid.
     * @param player the player throwing the component
     * @param gridX the x-coordinate in the grid
     * @param gridY the y-coordinate in the grid
     * @throws Exception if the action is not allowed in the current state
     */
    void throwComponent(Player player, int gridX, int gridY) throws Exception;

    /**
     * Rotates a component on the ship board multiple times.
     * @param player the player rotating the component
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception;

    /**
     * Rotates a component on the ship board once.
     * @param player the player rotating the component
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception;

    /**
     * Rotates the handled component once.
     * @param player the player rotating the component
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    void rotateComponent(Player player, boolean clockwise) throws Exception;

    /**
     * Rotates the handled component multiple times.
     * @param player the player rotating the component
     * @param nTimes the number of rotations
     * @param clockwise true for clockwise, false for counter-clockwise
     * @throws Exception if the action is not allowed in the current state
     */
    void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception;

    /**
     * Checks a pile of cards in advance.
     * @param player the player checking the pile
     * @param index the pile index
     * @throws Exception if the action is not allowed in the current state
     */
    void checkCardPile(Player player, int index) throws Exception;

    /**
     * Moves the hourglass for the player.
     * @param player the player moving the hourglass
     * @throws Exception if the action is not allowed in the current state
     */
    void moveHourglass(Player player) throws Exception;

    /**
     * Finishes assembling for a player and sets their position.
     * @param player the player finishing assembling
     * @param position the position to set
     * @throws Exception if the action is not allowed in the current state
     */
    void finishAssembling(Player player, int position) throws Exception;

    /**
     * Finishes assembling for all players.
     * @throws Exception if the action is not allowed in the current state
     */
    void finishAssembling() throws Exception;

    /**
     * Starts the ship checking phase for all players.
     * @throws Exception if the action is not allowed in the current state
     */
    void startChecking() throws Exception;

    /**
     * Removes a component from the ship board and adds it to the slush pile.
     * @param player the player removing the component
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    void removeComponent(Player player, int x, int y) throws Exception;

    /**
     * Ends the ship checking phase.
     * @throws Exception if the action is not allowed in the current state
     */
    void endChecking() throws Exception;

    /**
     * Places an inhabitant on the ship board.
     * @param player the player placing the inhabitant
     * @param inhabitantType the type of inhabitant
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception;

    /**
     * Finishes the inhabitants placing phase for a player.
     * @param player the player finishing the phase
     * @throws Exception if the action is not allowed in the current state
     */
    void finishPlacingInhabitants(Player player) throws Exception;

    /**
     * Draws the first card for the player.
     * @param player the player drawing the card
     * @throws Exception if the action is not allowed in the current state
     */
    void getFirstCard(Player player) throws Exception;

    /**
     * Accepts engine power for a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player accepting engine power
     * @throws Exception if the action is not allowed in the current state
     */
    void acceptEnginePower(int x, int y, Player player) throws Exception;

    /**
     * Declines engine power for a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player declining engine power
     * @throws Exception if the action is not allowed in the current state
     */
    void declineEnginePower(int x, int y, Player player) throws Exception;

    /**
     * Declines fire power for a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player declining fire power
     * @throws Exception if the action is not allowed in the current state
     */
    void declineFirePower(int x, int y, Player player) throws Exception;

    /**
     * Accepts fire power for a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player accepting fire power
     * @throws Exception if the action is not allowed in the current state
     */
    void acceptFirePower(int x, int y, Player player) throws Exception;

    /**
     * Accepts payment and reward for the player.
     * @param player the player accepting payment and reward
     * @throws Exception if the action is not allowed in the current state
     */
    void acceptPaymentAndReward(Player player) throws Exception;

    /**
     * Removes an astronaut from the ship board.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player removing the astronaut
     * @throws Exception if the action is not allowed in the current state
     */
    void removeAstro(int x, int y, Player player) throws Exception;

    /**
     * Declines an action for the player.
     * @param player the player declining the action
     * @throws Exception if the action is not allowed in the current state
     */
    void decline(Player player) throws Exception;

    /**
     * Accepts an action for the player.
     * @param player the player accepting the action
     * @throws Exception if the action is not allowed in the current state
     */
    void accept(Player player) throws Exception;

    /**
     * Stops an effect for the player.
     * @param player the player stopping the effect
     * @throws Exception if the action is not allowed in the current state
     */
    void stopEffect(Player player) throws Exception;

    /**
     * Removes resources from a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param resourceType the type of resource
     * @param quantity the quantity to remove
     * @param player the player removing the resources
     * @throws Exception if the action is not allowed in the current state
     */
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;

    /**
     * Adds resources to a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param resourceType the type of resource
     * @param quantity the quantity to add
     * @param player the player adding the resources
     * @throws Exception if the action is not allowed in the current state
     */
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;

    /**
     * Allows the player to choose a planet by index.
     * @param player the player choosing the planet
     * @param planetIndex the index of the chosen planet
     * @throws Exception if the action is not allowed in the current state
     */
    void choosePlanet(Player player, int planetIndex) throws Exception;

    /**
     * Removes a battery from a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player removing the battery
     * @throws Exception if the action is not allowed in the current state
     */
    void removeBatteryFromComponent(int x, int y, Player player) throws Exception;

    /**
     * Removes rare resources from a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param quantity the quantity to remove
     * @param player the player removing the rare resources
     * @throws Exception if the action is not allowed in the current state
     */
    void removeRare(int x, int y, int quantity, Player player) throws Exception;

    /**
     * Rolls a shot dice for the player.
     * @param player the player rolling the dice
     * @param dice the dice to roll
     * @throws Exception if the action is not allowed in the current state
     */
    void rollShotDice(Player player, Dice dice) throws Exception;

    /**
     * Declines to use a shield for the player.
     * @param player the player declining the shield
     * @throws Exception if the action is not allowed in the current state
     */
    void declineShield(Player player) throws Exception;

    /**
     * Activates a shield for a component.
     * @param player the player activating the shield
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    void activateShield(Player player, int x, int y) throws Exception;

    /**
     * Rolls a meteor dice for the player.
     * @param player the player rolling the dice
     * @param dice the dice to roll
     * @throws Exception if the action is not allowed in the current state
     */
    void rollMeteorDice(Player player, Dice dice) throws Exception;

    /**
     * Activates a double cannon for a component.
     * @param player the player activating the double cannon
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    void activateDoubleCannon(Player player, int x, int y) throws Exception;

    /**
     * Declines to use a double cannon for the player.
     * @param player the player declining the double cannon
     * @throws Exception if the action is not allowed in the current state
     */
    void declineDoubleCannon(Player player) throws Exception;

    /**
     * Accepts a reward for the player.
     * @param player the player accepting the reward
     * @throws Exception if the action is not allowed in the current state
     */
    void acceptReward(Player player) throws Exception;

    /**
     * Declines a reward for the player.
     * @param player the player declining the reward
     * @throws Exception if the action is not allowed in the current state
     */
    void declineReward(Player player) throws Exception;

    /**
     * Removes an inhabitant from a component.
     * @param player the player removing the inhabitant
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @throws Exception if the action is not allowed in the current state
     */
    void removeAnInhabitant(Player player, int x, int y) throws Exception;

    /**
     * Applies an effect for the player.
     * @param player the player applying the effect
     * @throws Exception if the action is not allowed in the current state
     */
    void applyEffect(Player player) throws Exception;

    /**
     * Removes a battery from a component.
     * @param x the x-coordinate
     * @param y the y-coordinate
     * @param player the player removing the battery
     * @throws Exception if the action is not allowed in the current state
     */
    void removeBattery(int x, int y, Player player) throws Exception;

    /**
     * Checks the current turn and handles automatic transitions.
     * @throws Exception if the action is not allowed in the current state
     */
    void checkTurn() throws Exception;

    /**
     * Allows a player to vote for the best ship in the game.
     * @param player the player voting
     * @param playerWithBestShip the player being voted for as having the best ship
     * @throws Exception if the action is not allowed in the current state
     */
    void chooseBestShip(Player player, Player playerWithBestShip) throws Exception;
}
