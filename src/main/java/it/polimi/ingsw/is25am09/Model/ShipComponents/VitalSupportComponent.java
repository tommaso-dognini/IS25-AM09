package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a vital support component in a spaceship.
 * This component provides life support for specific alien types.
 * Extends the base ShipComponent class with functionality specific to supporting alien life.
 */
public final class VitalSupportComponent extends ShipComponent{
    /** The type of alien that this vital support component can sustain */
    private final AlienType color;

    /**
     * Constructs a new VitalSupportComponent with specified connectors, image path, and alien type.
     *
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param color the type of alien this vital support component is designed for
     */
    public VitalSupportComponent(Map<Side, Integer> connectorsMap, String path,
                                 AlienType color){
        super(connectorsMap, path);
        this.flipped=false;
        this.color = color;
    }

    /**
     * Gets the alien type that this vital support component is designed for.
     *
     * @return the alien type supported by this component
     */
    @Override
    public AlienType getVitalColor(){
        return color;
    }
}