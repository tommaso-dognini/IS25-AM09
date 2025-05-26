package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a double cannon component with enhanced firepower.
 * Extends CannonComponent but provides double the firing capability.
 * Inherits all rotation and pointing functionality from the parent class.
 */
public final class DoubleCannonComponent extends CannonComponent{

    /**
     * Constructs a new DoubleCannonComponent with the specified connectors and image path.
     * The double cannon initially points North and is not flipped.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     */
    public DoubleCannonComponent(Map<Side, Integer> connectorsMap, String path) {
        super(connectorsMap, path);
        this.flipped=false;
        this.pointing = Side.NORTH;
    }

    /**
     * Checks if this is a double cannon.
     * @return true since this is a double cannon component
     */
    @Override
    public boolean isDouble(){
        return true;
    }
}
