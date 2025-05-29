package it.polimi.ingsw.is25am09.Model.PhysicalComponents;

/**
 * The type Physical component.
 */
public abstract class PhysicalComponent implements java.io.Serializable {
    private final String name;
    private final String description;

    /**
     * Instantiates a new Physical component.
     *
     * @param name        the name
     * @param description the description
     */
    public PhysicalComponent(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }
}
