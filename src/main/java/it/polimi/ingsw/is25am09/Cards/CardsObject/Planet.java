package it.polimi.ingsw.is25am09.Cards.CardsObject;
import it.polimi.ingsw.is25am09.Cards.CardsObject.ResourceType;
import java.util.Map;

public class Planet {
    public Map<ResourceType, Integer> resources;
    public Planet(Map<ResourceType, Integer> resources) {
        this.resources = resources;
    }

    public Map<ResourceType, Integer> getResourceMap() {
        return resources;
    }

    public int getResourceQuantity(ResourceType resourceType) {
        return resources.get(resourceType);
    }

    public void removeResources(ResourceType resourceType, int quantity) {
        resources.put(resourceType, resources.get(resourceType) - quantity);
    }

    public void addResources(ResourceType resourceType, int quantity) {
        resources.put(resourceType, resources.get(resourceType) + quantity);
    }
}
