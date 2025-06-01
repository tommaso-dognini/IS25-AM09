package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.Map;

/**
 * The type Double engine component.
 */
public final class DoubleEngineComponent extends EngineComponent{

    /**
     * Instantiates a new Double engine component.
     *
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent if it is a dumb component
     */
    public DoubleEngineComponent(Map<Side, Integer> connectorsMap, String path, boolean dumbComponent) {
        super(connectorsMap, path, dumbComponent);
        this.flipped = false;
        this.pointing = Side.SOUTH;
        this.active = false;
    }

    @Override
    public void activate(){
        try {
            super.activate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.active = true;
    }

    @Override
    public boolean isDouble(){
        return true;
    }
}
