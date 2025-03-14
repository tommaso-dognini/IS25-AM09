package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Shot;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.ShipComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public abstract class AdvancedEnemiesCard extends Card {
    protected final int numCosmicCredits;
    protected boolean defeated;
    protected List<Player> defeatedPlayers;
    protected final int firePower;

    public AdvancedEnemiesCard(String name, int dayToUse, boolean usableOnce, Game game,
                               int numCosmicCredits, int firePower) {
        super(name, dayToUse, usableOnce, game);
        this.numCosmicCredits = numCosmicCredits;
        this.firePower = firePower;
        this.defeated = false;
        this.defeatedPlayers = new ArrayList<>();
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
    public boolean getDefeated() {
        return defeated;
    }

    @Override
    public void setDefeated(boolean value) {
        super.setDefeated(value);
    }

    @Override
    public int getNumCosmicCredits() {
        return numCosmicCredits;
    }

    @Override
    public void acceptReward(Player player) throws Exception {
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Pirates")
                || super.getGame().getStatus() != GameStatus.TURN) {
            new Exception ("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer())
        {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (defeated) {
            player.setNumCosmicCredits(player.getNumCosmicCredits() + getNumCosmicCredits());
            this.getGame().getFlightBoard().moveRocket(player.getRocket(), -getDayToUse());
            super.getGame().setInternalState(1);
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
    }

    @Override
    public void declineReward(Player player) throws Exception {
        if (super.getGame().getInternalState() != 4 || !super.getGame().getCurrentCard().getName().equals("Pirates")
                || super.getGame().getStatus() != GameStatus.TURN) {
            new Exception ("Invalid action");
        }
        if (player != super.getGame().getCurrentPlayer()) {
            throw new Exception("The selected player cannot execute the requested action");
        }
        if (defeated) {
            super.getGame().setInternalState(1);
        } else {
            throw new Exception("Advanced Enemy Card not defeated!");
        }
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
    public ShipComponent lightShot(Player player, int shotIndex) throws Exception {
        return null;
    }

    @Override
    public void rollShotDice(Player player, int shotIndex, Dice dice) throws Exception {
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
    public void applyEffect(Map<Player, Integer> penaltyMap) {
    }


}
