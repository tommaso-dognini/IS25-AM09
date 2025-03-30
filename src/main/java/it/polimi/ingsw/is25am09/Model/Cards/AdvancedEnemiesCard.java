package it.polimi.ingsw.is25am09.Model.Cards;
import it.polimi.ingsw.is25am09.Model.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Model.Game.Game;
import it.polimi.ingsw.is25am09.Model.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Model.Player.Player;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ShipComponent;

import java.util.ArrayList;
import java.util.List;


public abstract class AdvancedEnemiesCard extends Card {
    protected final int numCosmicCredits;
    protected boolean defeated;
    protected List<Player> defeatedPlayers;
    protected final int firePower;
    protected Player firstDefeated;

    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game, int level,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game, level);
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

    // se non viene attivato lo scudo oppure il colpo è un heavyShot (da gestire nel main guardando la dimensione del colpo, altrimenti si usa lightShot e poi in caso questo metodo)
    // nel main se il colpo è pesante bisogna aggiungere:         System.out.println("Cannonata pesante! Non puo essere difesa!");
    // heavyShot quando shotSize >= 1, altrimenti lightShot
    public void removeComponent(Player player) throws Exception{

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
    public void activateShield(Player player, int x, int y, int shotIndex) throws Exception {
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
    public void applyEffectCard() throws Exception{

    }

    @Override
    public Player getFirstDefeated()
    {
        return this.firstDefeated;
    }
}
