package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Vital support component.
 */
public final class VitalSupportComponent extends ShipComponent{
    private final AlienType color;

    /**
     * Instantiates a new Vital support component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     * @param color         the color
     */
    public VitalSupportComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent,
                                 AlienType color) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.color = color;
    }

    @Override
    public AlienType getVitalColor(){
        return color;
    }
}