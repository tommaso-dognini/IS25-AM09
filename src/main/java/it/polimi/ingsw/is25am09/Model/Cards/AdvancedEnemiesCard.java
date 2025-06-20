package it.polimi.ingsw.is25am09.Model.Cards;

import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract class representing Advanced Enemy cards in the Galaxy Trucker game.
 * These cards represent encounters with hostile entities that require combat resolution.
 * 
 * Advanced enemies have fire power that players must overcome using their own
 * fire power. Players who fail to defeat the enemy face consequences such as
 * component damage from enemy attacks. Successful players can receive cosmic
 * credits as rewards.
 * 
 * This class provides the common framework for all advanced enemy encounters,
 * including pirates, slavers, and other hostile entities.
 * 
 * @author Galaxy Trucker Team
 * @version 1.0
 */
public abstract class AdvancedEnemiesCard extends Card {
    /**
     * The Num cosmic credits.
     */
    protected final int numCosmicCredits;
    /**
     * The Defeated.
     */
    protected boolean defeated;
    /**
     * The Defeated players.
     */
    protected List<Player> defeatedPlayers;
    /**
     * The Fire power.
     */
    protected final int firePower;
    /**
     * The First defeated.
     */
    protected Player firstDefeated;

    /**
     * Instantiates a new Advanced enemies card.
     *
     * @param name             the name
     * @param dayToUse         the day to use
     * @param usableOnce       the usable once
     * @param game             the game
     * @param level            the level
     * @param path             the path
     * @param numCosmicCredits the num cosmic credits
     * @param firePower        the fire power
     */
    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game, int level, String path,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game, level, path);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeated = false;
        this.defeatedPlayers = new ArrayList<>();
        this.firstDefeated = null;
    }

    @Override
    public int getFirePower() {
        return firePower;
    }

    @Override
    public void addDefeatedPlayer(Player player) {
        defeatedPlayers.add(player);
    }

    @Override
    public List<Player> getDefeatedPlayersForGame() {
        return null;
    }

    @Override
    public boolean getDefeated() {
        return defeated;
    }

    @Override
    public void setDefeated(boolean value) {
        this.defeated = value;
    }

    @Override
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    public void removeComponent(Player player) throws Exception {
    }

    @Override
    public void acceptReward(Player player) throws Exception {
    }

    @Override
    public void declineReward(Player player) throws Exception {
    }

    @Override
    public List<Shot> getShotsList() {
        return null;
    }

    @Override
    public void defeated(Player player, int pos) throws Exception {
    }

    @Override
    public void setShotsDirections(int value) {
    }

    @Override
    public int getShotsDirections(int index) {
        return 0;
    }

    @Override
    public void setValidShots(boolean value) {
    }

    @Override
    public boolean getValidShots(int index) {
        return false;
    }

    @Override
    public ShipComponent lightShot(Player player) throws Exception {
        return null;
    }

    @Override
    public void rollShotDice(Player player, Dice dice) throws Exception {
    }

    @Override
    public void setProperNumberToRemove(Player player) throws Exception {
    }

    @Override
    public void removeAnInhabitant(Player player, int x, int y) throws Exception {
    }

    @Override
    public void setRemainingToRemove(int remainingToRemove) {
    }

    @Override
    public void applyEffect() {
    }

    @Override
    public void applyEffectCard() throws Exception {
    }

    @Override
    public Player getFirstDefeated() {
        return this.firstDefeated;
    }

    @Override
    public void setFirstDefeated(Player player) {
        this.firstDefeated = player;
    }
}