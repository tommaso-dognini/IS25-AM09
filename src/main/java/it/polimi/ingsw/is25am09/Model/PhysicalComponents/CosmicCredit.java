package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

public class CosmicCredit extends PhysicalComponent {
    private final int value;

    public CosmicCredit(String name, String description, int value) {
        super(name, description);
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
