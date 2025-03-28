package it.polimi.ingsw.is25am09.Model.PhysicalComponents;
import it.polimi.ingsw.is25am09.Model.ShipComponents.ResourceType;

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
