package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

import it.polimi.ingsw.is25am09.Model.ShipComponents.InhabitantsType;

public class Pawn extends PhysicalComponent {
    private final InhabitantsType type;

    public Pawn(String name, String description, InhabitantsType type) {
        super(name, description);
        this.type = type;
    }

    public InhabitantsType getType() {
        return type;
    }

}
