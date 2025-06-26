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
 * The interface Game interface.
 */
public interface GameInterface  {
    /**
     * Quit game.
     *
     * @param player the player
     */
    void quitGame(Player player);

    /**
     * Leave game.
     *
     * @param player the player
     */
    void leaveGame(Player player);

    /**
     * Add player.
     *
     * @param name the name
     */
    void addPlayer(String name);

    /**
     * Start game.
     */
    void startGame();

    /**
     * Sets booked component.
     *
     * @param player the player
     */
    void setBookedComponent(Player player);

    /**
     * Pick component.
     *
     * @param player the player
     */
    void pickComponent(Player player);

    /**
     * Pick component.
     *
     * @param player the player
     * @param gridX  the grid x
     * @param gridY  the grid y
     */
    void pickComponent(Player player, int gridX, int gridY);

    /**
     * Pick component from ship board.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     */
    void pickComponentFromShipBoard(Player player, int x, int y);

    /**
     * Pick component from booked components.
     *
     * @param player the player
     * @param index  the index
     */
    void pickComponentFromBookedComponents(Player player, int index);

    /**
     * Place component.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     */
    void placeComponent(Player player, int x, int y);

    /**
     * Throw component.
     *
     * @param player the player
     */
    void throwComponent(Player player);

    /**
     * Throw component.
     *
     * @param player the player
     * @param gridX  the grid x
     * @param gridY  the grid y
     */
    void throwComponent(Player player, int gridX, int gridY);

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param x         the x
     * @param y         the y
     * @param nTimes    the n times
     * @param clockwise the clockwise
     */
    void rotateComponent(Player player, int x, int y, int nTimes, boolean clockwise);

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param x         the x
     * @param y         the y
     * @param clockwise the clockwise
     */
    void rotateComponent(Player player, int x, int y, boolean clockwise);

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param clockwise the clockwise
     */
    void rotateComponent(Player player, boolean clockwise);

    /**
     * Rotate component.
     *
     * @param player    the player
     * @param nTimes    the n times
     * @param clockwise the clockwise
     */
    void rotateComponent(Player player, int nTimes, boolean clockwise);

    /**
     * Check card pile.
     *
     * @param player the player
     * @param index  the index
     */
    void checkCardPile(Player player, int index);

    /**
     * Move hourglass.
     *
     * @param player the player
     */
    void moveHourglass(Player player);

    /**
     * Finish assembling.
     *
     * @param player   the player
     * @param position the position
     */
    void finishAssembling(Player player, int position);

    /**
     * Finish assembling.
     */
    void finishAssembling();

    /**
     * Remove component.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     */
    void removeComponent(Player player, int x, int y);

    /**
     * End checking.
     *
     * @param player the player
     */
    void endChecking(Player player);

    /**
     * Place inhabitant.
     *
     * @param player         the player
     * @param inhabitantType the inhabitant type
     * @param x              the x
     * @param y              the y
     */
    void placeInhabitant(Player player, InhabitantsType inhabitantType, int x, int y);

    /**
     * Finish placing inhabitants.
     *
     * @param player the player
     */
    void finishPlacingInhabitants(Player player);

    /**
     * Gets first card.
     *
     * @param player the player
     */
    void getFirstCard(Player player);

    /**
     * Accept engine power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void acceptEnginePower(int x, int y, Player player);

    /**
     * Decline engine power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void declineEnginePower(int x, int y, Player player);

    /**
     * Decline fire power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void declineFirePower(int x, int y, Player player);

    /**
     * Accept fire power.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void acceptFirePower(int x, int y, Player player);

    /**
     * Accept payment and reward.
     *
     * @param player the player
     */
    void acceptPaymentAndReward(Player player);

    /**
     * Remove astro.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void removeAstro(int x, int y, Player player);

    /**
     * Decline.
     *
     * @param player the player
     */
    void decline(Player player);

    /**
     * Accept.
     *
     * @param player the player
     */
    void accept(Player player);

    /**
     * Stop effect.
     *
     * @param player the player
     */
    void stopEffect(Player player);

    /**
     * Remove resources.
     *
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @param player       the player
     */
    void removeResources(int x, int y, ResourceType resourceType, int quantity, Player player);

    /**
     * Add resources.
     *
     * @param x            the x
     * @param y            the y
     * @param resourceType the resource type
     * @param quantity     the quantity
     * @param player       the player
     */
    void addResources(int x, int y, ResourceType resourceType, int quantity, Player player);

    /**
     * Choose planet.
     *
     * @param player      the player
     * @param planetIndex the planet index
     */
    void choosePlanet(Player player, int planetIndex);

    /**
     * Remove battery from component.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void removeBatteryFromComponent(int x, int y, Player player);

    /**
     * Remove rare.
     *
     * @param x        the x
     * @param y        the y
     * @param quantity the quantity
     * @param player   the player
     */
    void removeRare(int x, int y, int quantity, Player player);

    /**
     * Roll shot dice.
     *
     * @param player the player
     * @param dice   the dice
     */
    void rollShotDice(Player player, Dice dice);

    /**
     * Decline shield.
     *
     * @param player the player
     */
    void declineShield(Player player);

    /**
     * Activate shield.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     */
    void activateShield(Player player, int x, int y);

    /**
     * Roll meteor dice.
     *
     * @param player the player
     * @param dice   the dice
     */
    void rollMeteorDice(Player player, Dice dice);

    /**
     * Activate double cannon.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     */
    void activateDoubleCannon(Player player, int x, int y);

    /**
     * Decline double cannon.
     *
     * @param player the player
     */
    void declineDoubleCannon(Player player);

    /**
     * Accept reward.
     *
     * @param player the player
     */
    void acceptReward(Player player);

    /**
     * Decline reward.
     *
     * @param player the player
     */
    void declineReward(Player player);

    /**
     * Remove an inhabitant.
     *
     * @param player the player
     * @param x      the x
     * @param y      the y
     */
    void removeAnInhabitant(Player player, int x, int y);

    /**
     * Apply effect.
     *
     * @param player the player
     */
    void applyEffect(Player player);

    /**
     * Remove battery.
     *
     * @param x      the x
     * @param y      the y
     * @param player the player
     */
    void removeBattery(int x, int y, Player player);

    /**
     * Check turn.
     */
    void checkTurn();

    /**
     * Choose best ship.
     *
     * @param player             the player
     * @param playerWithBestShip the player with best ship
     */
    void chooseBestShip(Player player, Player playerWithBestShip);

    /**
     * Gets number of players.
     *
     * @return the number of players
     */
    int getNumberOfPlayers();

    /**
     * Gets num hour glass positions.
     *
     * @return the num hour glass positions
     */
    int getNumHourGlassPositions();

    /**
     * Gets hour glass position.
     *
     * @return the hour glass position
     */
    int getHourGlassPosition();

    /**
     * Start waiting timer.
     */
    void startWaitingTimer();

    /**
     * Gets player by name.
     *
     * @param name the name
     * @return the player by name
     */
    Player getPlayerByName(String name);

    /**
     * Gets observer manager.
     *
     * @return the observer manager
     */
    ObserverManager getObserverManager();

    /**
     * Gets state.
     *
     * @return the state
     */
    State getState();

    /**
     * Gets players.
     *
     * @return the players
     */
    List<Player> getPlayers();

    /**
     * Gets disconnected players.
     *
     * @return the disconnected players
     */
    List<Player> getDisconnectedPlayers();

    /**
     * Game quit game.
     *
     * @param disconnectedPlayer the disconnected player
     */
    void gameQuitGame(Player disconnectedPlayer);

    /**
     * Continue game.
     *
     * @param player the player
     */
    void continueGame(Player player);

    /**
     * Skip assembling.
     *
     * @param player the player
     */
    void skipAssembling(Player player);

    /**
     * Gets game level.
     *
     * @return the game level
     */
    int getGameLevel();
}

