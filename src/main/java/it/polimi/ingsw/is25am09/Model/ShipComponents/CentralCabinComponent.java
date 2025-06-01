package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.List;
import java.util.Map;

/**
 * The type Central cabin component.
 */
public final class CentralCabinComponent extends CabinComponent{
    private final RocketColor color;

    /**
     * Instantiates a new Central cabin component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     * @param inhabitants   the inhabitants
     * @param color         the color
     */
    public CentralCabinComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent,
                                 List<InhabitantsType> inhabitants, RocketColor color) {
        super(connectorsMap, path, dumbComponent, inhabitants);
        this.flipped = true;
        this.color = color;
    }

    public RocketColor getColor() {
        return color;
    }
}
