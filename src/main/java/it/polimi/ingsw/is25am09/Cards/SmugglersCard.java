package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.ResourceType;
import java.util.Map;

public class SmugglersCard extends Card {
    private final int penaltyPoints;
    private final int firePower;
    private final Map<ResourceType, Integer> reward;
    private boolean defeatedOrAllAttacked;

    public SmugglersCard(String name, int dayToUse, boolean usableOnce, Game game,
                         int penaltyPoints, int firePower, Map<ResourceType, Integer> reward) {
        super(name, dayToUse, usableOnce, game);
        this.penaltyPoints = penaltyPoints;
        this.firePower = firePower;
        this.reward = reward;
        this.defeatedOrAllAttacked = false;
    }

    public int getPenaltyPoints() {
        return penaltyPoints;
    }

    public int getFirePower() {
        return firePower;
    }

    public Map<ResourceType, Integer> getReward() {
        return reward;
    }

    public boolean getDefeated() {
        return defeatedOrAllAttacked;
    }

}