package it.polimi.ingsw.is25am09.PhysicalComponents;
import it.polimi.ingsw.is25am09.Cards.CardsObject.ResourceType;

public class CargoCube extends PhysicalComponent {
    private final ResourceType color;

    public CargoCube(String name, String description, ResourceType color) {
        super(name, description);
        this.color = color;
    }

    public ResourceType getColor() {
        return color;
    }
}
