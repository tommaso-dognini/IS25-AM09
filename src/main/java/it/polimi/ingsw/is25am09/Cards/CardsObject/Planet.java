package it.polimi.ingsw.is25am09.Cards.CardsObject;
import it.polimi.ingsw.is25am09.Cards.CardsObject.ResourceType;
import java.util.Map;

public class Planet {
    public Map<ResourceType, Integer> resources;
    public Planet(Map<ResourceType, Integer> resources) {
        this.resources = resources;
    }
}
