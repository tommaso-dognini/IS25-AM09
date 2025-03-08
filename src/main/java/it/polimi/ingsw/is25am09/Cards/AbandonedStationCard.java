package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Cards.CardsObject.ResourceType;
import java.util.Map;

public class AbandonedStationCard extends Card {
    public int crewNumberNeeded;
    public Map<ResourceType, Integer> resources;

    public AbandonedStationCard(String name, int dayToUse, boolean usableOnce, Game game,
                                int crewNumberNeeded, Map<ResourceType, Integer> resources) {
        super(name, dayToUse, usableOnce, game);
        this.crewNumberNeeded = crewNumberNeeded;
        this.resources = resources;
    }
}