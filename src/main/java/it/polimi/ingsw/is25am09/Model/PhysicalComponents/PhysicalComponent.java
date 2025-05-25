package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

public abstract class PhysicalComponent implements java.io.Serializable {
    private final String name;
    private final String description;

    public PhysicalComponent(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
