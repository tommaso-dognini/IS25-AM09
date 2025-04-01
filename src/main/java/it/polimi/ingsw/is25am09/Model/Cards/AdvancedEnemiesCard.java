package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class for advanced enemy cards.
 */
public abstract class AdvancedEnemiesCard extends Card {
    /**
     * Number of cosmic credits associated with the card.
     */
    protected final int numCosmicCredits;
    /**
     * Indicates whether the enemy has been defeated.
     */
    protected boolean defeated;
    /**
     * List of defeated players.
     */
    protected List<Player> defeatedPlayers;
    /**
     * The fire power of the enemy.
     */
    protected final int firePower;
    /**
     * The first player who got defeated.
     */
    protected Player firstDefeated;

    /**
     * Constructs an AdvancedEnemiesCard.
     *
     * @param name            the card name
     * @param dayToUse        the day when the card is usable
     * @param usableOnce      true if the card is usable only once
     * @param game            the current game instance
     * @param level           the level of the card
     * @param numCosmicCredits the number of cosmic credits
     * @param firePower       the fire power value
     */
    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game, level);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeated = false;
        this.defeatedPlayers = new ArrayList<>();
        this.firstDefeated = null;
    }

    /**
     * Returns the fire power of the enemy.
     *
     * @return fire power value
     */
    @Override
    public int getFirePower() {
        return firePower;
    }

    /**
     * Adds a defeated player to the list.
     *
     * @param player the player to add
     */
    @Override
    public void addDefeatedPlayer(Player player) {
        defeatedPlayers.add(player);
    }

    /**
     * Returns the list of players defeated during the game.
     *
     * @return list of defeated players
     */
    @Override
    public List<Player> getDefeatedPlayersForGame() {
        return null;
    }

    /**
     * Returns whether the enemy is defeated.
     *
     * @return true if defeated, false otherwise
     */
    @Override
    public boolean getDefeated() {
        return defeated;
    }

    /**
     * Sets the defeated flag.
     *
     * @param value true if defeated, false otherwise
     */
    @Override
    public void setDefeated(boolean value) {
        this.defeated = value;
    }

    /**
     * Returns the number of cosmic credits.
     *
     * @return number of cosmic credits
     */
    @Override
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    /**
     * Removes a component from the player's ship.
     *
     * @param player the player performing the action
     * @throws Exception if removal fails
     */
    public void removeComponent(Player player) throws Exception {
    }

    /**
     * Accepts the reward for defeating the enemy.
     *
     * @param player the player receiving the reward
     * @throws Exception if reward acceptance fails
     */
    @Override
    public void acceptReward(Player player) throws Exception {
    }

    /**
     * Declines the reward for defeating the enemy.
     *
     * @param player the player declining the reward
     * @throws Exception if operation fails
     */
    @Override
    public void declineReward(Player player) throws Exception {
    }

    /**
     * Returns the list of shot actions.
     *
     * @return list of shots
     */
    @Override
    public List<Shot> getShotsList() {
        return null;
    }

    /**
     * Performs actions when the enemy defeats a player.
     *
     * @param player the defeated player
     * @param pos    the position of the defeat
     * @throws Exception if the operation fails
     */
    @Override
    public void defeated(Player player, int pos) throws Exception {
    }

    /**
     * Sets the directions for shots.
     *
     * @param value new shot direction value
     */
    @Override
    public void setShotsDirections(int value) {
    }

    /**
     * Returns the shot direction at a given index.
     *
     * @param index index of the shot
     * @return shot direction value
     */
    @Override
    public int getShotsDirections(int index) {
        return 0;
    }

    /**
     * Sets the validity flag for shots.
     *
     * @param value new validity flag
     */
    @Override
    public void setValidShots(boolean value) {
    }

    /**
     * Returns whether the shot at a given index is valid.
     *
     * @param index index of the shot
     * @return true if valid, false otherwise
     */
    @Override
    public boolean getValidShots(int index) {
        return false;
    }

    /**
     * Activates the shield for a shot.
     *
     * @param player   the player activating the shield
     * @param x        the x coordinate
     * @param y        the y coordinate
     * @param shotIndex the index of the shot
     * @throws Exception if activation fails
     */
    @Override
    public void activateShield(Player player, int x, int y, int shotIndex) throws Exception {
    }

    /**
     * Executes a light shot action.
     *
     * @param player the player executing the shot
     * @return the affected ship component
     * @throws Exception if the shot fails
     */
    @Override
    public ShipComponent lightShot(Player player) throws Exception {
        return null;
    }

    /**
     * Rolls the dice for a shot action.
     *
     * @param player the player performing the roll
     * @param dice   the dice used
     * @throws Exception if rolling fails
     */
    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
    }

    /**
     * Sets the proper number of components to remove.
     *
     * @param player the player performing the operation
     * @throws Exception if the operation fails
     */
    @Override
    public void setProperNumberToRemove(Player player) throws Exception {
    }

    /**
     * Removes an inhabitant from a specific position.
     *
     * @param player the player performing the removal
     * @param x      the x coordinate
     * @param y      the y coordinate
     * @throws Exception if the removal fails
     */
    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
    }

    /**
     * Sets the remaining number of components to remove.
     *
     * @param remainingToRemove the number remaining
     */
    @Override
    public void setRemainingToRemove(int remainingToRemove) {
    }

    /**
     * Applies the card effect.
     */
    @Override
    public void applyEffect() {
    }

    /**
     * Applies the card effect.
     *
     * @throws Exception if the effect application fails
     */
    @Override
    public void applyEffectCard() throws Exception {
    }

    /**
     * Returns the first defeated player.
     *
     * @return the first defeated player
     */
    @Override
    public Player getFirstDefeated() {
        return this.firstDefeated;
    }
}