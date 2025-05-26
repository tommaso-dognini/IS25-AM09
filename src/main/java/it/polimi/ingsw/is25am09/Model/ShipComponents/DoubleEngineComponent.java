package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Represents a double engine component with enhanced propulsion.
 * Extends EngineComponent but provides double the engine power.
 * Can be activated and deactivated, initially pointing South.
 */
public final class DoubleEngineComponent extends EngineComponent{

    /**
     * Constructs a new DoubleEngineComponent with the specified connectors and image path.
     * The double engine initially points South and is inactive.
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     */
    public DoubleEngineComponent(Map<Side, Integer> connectorsMap, String path) {
        super(connectorsMap, path);
        this.flipped=false;
        this.pointing = Side.SOUTH;
        this.active = false;
    }

    /**
     * Activates the double engine component.
     * Calls the parent activation method and sets this engine as active.
     */
    @Override
    public void activate(){
        try {
            super.activate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.active = true;
    }

    /**
     * Deactivates the engine component.
     */
    @Override
    public void refuse(){
        this.active=false;
    }

    /**
     * Checks if this is a double engine.
     * @return true since this is a double engine component
     */
    @Override
    public boolean isDouble(){
        return true;
    }
}
