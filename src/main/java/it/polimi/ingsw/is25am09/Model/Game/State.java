package it.polimi.ingsw.is25am09.Model.Game;

import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

import java.io.Serializable;

/**
 * The interface State.
 */
public interface State extends Serializable {
    /**
     * Quit game.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void quitGame(Player player) throws Exception;

    /**
     * Leave game.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void leaveGame(Player player) throws Exception;

    /**
     * Continue game.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void continueGame(Player player) throws Exception;

    /**
     * Add player.
     *
     * @param name the name
     * @throws Exception the exception
     */
    void addPlayer(String name) throws Exception;

    /**
     * Start game.
     *
     * @throws Exception the exception
     */
    void startGame() throws Exception;

    /**
     * Sets booked component.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void setBookedComponent(Player player) throws Exception;

    /**
     * Pick component.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void pickComponent(Player player) throws Exception;

    /**
     * Pick component.
     *
     * @param player the player
     * @param gridX  the grid x
     * @param gridY  the grid y
     * @throws Exception the exception
     */
    void pickComponent(Player player, int gridX, int gridY) throws Exception;

    /**
     * Pick component from ship board.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    void pickComponentFromShipBoard(Player player, int x, int y) throws Exception;

    /**
     * Pick component from booked components.
     *
     * @param player the player
     * @param index  the index
     * @throws Exception the exception
     */
    void pickComponentFromBookedComponents(Player player, int index) throws Exception;

    /**
     * Place component.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    void placeComponent(Player player, int x, int y) throws Exception;

    /**
     * Throw component.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void throwComponent(Player player) throws Exception;

    /**
     * Throw component.
     *
     * @param player the player
     * @param gridX  the grid x
     * @param gridY  the grid y
     * @throws Exception the exception
     */
    void throwComponent(Player player, int gridX, int gridY) throws Exception;

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param x         the x
     * @param y         the y
     * @param nTimes    the n times
     * @param clockwise the clockwise
     * @throws Exception the exception
     */
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise) throws Exception;

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param x         the x
     * @param y         the y
     * @param clockwise the clockwise
     * @throws Exception the exception
     */
    void rotateComponent(Player player, int x, int y, boolean clockwise) throws Exception;

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param clockwise the clockwise
     * @throws Exception the exception
     */
    void rotateComponent(Player player, boolean clockwise) throws Exception;

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param nTimes    the n times
     * @param clockwise the clockwise
     * @throws Exception the exception
     */
    void rotateComponent(Player player, int nTimes, boolean clockwise) throws Exception;

    /**
     * Check card pile.
     *
     * @param player the player
     * @param index  the index
     * @throws Exception the exception
     */
    void checkCardPile(Player player, int index) throws Exception;

    /**
     * Move hourglass.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void moveHourglass(Player player) throws Exception;

    /**
     * Finish assembling.
     *
     * @param player   the player
     * @param position the position
     * @throws Exception the exception
     */
    void finishAssembling(Player player, int position) throws Exception;

    /**
     * Finish assembling.
     *
     * @throws Exception the exception
     */
    void finishAssembling() throws Exception;

    /**
     * Start checking.
     *
     * @throws Exception the exception
     */
    void startChecking() throws Exception;

    /**
     * Remove component.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    void removeComponent(Player player, int x, int y) throws Exception;

    /**
     * End checking.
     *
     * @throws Exception the exception
     */
    void endChecking() throws Exception;

    /**
     * Place inhabitant.
     *
     * @param player         the player
     * @param inhabitantType the inhabitant type
     * @param x              the x
     * @param y              the y
     * @throws Exception the exception
     */
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y) throws Exception;

    /**
     * Finish placing inhabitants.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void finishPlacingInhabitants(Player player) throws Exception;

    /**
     * Gets first card.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void getFirstCard(Player player) throws Exception;

    /**
     * Accept engine power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void acceptEnginePower(int x, int y, Player player) throws Exception;

    /**
     * Decline engine power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void declineEnginePower(int x, int y, Player player) throws Exception;

    /**
     * Decline fire power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void declineFirePower(int x, int y, Player player) throws Exception;

    /**
     * Accept fire power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void acceptFirePower(int x, int y, Player player) throws Exception;

    /**
     * Accept payment and reward.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void acceptPaymentAndReward(Player player) throws Exception;

    /**
     * Remove astro.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void removeAstro(int x, int y, Player player) throws Exception;

    /**
     * Decline.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void decline(Player player) throws Exception;

    /**
     * Accept.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void accept(Player player) throws Exception;

    /**
     * Stop effect.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void stopEffect(Player player) throws Exception;

    /**
     * Remove resources.
     *
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @param player       the player
     * @throws Exception the exception
     */
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;

    /**
     * Add resources.
     *
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @param player       the player
     * @throws Exception the exception
     */
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player) throws Exception;

    /**
     * Choose planet.
     *
     * @param player      the player
     * @param planetIndex the planet index
     * @throws Exception the exception
     */
    void choosePlanet(Player player, int planetIndex) throws Exception;

    /**
     * Remove battery from component.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void removeBatteryFromComponent(int x, int y, Player player) throws Exception;

    /**
     * Remove rare.
     *
     * @param x        the x
     * @param y        the y
     * @param quantity the quantity
     * @param player   the player
     * @throws Exception the exception
     */
    void removeRare(int x, int y, int quantity, Player player) throws Exception;

    /**
     * Roll shot dice.
     *
     * @param player the player
     * @param dice   the dice
     * @throws Exception the exception
     */
    void rollShotDice(Player player, Dice dice) throws Exception;

    /**
     * Decline shield.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void declineShield(Player player) throws Exception;

    /**
     * Activate shield.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    void activateShield(Player player, int x, int y) throws Exception;

    /**
     * Roll meteor dice.
     *
     * @param player the player
     * @param dice   the dice
     * @throws Exception the exception
     */
    void rollMeteorDice(Player player, Dice dice) throws Exception;

    /**
     * Activate double cannon.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    void activateDoubleCannon(Player player, int x, int y) throws Exception;

    /**
     * Decline double cannon.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void declineDoubleCannon(Player player) throws Exception;

    /**
     * Accept reward.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void acceptReward(Player player) throws Exception;

    /**
     * Decline reward.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void declineReward(Player player) throws Exception;

    /**
     * Remove an inhabitant.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     * @throws Exception the exception
     */
    void removeAnInhabitant(Player player, int x, int y) throws Exception;

    /**
     * Apply effect.
     *
     * @param player the player
     * @throws Exception the exception
     */
    void applyEffect(Player player) throws Exception;

    /**
     * Remove battery.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     * @throws Exception the exception
     */
    void removeBattery(int x, int y, Player player) throws Exception;

    /**
     * Check turn.
     *
     * @throws Exception the exception
     */
    void checkTurn() throws Exception;

    /**
     * Choose best ship.
     *
     * @param player             the player
     * @param playerWithBestShip the player with best ship
     * @throws Exception the exception
     */
    void chooseBestShip(Player player, Player playerWithBestShip) throws Exception;
}
