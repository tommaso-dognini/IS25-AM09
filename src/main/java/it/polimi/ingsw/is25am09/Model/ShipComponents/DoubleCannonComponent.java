package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Double cannon component.
 */
public final class DoubleCannonComponent extends CannonComponent{

    /**
     * Instantiates a new Double cannon component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     */
    public DoubleCannonComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.pointing = Side.NORTH;
    }

    @Override
    public boolean isDouble(){
        return true;
    }
}
