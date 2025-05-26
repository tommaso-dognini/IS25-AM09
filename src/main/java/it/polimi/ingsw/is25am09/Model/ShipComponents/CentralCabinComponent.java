package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents the central cabin component of a spaceship.
 * This is the main cabin that determines the rocket's color and is always flipped.
 * Extends CabinComponent with additional color functionality.
 */
public final class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    /**
     * Constructs a new CentralCabinComponent with the specified parameters.
     * The central cabin is automatically set as flipped.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param inhabitants list of current inhabitants in the cabin
     * @param color the rocket color this central cabin represents
     */
    public CentralCabinComponent(Map<Side, Integer> connectorsMap, String path,
                                 List<InhabitantsType> inhabitants , RocketColor color) {
        super(connectorsMap, path, inhabitants);
        this.flipped=true;
        this.color = color;
    }

    /**
     * Gets the rocket color associated with this central cabin.
     * @return the rocket color
     */
    public RocketColor getColor() {
        return color;
    }
}
